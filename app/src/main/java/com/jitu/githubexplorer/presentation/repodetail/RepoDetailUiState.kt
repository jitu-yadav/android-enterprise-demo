package com.jitu.githubexplorer.presentation.repodetail

import androidx.annotation.StringRes
import com.jitu.githubexplorer.domain.model.Repo

sealed interface RepoDetailUiState {
    data object Loading : RepoDetailUiState
    data class Success(val repo: Repo) : RepoDetailUiState
    data class Error(@StringRes val messageRes: Int) : RepoDetailUiState
}
