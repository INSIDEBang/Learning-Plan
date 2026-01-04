package com.nbsoftware.learningplan.util

import androidx.compose.material3.SnackbarDuration
import androidx.compose.ui.graphics.Color
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 定义任务的优先级级别。
 *
 * 每个级别包含标题、用于UI显示的颜色以及一个整数值。
 *
 * @property title 优先级名称（例如："Low"）。
 * @property color 优先级对应的 [Color]，用于 UI 渲染。
 * @property value 优先级的整数表示，用于数据库存储或转换。
 */
enum class Priority(val title: String, val color: Color, val value: Int) {
    // 使用标准且对比度更高的颜色定义优先级
    LOW(title = "Low", color = Color(0xFF4CAF50), value = 0),      // 绿色
    MEDIUM(title = "Medium", color = Color(0xFFFF9800), value = 1), // 橙色
    HIGH(title = "High", color = Color(0xFFF44336), value = 2);     // 红色

    companion object {
        /**
         * 根据给定的整数值获取对应的 [Priority] 枚举实例。
         *
         * 如果找不到匹配的值，默认返回 [MEDIUM] 优先级。
         *
         * @param value 要查找的优先级整数值。
         * @return 对应的 [Priority] 实例。
         */
        fun fromInt(value: Int?) = Priority.entries.firstOrNull { it.value == value } ?: MEDIUM
    }
}

/**
 * 将可空的 [Long] 类型毫秒时间戳转换为格式化的日期字符串。
 *
 * 如果接收者（时间戳）为 null，则返回当前系统日期。
 *
 * @receiver [Long]? 表示一个可为空的毫秒时间戳（自纪元以来的毫秒数）。
 * @return [String] 格式化的日期字符串，格式为 "dd MMM yyyy" (例如: "05 Nov 2025")。
 */
fun Long?.changeMillisToDateString(): String {
    val date: LocalDate = this?.let {
        Instant
            .ofEpochMilli(it)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    } ?: LocalDate.now()
    // 使用 Locale.CHINA 明确指定中文格式，以确保月份显示为“月”
    return date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.CHINA))
}

/**
 * 将持续时间（单位：秒）转换为格式化的小时数 [Float]。
 *
 * 计算结果将四舍五入保留两位小数。
 *
 * @receiver [Long] 表示持续时间（单位：秒）。
 * @return [Float] 转换后的小时数。
 */
fun Long.toHours(): Float {
    val hours = this.toFloat() / 3600f
    return "%.2f".format(hours).toFloat()
}

/**
 * 定义用于触发 UI 事件的密封类，主要用于控制 SnackBar 消息和导航。
 */
sealed class SnackBarEvent {
    /**
     * 用于显示 Snackbar 消息的事件。
     *
     * @property message 要显示的消息内容。
     * @property duration Snackbar 的显示持续时间，默认为 [SnackbarDuration.Short]。
     */
    data class ShowSnackBar(
        val message: String,
        val duration: SnackbarDuration = SnackbarDuration.Short
    ) : SnackBarEvent()

    /**
     * 导航回上一级界面的事件。
     */
    data object NavigateUp : SnackBarEvent()
}

/**
 * 将整数转换为字符串，并在左侧填充零，确保其长度至少为 2 位。
 *
 * 常用于时间（小时、分钟、秒）格式化。
 *
 * @receiver [Int] 要填充的数字。
 * @return [String] 填充后的字符串（例如：5 转换为 "05"）。
 */
fun Int.pad(): String {
    return this.toString().padStart(length = 2, padChar = '0')
}