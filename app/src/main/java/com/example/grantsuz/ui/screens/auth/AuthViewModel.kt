package com.example.grantsuz.ui.screens.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grantsuz.data.repository.AuthRepository
import com.example.grantsuz.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepo: AuthRepository,
    private val userRepo: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            authRepo.loginWithEmail(email, password)
                .onSuccess { _uiState.value = AuthUiState(isSuccess = true) }
                .onFailure { _uiState.value = AuthUiState(error = it.message) }
        }
    }

    fun register(email: String, password: String, name: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            authRepo.registerWithEmail(email, password, name)
                .onSuccess {
                    userRepo.createOrUpdateUser()
                    _uiState.value = AuthUiState(isSuccess = true)
                }
                .onFailure { _uiState.value = AuthUiState(error = it.message) }
        }
    }

    suspend fun signInWithGoogle(idToken: String) {
        _uiState.value = AuthUiState(isLoading = true)
        authRepo.signInWithGoogle(idToken)
            .onSuccess {
                userRepo.createOrUpdateUser()
                _uiState.value = AuthUiState(isSuccess = true)
            }
            .onFailure { _uiState.value = AuthUiState(error = it.message) }
    }

    fun getGoogleSignInClient(context: Context) = authRepo.getGoogleSignInClient(context)

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }
}