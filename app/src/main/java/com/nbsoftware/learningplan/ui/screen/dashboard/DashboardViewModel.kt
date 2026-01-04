package com.nbsoftware.learningplan.ui.screen.dashboard

import androidx.compose.material3.SnackbarDuration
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardData(
    val totalSubjectCount: Int = 0,
    val totalStudiedHours: Float = 0f,
    val totalGoalStudyHours: Float = 0f,
    val willBeDeletedSession: Session? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val sessionRepository: SessionRepository,
    private val taskRepository: TaskRepository,
    private val snackBarHandler: SnackBarHandler
) : ViewModel() {
    private val _dialogState = MutableStateFlow(DialogState())
    val dialogState: StateFlow<DialogState> = _dialogState.asStateFlow()

    private val _state = MutableStateFlow(DashboardData())

    // 获取面板数据
    val countState = combine(
        _state,
        subjectRepository.getTotalSubjectCount(),
        subjectRepository.getTotalGoalHours(),
        sessionRepository.getTotalSessionsDuration()
    ) { state, subjectCount, goalHours, totalSessionDuration ->
        state.copy(
            totalSubjectCount = subjectCount,
            totalStudiedHours = totalSessionDuration.toHours(),
            totalGoalStudyHours = goalHours
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = DashboardData()
    )

    // 学习方向列表数据
    val subjects: StateFlow<List<Subject>> = subjectRepository.getAllSubjects().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = emptyList()
    )

    // 任务清单数据
    val tasks: StateFlow<List<Task>> = taskRepository.getAllUpcomingTasks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = emptyList()
    )

    // 近期学习记录数据
    val recentSessions: StateFlow<List<Session>> = sessionRepository.getRecentFiveSessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = emptyList()
        )

    // 新增学习方向
    fun saveSubject() {
        val currentDialogState = _dialogState.value
        viewModelScope.launch {
            try {
                subjectRepository.upsertSubject(
                    subject = Subject(
                        name = currentDialogState.subjectName,
                        goalHours = currentDialogState.goalHours.toFloatOrNull() ?: 1f,
                        colors = currentDialogState.colors
                    )
                )

                // 成功后，重置对话框状态为空
                _dialogState.value = DialogState()

                // 成功提示
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(message = "添加了一个新的学习方向！")
                )
            } catch (e: Exception) {
                // 失败提示
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(
                        message = "学习方向添加失败 ${e.message}",
                        duration = SnackbarDuration.Long
                    )
                )
            }
        }
    }

    // 更新任务完成状态
    fun updateTask(task: Task) {
        viewModelScope.launch {
            try {
                taskRepository.upsertTask(
                    task = task.copy(isComplete = !task.isComplete)
                )
                // snackBarHandler.emitSnackBar(
                //     SnackBarEvent.ShowSnackBar(message = "任务更新成功")
                // )
            } catch (e: Exception) {
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(
                        "任务状态更新失败 ${e.message}",
                        SnackbarDuration.Long
                    )
                )
            }
        }
    }

    fun deleteSession() {
        viewModelScope.launch {
            try {
                _state.value.willBeDeletedSession?.let {
                    sessionRepository.deleteSession(it)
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

    fun onDialogSubjectNameChange(name: String) {
        _dialogState.update { it.copy(subjectName = name) }
    }

    fun onDialogGoalHoursChange(hours: String) {
        _dialogState.update { it.copy(goalHours = hours) }
    }

    fun onDialogColorChange(colors: List<Int>) {
        _dialogState.update { it.copy(colors = colors) }
    }

    fun onChangeWillDeletedSession(session: Session?) {
        _state.update {
            it.copy(willBeDeletedSession = session)
        }
    }
}