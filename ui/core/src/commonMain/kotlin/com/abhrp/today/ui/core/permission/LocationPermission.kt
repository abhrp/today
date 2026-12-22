package com.abhrp.today.ui.core.permission

import androidx.compose.runtime.Composable

/**
 * Returns a function that asks for the approximate location, only while the app is open. The
 * system shows its prompt the first time; after a refusal it answers no without asking again.
 */
@Composable
expect fun rememberLocationPermissionRequest(onAnswer: (isAllowed: Boolean) -> Unit): () -> Unit
