package com.nbsoftware.learningplan.ui.screen.session

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nbsoftware.learningplan.R
import com.nbsoftware.learningplan.ui.component.DeleteDialog
import com.nbsoftware.learningplan.ui.component.SubjectListBottomSheet
import com.nbsoftware.learningplan.ui.component.studySessionsList
import com.nbsoftware.learningplan.util.Constants.ACTION_SERVICE_CANCEL
import com.nbsoftware.learningplan.util.Constants.ACTION_SERVICE_START
import com.nbsoftware.learningplan.util.Constants.ACTION_SERVICE_STOP
import kotlinx.coroutines.launch
import kotlin.time.DurationUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(
    viewModel: SessionViewModel = hiltViewModel(),
    timerService: StudySessionTimerService,
    onBackButtonClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()

    val hours by timerService.hours
    val minutes by timerService.minutes
    val seconds by timerService.seconds
    val currentTimerState by timerService.currentTimerState

    val state by viewModel.state.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()

    var isBottomSheetOpen by remember { mutableStateOf(false) }
    var isDeleteDialogOpen by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = subjects) {
        val subjectId = timerService.subjectId.value
        if (subjectId != null) {
            val subjectName = subjects.find { it.id == subjectId }?.name ?: ""
            viewModel.onChangeSubject(
                subjectId = subjectId,
                relatedToSubject = subjectName
            )
        }
    }

    SubjectListBottomSheet(
        sheetState = sheetState,
        isOpen = isBottomSheetOpen,
        subjects = subjects,
        onDismissRequest = { isBottomSheetOpen = false },
        onSubjectClicked = { subject ->
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) isBottomSheetOpen = false
            }
            viewModel.onChangeSubject(subject.id!!, subject.name)
        })

    DeleteDialog(
        isOpen = isDeleteDialogOpen,
        title = "删除学习记录",
        bodyText = "你确定要删除这个学习记录吗？你的学习时长将会因此受到影响。删除后将无法恢复!",
        onDismissRequest = {
            viewModel.onChangeWillDeletedSession(null)
            isDeleteDialogOpen = false
        },
        onConfirmButtonClick = {
            viewModel.deleteSession()
            isDeleteDialogOpen = false
        }
    )

    Scaffold(
        topBar = {
            SessionScreenTopBar(
                onBackButtonClick = { onBackButtonClick() },
                subjectName = state.relatedToSubject,
                timerState = currentTimerState,
                onSubjectActionClick = {
                    if (currentTimerState == TimerState.IDLE) {
                        isBottomSheetOpen = true
                    } else {
                        viewModel.notifyToFinishSession()
                    }
                }
            )
        }) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                TimerSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    hours = hours,
                    minutes = minutes,
                    seconds = seconds
                )
            }

            item {
                ButtonsSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    onStartButtonClick = {
                        if (state.subjectId != null && state.relatedToSubject != null) {
                            // 在启动服务前设置科目 ID 和科目名称，确保通知栏能显示正确信息
                            timerService.subjectId.value = state.subjectId
                            timerService.subjectName.value = state.relatedToSubject ?: ""
                            
                            ServiceHelper.triggerForegroundService(
                                context = context,
                                action = if (currentTimerState == TimerState.STARTED) {
                                    ACTION_SERVICE_STOP
                                } else ACTION_SERVICE_START
                            )
                        } else {
                            viewModel.notifyToUpdateSubject()
                        }
                    },
                    onCancelButtonClick = {
                        ServiceHelper.triggerForegroundService(
                            context = context, action = ACTION_SERVICE_CANCEL
                        )
                    },
                    onFinishButtonClick = {
                        val duration = timerService.duration.toLong(DurationUnit.SECONDS)
                        if (duration >= 30) {
                            ServiceHelper.triggerForegroundService(
                                context = context, action = ACTION_SERVICE_CANCEL
                            )
                        }
                        viewModel.insertSession(duration)
                    },
                    timerState = currentTimerState
                )
            }

            studySessionsList(
                sessions = sessions,
                emptyListText = R.string.empty_sessions,
                emptyImage = R.drawable.img_record3,
                onDeleteIconClick = { session ->
                    viewModel.onChangeWillDeletedSession(session)
                    isDeleteDialogOpen = true
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionScreenTopBar(
    subjectName: String?,
    timerState: TimerState,
    onBackButtonClick: () -> Unit,
    onSubjectActionClick: () -> Unit
) {
    TopAppBar(navigationIcon = {
        IconButton(onClick = onBackButtonClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回"
            )
        }
    }, title = {
        Text(text = "开始学习", style = MaterialTheme.typography.headlineSmall)
    }, actions = {
        OutlinedButton(
            onClick = onSubjectActionClick,
            modifier = Modifier
                .padding(end = 8.dp)
                .widthIn(max = 160.dp)
                .animateContentSize(animationSpec = tween(durationMillis = 300)),
            contentPadding = if (timerState != TimerState.IDLE) PaddingValues(horizontal = 12.dp) else PaddingValues(start = 12.dp, end = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subjectName ?: "请选择学习方向",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (timerState == TimerState.IDLE) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "选择学习方向"
                    )
                }
            }
        }
    })
}

@Composable
private fun TimerSection(
    modifier: Modifier, hours: String, minutes: String, seconds: String
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,

        ) {
        Box(
            modifier = Modifier
                .size(300.dp)
                .border(15.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape)
        )
        Row {
            AnimatedContent(
                targetState = hours,
                label = hours,
                transitionSpec = { timerTextAnimation() }) { hours ->
                Text(
                    text = "$hours:",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 55.sp)
                )
            }
            AnimatedContent(
                targetState = minutes,
                label = minutes,
                transitionSpec = { timerTextAnimation() }) { minutes ->
                Text(
                    text = "$minutes:",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 55.sp)
                )
            }
            AnimatedContent(
                targetState = seconds,
                label = seconds,
                transitionSpec = { timerTextAnimation() }) { seconds ->
                Text(
                    text = seconds,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 55.sp)
                )
            }
        }
    }
}

@Composable
private fun ButtonsSection(
    modifier: Modifier,
    timerState: TimerState,
    onStartButtonClick: () -> Unit,
    onCancelButtonClick: () -> Unit,
    onFinishButtonClick: () -> Unit,
) {
    Row(
        modifier = modifier, verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            modifier = Modifier.weight(1f),
            onClick = onCancelButtonClick,
            enabled = timerState == TimerState.STOPPED
        ) {
            Text(text = "取消")
        }

        Spacer(modifier = Modifier.width(10.dp))

        Button(
            modifier = Modifier.weight(1f),
            onClick = onStartButtonClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (timerState == TimerState.STARTED) Red
                else MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        ) {
            Text(text = when (timerState) {
                TimerState.STARTED -> "停止"
                TimerState.STOPPED -> "继续"
                else -> "开始"
            })
        }

        Spacer(modifier = Modifier.width(10.dp))

        Button(
            modifier = Modifier.weight(1f),
            onClick = onFinishButtonClick,
            enabled = timerState == TimerState.STOPPED
        ) {
            Text(text = "结束")
        }
    }
}

private fun timerTextAnimation(duration: Int = 600): ContentTransform {
    return slideInVertically(animationSpec = tween(duration)) { fullHeight -> fullHeight } + fadeIn(
        animationSpec = tween(duration)
    ) togetherWith slideOutVertically(animationSpec = tween(duration)) { fullHeight -> -fullHeight } + fadeOut(
        animationSpec = tween(duration)
    )
}