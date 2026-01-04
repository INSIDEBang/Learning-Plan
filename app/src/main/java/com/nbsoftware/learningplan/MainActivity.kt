package com.nbsoftware.learningplan

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import com.nbsoftware.learningplan.ui.navigation.LearningPlanNavHost
import com.nbsoftware.learningplan.ui.navigation.rememberLearningPlanNavController
import com.nbsoftware.learningplan.ui.screen.session.StudySessionTimerService
import com.nbsoftware.learningplan.ui.theme.LearningPlanTheme
import com.nbsoftware.learningplan.util.SnackBarEvent
import com.nbsoftware.learningplan.util.SnackBarHandler
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var isBound by mutableStateOf(false)
    private lateinit var timerService: StudySessionTimerService

    @Inject
    lateinit var snackBarHandler: SnackBarHandler

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(p0: ComponentName?, service: IBinder?) {
            val binder = service as StudySessionTimerService.StudySessionTimerBinder
            timerService = binder.getService()
            isBound = true // 标记绑定成功，触发 Compose 重组
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            isBound = false
        }
    }

    // --- 新增：在生命周期中绑定和解绑 ---
    override fun onStart() {
        super.onStart()
        // 启动并绑定服务
        Intent(this, StudySessionTimerService::class.java).also { intent ->
            bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun onStop() {
        super.onStop()
        // 解绑服务防止内存泄漏
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LearningPlanTheme {
                val snackBarHostState = remember { SnackbarHostState() }
                val learningPlanNavController = rememberLearningPlanNavController()

                LaunchedEffect(Unit) {
                    snackBarHandler.snackBarEventFlow.collectLatest { event ->
                        when (event) {
                            is SnackBarEvent.ShowSnackBar -> {
                                // 处理 Snackbar 提示
                                snackBarHostState.showSnackbar(
                                    event.message,
                                    duration = event.duration
                                )
                            }

                            is SnackBarEvent.NavigateUp -> {
                                // 处理全局导航事件
                                learningPlanNavController.upPress()
                            }
                        }
                    }
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
                ) { paddingValues ->
                    if (isBound) {
                        LearningPlanNavHost(
                            modifier = Modifier.padding(paddingValues),
                            learningPlanNavController = learningPlanNavController,
                            timerService = timerService // 此时 timerService 保证已经初始化
                        )
                    }
                }
            }
        }
        requestPermission()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun requestPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
            0
        )
    }
}


