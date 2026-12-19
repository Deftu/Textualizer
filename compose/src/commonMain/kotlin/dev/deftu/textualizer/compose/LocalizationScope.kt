package dev.deftu.textualizer.compose

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import dev.deftu.textualizer.Localization

/** Not equal to the one before, so that everything that read it is composed again. */
@Stable
internal class LocalizationScope(val localization: Localization) {
    companion object {
        val LOCAL: ProvidableCompositionLocal<LocalizationScope> = compositionLocalOf {
            error("There is no localization here. Put ProvideLocalization around your UI.")
        }
    }
}
