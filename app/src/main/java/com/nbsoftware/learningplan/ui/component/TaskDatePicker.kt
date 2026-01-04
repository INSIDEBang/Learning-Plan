package com.nbsoftware.learningplan.ui.component

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDatePicker(
    isOpen: Boolean,
    initialDate: Long, // 添加 initialDate 参数
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    // 使用 initialDate 初始化 DatePicker 的状态
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate
    )

    if (isOpen) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    onDateSelected(datePickerState.selectedDateMillis)
                    onDismiss()
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}