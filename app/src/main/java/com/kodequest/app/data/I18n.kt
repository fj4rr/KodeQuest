package com.kodequest.app.data

/** App languages. Lesson IDs are shared, so progress carries over when switching. */
enum class Lang(val code: String, val label: String, val flag: String) {
    ID("id", "Bahasa Indonesia", "🇮🇩"),
    EN("en", "English", "🇬🇧");

    companion object {
        fun fromCode(code: String?): Lang? = entries.firstOrNull { it.code == code }
    }
}

/**
 * Tiny i18n helper. The current language is a global set by the UI root (from saved progress),
 * so pure-Kotlin game logic can produce localized text without extra plumbing.
 * The UI is re-composed from scratch (`key(lang)`) whenever it changes.
 */
object I18n {
    @Volatile var lang: Lang = Lang.ID
    val isEn: Boolean get() = lang == Lang.EN
}

/** Pick the Indonesian or English variant of a string. */
fun tr(id: String, en: String): String = if (I18n.lang == Lang.EN) en else id
