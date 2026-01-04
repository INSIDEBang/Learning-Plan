package com.nbsoftware.learningplan.ui.screen.subject

import androidx.compose.material3.SnackbarDuration
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nbsoftware.learningplan.data.model.Session
import com.nbsoftware.learningplan.data.model.Subject
import com.nbsoftware.learningplan.data.model.Task
import com.nbsoftware.learningplan.data.repository.SessionRepository
import com.nbsoftware.learningplan.data.repository.SubjectRepository
import com.nbsoftware.learningplan.data.repository.TaskRepository
import com.nbsoftware.learningplan.ui.component.DialogState
import com.nbsoftware.learningplan.util.SnackBarEvent
import com.nbsoftware.learningplan.util.SnackBarHandler
import com.nbsoftware.learningplan.util.toHours
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class SubjectScreenState(
    val subject: Subject = Subject(
        id = 0,
        name = "",
        goalHours = 0f,
        colors = Subject.subjectCardColors.random().map { it.toArgb() }),
    val studiedHours: Float = 0f,
    val progress: Float = 0f,
    val willBeDeletedSession: Session? = null
)

data class TaskList(
    val upcomingTasks: List<Task> = emptyList(),
    val completedTasks: List<Task> = emptyList()
)

@HiltViewModel
class SubjectViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val taskRepository: TaskRepository,
    private val sessionRepository: SessionRepository,
    private val snackBarHandler: SnackBarHandler,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val subjectId: Int = checkNotNull(savedStateHandle["subjectId"])

    // 用于保存 UI 层的临时状态（待删除的会话）
    private val _willBeDeletedSession = MutableStateFlow<Session?>(null)

    val subjectScreenState = combine(
        subjectRepository.getSubjectFlowById(subjectId).filterNotNull(),
        sessionRepository.getTotalSessionsDurationBySubject(subjectId),
        _willBeDeletedSession // 将 UI 状态流引入 combine
    ) { subject, totalSessionsDuration, willDeletedSession ->
        SubjectScreenState(
            subject = subject,
            studiedHours = totalSessionsDuration.toHours(),
            progress = if (subject.goalHours > 0f) {
                (totalSessionsDuration.toHours() / subject.goalHours).coerceIn(0f, 1f)
            } else {
                0f
            },
            willBeDeletedSession = willDeletedSession
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = SubjectScreenState()
    )

    val tasks = combine(
        taskRepository.getUpcomingTasksForSubject(subjectId),
        taskRepository.getCompletedTasksForSubject(subjectId)
    ) { upcomingTasks, completedTasks ->
        TaskList(
            upcomingTasks = upcomingTasks,
            completedTasks = completedTasks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = TaskList()
    )

    val recentSessions: StateFlow<List<Session>> =
        sessionRepository.getRecentTenSessionsForSubject(subjectId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
                initialValue = emptyList()
            )

    private val _dialogState = MutableStateFlow(DialogState())
    val dialogState: StateFlow<DialogState> = _dialogState.asStateFlow()

    fun updateSubject() {
        viewModelScope.launch {
            try {
                val currentDialogState = _dialogState.value
                subjectRepository.upsertSubject(
                    subject = Subject(
                        id = subjectScreenState.value.subject.id,
                        name = currentDialogState.subjectName,
                        goalHours = currentDialogState.goalHours.toFloatOrNull() ?: 1f,
                        colors = currentDialogState.colors
                    )
                )

                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(message = "更新成功")
                )
            } catch (e: Exception) {
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(
                        message = "更新失败 ${e.message}",
                        duration = SnackbarDuration.Long
                    )
                )
            }
        }
    }

    fun deleteSubject() {
        viewModelScope.launch {
            try {
                val currentSubjectId = subjectScreenState.value.subject.id
                if (currentSubjectId != null) {
                    withContext(Dispatchers.IO) {
                        subjectRepository.deleteSubjectById(subjectId = currentSubjectId)
                    }
                    snackBarHandler.emitSnackBar(SnackBarEvent.NavigateUp)
                    delay(50L)
                    snackBarHandler.emitSnackBar(
                        SnackBarEvent.ShowSnackBar(message = "删除成功")
                    )
                } else {
                    snackBarHandler.emitSnackBar(
                        SnackBarEvent.ShowSnackBar(message = "没有找到要删除的学习方向")
                    )
                }
            } catch (e: Exception) {
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(
                        message = "删除失败 ${e.message}",
                        duration = SnackbarDuration.Long
                    )
                )
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            try {
                taskRepository.upsertTask(
                    task = task.copy(isComplete = !task.isComplete)
                )

                if (task.isComplete) {
                    snackBarHandler.emitSnackBar(
                        SnackBarEvent.ShowSnackBar(message = "保存于正在进行的任务")
                    )
                } else {
                    snackBarHandler.emitSnackBar(
                        SnackBarEvent.ShowSnackBar(message = "保存于已完成的任务")
                    )
                }
            } catch (e: Exception) {
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(
                        message = "更新任务失败 ${e.message}",
                        duration = SnackbarDuration.Long
                    )
                )
            }
        }
    }

    fun deleteSession() {
        viewModelScope.launch {
            try {
                _willBeDeletedSession.value?.let { session ->
                    sessionRepository.deleteSession(session)
                    snackBarHandler.emitSnackBar(
                        SnackBarEvent.ShowSnackBar(message = "学习记录删除成功")
                    )
                }
            } catch (e: Exception) {
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(
                        message = "学习记录删除失败 ${e.message}",
                        duration = SnackbarDuration.Long
                    )
                )
            }
        }
    }

    fun onOpenEditDialog() {
        val currentSubject = subjectScreenState.value.subject
        _dialogState.value = DialogState(
            subjectName = currentSubject.name,
            goalHours = currentSubject.goalHours.toString(),
            colors = currentSubject.colors
        )
    }

    fun onDialogSubjectNameChange(name: String) {
        _dialogState.update { it.copy(subjectName = name) }
    }

    fun onDialogGoalHoursChange(hours: String) {
        _dialogState.update { it.copy(goalHours = hours) }
    }

    fun onDialogColorChange(colors: List<Int>) {
        _dialogState.update { it.copy(colors = colors) }
    }

    fun onChangeWillDeletedSession(willBeDeletedSession: Session?) {
        _willBeDeletedSession.value = willBeDeletedSession
    }
}