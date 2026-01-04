package com.nbsoftware.learningplan.ui.screen.session

import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nbsoftware.learningplan.data.model.Session
import com.nbsoftware.learningplan.data.model.Subject
import com.nbsoftware.learningplan.data.repository.SessionRepository
import com.nbsoftware.learningplan.data.repository.SubjectRepository
import com.nbsoftware.learningplan.util.SnackBarEvent
import com.nbsoftware.learningplan.util.SnackBarHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

data class SessionScreenState(
    val subjectId: Int? = null,
    val relatedToSubject: String? = null,
    val willBeDeletedSession: Session? = null
)

@HiltViewModel
class SessionViewModel @Inject constructor(
    subjectRepository: SubjectRepository,
    private val sessionRepository: SessionRepository,
    private val snackBarHandler: SnackBarHandler
) : ViewModel() {
    private val _state = MutableStateFlow(SessionScreenState())
    val state = _state.asStateFlow()

    val subjects: StateFlow<List<Subject>> = subjectRepository.getAllSubjects()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = emptyList()
        )

    val sessions: StateFlow<List<Session>> = sessionRepository.getAllSessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = emptyList()
        )

    fun notifyToUpdateSubject() {
        viewModelScope.launch {
            if (state.value.subjectId == null || state.value.relatedToSubject == null) {
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(
                        message = "请选择学习方向"
                    )
                )
            }
        }
    }

    fun insertSession(duration: Long) {
        viewModelScope.launch {
            if (duration < 30) {
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(
                        message = "学习记录不能小于30秒"
                    )
                )
                return@launch
            }
            try {
                if (state.value.subjectId != null || state.value.relatedToSubject != null) {
                    sessionRepository.insertSession(
                        session = Session(
                            subjectId = state.value.subjectId!!,
                            relatedToSubject = state.value.relatedToSubject!!,
                            date = Instant.now().toEpochMilli(),
                            duration = duration
                        )
                    )

                    snackBarHandler.emitSnackBar(
                        SnackBarEvent.ShowSnackBar(message = "学习记录保存成功")
                    )
                }
            } catch (e: Exception) {
                snackBarHandler.emitSnackBar(
                    SnackBarEvent.ShowSnackBar(
                        message = "学习记录保存失败 ${e.message}",
                        duration = SnackbarDuration.Long
                    )
                )
            }
        }
    }

    fun deleteSession() {
        viewModelScope.launch {
            try {
                state.value.willBeDeletedSession?.let {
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

    fun onChangeSubject(subject: Subject) {
        _state.value = _state.value.copy(
            subjectId = subject.id,
            relatedToSubject = subject.name
        )
    }

    fun onChangeSubject(subjectId: Int, relatedToSubject: String) {
        _state.value = _state.value.copy(
            subjectId = subjectId,
            relatedToSubject = relatedToSubject
        )
    }

    fun onChangeWillDeletedSession(willBeDeletedSession: Session?) {
        _state.update {
            it.copy(willBeDeletedSession = willBeDeletedSession)
        }
    }

    fun notifyToFinishSession() {
        viewModelScope.launch {
            snackBarHandler.emitSnackBar(
                SnackBarEvent.ShowSnackBar(
                    message = "请先结束当前学习计时，然后再切换学习方向"
                )
            )
        }
    }
}