package com.livetranslate.app.languagedetection

import com.livetranslate.app.model.TextRegion
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.subjects.PublishSubject

class LanguageDetector {

    // Subject for broadcasting detected languages
    private val languageSubject = PublishSubject.create<String>()

    /** Detect the language of a text region */
    fun detectRegionLanguage(region: TextRegion): Observable<String> {
        return Observable.just(region.language)
            .doOnNext { language ->
                languageSubject.onNext(language)
            }
    }

    /** Get a flow of detected languages */
    fun getDetectedLanguages(): Observable<String> {
        return languageSubject
    }

    /** Detect automatic source language from multiple regions */
    fun detectSourceLanguage(regions: List<TextRegion>): String {
        if (regions.isEmpty()) return "en"

        // Count language occurrences
        val languageCounts = mutableMapOf<String, Int>()

        regions.forEach { region ->
            val lang = region.language
            languageCounts[lang] = (languageCounts[lang] ?: 0) + 1
        }

        // Return most common language
        return languageCounts.maxBy { it.value }?.key ?: "en"
    }

    /** Check if text is already in the target language */
    fun isTargetLanguage(text: String, targetLanguage: String): Boolean {
        val detected = detectLanguage(text)
        return detected.equals(targetLanguage, ignoreCase = true)
    }

    /** Simple language detection heuristic */
    private fun detectLanguage(text: String): String {
        if (text.isEmpty()) return "en"

        // Get all code points in the text
        val codePoints = mutableListOf<Int>()
        var i = 0
        while (i < text.length) {
            codePoints.add(text.codePointAt(i))
            i += text.codePointAt(i).toInt().let { 
                if (it >= 0x10000) 2 else 1
            }
        }

        // Check character ranges for different scripts
        val hasChinese = codePoints.any { it in 0x4E00..0x9FFF } // CJK Unified Ideographs
        val hasJapanese = codePoints.any { it in 0x3040..0x309F || it in 0x30A0..0x30FF } // Hiragana/Katakana
        val hasArabic = codePoints.any { it in 0x0600..0x06FF || it in 0x0750..0x077F }
        val hasCyrillic = codePoints.any { it in 0x0400..0x04FF }
        val hasGreek = codePoints.any { it in 0x0370..0x03FF }
        val hasHebrew = codePoints.any { it in 0x0590..0x05FF }

        return when {
            hasChinese -> "zh"
            hasJapanese -> "ja"
            hasArabic -> "ar"
            hasCyrillic -> "ru"
            hasGreek -> "el"
            hasHebrew -> "he"
            else -> "en"
        }
    }

    /** Stop the detector and release resources */
    fun stop() {
        languageSubject.onComplete()
    }
}