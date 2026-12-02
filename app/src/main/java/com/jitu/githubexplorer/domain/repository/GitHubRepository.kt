package com.jitu.githubexplorer.domain.repository

import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.domain.model.Repo

/** Abstraction owned by the domain layer; implemented in the data layer (Dependency Inversion). */
interface GitHubRepository {
    suspend fun getUserRepos(username: String): AppResult<List<Repo>>
    suspend fun getRepo(owner: String, name: String): AppResult<Repo>
}
