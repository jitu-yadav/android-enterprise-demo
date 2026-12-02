package com.jitu.githubexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jitu.githubexplorer.presentation.navigation.AppNavHost
import com.jitu.githubexplorer.presentation.theme.GitHubExplorerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GitHubExplorerTheme {
                AppNavHost()
            }
        }
    }
}
