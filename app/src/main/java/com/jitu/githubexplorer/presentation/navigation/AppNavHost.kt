package com.jitu.githubexplorer.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jitu.githubexplorer.presentation.repodetail.RepoDetailRoute
import com.jitu.githubexplorer.presentation.repolist.RepoListRoute
import kotlinx.serialization.Serializable

/** Type-safe navigation destinations (Navigation Compose 2.8+). */
@Serializable
data object RepoListDestination

@Serializable
data class RepoDetailDestination(val owner: String, val name: String)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = RepoListDestination) {
        composable<RepoListDestination> {
            RepoListRoute(
                onRepoClick = { repo ->
                    navController.navigate(RepoDetailDestination(repo.ownerLogin, repo.name))
                }
            )
        }
        composable<RepoDetailDestination> {
            RepoDetailRoute(onBack = { navController.popBackStack() })
        }
    }
}
