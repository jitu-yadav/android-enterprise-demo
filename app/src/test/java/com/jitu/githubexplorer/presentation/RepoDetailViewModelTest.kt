package com.jitu.githubexplorer.presentation

import androidx.lifecycle.SavedStateHandle
import com.jitu.githubexplorer.R
import com.jitu.githubexplorer.core.common.AppError
import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.domain.usecase.GetRepoDetailUseCase
import com.jitu.githubexplorer.presentation.repodetail.RepoDetailUiState
import com.jitu.githubexplorer.presentation.repodetail.RepoDetailViewModel
import com.jitu.githubexplorer.testutil.MainDispatcherRule
import com.jitu.githubexplorer.testutil.TestData
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class RepoDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getRepoDetail: GetRepoDetailUseCase = mock()
    private val savedStateHandle = SavedStateHandle(mapOf("owner" to "google", "name" to "demo"))

    @Test
    fun `loads repo using navigation arguments`() = runTest {
        val repo = TestData.repo(1, "demo")
        whenever(getRepoDetail("google", "demo")).thenReturn(AppResult.Success(repo))

        val viewModel = RepoDetailViewModel(savedStateHandle, getRepoDetail)
        assertEquals(RepoDetailUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(RepoDetailUiState.Success(repo), viewModel.uiState.value)
    }

    @Test
    fun `emits error state on failure`() = runTest {
        whenever(getRepoDetail("google", "demo")).thenReturn(AppResult.Error(AppError.RateLimited))

        val viewModel = RepoDetailViewModel(savedStateHandle, getRepoDetail)
        advanceUntilIdle()

        assertEquals(RepoDetailUiState.Error(R.string.error_rate_limited), viewModel.uiState.value)
    }
}
