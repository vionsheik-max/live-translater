package com.livetranslate.app.engine

import com.livetranslate.app.model.TextRegion
import java.util.concurrent.ConcurrentHashMap

class TextRegionTracker {

    // Track regions by ID
    private val activeRegions = ConcurrentHashMap<String, TextRegion>()
    private val regionHistory = ConcurrentHashMap<String, RegionHistory>()

    data class RegionHistory(
        val firstSeen: Long = System.currentTimeMillis(),
        val lastSeen: Long = System.currentTimeMillis(),
        val translation: String = "",
        val positionStability: Float = 1.0f
    )

    /** Add a newly detected region */
    fun addRegion(region: TextRegion) {
        val id = region.id
        activeRegions[id] = region

        // Initialize history if not present
        regionHistory.getOrPut(id) { RegionHistory() }

        // Update history
        regionHistory[id]?.let { history ->
            history.lastSeen = System.currentTimeMillis()
        }
    }

    /** Update an existing region */
    fun updateRegion(region: TextRegion) {
        val id = region.id
        if (activeRegions.containsKey(id)) {
            val existing = activeRegions[id]!!
            // Preserve translation if new region doesn't have one
            if (region.translation.isEmpty() && existing.hasTranslation) {
                region.translation = existing.translation
            }
            // Update position
            activeRegions[id] = region
            regionHistory[id]?.let { it.lastSeen = System.currentTimeMillis() }
        } else {
            addRegion(region)
        }
    }

    /** Remove a region */
    fun removeRegion(id: String) {
        activeRegions.remove(id)
        // Don't remove from history - allows tracking
    }

    /** Get all active regions */
    fun getActiveRegions(): List<TextRegion> {
        return activeRegions.values.toList()
    }

    /** Get translation for a region, using cache if available */
    fun getTranslation(region: TextRegion): String {
        // Check cache first
        if (region.isCached || region.translation.isNotBlank()) {
            return region.translation
        }

        // Check global cache
        TranslationCache.instance.get(region.text)?.let {
            region.isCached = true
            return it
        }

        return ""
    }

    /** Update translation for a region */
    fun setTranslation(region: TextRegion, translation: String) {
        region.translation = translation
        region.isCached = true
        regionHistory[region.id]?.let { it.translation = translation }
    }

    /** Mark region as translated and cached */
    fun cacheTranslation(region: TextRegion) {
        region.isCached = true
        TranslationCache.instance.put(region.text, region.translation)
    }

    /** Clear stale translations - remove regions that have disappeared */
    fun clearDisappearingRegions(currentRegions: List<TextRegion>) {
        val currentIds = currentRegions.map { it.id }
        activeRegions.keys.filter { !currentIds.contains(it) }
            .forEach { id ->
                removeRegion(id)
            }
    }

    /** Smooth position for moving text */
    fun smoothPosition(region: TextRegion, targetX: Float, targetY: Float): (Float, Float) {
        val history = regionHistory[region.id]
        val stability = history?.positionStability ?: 0.5f

        // Apply smoothing based on stability
        val smoothedX = region.centerX + (targetX - region.centerX) * (1 - stability)
        val smoothedY = region.centerY + (targetY - region.centerY) * (1 - stability)

        return (smoothedX, smoothedY)
    }

    /** Update position stability based on movement pattern */
    fun updatePositionStability(id: String, isMoving: Boolean) {
        regionHistory[id]?.let { history ->
            history.positionStability = if (isMoving) 0.3f else 0.8f
        }
    }

    /** Get the translation tracking state */
    data class TrackState(
        val isNew: Boolean,
        val isChanged: Boolean,
        val isUnchanged: Boolean,
        val isMoving: Boolean,
        val isDisappearing: Boolean
    )
}