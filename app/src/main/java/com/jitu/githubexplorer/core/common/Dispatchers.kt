package com.jitu.githubexplorer.core.common

import javax.inject.Qualifier

/** Qualifier so dispatchers are injected (and replaceable in tests) instead of hardcoded. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher
