package com.jitu.githubexplorer.presentation.components

import androidx.annotation.StringRes
import com.jitu.githubexplorer.R
import com.jitu.githubexplorer.core.common.AppError

@StringRes
fun AppError.toMessageRes(): Int = when (this) {
    AppError.Network -> R.string.error_network
    AppError.NotFound -> R.string.error_not_found
    AppError.RateLimited -> R.string.error_rate_limited
    is AppError.Server -> R.string.error_server
    is AppError.Unknown -> R.string.error_unknown
}
