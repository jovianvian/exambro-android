package com.sph.exambrowser.feature_auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sph.exambrowser.domain.model.UserRole
import com.sph.exambrowser.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class RoleSelectionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {
    fun selectRole(role: UserRole) {
        viewModelScope.launch {
            authRepository.setCurrentRole(role)
        }
    }
}
