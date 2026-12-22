package com.abhrp.today.ui.core.links

import androidx.compose.runtime.Composable

/** Opens a link outside the app: web pages in a browser, other schemes in whichever app handles them. */
@Composable
expect fun rememberExternalLinkOpener(): (String) -> Unit
