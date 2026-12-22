package com.livetranslate.app.repository

import android.content.Context
import androidx.datastore.core.Serializer
import androidx.datastore.data.stringSerializer
import androidx.datastore.rxjava2.dataStore
import androidx.datastore.rxjava2.dataStore
import com.livetranslate.app.ui.language.Language
import io.reactivex.rxjava3.core.Observable
import java.io.IOException

private val PREFS_KEY_TARGET_LANGUAGE = "target_language"
private val PREFS_KEY_IS_TRANSLATING = "is_translating"
private val PREFS_KEY_FLOATING_BUTTON_X = "floating_button_x"
private val PREFS_KEY_FLOATING_BUTTON_Y = "floating_button_y"

object SettingsRepository {

    private val dataStore: Observable<DataStore<Preferences>> = dataStore(
        name = "settings_data_store",
        fileName = "settings.datastore"
    ).map { it }

    private val preferencesSerializer: Serializer<Preferences> = deriveSerializer()

    data class Preferences(
        val targetLanguage: String = "en",
        val isTranslating: Boolean = false,
        val floatingButtonX: Float = 0f,
        val floatingButtonY: Float = 0f
    )

    fun getTargetLanguage(): Observable<String> {
        return dataStore.map { preferences ->
            preferences.targetLanguage
        }
    }

    fun setTargetLanguage(language: String) {
        dataStore.subscribe { preferences ->
            preferences.targetLanguage = language
        }.exceptionHandler { error ->
            // Handle error silently or log
        }
    }

    fun isTranslating(): Observable<Boolean> {
        return dataStore.map { preferences ->
            preferences.isTranslating
        }
    }

    fun setIsTranslating(translating: Boolean) {
        dataStore.subscribe { preferences ->
            preferences.isTranslating = translating
        }.exceptionHandler { error ->
            // Handle error silently
        }
    }

    fun getFloatingButtonPosition(): Observable<(Float, Float)> {
        return dataStore.map { preferences ->
            (preferences.floatingButtonX, preferences.floatingButtonY)
        }
    }

    fun setFloatingButtonPosition(x: Float, y: Float) {
        dataStore.subscribe { preferences ->
            preferences.floatingButtonX = x
            preferences.floatingButtonY = y
        }.exceptionHandler { error ->
            // Handle error silently
        }
    }

    // Serializer for Preferences data class
    private object PreferencesSerializer : Serializer<Preferences> {
        override val schema: String = "Preferences"

        override fun serialize(value: Preferences): Array<Byte> {
            val builder = StringBuilder()
            builder.append(value.targetLanguage).append("\n")
            builder.append(value.isTranslating.toString()).append("\n")
            builder.append(value.floatingButtonX.toString()).append("\n")
            builder.append(value.floatingButtonY.toString()).append("\n")
            return builder.toString().toByteArray(Charsets.UTF_8)
        }

        override fun deserialize(data: ByteArray): Preferences {
            val text = String(data, Charsets.UTF_8)
            val lines = text.split("\n")
            return Preferences(
                targetLanguage = lines.getOrDefault(0, "en"),
                isTranslating = lines.getOrDefault(1, "false") == "true",
                floatingButtonX = lines.getOrDefault(2, "0f").toFloat(),
                floatingButtonY = lines.getOrDefault(3, "0f").toFloat()
            )
        }
    }
}