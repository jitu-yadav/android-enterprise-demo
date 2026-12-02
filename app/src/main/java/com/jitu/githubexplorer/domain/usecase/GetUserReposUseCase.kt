package com.jitu.githubexplorer.domain.usecase

import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.domain.model.Repo
import com.jitu.githubexplorer.domain.repository.GitHubRepository
import javax.inject.Inject

/** Fetches a user's repositories, sorted by stars (business rule lives in the domain layer). */
class GetUserReposUseCase @Inject constructor(
    private val repository: GitHubRepository,
) {
    suspend operator fun invoke(username: String): AppResult<List<Repo>> =
        when (val result = repository.getUserRepos(username.trim())) {
            is AppResult.Success -> AppResult.Success(result.data.sortedByDescending { it.stars })
            is AppResult.Error -> result
        }
}
