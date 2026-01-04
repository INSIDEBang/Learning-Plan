package com.nbsoftware.learningplan.ui.screen.subject

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nbsoftware.learningplan.R
import com.nbsoftware.learningplan.ui.component.AddOrEditSubjectDialog
import com.nbsoftware.learningplan.ui.component.CountCard
import com.nbsoftware.learningplan.ui.component.DeleteDialog
import com.nbsoftware.learningplan.ui.component.studySessionsList
import com.nbsoftware.learningplan.ui.component.tasksList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectScreen(
    viewModel: SubjectViewModel = hiltViewModel(),
    onBackButtonClick: () -> Unit,
    onAddTaskButtonClick: (Int) -> Unit,
    onTaskCardClick: (Int, Int) -> Unit
) {
    val subjectDataState by viewModel.subjectScreenState.collectAsStateWithLifecycle()
    val taskList by viewModel.tasks.collectAsStateWithLifecycle()
    val recentSessions by viewModel.recentSessions.collectAsStateWithLifecycle()
    val dialogState by viewModel.dialogState.collectAsStateWithLifecycle()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val listState = rememberLazyListState()
    val isFABExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    val snackBarHostState = remember { SnackbarHostState() }

    var isAddOrEditSubjectDialogOpen by rememberSaveable { mutableStateOf(false) }
    var isDeleteSubjectDialogOpen by rememberSaveable { mutableStateOf(false) }
    var isDeleteSessionDialogOpen by rememberSaveable { mutableStateOf(false) }

    AddOrEditSubjectDialog(
        isOpen = isAddOrEditSubjectDialogOpen,
        isAdd = false,
        dialogState = dialogState,
        onSubjectNameChange = viewModel::onDialogSubjectNameChange,
        onGoalHoursChange = viewModel::onDialogGoalHoursChange,
        onColorsChange = viewModel::onDialogColorChange,
        onDismissRequest = {
            viewModel.onDialogSubjectNameChange(subjectDataState.subject.name)
            viewModel.onDialogGoalHoursChange(subjectDataState.subject.goalHours.toString())
            viewModel.onDialogColorChange(subjectDataState.subject.colors)
            isAddOrEditSubjectDialogOpen = false
        },
        onConfirmButtonClick = {
            viewModel.updateSubject()
            isAddOrEditSubjectDialogOpen = false
        }
    )

    DeleteDialog(
        isOpen = isDeleteSubjectDialogOpen,
        title = "删除学习方向",
        bodyText = "你确定要删除这个学习方向吗？与其相关的学习任务与学习记录都将被永久移除！",
        onDismissRequest = { isDeleteSubjectDialogOpen = false },
        onConfirmButtonClick = {
            viewModel.deleteSubject()
            isDeleteSubjectDialogOpen = false
        }
    )

    DeleteDialog(
        isOpen = isDeleteSessionDialogOpen,
        title = "删除学习记录",
        bodyText = "你确定要删除这个学习记录吗？你的学习时长将会因此受到影响。删除后将无法恢复!",
        onDismissRequest = { isDeleteSessionDialogOpen = false },
        onConfirmButtonClick = {
            viewModel.deleteSession()
            isDeleteSessionDialogOpen = false
        }
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        topBar = {
            SubjectScreenTopBar(
                title = subjectDataState.subject.name,
                onBackButtonClick = onBackButtonClick,
                onDeleteButtonClick = { isDeleteSubjectDialogOpen = true },
                onEditButtonClick = {
                    viewModel.onOpenEditDialog()
                    isAddOrEditSubjectDialogOpen = true
                },
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    subjectDataState.subject.id?.let {
                        onAddTaskButtonClick(it)
                    }
                },
                icon = { Icon(imageVector = Icons.Default.Add, contentDescription = "Add") },
                text = { Text(text = "创建任务") },
                expanded = isFABExpanded
            )
        }
    ) { paddingValue ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValue)
        ) {
            item {
                SubjectOverviewSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    studiedHours = subjectDataState.studiedHours.toString(),
                    goalHours = subjectDataState.subject.goalHours.toString(),
                    progress = subjectDataState.progress
                )
            }

            tasksList(
                emptyListText = R.string.empty_upcoming_tasks,
                emptyImage = R.drawable.img_tasks2,
                title = "正在进行中的任务",
                tasks = taskList.upcomingTasks,
                haveAddButton = false,
                onAddIconClicked = { },
                onTaskCardClick = { taskId ->
                    subjectDataState.subject.id?.let { subjectId ->
                        onTaskCardClick(
                            taskId,
                            subjectId
                        )
                    }
                },
                onCheckBoxClick = { task -> viewModel.updateTask(task) }
            )

            tasksList(
                emptyListText = R.string.empty_completed_tasks,
                emptyImage = R.drawable.img_tasks3,
                title = "已完成的任务",
                tasks = taskList.completedTasks,
                haveAddButton = false,
                onAddIconClicked = { },
                onTaskCardClick = { taskId ->
                    subjectDataState.subject.id?.let { subjectId ->
                        onTaskCardClick(
                            taskId,
                            subjectId
                        )
                    }
                },
                onCheckBoxClick = { task -> viewModel.updateTask(task) }
            )
            item {
                Spacer(modifier = Modifier.height(20.dp))
            }

            studySessionsList(
                emptyListText = R.string.empty_sessions,
                emptyImage = R.drawable.img_record2,
                sessions = recentSessions,
                onDeleteIconClick = {
                    viewModel.onChangeWillDeletedSession(it)
                    isDeleteSessionDialogOpen = true
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectScreenTopBar(
    title: String,
    onBackButtonClick: () -> Unit,
    onDeleteButtonClick: () -> Unit,
    onEditButtonClick: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior
) {
    MediumTopAppBar(
        scrollBehavior = scrollBehavior,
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
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.headlineMedium
            )
        },
        actions = {
            IconButton(onClick = {
                Log.d("SubjectScreen", "Delete button clicked!")
                onDeleteButtonClick()
            }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除学习方向"
                )
            }
            IconButton(onClick = onEditButtonClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "编辑学习方向"
                )
            }
        }
    )
}

