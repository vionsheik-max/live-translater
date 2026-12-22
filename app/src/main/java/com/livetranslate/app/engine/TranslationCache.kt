package com.livetranslate.app.engine

import com.livetranslate.app.model.TextRegion

object TranslationCache {

    // In-memory cache with size limit
    private val cache = ConcurrentHashMap<String, String>()
    private val maxSize = 500

    /** Get translation from cache */
    fun get(text: String): String? {
        return cache[text]
    }

    /** Put translation into cache */
    fun put(text: String, translation: String) {
        cache[text] = translation

        // Evict oldest entries if over limit
        if (cache.size > maxSize) {
            // Simple eviction - remove first entries
            val keysToRemove = listOf(cache.keys.first())
            keysToRemove.forEach { cache.remove(it) }
        }
    }

    /** Clear all cached translations */
    fun clear() {
        cache.clear()
    }

    /** Check if text is in cache */
    fun contains(text: String): Boolean {
        return cache.containsKey(text)
    }

    /** Get cache size */
    fun getSize(): Int {
        return cache.size
    }
}