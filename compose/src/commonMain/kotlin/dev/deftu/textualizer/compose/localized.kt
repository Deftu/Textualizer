package dev.deftu.textualizer.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import dev.deftu.textile.StyleMapping
import dev.deftu.textile.compose.toAnnotatedString

@Composable
public fun localized(key: String): String {
    return LocalizationScope.LOCAL.current.localization.string(key)
}

// Compose runs these often, and a vararg allocates an array every time.

@Composable
public fun localized(key: String, argument: Pair<String, Any?>): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, argument) { scope.localization.string(key, argument) }
}

@Composable
public fun localized(key: String, first: Pair<String, Any?>, second: Pair<String, Any?>): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, first, second) { scope.localization.string(key, first, second) }
}

@Composable
public fun localized(key: String, vararg arguments: Pair<String, Any?>): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, *arguments) { scope.localization.string(key, *arguments) }
}

@Composable
public fun localizedPlural(key: String, count: Int): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, count) { scope.localization.plural(key, count).string }
}

@Composable
public fun localizedPlural(key: String, count: Int, vararg arguments: Pair<String, Any?>): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, count, *arguments) { scope.localization.plural(key, count, *arguments).string }
}

@Composable
public fun localizedPlural(key: String, count: Long): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, count) { scope.localization.plural(key, count).string }
}

@Composable
public fun localizedPlural(key: String, count: Long, vararg arguments: Pair<String, Any?>): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, count, *arguments) { scope.localization.plural(key, count, *arguments).string }
}

@Composable
public fun localizedVariant(key: String, variant: String, vararg arguments: Pair<String, Any?>): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, variant, *arguments) {
        scope.localization.variant(key, variant, *arguments).string
    }
}

@Composable
public fun localizedVariant(key: String, variant: String, count: Int, vararg arguments: Pair<String, Any?>): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, variant, count, *arguments) {
        scope.localization.variant(key, variant, count, *arguments).string
    }
}

@Composable
public fun localizedVariant(key: String, variant: String, count: Long, vararg arguments: Pair<String, Any?>): String {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, variant, count, *arguments) {
        scope.localization.variant(key, variant, count, *arguments).string
    }
}

/** Keeps the styles of arguments that are text. [mapping] is for styles made for another target. */
@Composable
public fun localizedText(key: String, vararg arguments: Pair<String, Any?>, mapping: StyleMapping? = null): AnnotatedString {
    val scope = LocalizationScope.LOCAL.current
    return remember(scope, key, mapping, *arguments) {
        val text = scope.localization.text(key, *arguments)
        (if (mapping == null) text else text.mapStyles(mapping)).toAnnotatedString()
    }
}
