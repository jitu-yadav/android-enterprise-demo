package com.jitu.githubexplorer.data

import com.jitu.githubexplorer.core.common.AppError
import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.data.remote.GitHubApi
import com.jitu.githubexplorer.data.repository.GitHubRepositoryImpl
import com.jitu.githubexplorer.testutil.TestData
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class GitHubRepositoryImplTest {

    private val api: GitHubApi = mock()

    private fun repositoryWith(dispatcher: TestDispatcher) = GitHubRepositoryImpl(api, dispatcher)

    @Test
    fun `maps dto to domain on success`() = runTest {
        whenever(api.getUserRepos(any(), any(), any())).thenReturn(listOf(TestData.repoDto(1, "a")))
        val repository = repositoryWith(StandardTestDispatcher(testScheduler))

        val result = repository.getUserRepos("google")

        val repo = (result as AppResult.Success).data.single()
        assertEquals("a", repo.name)
        assertEquals("google", repo.ownerLogin)
        assertEquals("https://github.com/google/a", repo.url)
    }

    @Test
    fun `maps IOException to Network error`() = runTest {
        whenever(api.getUserRepos(any(), any(), any())).doAnswer { throw IOException("offline") }
        val repository = repositoryWith(StandardTestDispatcher(testScheduler))

        assertEquals(AppResult.Error(AppError.Network), repository.getUserRepos("google"))
    }

    @Test
    fun `maps HTTP 404 to NotFound error`() = runTest {
        whenever(api.getRepo(any(), any())).doAnswer { throw httpException(404) }
        val repository = repositoryWith(StandardTestDispatcher(testScheduler))

        assertEquals(AppResult.Error(AppError.NotFound), repository.getRepo("google", "x"))
    }

    @Test
    fun `maps HTTP 403 to RateLimited error`() = runTest {
        whenever(api.getUserRepos(any(), any(), any())).doAnswer { throw httpException(403) }
        val repository = repositoryWith(StandardTestDispatcher(testScheduler))

        assertEquals(AppResult.Error(AppError.RateLimited), repository.getUserRepos("google"))
    }

    private fun httpException(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody(null)))
}
