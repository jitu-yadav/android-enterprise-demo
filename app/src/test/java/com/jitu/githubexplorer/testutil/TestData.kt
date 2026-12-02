package com.jitu.githubexplorer.testutil

import com.jitu.githubexplorer.data.remote.dto.OwnerDto
import com.jitu.githubexplorer.data.remote.dto.RepoDto
import com.jitu.githubexplorer.domain.model.Repo

object TestData {
    fun repo(id: Long = 1, name: String = "repo$id", stars: Int = 0) = Repo(
        id = id, name = name, fullName = "google/$name", description = "desc",
        language = "Kotlin", stars = stars, forks = 1, openIssues = 2,
        url = "https://github.com/google/$name", ownerLogin = "google", ownerAvatarUrl = "avatar",
    )

    fun repoDto(id: Long = 1, name: String = "repo$id") = RepoDto(
        id = id, name = name, fullName = "google/$name", description = "desc",
        language = "Kotlin", stars = 5, forks = 1, openIssues = 2,
        htmlUrl = "https://github.com/google/$name", owner = OwnerDto("google", "avatar"),
    )
}
