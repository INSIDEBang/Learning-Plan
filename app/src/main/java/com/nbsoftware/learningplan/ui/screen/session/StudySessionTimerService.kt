package com.nbsoftware.learningplan.ui.screen.session

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationCompat
import com.nbsoftware.learningplan.util.Constants.ACTION_SERVICE_CANCEL
import com.nbsoftware.learningplan.util.Constants.ACTION_SERVICE_START
import com.nbsoftware.learningplan.util.Constants.ACTION_SERVICE_STOP
import com.nbsoftware.learningplan.util.Constants.NOTIFICATION_CHANNEL_ID
import com.nbsoftware.learningplan.util.Constants.NOTIFICATION_CHANNEL_NAME
import com.nbsoftware.learningplan.util.Constants.NOTIFICATION_ID
import com.nbsoftware.learningplan.util.pad
import dagger.hilt.android.AndroidEntryPoint
import java.util.Timer
import javax.inject.Inject
import kotlin.concurrent.fixedRateTimer
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * 计时器的状态枚举。
 */
enum class TimerState {
    IDLE,    // 空闲状态（未开始或已重置）
    STARTED, // 正在计时
    STOPPED  // 暂停计时
}

/**
 * 学习会话计时服务所。
 *
 * 这是一个前台服务，用于在后台持续追踪用户的学习时长。
 * 它维护了计时器的状态，并通过 Jetpack Compose 的 State 将数据暴露给 UI 层。
 * 同时，它管理系统通知，确保服务在应用退到后台时不会被系统杀死。
 */
@AndroidEntryPoint
class StudySessionTimerService : Service() {

    /**
     * 注入系统通知管理器，用于创建和取消通知。
     */
    @Inject
    lateinit var notificationManager: NotificationManager

    /**
     * 注入通知构建器，已预设基本配置（由 NotificationModule 提供）。
     * 用于构建前台服务的持久通知。
     */
    @Inject
    lateinit var notificationBuilder: NotificationCompat.Builder
    
    /**
     * 服务绑定的 Binder 实例。
     * 客户端通过此 Binder 获取 [StudySessionTimerService] 的实例，从而观察状态变化。
     */
    private val binder = StudySessionTimerBinder()

    /**
     * 内部计时器实例，用于执行周期性任务。
     */
    private lateinit var timer: Timer

    /**
     * 当前累计的学习时长（核心数据源）。
     * 每次计时器触发时会增加 1 秒。
     */
    var duration: Duration = Duration.ZERO
        private set

    /**
     * 秒数的字符串表示（UI 状态，两位数字）。
     * 例如："05", "59"。
     */
    var seconds = mutableStateOf("00")
        private set

    /**
     * 分钟数的字符串表示（UI 状态，两位数字）。
     * 例如："01", "30"。
     */
    var minutes = mutableStateOf("00")
        private set

    /**
     * 小时数的字符串表示（UI 状态，两位数字）。
     * 例如："00", "12"。
     */
    var hours = mutableStateOf("00")
        private set

    /**
     * 当前计时器的运行状态（UI 状态）。
     * 用于驱动 UI 显示“开始”、“暂停”或“停止”按钮。
     */
    var currentTimerState = mutableStateOf(TimerState.IDLE)
        private set

    /**
     * 关联的学习科目 ID（UI 状态）。
     * 标识当前正在进行哪个科目的学习会话。
     */
    var subjectId = mutableStateOf<Int?>(null)

    /**
     * 关联的学习科目名称（UI 状态）。
     * 用于在通知栏显示当前正在学习的科目。
     */
    var subjectName = mutableStateOf("")

    /**
     * 绑定服务时调用。
     *
     * @param intent 传递给 bindService 的 Intent。
     * @return 返回 [binder] 实例，允许 Activity/Fragment 获取服务实例。
     */
    override fun onBind(intent: Intent?) = binder

    /**
     * 启动服务时调用（通常由 startService 或 startForegroundService 触发）。
     *
     * 处理来自 Intent 的指令：
     * - [ACTION_SERVICE_START]: 启动前台服务并开始计时。
     * - [ACTION_SERVICE_STOP]: 暂停计时。
     * - [ACTION_SERVICE_CANCEL]: 停止计时并关闭服务。
     */
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.action.let {
            when (it) {
                ACTION_SERVICE_START -> {
                    startForegroundService()
                    startTimer { hours, minutes, seconds ->
                        updateNotification(hours, minutes, seconds)
                    }
                }

                ACTION_SERVICE_STOP -> {
                    stopTimer()
                }

                ACTION_SERVICE_CANCEL -> {
                    stopTimer()
                    cancelTimer()
                    stopForegroundService()
                }
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    /**
     * 创建通知渠道。
     * 这是 Android 8.0 (API 26) 及以上版本启动前台服务所必需的。
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID, NOTIFICATION_CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW
        )
        notificationManager.createNotificationChannel(channel)
    }

    private fun updateNotification(hours: String, minutes: String, seconds: String) {
        notificationManager.notify(
            NOTIFICATION_ID,
            notificationBuilder
                .setContentTitle("正在学习：${subjectName.value}")
                .setContentText("$hours:$minutes:$seconds")
                .build()
        )
    }

    /**
     * 启动前台服务。
     * 创建通知渠道并显示持续的通知，提升服务优先级。
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun startForegroundService() {
        createNotificationChannel()
        startForeground(
            NOTIFICATION_ID, 
            notificationBuilder
                .setContentTitle("正在学习：${subjectName.value}")
                .build()
        )
    }

    /**
     * 停止前台服务。
     * 移除状态栏通知并停止服务。
     */
    private fun stopForegroundService() {
        notificationManager.cancel(NOTIFICATION_ID)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    /**
     * 启动计时逻辑。
     *
     * 设置状态为 STARTED，并启动一个固定频率（每秒）的定时任务。
     * 每次触发时增加时长，更新 UI 状态，并调用回调。
     *
     * @param onTick 每秒触发的回调，参数为格式化后的 时、分、秒 字符串。
     */
    private fun startTimer(
        onTick: (h: String, m: String, s: String) -> Unit
    ) {
        currentTimerState.value = TimerState.STARTED
        timer = fixedRateTimer(initialDelay = 1000L, period = 1000L) {
            duration = duration.plus(1.seconds)
            updateTimeUnits()
            onTick(hours.value, minutes.value, seconds.value)
        }
    }

    /**
     * 暂停计时。
     * 取消当前的定时任务，并将状态设置为 STOPPED。
     */
    private fun stopTimer() {
        if (this::timer.isInitialized) {
            timer.cancel()
        }
        currentTimerState.value = TimerState.STOPPED
    }

    /**
     * 取消计时并重置。
     * 重置时长为 0，更新显示状态，并将状态设置为 IDLE。
     */
    private fun cancelTimer() {
        duration = Duration.ZERO
        updateTimeUnits()
        currentTimerState.value = TimerState.IDLE
    }

    /**
     * 更新时间单位状态。
     * 将当前的 [duration] 对象分解为 时、分、秒，并更新对应的 MutableState。
     */
    private fun updateTimeUnits() {
        duration.toComponents { hours, minutes, seconds, _ ->
            this@StudySessionTimerService.hours.value = hours.toInt().pad()
            this@StudySessionTimerService.minutes.value = minutes.pad()
            this@StudySessionTimerService.seconds.value = seconds.pad()
        }
    }

    /**
     * 自定义 Binder 类。
     * 用于向客户端提供当前 Service 实例的访问权限。
     */
    inner class StudySessionTimerBinder : Binder() {
        fun getService(): StudySessionTimerService = this@StudySessionTimerService
    }
}