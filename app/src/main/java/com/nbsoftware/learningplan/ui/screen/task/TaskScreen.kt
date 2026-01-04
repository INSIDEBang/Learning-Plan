package com.nbsoftware.learningplan.ui.screen.task

import androidx.compose.animation.core.animateFloatAsState // 引入动画
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nbsoftware.learningplan.data.model.Subject
import com.nbsoftware.learningplan.ui.component.DeleteDialog
import com.nbsoftware.learningplan.ui.component.SubjectListBottomSheet
import com.nbsoftware.learningplan.ui.component.TaskCheckBox
import com.nbsoftware.learningplan.ui.component.TaskDatePicker
import com.nbsoftware.learningplan.util.Priority
import com.nbsoftware.learningplan.util.changeMillisToDateString
import kotlinx.coroutines.launch
import java.util.Calendar
import androidx.compose.foundation.layout.width // 导入 width Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nbsoftware.learningplan.ui.screen.subject.SubjectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    viewModel: TaskViewModel = hiltViewModel(),
    onBackButtonClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()

    val task by viewModel.task.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    var isDeleteDialogOpen by rememberSaveable { mutableStateOf(false) }
    var isDatePickerDialogOpen by rememberSaveable { mutableStateOf(false) }
    var isBottomSheetOpen by rememberSaveable { mutableStateOf(false) }

    var taskTitleError by rememberSaveable { mutableStateOf<String?>(null) }
    taskTitleError = when {
        task.title.isBlank() -> "请输入学习任务的名称"
        task.title.length < 2 -> "名称不能少于2个字符"
        task.title.length > 20 -> "名称不能长于20个字符"
        else -> null
    }

    DeleteDialog(
        isOpen = isDeleteDialogOpen,
        title = "删除学习记录",
        bodyText = "你确定要删除这个学习记录吗？你的学习时长将会因此受到影响。删除后将无法恢复!",
        onDismissRequest = { isDeleteDialogOpen = false },
        onConfirmButtonClick = {
            viewModel.deleteTask()
            isDeleteDialogOpen = false
        }
    )

    // 2. 将日期状态和更新逻辑连接到 TaskDatePicker
    TaskDatePicker(
        isOpen = isDatePickerDialogOpen,
        initialDate = task.dueDate,
        onDateSelected = { selectedDate ->
            selectedDate?.let {
                viewModel.onDateChange(it)
            }
        },
        onDismiss = { isDatePickerDialogOpen = false }
    )

    SubjectListBottomSheet(
        sheetState = sheetState,
        isOpen = isBottomSheetOpen,
        subjects = subjects,
        onDismissRequest = { isBottomSheetOpen = false },
        onSubjectClicked = { subject ->
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) isBottomSheetOpen = false
            }
            viewModel.onRelatedSubjectSelect(subject)
        }
    )

    Scaffold(
        topBar = {
            // 更新：使用当前选中的优先级颜色
            val currentPriorityColor = Priority.fromInt(task.priority).color

            TaskScreenTopBar(
                isTaskExist = task.id != null,
                isComplete = task.isComplete,
                checkBoxBorderColor = currentPriorityColor,
                onBackButtonClick = onBackButtonClick,
                onDeleteButtonClick = { isDeleteDialogOpen = true },
                onCheckBoxClick = { viewModel.onCompletionChange(!task.isComplete) }
            )
        }
    ) { paddingValue ->
        Column(
            modifier = Modifier
                .verticalScroll(state = rememberScrollState())
                .fillMaxSize()
                .padding(paddingValue)
                .padding(horizontal = 12.dp)
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = task.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text(text = "任务名") },
                singleLine = true,
                isError = taskTitleError != null && task.title.isNotBlank(),
                supportingText = { Text(text = taskTitleError.orEmpty()) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = task.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text(text = "备注") },
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "截止日期",
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 3. 显示格式化后的日期
                Text(
                    text = task.dueDate.changeMillisToDateString(),
                    style = MaterialTheme.typography.bodyLarge
                )
                IconButton(onClick = { isDatePickerDialogOpen = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "选择截止日期"
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "优先级",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Priority.entries.forEachIndexed { index, priority ->
                    val isSelected = priority.value == task.priority // 检查是否选中

                    // 目标权重值
                    val targetWeight = if (isSelected) 1.5f else 1f

                    // 使用动画平滑过渡权重值， durationMillis 设置一个合适的动画时长
                    val animatedWeight by animateFloatAsState(
                        targetValue = targetWeight,
                        animationSpec = tween(durationMillis = 300),
                        label = "priorityWeightAnimation"
                    )

                    // 目标颜色 alpha
                    val targetAlpha = if (isSelected) 1f else 0.7f
                    val animatedAlpha by animateFloatAsState(
                        targetValue = targetAlpha,
                        animationSpec = tween(durationMillis = 300),
                        label = "priorityAlphaAnimation"
                    )

                    // 目标文字 alpha
                    val targetContentAlpha = if (isSelected) 1f else 0.5f
                    val animatedContentAlpha by animateFloatAsState(
                        targetValue = targetContentAlpha,
                        animationSpec = tween(durationMillis = 300),
                        label = "priorityContentAlphaAnimation"
                    )


                    PriorityButton(
                        modifier = Modifier.weight(animatedWeight), // 应用动画权重
                        label = priority.title,
                        priorityColor = priority.color.copy(alpha = animatedAlpha), // 应用动画后的颜色 alpha
                        labelColor = Color.White.copy(alpha = animatedContentAlpha), // 应用动画后的文字 alpha
                        // 点击时更新 taskPriority 状态
                        onClick = { viewModel.onPriorityChange(priority) }
                    )

                    // 在每个按钮后添加 10.dp 间距，除了最后一个
                    if (index < Priority.entries.size - 1) {
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text(
                text = "关联到相关学习方向",
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 修复：使用 selectedSubject 状态变量
                val subjectText = task.relatedToSubject.ifEmpty { "选择学习方向" }

                // 显示关联的学习方向
                Text(
                    text = subjectText,
                    style = MaterialTheme.typography.bodyLarge
                )
                IconButton(onClick = { isBottomSheetOpen = true }) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "选择学习方向"
                    )
                }
            }

            Button(
                enabled = taskTitleError == null,
                onClick = { viewModel.upsertTask() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp)
            ) {
                Text(text = "保存")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskScreenTopBar(
    isTaskExist: Boolean,
    isComplete: Boolean,
    checkBoxBorderColor: Color,
    onBackButtonClick: () -> Unit,
    onDeleteButtonClick: () -> Unit,
    onCheckBoxClick: () -> Unit,
) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onBackButtonClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回"
                )
            }
        },
        title = {
            Text(
                text = "Task",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        actions = {
            if (isTaskExist) {
                TaskCheckBox(
                    isComplete = isComplete,
                    borderColor = checkBoxBorderColor,
                    onCheckBoxClick = onCheckBoxClick
                )
                IconButton(onClick = onDeleteButtonClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除任务"
                    )
                }
            }
        }
    )
}

@Composable
private fun PriorityButton(
    modifier: Modifier = Modifier,
    label: String,
    priorityColor: Color, // 接收动画后的颜色
    labelColor: Color,    // 接收动画后的文字颜色
    onClick: () -> Unit
) {
    // 使用 Surface 提供 Material 效果，确保点击效果
    Surface(
        modifier = modifier.padding(vertical = 2.dp),
        onClick = onClick,
        shape = RoundedCornerShape(8.dp), // 统一圆角
        color = priorityColor, // 直接使用传入的动画后的颜色
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 5.dp), // 增加内容填充，让按钮更饱满
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = labelColor, // 直接使用传入的动画后的文字颜色
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}