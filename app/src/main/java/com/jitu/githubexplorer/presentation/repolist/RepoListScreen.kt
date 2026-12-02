package com.jitu.githubexplorer.presentation.repolist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.jitu.githubexplorer.R
import com.jitu.githubexplorer.domain.model.Repo
import com.jitu.githubexplorer.presentation.components.ErrorView
import com.jitu.githubexplorer.presentation.components.LoadingView
import com.jitu.githubexplorer.presentation.theme.GitHubExplorerTheme

/** Stateful entry point: wires the ViewModel to the stateless screen. */
@Composable
fun RepoListRoute(
    onRepoClick: (Repo) -> Unit,
    viewModel: RepoListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RepoListScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSearch = viewModel::search,
        onRepoClick = onRepoClick,
    )
}

/** Stateless screen – easy to preview and UI-test. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepoListScreen(
    uiState: RepoListUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onRepoClick: (Repo) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                label = { Text(stringResource(R.string.search_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                trailingIcon = {
                    IconButton(onClick = onSearch) {
                        Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("search_field"),
            )
            when {
                uiState.isLoading -> LoadingView()
                uiState.errorMessageRes != null -> ErrorView(uiState.errorMessageRes, onRetry = onSearch)
                uiState.repos.isEmpty() -> ErrorView(R.string.empty_repos, onRetry = onSearch)
                else -> RepoList(uiState.repos, onRepoClick)
            }
        }
    }
}

@Composable
private fun RepoList(repos: List<Repo>, onRepoClick: (Repo) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.testTag("repo_list"),
    ) {
        items(repos, key = { it.id }) { repo ->
            RepoItem(repo = repo, onClick = { onRepoClick(repo) })
        }
    }
}

@Composable
private fun RepoItem(repo: Repo, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = repo.ownerAvatarUrl,
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(CircleShape),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(repo.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = repo.description ?: stringResource(R.string.no_description),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Star, contentDescription = stringResource(R.string.stars), Modifier.size(16.dp))
            Text(repo.stars.toString(), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RepoListScreenPreview() {
    GitHubExplorerTheme(dynamicColor = false) {
        RepoListScreen(
            uiState = RepoListUiState(
                repos = listOf(
                    Repo(1, "android-demo", "google/android-demo", "Sample repo", "Kotlin", 120, 10, 3, "", "google", ""),
                )
            ),
            onQueryChange = {}, onSearch = {}, onRepoClick = {},
        )
    }
}
