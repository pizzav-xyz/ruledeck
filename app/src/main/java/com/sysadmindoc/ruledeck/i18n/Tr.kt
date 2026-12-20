package com.sysadmindoc.ruledeck.i18n

import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Interface strings are English literals. Only explicitly localized exports need a table. */
fun tr(text: String, vararg args: Any?): String = Translations.translate(null, text, args)

/** As [tr], for a word that needs different translations in different places ([context] tells them apart). */
fun trc(context: String, text: String, vararg args: Any?): String = Translations.translate(context, text, args)

/**
 * As [tr], in [language] whatever the device speaks — for a text that is written for somebody else,
 * like the note beside a project exported in another language. An unknown language, or one without
 * a table, gives the English.
 */
fun trIn(language: String, text: String, vararg args: Any?): String = Translations.translate(null, text, args, language)

internal object Translations {
    private val tables = ConcurrentHashMap<String, Map<String, String>>()

    fun translate(context: String?, text: String, args: Array<out Any?>, inLanguage: String = "en"): String {
        val language = inLanguage
        val found = if (language == "en" || text.isEmpty()) null else {
            val table = table(language)
            (if (context != null) table["$context|$text"] else null) ?: table[text]
        }
        if (args.isEmpty()) return found ?: text
        if (found != null) {
            // A translation with a broken placeholder must never take the screen down with it.
            runCatching { return String.format(Locale.US, found, *args) }
        }
        return String.format(Locale.US, text, *args)
    }

    fun table(language: String): Map<String, String> = tables.getOrPut(language) { load(language) }

    private fun load(language: String): Map<String, String> {
        val loader = Translations::class.java.classLoader ?: return emptyMap()
        val index = loader.getResourceAsStream("i18n/$language/index.txt") ?: return emptyMap()
        val table = HashMap<String, String>()
        index.bufferedReader(Charsets.UTF_8).useLines { names ->
            names.map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.forEach { name ->
                loader.getResourceAsStream("i18n/$language/$name")?.bufferedReader(Charsets.UTF_8)?.useLines { lines ->
                    parse(lines) { key, value -> table.putIfAbsent(key, value) }
                }
            }
        }
        return table
    }

    /**
     * The table format: an entry is a line `= English` followed by a line `: translation`. In both,
     * `\n` is a line break and `\\` a backslash. A context is written `=[context] English`. Lines
     * starting with `#` and blank lines are skipped.
     */
    internal fun parse(lines: Sequence<String>, entry: (String, String) -> Unit) {
        var key: String? = null
        for (line in lines) {
            when {
                line.startsWith("= ") -> key = unescape(line.substring(2))
                line.startsWith("=[") && "] " in line -> {
                    val close = line.indexOf("] ")
                    key = line.substring(2, close) + "|" + unescape(line.substring(close + 2))
                }
                line.startsWith(": ") && key != null -> {
                    entry(key, unescape(line.substring(2)))
                    key = null
                }
            }
        }
    }

    private fun unescape(text: String): String {
        if ('\\' !in text) return text
        val out = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c == '\\' && i + 1 < text.length) {
                when (text[i + 1]) {
                    'n' -> out.append('\n')
                    't' -> out.append('\t')
                    '\\' -> out.append('\\')
                    else -> out.append(c).append(text[i + 1])
                }
                i += 2
            } else {
                out.append(c)
                i++
            }
        }
        return out.toString()
    }
}
