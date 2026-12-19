package dev.deftu.textualizer.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.deftu.textualizer.Localization

/** Lets [content] use [localized] and the like, and updates it when the language changes. */
@Composable
public fun ProvideLocalization(localization: Localization, content: @Composable () -> Unit) {
    var revision by remember(localization) { mutableStateOf(localization.revision) }
    DisposableEffect(localization) {
        val registration = localization.onChange { revision = localization.revision }
        // It may have changed before this effect ran.
        revision = localization.revision
        onDispose(registration::close)
    }

    val scope = remember(localization, revision) { LocalizationScope(localization) }
    CompositionLocalProvider(LocalizationScope.LOCAL provides scope, content)
}
