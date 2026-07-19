package com.example.grantsuz.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.grantsuz.data.model.Grant
import com.example.grantsuz.data.repository.GrantRepository
import com.example.grantsuz.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeFilterState(
    val searchQuery: String = "",
    val selectedCategory: String = "all"
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val grantRepo: GrantRepository,
    private val userRepo: UserRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(HomeFilterState())
    val filterState = _filterState.asStateFlow()

    private val _savedGrantIds = MutableStateFlow<List<String>>(emptyList())
    val savedGrantIds = _savedGrantIds.asStateFlow()

    val grantsPaged: Flow<PagingData<Grant>> = _filterState
        .debounce(300L)
        .flatMapLatest { filter ->
            grantRepo.getGrantsPaged(
                category = filter.selectedCategory,
                searchQuery = filter.searchQuery
            )
        }
        .cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            userRepo.getUserProfile().collect { result ->
                result.onSuccess { user ->
                    _savedGrantIds.value = user?.savedGrants ?: emptyList()
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelected(category: String) {
        _filterState.update { it.copy(selectedCategory = category) }
    }

    fun toggleSaveGrant(grantId: String) {
        viewModelScope.launch { userRepo.toggleSavedGrant(grantId) }
    }
}