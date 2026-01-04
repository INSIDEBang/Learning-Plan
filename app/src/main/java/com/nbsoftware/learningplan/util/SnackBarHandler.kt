package com.nbsoftware.learningplan.util

import com.nbsoftware.learningplan.di.ApplicationScope
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

interface SnackBarHandler {
    val snackBarEventFlow: SharedFlow<SnackBarEvent>
    fun emitSnackBar(event: SnackBarEvent)
}

@Singleton
class SnackBarHandlerImpl @Inject constructor(
    // 注入带有限定符的 ApplicationScope
    @property:ApplicationScope private val applicationScope: CoroutineScope
) : SnackBarHandler {
    private val _snackBarEventFlow = MutableSharedFlow<SnackBarEvent>()
    override val snackBarEventFlow = _snackBarEventFlow.asSharedFlow()

    override fun emitSnackBar(event: SnackBarEvent) {
        // 使用注入的 applicationScope 替代 GlobalScope
        applicationScope.launch {
            _snackBarEventFlow.emit(event)
        }
    }
}