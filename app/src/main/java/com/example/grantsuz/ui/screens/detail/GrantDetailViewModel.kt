package com.example.grantsuz.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grantsuz.data.model.Grant
import com.example.grantsuz.data.repository.GrantRepository
import com.example.grantsuz.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailUiState(
    val isLoading: Boolean = true,
    val grant: Grant? = null,
    val savedGrantIds: List<String> = emptyList(),
    val error: String? = null
) {
    val isSaved: Boolean get() = savedGrantIds.contains(grant?.id)
}

@HiltViewModel
class GrantDetailViewModel @Inject constructor(
    private val grantRepo: GrantRepository,
    private val userRepo: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState = _uiState.asStateFlow()

    fun loadGrant(grantId: String) {
        viewModelScope.launch {
            grantRepo.getGrantById(grantId).collect { result ->
                result
                    .onSuccess { grant ->
                        _uiState.update { it.copy(isLoading = false, grant = grant) }
                    }
                    .onFailure { e ->
                        _uiState.update { it.copy(isLoading = false, error = e.message) }
                    }
            }
        }
        viewModelScope.launch {
            userRepo.getUserProfile().collect { result ->
                result.onSuccess { user ->
                    _uiState.update { it.copy(savedGrantIds = user?.savedGrants ?: emptyList()) }
                }
            }
        }
    }

    fun toggleSave() {
        val grantId = _uiState.value.grant?.id ?: return
        viewModelScope.launch { userRepo.toggleSavedGrant(grantId) }
    }
}