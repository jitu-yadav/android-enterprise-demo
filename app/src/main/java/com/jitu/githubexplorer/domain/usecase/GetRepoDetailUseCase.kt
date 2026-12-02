package com.jitu.githubexplorer.domain.usecase

import com.jitu.githubexplorer.core.common.AppResult
import com.jitu.githubexplorer.domain.model.Repo
import com.jitu.githubexplorer.domain.repository.GitHubRepository
import javax.inject.Inject

class GetRepoDetailUseCase @Inject constructor(
    private val repository: GitHubRepository,
) {
    suspend operator fun invoke(owner: String, name: String): AppResult<Repo> =
        repository.getRepo(owner, name)
}
