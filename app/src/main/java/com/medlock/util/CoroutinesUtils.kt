package com.medlock.util

import kotlinx.coroutines.flow.SharingStarted

/**
 * A [SharingStarted] strategy meant to be used in StateFlow transformations within ViewModels.
 *
 * It keeps the upstream flow active for 5 seconds after the disappearance of the last subscriber.
 * This avoids restarting upstream work during brief configuration changes such as screen rotations.
 * Modeled after Google's official Android Architecture Samples.
 */
val WhileUiSubscribed: SharingStarted = SharingStarted.WhileSubscribed(5_000)
