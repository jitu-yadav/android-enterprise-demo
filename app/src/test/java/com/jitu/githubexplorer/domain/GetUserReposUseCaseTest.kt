package com.jitu.githubexplorer.domain

import com.jitu.githubexplorer.core.common.AppError
import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.domain.repository.GitHubRepository
import com.jitu.githubexplorer.domain.usecase.GetUserReposUseCase
import com.jitu.githubexplorer.testutil.TestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class GetUserReposUseCaseTest {

    private lateinit var repository: GitHubRepository
    private lateinit var useCase: GetUserReposUseCase

    @Before
    fun setUp() {
        repository = mock()
        useCase = GetUserReposUseCase(repository)
    }

    @Test
    fun `returns repos sorted by stars descending`() = runTest {
        val repos = listOf(TestData.repo(1, stars = 5), TestData.repo(2, stars = 50), TestData.repo(3, stars = 10))
        whenever(repository.getUserRepos("google")).thenReturn(AppResult.Success(repos))

        val result = useCase("google")

        assertEquals(listOf(50, 10, 5), (result as AppResult.Success).data.map { it.stars })
    }

    @Test
    fun `trims username before calling repository`() = runTest {
        whenever(repository.getUserRepos("google")).thenReturn(AppResult.Success(emptyList()))

        useCase("  google  ")

        verify(repository).getUserRepos("google")
    }

    @Test
    fun `propagates error from repository`() = runTest {
        whenever(repository.getUserRepos("x")).thenReturn(AppResult.Error(AppError.NotFound))

        assertEquals(AppResult.Error(AppError.NotFound), useCase("x"))
    }
}
