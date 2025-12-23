package ua.mkotlin.larr4k.localization

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import java.util.Locale

public object Localization {
    private val mapper = jacksonObjectMapper()
    private val bundles = mutableMapOf<String, Map<String, String>>()

    public var locale: Locale = Locale("uk")
        set(value) {
            field = value
            loadBundle(value.language)
        }

    init {
        loadBundle("uk")
        loadBundle("en")
        loadBundle("ru")
    }

    private fun loadBundle(lang: String) {
        val resource = "/messages_$lang.json"
        val stream = javaClass.getResourceAsStream(resource)
            ?: throw IllegalStateException("Не знайдено ресурс: $resource")
        bundles[lang] = mapper.readValue(stream)
    }

    public fun t(key: String, vararg args: Any): String {
        val lang = locale.language.lowercase()
        val bundle = bundles[lang] ?: bundles["en"] ?: emptyMap()
        val template = bundle[key] ?: key
        return if (args.isEmpty()) template else template.format(*args)
    }
}