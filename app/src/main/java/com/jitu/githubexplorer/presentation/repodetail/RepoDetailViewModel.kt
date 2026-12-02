package com.jitu.githubexplorer.presentation.repodetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.domain.usecase.GetRepoDetailUseCase
import com.jitu.githubexplorer.presentation.components.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RepoDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRepoDetail: GetRepoDetailUseCase,
) : ViewModel() {

    // Navigation arguments are delivered via SavedStateHandle (survives process death).
    private val owner: String = checkNotNull(savedStateHandle[ARG_OWNER])
    private val name: String = checkNotNull(savedStateHandle[ARG_NAME])

    private val _uiState = MutableStateFlow<RepoDetailUiState>(RepoDetailUiState.Loading)
    val uiState: StateFlow<RepoDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = RepoDetailUiState.Loading
            _uiState.value = when (val result = getRepoDetail(owner, name)) {
                is AppResult.Success -> RepoDetailUiState.Success(result.data)
                is AppResult.Error -> RepoDetailUiState.Error(result.error.toMessageRes())
            }
        }
    }

    companion object {
        // Must match property names of RepoDetailDestination.
        const val ARG_OWNER = "owner"
        const val ARG_NAME = "name"
    }
}
