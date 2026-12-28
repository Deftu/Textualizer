# Minecraft mods

The Textualizer mod follows the language selected in the game and adds your translations to Minecraft's own. It includes
`textualizer`, `textualizer-format` and `textualizer-download`, so the other pages apply here too.

## Supported versions

| Minecraft | Loaders | `<minecraft>-<loader>` |
| --- | --- | --- |
| 26.4.1 | Fabric, NeoForge | `26.4-fabric`, `26.4-neoforge` |
| 26.3 | Fabric, NeoForge | `26.3-fabric`, `26.3-neoforge` |
| 26.2 | Fabric, NeoForge | `26.2-fabric`, `26.2-neoforge` |
| 26.1 | Fabric, NeoForge | `26.1-fabric`, `26.1-neoforge` |
| 1.21.11 | Fabric, NeoForge | `1.21.11-fabric`, `1.21.11-neoforge` |
| 1.21 and 1.21.1 | Fabric, NeoForge | `1.21.1-fabric`, `1.21.1-neoforge` |
| 1.20.1 | Fabric, Forge | `1.20.1-fabric`, `1.20.1-forge` |
| 1.8.9 | Ornithe | `1.8.9-ornithe` |

On NeoForge, use 1.21.1 instead of 1.21, and 26.1.2 instead of 26.1 or 26.1.1.

## Setup

```kts
repositories {
    maven("https://maven.deftu.dev/releases")
}

dependencies {
    modImplementation("dev.deftu:textualizer-minecraft-platform-1.21.1-fabric:<version>")
}
```

Use `implementation` instead of `modImplementation` on NeoForge, and on Fabric for 26.1 and newer.

Players also need [Textile](https://modrinth.com/mod/textile-library) and Kotlin. Kotlin comes from Fabric Language Kotlin
on Fabric and Ornithe, and from Kotlin for Forge on NeoForge and Forge.

To require Textualizer on Fabric or Ornithe, add its mod ID to `fabric.mod.json`:

```json
"depends": {
    "textualizer": "*"
}
```

Or bundle it together with Textile, so that players don't have to install either:

```kts
dependencies {
    include("dev.deftu:textualizer-minecraft-platform-1.21.1-fabric:<version>") { isTransitive = false }
    include("dev.deftu:textile-minecraft-platform-1.21.1-fabric:<version>") { isTransitive = false }
}
```

On NeoForge and Forge, use `jarJar` instead of `include`.

## Loading your translations

Put your files in `assets/<mod ID>/lang/`, and create one `MCLocalization` when your mod starts:

```kotlin
import dev.deftu.textualizer.minecraft.platform.MCLocalization

val lang = MCLocalization("examplemod")

lang.string("examplemod.welcome")
```

From Java, use `MCLocalization.create("examplemod")`.

- `lang` uses the language selected in the game and updates when the player changes it.
- Resource packs can replace your translations.
- `I18n` and `Component.translatable` find your translations too. This doesn't need Fabric API, and JSON files also
  work on 1.8.9.
- `lang` finds the game's keys as well, such as `gui.done`.

Your files use `{name}`, and Minecraft's use `%s`. Textualizer converts between them:

- `I18n` and `Component.translatable` fill your values in the order they first appear in your default language.
- In the game's own texts, the values are called `{1}`, `{2}` and so on: `lang.string("book.pageIndicator", "1" to 2, "2" to 9)`.
- A resource pack that replaces your texts uses `{name}` too.
- `MCLocalization.pattern("othermod.welcome")` returns the text of any mod that uses Textualizer as its file has it. Use it
  instead of `I18n` if you fill in the values yourself.

To let players override translations with files on disk, add a folder. Resource packs still win over it:

```kotlin
val lang = MCLocalization("examplemod") {
    directory(configFolder.resolve("lang"))
}
```

## Components

```kotlin
import dev.deftu.textile.minecraft.platform.asVanilla

val component = lang.text("examplemod.kills", "name" to player.name, "kills" to 5).asVanilla()
```

On 1.20.1 and newer, this becomes a translatable component. Players with your mod see it in their own language, and
players without it see your default language.

Minecraft has no plurals or variants, so those are translated before the component is created. On 1.8.9 that happens to
every text. A server then has to pick the language itself.

## Text from a server

`forPlayer` translates to the language a player has selected:

```kotlin
import dev.deftu.textile.minecraft.platform.asVanilla
import dev.deftu.textualizer.minecraft.platform.forPlayer

fun welcome(player: ServerPlayer, name: String) {
    val message = lang.forPlayer(player).text("examplemod.welcome", "name" to name)
    player.sendSystemMessage(message.asVanilla())
}
```
