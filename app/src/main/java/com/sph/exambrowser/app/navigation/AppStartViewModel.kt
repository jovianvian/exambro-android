package com.sph.exambrowser.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class AppStartState(
    val isReady: Boolean = false,
    val shouldRestoreExamMode: Boolean = false,
)

@HiltViewModel
class AppStartViewModel @Inject constructor(
    private val sessionStore: SessionDataStoreManager,
) : ViewModel() {
    private val _state = MutableStateFlow(AppStartState())
    val state: StateFlow<AppStartState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionStore.currentExamSessionIdFlow,
                sessionStore.examModeActiveFlow,
            ) { sessionId, examModeActive ->
                AppStartState(
                    isReady = true,
                    shouldRestoreExamMode = !sessionId.isNullOrBlank() || examModeActive,
                )
            }.collect { _state.value = it }
        }
    }
}
