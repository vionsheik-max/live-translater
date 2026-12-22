package com.livetranslate.app.ui.main

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewmodels.ViewModelProvider
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.livetranslate.app.R
import com.livetranslate.app.engine.TranslationEngineImpl
import com.livetranslate.app.languagedetection.LanguageDetector
import com.livetranslate.app.ocr.OCRProcessor
import com.livetranslate.app.repository.SettingsRepository
import com.livetranslate.app.screen.ScreenCaptureManager
import com.livetranslate.app.viewmodel.TranslationViewModel
import kotlinx.coroutines.flow.isNotEmpty
import kotlinx.coroutines.flow.collectAsState

class MainActivity : ComponentActivity() {

    private var mediaProjection: android.media.projection.MediaProjection? = null
    private var captureLauncher: androidx.activity.result.ActivityResultLauncher<Intent>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set up Activity Result launcher for MediaProjection permission
        captureLauncher = androidx.activity.result.contract.ActivityResultContracts::class.java

        setContent {
            LiveTranslatorTheme {
                // Initialize all components
                val settingsRepository = SettingsRepository
                val ocrProcessor = OCRProcessor()
                val languageDetector = LanguageDetector()
                val translationEngine = TranslationEngineImpl()

                // Screen capture manager - will be initialized after permission
                val screenCaptureManager = ScreenCaptureManager(
                    mediaProjection = android.media.projection.MediaProjection(0, null),
                    onCaptureReady = { bitmap ->
                        // Handle captured bitmap
                    },
                    onRegionDetected = { regions ->
                        // Handle detected regions
                    }
                )

                // Create ViewModel with proper dependencies using factory
                val viewModel = ViewModelProvider(
                    this,
                    ViewModelProvider.Factory { settingsRepository, ocrProcessor, languageDetector, translationEngine, screenCaptureManager }
                ).get(TranslationViewModel::class.java)

                // Main screen composition
                MaterialTheme {
                    MainScreen(
                        viewModel = viewModel,
                        settingsRepository = settingsRepository
                    )
                }
            }
        }
    }
}

/** Custom ViewModelProvider.Factory for TranslationViewModel */
class TranslationViewModelFactory(
    private val settingsRepository: SettingsRepository,
    private val ocrProcessor: OCRProcessor,
    private val languageDetector: LanguageDetector,
    private val translationEngine: TranslationEngineImpl,
    private val screenCaptureManager: ScreenCaptureManager
) : ViewModelProvider.Factory() {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TranslationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TranslationViewModel(
                settingsRepository = settingsRepository,
                screenCaptureManager = screenCaptureManager,
                translationEngine = translationEngine,
                ocrProcessor = ocrProcessor,
                languageDetector = languageDetector
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
    }
}