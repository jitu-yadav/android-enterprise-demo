package com.jitu.githubexplorer.presentation.repolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jitu.githubexplorer.R
import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.domain.usecase.GetUserReposUseCase
import com.jitu.githubexplorer.presentation.components.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RepoListViewModel @Inject constructor(
    private val getUserRepos: GetUserReposUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RepoListUiState())
    val uiState: StateFlow<RepoListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        search()
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun search() {
        val username = _uiState.value.query.trim()
        if (username.isEmpty()) {
            _uiState.update { it.copy(errorMessageRes = R.string.error_empty_query, repos = emptyList()) }
            return
        }
        // Cancel any in-flight request so only the latest search updates the UI.
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            when (val result = getUserRepos(username)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, repos = result.data)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, repos = emptyList(), errorMessageRes = result.error.toMessageRes())
                }
            }
        }
    }

    companion object {
        const val DEFAULT_USERNAME = "google"
    }
}
