package com.example.grantsuz.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grantsuz.data.model.User
import com.example.grantsuz.data.repository.AuthRepository
import com.example.grantsuz.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepo: AuthRepository,
    private val userRepo: UserRepository
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    init {
        viewModelScope.launch {
            userRepo.getUserProfile().collect { result ->
                result.onSuccess { _user.value = it }
            }
        }
    }

    fun signOut() = authRepo.signOut()
}