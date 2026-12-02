package com.jitu.githubexplorer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jitu.githubexplorer.domain.model.Repo
import com.jitu.githubexplorer.presentation.repolist.RepoListScreen
import com.jitu.githubexplorer.presentation.repolist.RepoListUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepoListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val repo = Repo(1, "compose-demo", "google/compose-demo", "desc", "Kotlin", 10, 1, 0, "", "google", "")

    @Test
    fun showsLoadingIndicator() {
        composeRule.setContent {
            RepoListScreen(RepoListUiState(isLoading = true), {}, {}, {})
        }
        composeRule.onNodeWithTag("loading").assertIsDisplayed()
    }

    @Test
    fun clickingRepoInvokesCallback() {
        var clicked: Repo? = null
        composeRule.setContent {
            RepoListScreen(RepoListUiState(repos = listOf(repo)), {}, {}, { clicked = it })
        }
        composeRule.onNodeWithText("compose-demo").performClick()
        assertEquals(repo, clicked)
    }
}
