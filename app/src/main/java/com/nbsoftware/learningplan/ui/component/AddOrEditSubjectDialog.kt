package com.nbsoftware.learningplan.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nbsoftware.learningplan.data.model.Subject

// 定义一个Saver来告诉rememberSaveable如何保存和恢复List<Color>
// val ColorListSaver = listSaver<List<Color>, Int>(
//     save = { colorList -> colorList.map { it.toArgb() } },
//     restore = { intList -> listOf(intList.map { Color(it) }) } // 注意这里的嵌套
// )

data class DialogState(
    val subjectName: String = "",
    val goalHours: String = "",
    val colors: List<Int> = Subject.subjectCardColors.random().map { it.toArgb() }
)

@Composable
fun AddOrEditSubjectDialog(
    isOpen: Boolean,
    isAdd: Boolean,
    dialogState: DialogState,
    onSubjectNameChange: (String) -> Unit,
    onGoalHoursChange: (String) -> Unit,
    onColorsChange: (List<Int>) -> Unit,
    onDismissRequest: () -> Unit,
    onConfirmButtonClick: () -> Unit
) {
    var subjectNameError by rememberSaveable { mutableStateOf<String?>(null) }
    var goalHoursError by rememberSaveable { mutableStateOf<String?>(null) }

    subjectNameError = when {
        dialogState.subjectName.isBlank() -> "请输入学习方向的名称"
        dialogState.subjectName.length < 2 -> "名称不能少于2个字符"
        dialogState.subjectName.length > 20 -> "名称不能长于20个字符"
        else -> null
    }
    goalHoursError = when {
        dialogState.goalHours.isBlank() -> "请输入目标学习时长"
        dialogState.goalHours.toFloatOrNull() == null -> "请输入一个有效的数字"
        dialogState.goalHours.toFloat() < 1f -> "时长不能少于1小时"
        dialogState.goalHours.toFloat() > 1000f -> "时长不能高于1000小时"
        else -> null
    }

    if (isOpen) {
        AlertDialog(
            title = { Text(text = if (isAdd) "添加学习方向" else "编辑学习方向") },
            onDismissRequest = { onDismissRequest() },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    // 卡片背景颜色选择区域
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Subject.subjectCardColors.forEach { colors ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (colors == dialogState.colors.map { Color(it) }) Color.Black else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .background(brush = Brush.verticalGradient(colors))
                                    .clickable { onColorsChange(colors.map { it.toArgb() }) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = dialogState.subjectName,
                        onValueChange = { onSubjectNameChange(it) },
                        label = { Text(text = "学习方向名称") },
                        singleLine = true,
                        isError = subjectNameError != null && dialogState.subjectName.isNotBlank(),
                        supportingText = { Text(text = subjectNameError.orEmpty()) },
                        trailingIcon = {
                            if (dialogState.subjectName.isNotEmpty()) {
                                IconButton(onClick = { onSubjectNameChange("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "清除学习方向名称"
                                    )
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = dialogState.goalHours,
                        onValueChange = { onGoalHoursChange(it) },
                        label = { Text(text = "目标时长（小时）") },
                        singleLine = true,
                        isError = goalHoursError != null && dialogState.goalHours.isNotBlank(),
                        supportingText = { Text(text = goalHoursError.orEmpty()) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        trailingIcon = {
                            // 只有当 goalHours 不为空时才显示清除图标
                            if (dialogState.goalHours.isNotEmpty()) {
                                IconButton(onClick = { onGoalHoursChange("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "清除目标时长"
                                    )
                                }
                            }
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRequest) {
                    Text(text = "取消")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmButtonClick,
                    enabled = subjectNameError == null && goalHoursError == null
                ) {
                    Text(text = "保存")
                }
            }
        )
    }
}