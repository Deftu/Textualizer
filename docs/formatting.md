# Times, dates and lists

## Relative times and durations

These are in the `textualizer-format` module. The Minecraft mod includes it.

```kts
dependencies {
    implementation("dev.deftu:textualizer-format:<version>")
}
```

They work on a `Localization` and on a translator from `forLanguage`. You don't need to translate anything yourself:

```kotlin
import dev.deftu.textualizer.format.duration
import dev.deftu.textualizer.format.relativeDay
import dev.deftu.textualizer.format.relativeTime
import kotlin.time.Duration.Companion.minutes

localization.relativeTime((-5).minutes) // 5 minutes ago
localization.relativeTime(5.minutes)    // in 5 minutes
localization.relativeDay(-1)            // yesterday
localization.duration(125.minutes)      // 2 hours, 5 minutes

localization.forLanguage("de_de").relativeTime((-5).minutes) // vor 5 Minuten
```

- Negative values are in the past.
- Units are rounded down, so 119 minutes ago is "1 hour ago". Anything under a minute is "now".
- `relativeDay` counts calendar days, which you work out in the user's time zone.
- `duration` shows the largest unit and the next smaller one.
- On the JVM, `relativeTime` and `duration` also take a `java.time.Duration`.

For less space, use the short style:

```kotlin
import dev.deftu.textualizer.format.TimeStyle
import dev.deftu.textualizer.format.duration
import dev.deftu.textualizer.format.relativeTime
import kotlin.time.Duration.Companion.minutes

localization.relativeTime((-5).minutes, TimeStyle.SHORT) // 5m ago
localization.duration(125.minutes, TimeStyle.SHORT)      // 2h 5m
```

The words come from [Unicode CLDR](https://cldr.unicode.org) and cover over 100 languages. The others use English.

## Lists

`list` joins names the way the language does it:

```kotlin
import dev.deftu.textualizer.format.ListType
import dev.deftu.textualizer.format.list

localization.list(listOf("Alex", "Sam", "Jo"))              // Alex, Sam, and Jo
localization.list(listOf("Alex", "Sam"), ListType.OR)       // Alex or Sam
localization.forLanguage("de_de").list(listOf("Alex", "Jo")) // Alex und Jo
```

It returns a string that you can put into a translation. `textList` does the same for styled [text](text.md) and keeps
the styles.

## Dates and numbers

On the JVM, `toLocale` gives you the `Locale` for Java's formatters:

```kotlin
import dev.deftu.textualizer.toLocale
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

val locale = localization.language.toLocale()
val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale)
formatter.format(LocalDate.of(2026, 3, 14)) // March 14, 2026
```

Java picks the order of day, month and year for the language, and the result can differ between Java versions.
