package com.sysadmindoc.ruledeck.i18n

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Path
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.io.path.name
import kotlin.io.path.readText

/** The translation tables remain available for projects exported for another reader. */
abstract class TranslationCoverageTest(
    private val language: String,
    /** The resource directory, `values-<qualifier>`. */
    private val resourceDir: String,
    /** Words a translation must not use, with the reason shown when one does. */
    private val forbidden: Map<String, String>,
) {
    private val moduleRoot: Path = listOf(Path.of("."), Path.of("app")).first { Files.isDirectory(it.resolve("src/main")) }
    private val placeholder = Regex("""%(?:\d+\$)?(?:\.\d+)?[sdfxXc]|%%""")

    private fun resourceKeys(dir: String, file: String): Map<String, String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(moduleRoot.resolve("src/main/res/$dir/$file").toFile())
        val out = LinkedHashMap<String, String>()
        val root = document.documentElement.childNodes
        for (i in 0 until root.length) {
            val node = root.item(i)
            val name = node.attributes?.getNamedItem("name")?.nodeValue ?: continue
            if (node.attributes?.getNamedItem("translatable")?.nodeValue == "false") continue
            if (node.nodeName == "string") {
                out["string/$name"] = node.textContent
            } else {
                val items = node.childNodes
                var n = 0
                for (j in 0 until items.length) {
                    val item = items.item(j)
                    if (item.nodeName != "item") continue
                    val quantity = item.attributes?.getNamedItem("quantity")?.nodeValue ?: (n++).toString()
                    out["${node.nodeName}/$name/$quantity"] = item.textContent
                }
            }
        }
        return out
    }

    @Test
    fun everyResourceKeyHasItsTranslation() {
        listOf("strings.xml", "action_catalog_strings.xml", "dynamic_surface_strings.xml").forEach { file ->
            val english = resourceKeys("values", file)
            val japanese = resourceKeys(resourceDir, file)
            assertEquals("$file: keys missing from $resourceDir", emptySet<String>(), english.keys - japanese.keys)
            val broken = english.keys.filter { key ->
                placeholder.findAll(english.getValue(key)).map { it.value }.sorted().toList() !=
                    placeholder.findAll(japanese.getValue(key)).map { it.value }.sorted().toList()
            }
            assertEquals("$file: placeholders differ", emptyList<String>(), broken)
        }
    }

    @Test
    fun theTablesAreWellFormedAndListed() {
        val dir = moduleRoot.resolve("src/main/resources/i18n/$language")
        val listed = dir.resolve("index.txt").readText().lines().map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val present = Files.list(dir).use { files -> files.map { it.name }.filter { it != "index.txt" }.toList().toSet() }
        assertEquals("index.txt must list every table", present, listed)
        val problems = ArrayList<String>()
        val seen = HashMap<String, String>()
        present.sorted().forEach { name ->
            Translations.parse(dir.resolve(name).readText().lineSequence()) { key, value ->
                val english = key.substringAfter('|', key).takeIf { Regex("^[a-z_-]+\\|").containsMatchIn(key) } ?: key
                if (placeholder.findAll(english).map { it.value }.sorted().toList() !=
                    placeholder.findAll(value).map { it.value }.sorted().toList()
                ) problems += "$name: placeholders differ for “$key”"
                forbidden.forEach { (word, why) ->
                    if (word in value.lowercase()) problems += "$name: $word in “$key” — $why"
                }
                val other = seen.put(key, value)
                if (other != null && other != value) problems += "$name: “$key” has two translations"
            }
        }
        assertEquals(emptyList<String>(), problems)
    }

    @Test
    fun uiStaysEnglishEvenWhenAnExportUsesTheDeviceLanguage() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag(language))
            assertTrue(trIn(language, "How to import") != "How to import")
            assertEquals("How to import", tr("How to import"))
            assertEquals("Import", trc("islands", "Import"))
            assertEquals("1.5", tr("%.1f", 1.5))
        } finally {
            Locale.setDefault(previous)
        }
    }
}

class JapaneseTranslationTest : TranslationCoverageTest(
    language = "ja",
    resourceDir = "values-ja",
    forbidden = mapOf("フォルダ" to "a directory is ディレクトリ"),
)

class CzechTranslationTest : TranslationCoverageTest(
    language = "cs",
    resourceDir = "values-cs",
    forbidden = mapOf("složk" to "a directory is „adresář“"),
)
