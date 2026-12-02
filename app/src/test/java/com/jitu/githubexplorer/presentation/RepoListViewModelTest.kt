package com.jitu.githubexplorer.presentation

import app.cash.turbine.test
import com.jitu.githubexplorer.R
import com.jitu.githubexplorer.core.common.AppError
import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.domain.usecase.GetUserReposUseCase
import com.jitu.githubexplorer.presentation.repolist.RepoListUiState
import com.jitu.githubexplorer.presentation.repolist.RepoListViewModel
import com.jitu.githubexplorer.testutil.MainDispatcherRule
import com.jitu.githubexplorer.testutil.TestData
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class RepoListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getUserRepos: GetUserReposUseCase = mock()

    @Test
    fun `emits loading then success on init`() = runTest {
        val repos = listOf(TestData.repo(1), TestData.repo(2))
        whenever(getUserRepos("google")).doSuspendableAnswer {
            delay(100)
            AppResult.Success(repos)
        }

        val viewModel = RepoListViewModel(getUserRepos)

        viewModel.uiState.test {
            assertEquals(RepoListUiState(), awaitItem())
            assertTrue(awaitItem().isLoading)
            val success = awaitItem()
            assertFalse(success.isLoading)
            assertEquals(repos, success.repos)
            assertNull(success.errorMessageRes)
        }
    }

    @Test
    fun `maps error to message resource`() = runTest {
        whenever(getUserRepos(any())).thenReturn(AppResult.Error(AppError.Network))

        val viewModel = RepoListViewModel(getUserRepos)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(R.string.error_network, state.errorMessageRes)
        assertTrue(state.repos.isEmpty())
    }

    @Test
    fun `blank query shows validation error without calling use case`() = runTest {
        whenever(getUserRepos(any())).thenReturn(AppResult.Success(emptyList()))
        val viewModel = RepoListViewModel(getUserRepos)
        advanceUntilIdle()

        viewModel.onQueryChange("   ")
        viewModel.search()
        advanceUntilIdle()

        assertEquals(R.string.error_empty_query, viewModel.uiState.value.errorMessageRes)
        verify(getUserRepos, times(1)).invoke(any()) // only the initial load
        verify(getUserRepos, never()).invoke("   ")
    }

    @Test
    fun `search uses updated query`() = runTest {
        whenever(getUserRepos(any())).thenReturn(AppResult.Success(emptyList()))
        whenever(getUserRepos("jetbrains")).thenReturn(AppResult.Success(listOf(TestData.repo(7))))
        val viewModel = RepoListViewModel(getUserRepos)
        advanceUntilIdle()

        viewModel.onQueryChange("jetbrains")
        viewModel.search()
        advanceUntilIdle()

        assertEquals(7L, viewModel.uiState.value.repos.single().id)
    }
}
