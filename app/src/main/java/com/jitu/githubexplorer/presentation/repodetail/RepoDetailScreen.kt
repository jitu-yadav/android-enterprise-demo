package com.jitu.githubexplorer.presentation.repodetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.jitu.githubexplorer.R
import com.jitu.githubexplorer.domain.model.Repo
import com.jitu.githubexplorer.presentation.components.ErrorView
import com.jitu.githubexplorer.presentation.components.LoadingView

@Composable
fun RepoDetailRoute(
    onBack: () -> Unit,
    viewModel: RepoDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RepoDetailScreen(uiState = uiState, onBack = onBack, onRetry = viewModel::load)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepoDetailScreen(
    uiState: RepoDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.repo_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
            )
        }
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (uiState) {
            RepoDetailUiState.Loading -> LoadingView(modifier)
            is RepoDetailUiState.Error -> ErrorView(uiState.messageRes, onRetry, modifier)
            is RepoDetailUiState.Success -> RepoDetailContent(uiState.repo, modifier)
        }
    }
}

@Composable
private fun RepoDetailContent(repo: Repo, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = repo.ownerAvatarUrl,
            contentDescription = repo.ownerLogin,
            modifier = Modifier.size(96.dp).clip(CircleShape),
        )
        Text(repo.fullName, style = MaterialTheme.typography.headlineSmall)
        Text(
            repo.description ?: stringResource(R.string.no_description),
            style = MaterialTheme.typography.bodyMedium,
        )
        StatRow(stringResource(R.string.stars), repo.stars.toString())
        StatRow(stringResource(R.string.forks), repo.forks.toString())
        StatRow(stringResource(R.string.open_issues), repo.openIssues.toString())
        StatRow(stringResource(R.string.language), repo.language ?: "-")
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
