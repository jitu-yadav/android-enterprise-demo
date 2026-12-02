package com.jitu.githubexplorer.data.mapper

import com.jitu.githubexplorer.data.remote.dto.RepoDto
import com.jitu.githubexplorer.domain.model.Repo

fun RepoDto.toDomain(): Repo = Repo(
    id = id,
    name = name,
    fullName = fullName,
    description = description,
    language = language,
    stars = stars,
    forks = forks,
    openIssues = openIssues,
    url = htmlUrl,
    ownerLogin = owner.login,
    ownerAvatarUrl = owner.avatarUrl,
)
