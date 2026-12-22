package com.livetranslate.app.engine

import com.livetranslate.app.model.TextRegion
import com.livetranslate.app.model.Language

class TranslationEngineImpl : TranslationEngine() {

    private val translationCache = TranslationCache()
    private var targetLanguage = Language.defaultLanguage

    override val translationCache: Map<String, TranslatedTextRegion> {
        return cache.map { it }
    }

    private val cache = mutableMapOf<String, TranslatedTextRegion>()

    override fun translate(
        regions: List<TextRegion>,
        onComplete: (List<TranslatedTextRegion>) -> Unit
    ) {
        // Translate each region asynchronously
        val translated = regions.map { region ->
            translateRegion(region)
        }

        onComplete(translated)
    }

    override fun isCached(text: String): Boolean {
        return cache.containsKey(text)
    }

    override fun clearCache() {
        cache.clear()
    }

    override fun setTargetLanguage(languageCode: String) {
        // Map language code to Language object
        targetLanguage = when (languageCode) {
            "en" -> Language("en", "English")
            "es" -> Language("es", "Spanish")
            "fr" -> Language("fr", "French")
            "de" -> Language("de", "German")
            "zh" -> Language("zh", "Chinese")
            "ja" -> Language("ja", "Japanese")
            "ar" -> Language("ar", "Arabic")
            "ru" -> Language("ru", "Russian")
            "pt" -> Language("pt", "Portuguese")
            "it" -> Language("it", "Italian")
            "ko" -> Language("ko", "Korean")
            "hi" -> Language("hi", "Hindi")
            "auto" -> Language.defaultLanguage
            else -> Language.defaultLanguage
        }
    }

    /** Translate a single text region */
    private fun translateRegion(region: TextRegion): TranslatedTextRegion {
        // Check if we have a cached translation
        if (cache.containsKey(region.text)) {
            val cached = cache[region.text]!!
            return TranslatedTextRegion(
                originalText = region.text,
                translatedText = cached.translatedText,
                boundingBox = region.boundingBox,
                sourceLanguage = region.sourceLanguage ?? "en",
                targetLanguage = targetLanguage
            )
        }

        // Perform translation (mock translation for now)
        val translatedText = mockTranslate(region.text, targetLanguage.code)

        // Cache the result
        cache[region.text] = TranslatedTextRegion(
            originalText = region.text,
            translatedText = translatedText,
            boundingBox = region.boundingBox,
            sourceLanguage = region.sourceLanguage ?? "en",
            targetLanguage = targetLanguage
        )

        return TranslatedTextRegion(
            originalText = region.text,
            translatedText = translatedText,
            boundingBox = region.boundingBox,
            sourceLanguage = region.sourceLanguage ?? "en",
            targetLanguage = targetLanguage
        )
    }

    /** Mock translation - in production, this would call a translation API */
    private fun mockTranslate(text: String, targetLanguageCode: String): String {
        // Simple mock: return text with prefix indicating target language
        val languageNames = mapOf(
            "en" to "English",
            "es" to "Español",
            "fr" to "Français",
            "de" to "Deutsch",
            "zh" to "中文",
            "ja" to "日本語",
            "ar" to "العربية",
            "ru" to "Русский"
        )

        val langName = languageNames[targetLanguageCode] ?: "Target"
        return "$langName: $text"
    }
}

/** Data class for translated text region */
data class TranslatedTextRegion(
    val originalText: String,
    val translatedText: String,
    val boundingBox: android.graphics.RectF,
    val sourceLanguage: String,
    val targetLanguage: Language
)