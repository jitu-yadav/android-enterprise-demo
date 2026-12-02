package com.jitu.githubexplorer.data.repository

import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.core.common.IoDispatcher
import com.jitu.githubexplorer.core.network.safeApiCall
import com.jitu.githubexplorer.data.mapper.toDomain
import com.jitu.githubexplorer.data.remote.GitHubApi
import com.jitu.githubexplorer.domain.model.Repo
import com.jitu.githubexplorer.domain.repository.GitHubRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GitHubRepositoryImpl @Inject constructor(
    private val api: GitHubApi,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : GitHubRepository {

    override suspend fun getUserRepos(username: String): AppResult<List<Repo>> =
        withContext(ioDispatcher) {
            safeApiCall { api.getUserRepos(username).map { it.toDomain() } }
        }

    override suspend fun getRepo(owner: String, name: String): AppResult<Repo> =
        withContext(ioDispatcher) {
            safeApiCall { api.getRepo(owner, name).toDomain() }
        }
}
