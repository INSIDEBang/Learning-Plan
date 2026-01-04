package com.nbsoftware.learningplan.ui.screen.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nbsoftware.learningplan.R
import com.nbsoftware.learningplan.data.model.Session
import com.nbsoftware.learningplan.data.model.Subject
import com.nbsoftware.learningplan.ui.component.AddOrEditSubjectDialog
import com.nbsoftware.learningplan.ui.component.CountCard
import com.nbsoftware.learningplan.ui.component.DeleteDialog
import com.nbsoftware.learningplan.ui.component.DialogState
import com.nbsoftware.learningplan.ui.component.SubjectCard
import com.nbsoftware.learningplan.ui.component.studySessionsList
import com.nbsoftware.learningplan.ui.component.tasksList

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onSubjectCardClick: (Int) -> Unit,
    onStartSessionButtonClick: () -> Unit,
    onAddTaskClick: () -> Unit,
    onTaskCardClick: (Int) -> Unit
) {
    val state by viewModel.countState.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val sessions by viewModel.recentSessions.collectAsStateWithLifecycle()
    val dialogState by viewModel.dialogState.collectAsStateWithLifecycle()

    val snackBarHostState = remember { SnackbarHostState() }

    var isAddSubjectDialogOpen by rememberSaveable { mutableStateOf(false) }
    var isDeleteSessionDialogOpen by rememberSaveable { mutableStateOf(false) }

    AddOrEditSubjectDialog(
        isOpen = isAddSubjectDialogOpen,
        isAdd = true,
        dialogState = dialogState,
        onSubjectNameChange = { viewModel.onDialogSubjectNameChange(it) },
        onGoalHoursChange = { viewModel.onDialogGoalHoursChange(it) },
        onColorsChange = { viewModel.onDialogColorChange(it) },
        onDismissRequest = { isAddSubjectDialogOpen = false },
        onConfirmButtonClick = {
            viewModel.saveSubject()
            isAddSubjectDialogOpen = false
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
        topBar = { DashboardScreenTopBar() },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                CountCardsSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    subjectCount = state.totalSubjectCount,
                    studiedHours = state.totalStudiedHours.toString(),
                    goalHours = state.totalGoalStudyHours.toString()
                )
            }

            item {
                SubjectCardsSection(
                    modifier = Modifier.fillMaxWidth(),
                    subjectList = subjects,
                    onAddIconClicked = { isAddSubjectDialogOpen = true },
                    onSubjectCardClick = { subjectId ->
                        onSubjectCardClick(subjectId)
                    }
                )

                Button(
                    onClick = {
                        if (subjects.isEmpty()) {
                            isAddSubjectDialogOpen = true
                        } else {
                            onStartSessionButtonClick()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp, vertical = 6.dp)
                ) {
                    Text(text = "开始学习")
                }
            }

            // 任务清单
            tasksList(
                emptyListText = R.string.empty_tasks,
                emptyImage = R.drawable.img_tasks,
                title = "任务清单",
                tasks = tasks,
                onAddIconClicked = { onAddTaskClick() },
                onTaskCardClick = { onTaskCardClick(it) },
                onCheckBoxClick = { viewModel.updateTask(it) }
            )

            // 学习记录
            studySessionsList(
                emptyListText = R.string.empty_sessions,
                emptyImage = R.drawable.img_record,
                sessions = sessions,
                onDeleteIconClick = {
                    viewModel.onChangeWillDeletedSession(it)
                    isDeleteSessionDialogOpen = true
                }
            )
        }
    }
}

// 顶部标题栏
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScreenTopBar() {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "Study Plan",
                style = MaterialTheme.typography.headlineMedium
            )
        }
    )
}

// 统计区域
@Composable
private fun CountCardsSection(
    modifier: Modifier,
    subjectCount: Int,
    studiedHours: String,
    goalHours: String
) {
    Row(modifier = modifier) {
        CountCard(
            modifier = Modifier.weight(1f),
            headingText = "课程数量",
            count = "$subjectCount"
        )
        Spacer(modifier = Modifier.width(10.dp))
        CountCard(
            modifier = Modifier.weight(1f),
            headingText = "学习时长",
            count = studiedHours
        )
        Spacer(modifier = Modifier.width(10.dp))
        CountCard(
            modifier = Modifier.weight(1f),
            headingText = "目标时长",
            count = goalHours
        )
    }
}

// 学习方向卡片展示区
@Composable
private fun SubjectCardsSection(
    modifier: Modifier,
    subjectList: List<Subject>,
    emptyListText: Int = R.string.empty_subjects,
    onAddIconClicked: () -> Unit,
    onSubjectCardClick: (Int) -> Unit
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "学习方向",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 12.dp)
            )
            IconButton(onClick = onAddIconClicked) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "添加新方向"
                )
            }
        }

        if (subjectList.isEmpty()) {
            Image(
                modifier = Modifier
                    .width(240.dp)
                    .height(160.dp)
                    .align(Alignment.CenterHorizontally),
                painter = painterResource(R.drawable.img_books),
                contentDescription = stringResource(id = emptyListText)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(id = emptyListText),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp)
            ) {
                items(subjectList) { subject ->
                    SubjectCard(
                        subjectName = subject.name,
                        gradientColors = subject.colors.map { colorInt -> Color(colorInt) },
                        onClick = { onSubjectCardClick(subject.id!!) }
                    )
                }
            }
        }
    }
}
