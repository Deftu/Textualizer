# Downloading translations

The `textualizer-download` module gets newer translations from the internet, so your users don't have to wait for a
release. The Minecraft mod includes it.

```kts
dependencies {
    implementation("dev.deftu:textualizer-download:<version>")
}
```

## Setup with Crowdin

In your Crowdin project, create a [CDN distribution](https://support.crowdin.com/content-delivery/) with your JSON files
and copy its hash. Then add it as a source, after your own files:

```kotlin
import dev.deftu.textualizer.download.DirectoryStorage
import dev.deftu.textualizer.download.TranslationDownloads

val downloads = TranslationDownloads.crowdin("your-distribution-hash", DirectoryStorage(cacheFolder))
val localization = Localization("en_us") {
    classpath("lang")
    source(downloads)
}

val updates = downloads.keepUpdated(localization)
```

- Building the localization only reads what was downloaded before, so it never waits for the internet.
- `keepUpdated` checks for new translations in the background: right away, when the language changes, and every six
  hours. Close `updates` to stop it.
- Only the active language is downloaded, and only files that have changed.
- Give each distribution a storage of its own.

| Storage | Platforms |
| --- | --- |
| `DirectoryStorage(folder)` | JVM and native |
| `BrowserStorage("my-app:")` | Browsers. Every name in the local storage starts with the text you pass. |
| `MemoryStorage()` | All. Downloads everything again after a restart. |

If you build a Linux program on Windows, the linker can fail on Ktor's curl library. Build it on Linux instead.

For anything else, write your own `DownloadStorage`. It has to keep a few small texts.

In a Minecraft mod, call `source(downloads)` in the block of `MCLocalization`. Resource packs still win over downloads.

## Your own server

Any server works if it has the same files as a Crowdin distribution:

```kotlin
import dev.deftu.textualizer.download.DirectoryStorage
import dev.deftu.textualizer.download.TranslationDownloads

val downloads = TranslationDownloads(
    url = "https://translations.example.com/v1",
    storage = DirectoryStorage(cacheFolder),
    file = "examplemod.json"
)
```

`file` picks one file by its name, for servers that have translations for several projects.

The folder needs a `manifest.json` that lists the files of each language. Change `timestamp` whenever a file changes:

```json
{
    "timestamp": 1767225600,
    "content": {
        "fr": ["/content/fr/examplemod.json"],
        "pt-BR": ["/content/pt-BR/examplemod.json"]
    }
}
```

Paths start at the folder of the manifest. The address must use HTTPS, except on `localhost`. For a web app
on another domain, the server also has to send an `Access-Control-Allow-Origin` header.

## Bots and servers

If you use `forLanguage`, download every language:

```kotlin
import dev.deftu.textualizer.download.DirectoryStorage
import dev.deftu.textualizer.download.TranslationDownloads

val storage = DirectoryStorage(cacheFolder)
val downloads = TranslationDownloads.crowdin("your-distribution-hash", storage, allLanguages = true)
```

To choose when to check, call `downloads.refresh(localization)` instead of `keepUpdated`. It is a `suspend` function and
throws a `DownloadException` if something fails. On the JVM, `refreshBlocking` does the same without coroutines.

## Showing the status

`downloads.status` tells you what is going on, for example for a settings screen:

- `lastChecked`: when the server was last asked, or `null` if it never was
- `lastChanged`: when new translations last arrived
- `progress`: how many files are done, or `null` while nothing is downloading
- `failure`: what went wrong the last time, if anything did

```kotlin
val listener = downloads.onStatusChange { status ->
    val progress = status.progress
    if (progress != null) println("Downloading ${progress.completed} of ${progress.total}")
}

listener.close() // when you no longer need it
```

The listener runs on the thread that downloads. `lastChecked` and `lastChanged` are kept after a restart.

## What is left out

Your own files stay in charge. A downloaded translation is ignored if:

- the default language doesn't have its key
- it has a placeholder that the default text doesn't have
- it is empty or the same as the default text, which is how Crowdin exports what nobody has translated yet

The default language itself is never downloaded.

## Privacy

Requests carry nothing about the user, but the server sees their IP address and which language they load. On the JVM,
users can turn all downloads off with the option `-Dtextualizer.download=false`.
