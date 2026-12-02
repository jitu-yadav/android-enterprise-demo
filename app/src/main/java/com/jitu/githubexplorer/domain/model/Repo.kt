package com.jitu.githubexplorer.domain.model

/** Pure Kotlin domain model – independent of network/DB representations. */
data class Repo(
    val id: Long,
    val name: String,
    val fullName: String,
    val description: String?,
    val language: String?,
    val stars: Int,
    val forks: Int,
    val openIssues: Int,
    val url: String,
    val ownerLogin: String,
    val ownerAvatarUrl: String,
)
