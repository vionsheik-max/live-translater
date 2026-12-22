package com.livetranslate.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livetranslate.app.repository.SettingsRepository
import com.livetranslate.app.screen.ScreenCaptureManager
import com.livetranslate.app.engine.TranslationEngine
import com.livetranslate.app.ocr.OCRProcessor
import com.livetranslate.app.languagedetection.LanguageDetector
import io.reactivex.rxjava3.disposables.CompositeDisposable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow MutableStateFlow
import kotlinx.coroutines.flow stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TranslationViewModel(
    private val settingsRepository: SettingsRepository,
    private val screenCaptureManager: ScreenCaptureManager,
    private val translationEngine: TranslationEngine,
    private val ocrProcessor: OCRProcessor,
    private val languageDetector: LanguageDetector
) : ViewModel() {

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: Flow<Boolean> = _isTranslating.stateIn(
        scope = viewModelScope,
        initialValue = false,
        transform = { it }
    )

    // Use LiveData-compatible wrapper from Observable
    private val _targetLanguage: MutableStateFlow<String> = MutableStateFlow("en")
    val targetLanguage: Flow<String> = _targetLanguage.distinctUntilChanged()

    init {
        // Observe changes from DataStore and update internal state
        settingsRepository.getTargetLanguage()
            .subscribe { language ->
                _targetLanguage.value = language
            }.also { subscription ->
                // Keep subscription alive during ViewModel lifetime
                disposable.add(subscription)
            }
    }

    // Dispose cleanup in onCleared would go here
    private val disposable = CompositeDisposable()

    fun startTranslation() {
        _isTranslating.value = true
        screenCaptureManager.startCapture()
        // Start the translation pipeline
    }

    fun stopTranslation() {
        _isTranslating.value = false
        screenCaptureManager.stopCapture()
        // Clear translations
        disposable.clear()
    }

    fun refreshTranslation() {
        screenCaptureManager.requestRefresh()
    }

    fun updateTargetLanguage(language: String) {
        settingsRepository.setTargetLanguage(language)
        _targetLanguage.value = language
    }

    // Processing pipeline
    private fun processFrame() {
        if (!_isTranslating.value) return

        // Capture screen
        screenCaptureManager.captureFrame { bitmap ->
            if (bitmap == null) return@captureFrame

            // Run OCR
            val textRegions = ocrProcessor.detectText(bitmap)

            // Detect source language
            val detectedLanguages = languageDetector.detectSourceLanguage(textRegions)

            // Filter out target language text
            val foreignTexts = textRegions.filter { region ->
                region.sourceLanguage != null &&
                !region.sourceLanguage.equals(_targetLanguage.value, ignoreCase = true)
            }

            // Check translation cache and translate new text
            val textsToTranslate = foreignTexts.filter { region ->
                !translationEngine.isCached(region.text)
            }

            if (textsToTranslate.isNotEmpty()) {
                translationEngine.translate(textsToTranslate) { translatedRegions ->
                    // Render translations in-place
                    screenCaptureManager.renderTranslations(translatedRegions)
                }
            }
        }
    }

    // Start periodic processing with coroutine
    private val captureJob: Job? = withContext(viewModelScope) {
        while (_isTranslating.value) {
            processFrame()
            delay(300L)
        }
        null
    }
}