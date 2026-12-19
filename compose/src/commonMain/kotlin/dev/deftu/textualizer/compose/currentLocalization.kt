package dev.deftu.textualizer.compose

import androidx.compose.runtime.Composable
import dev.deftu.textualizer.Localization

/**
 * The localization from [ProvideLocalization]. A composable that calls this is composed again when the language or a
 * translation changes. Passing the result to another one does not do that, so call it where you need it.
 */
@Composable
public fun currentLocalization(): Localization {
    return LocalizationScope.LOCAL.current.localization
}
