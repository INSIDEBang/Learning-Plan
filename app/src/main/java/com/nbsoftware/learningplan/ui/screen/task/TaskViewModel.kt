package com.nbsoftware.learningplan.ui.screen.task

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nbsoftware.learningplan.data.model.Subject
import com.nbsoftware.learningplan.data.model.Task
import com.nbsoftware.learningplan.data.repository.SubjectRepository
import com.nbsoftware.learningplan.data.repository.TaskRepository
import com.nbsoftware.learningplan.ui.navigation.MainDestinations
import com.nbsoftware.learningplan.util.Priority
import com.nbsoftware.learningplan.util.SnackBarEvent
import com.nbsoftware.learningplan.util.SnackBarHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val subjectRepository: SubjectRepository,
    private val snackBarHandler: SnackBarHandler,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val taskId: Int = checkNotNull(savedStateHandle[MainDestinations.TASK_ID_KEY])
    val subjectId: Int = checkNotNull(savedStateHandle[MainDestinations.SUBJECT_ID_KEY])

    private val _task = MutableStateFlow(
        Task(
            id = null, title = "", description = "",
            dueDate = Instant.now().toEpochMilli(),
            priority = Priority.LOW.value,
            relatedToSubject = "",
            isComplete = false,
            subjectId = -1
        )
    )
    val task: StateFlow<Task> = _task.asStateFlow()

    val subjects: StateFlow<List<Subject>> = subjectRepository.getAllSubjects()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = emptyList()
        )

    init {
        getTask()
    }

    fun getTask() {
        viewModelScope.launch {
            if (taskId != -1) {
                // 编辑模式
                taskRepository.getTaskById(taskId)?.let { task ->
                    _task.value = task
                }
            } else {
                // 创建模式
                if (subjectId != -1) {
                    // 如果是从 SubjectScreen 进入，预填关联的Subject信息
                    val subject = subjectRepository.getSubjectById(subjectId)
                    if (subject != null) {
                        _task.update {
                            it.copy(
                                relatedToSubject = subject.name,
                                subjectId = subject.id!!
                            )
                        }
                    } else {
                        snackBarHandler.emitSnackBar(
                            SnackBarEvent.ShowSnackBar(message = "没有找到相关联的学习方向")
                        )
                    }
                }
            }
        }
    }

    fun upsertTask() {
        viewModelScope.launch {
            val taskToSave = _task.value

            if (taskToSave.subjectId == 0 || taskToSave.relatedToSubject.isEmpty()) {
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(message = "请选择学习方向")
                )
                return@launch
            }

            try {
                taskRepository.upsertTask(task = taskToSave)
                snackBarHandler.emitSnackBar(SnackBarEvent.NavigateUp)
                delay(50L)
                snackBarHandler.emitSnackBar(SnackBarEvent.ShowSnackBar(message = "保存成功"))
            } catch (e: Exception) {
                snackBarHandler.emitSnackBar(SnackBarEvent.ShowSnackBar(message = "保存失败: ${e.message}"))
            }
        }
    }

    fun deleteTask() {
        viewModelScope.launch {
            val taskToDelete = _task.value
            if (taskToDelete.id != null) {
                try {
                    taskRepository.deleteTask(taskToDelete.id)
                    snackBarHandler.emitSnackBar(SnackBarEvent.NavigateUp)
                    delay(50L)
                    snackBarHandler.emitSnackBar(SnackBarEvent.ShowSnackBar(message = "删除成功"))
                } catch (e: Exception) {
                    snackBarHandler.emitSnackBar(SnackBarEvent.ShowSnackBar(message = "删除失败: ${e.message}"))
                }
            }
        }
    }

    fun onTitleChange(title: String) {
        _task.update { it.copy(title = title) }
    }

    fun onDescriptionChange(description: String) {
        _task.update { it.copy(description = description) }
    }

    fun onDateChange(millis: Long) {
        _task.update { it.copy(dueDate = millis) }
    }

    fun onPriorityChange(priority: Priority) {
        _task.update { it.copy(priority = priority.value) }
    }

    fun onRelatedSubjectSelect(subject: Subject) {
        _task.update {
            it.copy(
                relatedToSubject = subject.name,
                subjectId = subject.id ?: -1
            )
        }
    }

    fun onCompletionChange(isComplete: Boolean) {
        _task.update { it.copy(isComplete = isComplete) }

        viewModelScope.launch {
            val taskToSave = _task.value
            try {
                taskRepository.upsertTask(task = taskToSave)
                snackBarHandler.emitSnackBar(SnackBarEvent.ShowSnackBar(message = "保存成功"))
            } catch (e: Exception) {
                snackBarHandler.emitSnackBar(SnackBarEvent.ShowSnackBar(message = "保存失败: ${e.message}"))
            }
        }
    }
}