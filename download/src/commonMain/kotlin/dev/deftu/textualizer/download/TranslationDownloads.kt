package dev.deftu.textualizer.download

import dev.deftu.textualizer.EarlierTranslations
import dev.deftu.textualizer.Language
import dev.deftu.textualizer.LanguageFile
import dev.deftu.textualizer.LanguageFileException
import dev.deftu.textualizer.Localization
import dev.deftu.textualizer.TranslationSource
import kotlin.concurrent.Volatile
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.update
import kotlin.coroutines.cancellation.CancellationException
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * Translations from a Crowdin distribution, or from any server with the same files.
 *
 * As a source it only reads what is in the storage, so building a [Localization] never waits for the network.
 *
 * @param url the folder that has `manifest.json`
 * @param storage needs to be another one for each combination of [url] and [file]
 * @param file the name of the one file to load, such as `examplemod.json`, if the distribution has other files too
 * @param allLanguages also downloads languages that are not active, for programs that use `forLanguage`
 */
@OptIn(ExperimentalAtomicApi::class)
public class TranslationDownloads @JvmOverloads constructor(
    url: String,
    storage: DownloadStorage,
    private val file: String? = null,
    private val allLanguages: Boolean = false
) : TranslationSource {
    public companion object {
        private const val CROWDIN = "https://distributions.crowdin.net"

        @JvmStatic
        @JvmOverloads
        public fun crowdin(
            distributionHash: String,
            storage: DownloadStorage,
            file: String? = null,
            allLanguages: Boolean = false
        ): TranslationDownloads {
            return TranslationDownloads("$CROWDIN/$distributionHash", storage, file, allLanguages)
        }
    }

    private val address = ServerAddress(url)
    private val server = TranslationServer()
    private val cache = DownloadCache(storage)
    private val lock = DownloadLock()
    private val listeners = AtomicReference<List<StatusListener>>(emptyList())

    @Volatile
    private var currentStatus: DownloadStatus? = null

    public val status: DownloadStatus
        get() = currentStatus ?: readStatus().also { status -> currentStatus = status }

    /** Calls [listener] after every change of [status], on the thread that downloads, until the result is closed. */
    public fun onStatusChange(listener: (DownloadStatus) -> Unit): AutoCloseable {
        val added = StatusListener(listener)
        listeners.update { current -> current + added }
        return AutoCloseable { listeners.update { current -> current - added } }
    }

    override fun load(): Map<Language, Map<String, String>> {
        val loaded = LinkedHashMap<Language, MutableMap<String, String>>()
        for ((path, download) in cache.readIndex().files) {
            loaded.getOrPut(Language(download.language), ::LinkedHashMap).putAll(readCached(path))
        }

        return loaded
    }

    /** Leaves out the default language, and translations that do not fit its text. */
    override fun load(earlier: EarlierTranslations): Map<Language, Map<String, String>> {
        val loaded = LinkedHashMap<Language, MutableMap<String, String>>()
        for ((code, translations) in load()) {
            val language = CrowdinLanguages.match(code, earlier.languages)
            if (language != earlier.defaultLanguage) {
                val accepted = translations.filter { (key, value) -> earlier.accepts(key, value) }
                loaded.getOrPut(language, ::LinkedHashMap).putAll(accepted)
            }
        }

        return loaded
    }

    /**
     * Asks the server for changes and reloads [localization] if there are any.
     *
     * @return whether anything has changed
     * @throws DownloadException if anything could not be downloaded. The rest is in use, and so is what was there
     * before.
     */
    @Throws(DownloadException::class, CancellationException::class)
    public suspend fun refresh(localization: Localization): Boolean {
        return DownloadRunner.run { refresh(localization, Duration.ZERO) }
    }

    /**
     * Refreshes in the background: now, after every change of language, and every six hours.
     *
     * [localization] calls its listeners from there after a download.
     *
     * @param onError gets what went wrong. The next try is after ten minutes, then twenty, and so on.
     */
    @JvmOverloads
    public fun keepUpdated(localization: Localization, onError: (DownloadException) -> Unit = {}): AutoCloseable {
        return DownloadSchedule(localization, onError) { maxAge -> refresh(localization, maxAge) }
    }

    internal suspend fun refresh(localization: Localization, maxAge: Duration): Boolean {
        if (DownloadRunner.isDisabled) {
            return false
        }

        val update = Update(localization)
        // Not under the lock: listeners may refresh again.
        try {
            lock.withLock { update.run(maxAge) }
        } finally {
            if (update.hasChanged) {
                localization.reload()
            }
        }

        return update.hasChanged
    }

    private fun setStatus(status: DownloadStatus) {
        currentStatus = status
        for (listener in listeners.load()) {
            listener.action(status)
        }
    }

    private fun readStatus(): DownloadStatus {
        val index = cache.readIndex()
        return DownloadStatus(instantOf(index.checkedAt), instantOf(index.changedAt), null, null)
    }

    private fun instantOf(millis: Long): Instant? {
        return if (millis == 0L) null else Instant.fromEpochMilliseconds(millis)
    }

    private fun isOurs(path: String): Boolean {
        val name = path.substringAfterLast('/')
        return if (file == null) name.endsWith(".json") else name == file
    }

    private fun readCached(path: String): Map<String, String> {
        val text = cache.read(path) ?: return emptyMap()
        return try {
            LanguageFile.parse(path, text)
        } catch (_: LanguageFileException) {
            // It is downloaded again once it is gone.
            cache.delete(path)
            emptyMap()
        }
    }

    private class StatusListener(val action: (DownloadStatus) -> Unit)

    private inner class Update(private val localization: Localization) {
        var hasChanged = false
            private set

        private var failure: DownloadException? = null
        private val index = cache.readIndex()

        suspend fun run(maxAge: Duration) {
            setStatus(status.copy(progress = DownloadProgress(0, 0)))
            try {
                val manifest = findManifest(maxAge)
                removeMissing(manifest)
                download(manifest)
            } catch (exception: DownloadException) {
                addFailure(exception)
            } finally {
                // Also if this was cancelled: what has arrived is kept.
                if (hasChanged) {
                    index.changedAt = now()
                }

                writeIndex()
                setStatus(DownloadStatus(instantOf(index.checkedAt), instantOf(index.changedAt), null, failure))
            }

            failure?.let { exception -> throw exception }
        }

        private fun writeIndex() {
            try {
                cache.writeIndex(index)
            } catch (exception: DownloadException) {
                addFailure(exception)
            }
        }

        private suspend fun findManifest(maxAge: Duration): Manifest {
            val cached = cache.readManifest()
            val age = now() - index.checkedAt
            if (cached != null && age in 0 until maxAge.inWholeMilliseconds) {
                return Manifest.parse(cached)
            }

            val response = server.get(address.of("/manifest.json"), index.manifestTag.takeIf { cached != null })
            val text = response.text ?: cached ?: throw DownloadException("The server sent no manifest")
            val manifest = Manifest.parse(text)
            if (response.text != null) {
                cache.writeManifest(text)
                index.manifestTag = response.tag
            }

            index.checkedAt = now()
            return manifest
        }

        private fun removeMissing(manifest: Manifest) {
            val existing = manifest.content.values.flatMapTo(HashSet()) { paths -> paths.filter(::isOurs) }
            for (path in index.files.keys.filter { path -> path !in existing }) {
                index.files.remove(path)
                cache.delete(path)
                hasChanged = true
            }
        }

        /** Goes on after a failure, so that one bad file does not keep the others from being used. */
        private suspend fun download(manifest: Manifest) {
            val outdated = wantedFiles(manifest).filterKeys { path ->
                index.files[path]?.timestamp != manifest.timestamp || cache.read(path) == null
            }
            var completed = 0
            for ((path, language) in outdated) {
                setStatus(status.copy(progress = DownloadProgress(completed++, outdated.size)))
                try {
                    downloadFile(path, language, manifest.timestamp)
                } catch (exception: DownloadException) {
                    addFailure(exception)
                } catch (exception: LanguageFileException) {
                    addFailure(DownloadException("$path is not a language file", exception))
                }
            }
        }

        private suspend fun downloadFile(path: String, language: String, timestamp: Long) {
            val cached = cache.read(path)
            val known = index.files[path]?.takeIf { cached != null }
            val response = server.get("${address.of(path)}?timestamp=$timestamp", known?.tag)
            if (response.text != null && response.text != cached) {
                LanguageFile.parse(path, response.text)
                cache.write(path, response.text)
                hasChanged = true
            }

            index.files[path] = Download(language, timestamp, response.tag ?: known?.tag)
        }

        /** The path of each file with its language. */
        private fun wantedFiles(manifest: Manifest): Map<String, String> {
            val wanted = LinkedHashMap<String, String>()
            for ((code, paths) in manifest.content) {
                val language = Language(code)
                val isActive = allLanguages || CrowdinLanguages.areRelated(language, localization.selectedLanguage)
                if (isActive && CrowdinLanguages.match(language, localization.languages) != localization.defaultLanguage) {
                    paths.filter(::isOurs).forEach { path -> wanted[path] = code }
                }
            }

            return wanted
        }

        private fun addFailure(exception: DownloadException) {
            failure?.addSuppressed(exception) ?: run { failure = exception }
        }

        private fun now(): Long {
            return Clock.System.now().toEpochMilliseconds()
        }
    }
}
