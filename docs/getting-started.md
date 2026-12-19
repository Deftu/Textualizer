# Getting started

## Pick a module

| You are writing | Add |
| --- | --- |
| A bot, server or desktop app | `textualizer` |
| A Compose app | `textualizer-compose` |
| Something that shows times or lists of names | `textualizer-format`, see [Times, dates and lists](formatting.md) |
| Something that updates its translations online | `textualizer-download`, see [Downloading translations](downloads.md) |
| A Minecraft mod | `textualizer-minecraft-platform-<minecraft>-<loader>`, see [Minecraft mods](minecraft-mod.md) |

```kts
repositories {
    mavenCentral()
    maven("https://maven.deftu.dev/releases")
}

dependencies {
    implementation("dev.deftu:textualizer:<version>")
}
```

All but the Minecraft mod are Kotlin Multiplatform libraries.

| Module | Targets |
| --- | --- |
| `textualizer`, `textualizer-format`, `textualizer-download` | JVM (Java 8 and newer), JavaScript, WebAssembly, Linux x64, Windows x64, macOS, iOS, tvOS, watchOS |
| `textualizer-compose` | JVM (Java 11 and newer), JavaScript, WebAssembly, macOS on ARM, iOS |

## Add a language file

Put one JSON file for each language in a resource folder, such as `src/main/resources/lang/en_us.json`:

```json
{
    "greeting": "Hello, {name}!",
    "farewell": "Goodbye!"
}
```

## Load and use it

```kotlin
import dev.deftu.textualizer.Localization
import dev.deftu.textualizer.classpath

val localization = Localization("en_us") {
    classpath("lang")
}

localization.string("farewell")                   // Goodbye!
localization.string("greeting", "name" to "Alex") // Hello, Alex!
```

`en_us` is the default language. It is active until you choose another one, and fills in what other languages are
missing. Loading fails if there is no file for it.

To add German, put `de_de.json` in the same folder and select it:

```kotlin
import dev.deftu.textualizer.Language

localization.language = Language("de_de")
localization.string("greeting", "name" to "Alex") // Hallo, Alex!
```

From Java, start with the builder:

```java
Localization localization = SourcesKt.classpath(Localization.builder("en_us"), "lang", Main.class.getClassLoader()).build();
String farewell = localization.string("farewell");
```

## Next

- [Language files](language-files.md): placeholders, and loading from a folder or from code.
- [Choosing a language](languages.md): one language per user, and what happens if a translation is missing.
- [Plurals](plurals.md)
- [Variants](variants.md)
- [Styled text](text.md)
- [Times, dates and lists](formatting.md)
- [Downloading translations](downloads.md)
