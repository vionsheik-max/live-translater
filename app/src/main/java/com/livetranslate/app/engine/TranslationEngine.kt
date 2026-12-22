package com.livetranslate.app.engine

import com.livetranslate.app.model.TranslatedTextRegion

interface TranslationEngine {

    /** Cache of previously translated text regions */
    val translationCache: Map<String, TranslatedTextRegion>

    /** Translate the given text regions */
    fun translate(
        regions: List<TextRegion>,
        onComplete: (List<TranslatedTextRegion>) -> Unit
    )

    /** Check if text is already in cache */
    fun isCached(text: String): Boolean

    /** Clear the translation cache */
    fun clearCache()

    /** Update the target language for translations */
    fun setTargetLanguage(languageCode: String)
}