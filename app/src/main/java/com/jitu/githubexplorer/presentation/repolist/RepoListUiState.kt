package com.jitu.githubexplorer.presentation.repolist

import androidx.annotation.StringRes
import com.jitu.githubexplorer.domain.model.Repo

/** Single immutable state object exposed to the UI (Unidirectional Data Flow). */
data class RepoListUiState(
    val query: String = RepoListViewModel.DEFAULT_USERNAME,
    val isLoading: Boolean = false,
    val repos: List<Repo> = emptyList(),
    @StringRes val errorMessageRes: Int? = null,
)
