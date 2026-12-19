# Compose

Put `ProvideLocalization` around your UI once:

```kotlin
@Composable
fun App(localization: Localization) {
    ProvideLocalization(localization) {
        Greeting(name = "Alex", messages = 5)
    }
}
```

Then use translations in any composable below it:

```kotlin
@Composable
fun Greeting(name: String, messages: Int) {
    Column {
        BasicText(localized("app.title"))
        BasicText(localized("greeting", "name" to name))
        BasicText(localizedPlural("messages", messages))
    }
}
```

For [variants](variants.md), use `localizedVariant`.

The UI updates when you change `localization.language` or call `reload`. Results are kept between recompositions.

Compose needs Google's Maven repository, so add `google()` to your repositories.

## Dates, times and lists

`currentLocalization` gives you the localization itself, for everything that has no function of its own, such as [times and lists](formatting.md):

```kotlin
@Composable
fun LastSeen(timeAgo: Duration) {
    BasicText(currentLocalization().relativeTime(-timeAgo))
}
```

The text updates when the language changes. Call it in the composable that shows the text, and don't pass the result on.

## Styles

`localizedText` returns an `AnnotatedString` and keeps the styles of its arguments:

```kotlin
@Composable
fun StyledGreeting(name: String) {
    val boldName = remember(name) { ComposeText { bold(name) } }
    BasicText(localizedText("greeting", "name" to boldName))
}
```

If an argument was made for another target, such as Discord or Minecraft, pass a `StyleMapping` as `mapping`. Textile's
page on [mapping styles](https://github.com/Deftu/Textile/blob/main/docs/style-mapping.md) shows how to write one.
