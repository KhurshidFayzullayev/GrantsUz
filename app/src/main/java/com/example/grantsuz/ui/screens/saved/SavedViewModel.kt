package com.example.grantsuz.ui.screens.saved


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grantsuz.data.model.Grant
import com.example.grantsuz.data.repository.GrantRepository
import com.example.grantsuz.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val grantRepo: GrantRepository,
    private val userRepo: UserRepository
) : ViewModel() {

    private val _savedIds = MutableStateFlow<List<String>>(emptyList())
    private val _allGrants = MutableStateFlow<List<Grant>>(emptyList())
    private val _isLoading = MutableStateFlow(true)

    val savedGrants: StateFlow<List<Grant>> = combine(_savedIds, _allGrants) { ids, grants ->
        grants.filter { it.id in ids }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val isLoading = _isLoading.asStateFlow()
    val savedIds = _savedIds.asStateFlow()

    init {
        viewModelScope.launch {
            userRepo.getUserProfile().collect { result ->
                result.onSuccess { user ->
                    _savedIds.value = user?.savedGrants ?: emptyList()
                }
            }
        }
        viewModelScope.launch {
            grantRepo.getGrants().collect { result ->
                result.onSuccess { grants ->
                    _allGrants.value = grants
                    _isLoading.value = false
                }
            }
        }
    }

    fun toggleSave(grantId: String) {
        viewModelScope.launch { userRepo.toggleSavedGrant(grantId) }
    }
}