@Composable
private fun SubjectOverviewSection(
    modifier: Modifier,
    studiedHours: String,
    goalHours: String,
    progress: Float
) {
    val progressPercentage = remember(key1 = progress) {
        (progress * 100).toInt().coerceIn(0, 100)
    }

    Row(
        modifier = modifier.padding(end = 5.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CountCard(
            modifier = Modifier.weight(1f),
            headingText = "目标时长",
            count = goalHours
        )
        Spacer(modifier = Modifier.width(10.dp))
        CountCard(
            modifier = Modifier.weight(1f),
            headingText = "学习时长",
            count = studiedHours
        )
        Spacer(modifier = Modifier.width(15.dp))
        Box(
            modifier = Modifier.size(72.dp),
            contentAlignment = Alignment.Center
        ) {
            val strokeWidth = 12.dp
            val backgroundArcColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            val progressArcColor = MaterialTheme.colorScheme.primary

            val totalCircle = 360f
            val smallGapAngle = if (progress == 1f || progress == 0f) 0f else 25f // 微小的间隙角度

            val totalDrawableAngle = totalCircle - 2 * smallGapAngle

            // 进度圆弧的扫描角度，减去微小的间隙
            val progressSweepAngle = totalDrawableAngle * progress

            // 剩余圆弧的扫描角度，减去微小的间隙
            val remainingSweepAngle = totalDrawableAngle * (1 - progress)

            // 确保总角度仍为 360 - 2 * gap
            val startAngle = -90f + smallGapAngle / 2f

            Canvas(modifier = Modifier.fillMaxSize()) {
                // 绘制"已完成"的圆弧
                drawArc(
                    color = progressArcColor,
                    startAngle = startAngle,
                    sweepAngle = progressSweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )

                // 绘制"未完成"的圆弧
                // 剩余弧的起点 = 进度弧终点 + 间隙
                val remainingStartAngle = startAngle + progressSweepAngle + smallGapAngle

                drawArc(
                    color = backgroundArcColor,
                    startAngle = remainingStartAngle,
                    sweepAngle = remainingSweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )
            }
            Text(
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 20.sp),
                text = "$progressPercentage%"
            )
        }
    }
}