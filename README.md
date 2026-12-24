# Textualizer

Textualizer is a Kotlin library for translations. Its language files are plain JSON, with named values,
plurals and variants for things like gender. Use it in bots, desktop and Compose apps, or Minecraft mods.

[![CurseForge Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/available/curseforge_64h.png)](https://www.curseforge.com/minecraft/mc-mods/textualizer)
[![Modrinth Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/available/modrinth_64h.png)](https://modrinth.com/mod/textualizer)  
[![Discord Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/social/discord-singular_64h.png)](https://discord.gg/ubpYRpUknB)
[![GitHub Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/social/github-singular_64h.png)](https://github.com/Deftu/Textualizer)  
[![Ko-Fi Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/donate/kofi-singular_64h.png)](https://ko-fi.com/Deftu)

`lang/en_us.json`:

```json
{
    "greeting": "Hello, {name}!",
    "messages.one": "{count} new message",
    "messages.other": "{count} new messages"
}
```

```kotlin
val localization = Localization("en_us") {
    classpath("lang")
}

localization.string("greeting", "name" to "Alex") // Hello, Alex!
localization.plural("messages", 5).string         // 5 new messages
```

## Modules

| Artifact | Use it for |
| --- | --- |
| `textualizer` | Translations anywhere. Every other module includes it. |
| `textualizer-compose` | Compose Multiplatform |
| `textualizer-download` | Newer translations from Crowdin or your own server |
| `textualizer-format` | "5 minutes ago", "2h 5m" and "Alex, Sam, and Jo" in over 100 languages |
| `textualizer-minecraft-platform-<minecraft>-<loader>` | Minecraft mods. Follows the language selected in the game. |

The mod runs on Fabric, NeoForge, Forge and Ornithe. See the
[supported Minecraft versions](docs/minecraft-mod.md#supported-versions).

Translated text is [Textile](https://github.com/Deftu/Textile) text, so it can have styles on every target Textile
supports.

## Installation

![Latest version](https://maven.deftu.dev/api/badge/latest/releases/dev/deftu/textualizer?color=C33F3F&name=Textualizer)

```kts
repositories {
    mavenCentral()
    maven("https://maven.deftu.dev/releases")
}

dependencies {
    implementation("dev.deftu:textualizer:<version>")
}
```

<details>
    <summary>Groovy</summary>

```gradle
repositories {
    mavenCentral()
    maven { url = "https://maven.deftu.dev/releases" }
}

dependencies {
    implementation "dev.deftu:textualizer:<version>"
}
```

</details>

The Compose module also needs `google()`. For a Minecraft mod, follow the [mod setup](docs/minecraft-mod.md#setup)
instead.

Players only need the mod if another mod asks for it. It does nothing on its own.

## Documentation

- [Getting started](docs/getting-started.md)
- [Language files](docs/language-files.md)
- [Choosing a language](docs/languages.md)
- [Plurals](docs/plurals.md)
- [Variants](docs/variants.md)
- [Styled text](docs/text.md)
- [Times, dates and lists](docs/formatting.md)
- [Downloading translations](docs/downloads.md)
- [Compose](docs/compose.md)
- [Minecraft mods](docs/minecraft-mod.md)
- [Custom sources and hosts](docs/custom-sources.md)

---

[![BisectHosting](https://www.bisecthosting.com/partners/custom-banners/8fb6621b-811a-473b-9087-c8c42b50e74c.png)](https://bisecthosting.com/deftu)

---

**This project is licensed under [AGPL-3.0-or-later][agpl]**\
**&copy; 2026 Deftu**

The words in `textualizer-format` come from Unicode CLDR 47, &copy; 2004-2025 Unicode, Inc., under the
[Unicode License v3](format/src/jvmMain/resources/META-INF/licenses/unicode-cldr.txt).

[agpl]: LICENSE.md
