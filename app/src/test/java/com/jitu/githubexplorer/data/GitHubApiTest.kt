package com.jitu.githubexplorer.data

import com.jitu.githubexplorer.data.remote.GitHubApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Verifies the Retrofit contract (paths, query params, JSON parsing) against a fake server. */
class GitHubApiTest {

    private lateinit var server: MockWebServer
    private lateinit var api: GitHubApi

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(GitHubApi::class.java)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `getUserRepos hits correct path and parses response`() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                [{"id":1,"name":"demo","full_name":"google/demo","description":null,
                  "language":"Kotlin","stargazers_count":42,"forks_count":3,"open_issues_count":1,
                  "html_url":"https://github.com/google/demo","unknown_field":true,
                  "owner":{"login":"google","avatar_url":"https://avatar"}}]
                """.trimIndent()
            )
        )

        val repos = api.getUserRepos("google")

        val request = server.takeRequest()
        assertEquals("/users/google/repos?sort=updated&per_page=30", request.path)
        assertEquals(42, repos.single().stars)
        assertEquals("google", repos.single().owner.login)
    }
}
