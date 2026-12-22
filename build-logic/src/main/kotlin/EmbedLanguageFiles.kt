import groovy.json.JsonGenerator
import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.NormalizeLineEndings

/** Writes a Kotlin object with the text of language files, because only the JVM can load resources from a library. */
@CacheableTask
abstract class EmbedLanguageFiles : DefaultTask() {
    @get:InputFiles
    @get:NormalizeLineEndings
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val files: ConfigurableFileCollection

    @get:Input
    abstract val packageName: Property<String>

    @get:Input
    abstract val objectName: Property<String>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun embed() {
        val generator = JsonGenerator.Options().disableUnicodeEscaping().build()
        val branches = files.files.sortedBy { file -> file.name }.joinToString("\n") { file ->
            val json = generator.toJson(JsonSlurper().parse(file, "UTF-8"))
            "            ${literal(file.nameWithoutExtension)} -> ${literal(json)}"
        }

        val directory = output.get().asFile
        directory.deleteRecursively()
        directory.mkdirs()
        directory.resolve("${objectName.get()}.kt").writeText(
            """
            |package ${packageName.get()}
            |
            |internal object ${objectName.get()} {
            |    /** The language file of [locale], which is lowercase with underscores, or `null`. */
            |    fun find(locale: String): String? {
            |        return when (locale) {
            |$branches
            |            else -> null
            |        }
            |    }
            |}
            |
            """.trimMargin()
        )
    }

    private fun literal(text: String): String {
        val escaped = text.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$")
        return "\"$escaped\""
    }
}
