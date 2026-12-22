package com.livetranslate.app.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.platform.android.AndroidView
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.livetranslate.app.R
import com.livetranslate.app.ui.language.LanguageSelector
import com.livetranslate.app.ui.floating.FloatingTranslatorButton
import com.livetranslate.app.viewmodel.TranslationViewModel
import com.livetranslate.app.repository.SettingsRepository
import kotlinx.coroutines.flow.isNotEmpty
import kotlinx.coroutines.flow.collectAsState

@Composable
fun MainScreen(
    viewModel: TranslationViewModel,
    settingsRepository: SettingsRepository
) {
    val isTranslating by viewModel.isTranslating.collectAsState()
    val targetLanguage by viewModel.targetLanguage.collectAsState()

    // Screen dimensions
    val maxWidth = 400.dp
    val maxHeight = 600.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterStart
    ) {
        // Branding section
        Text(
            text = "Live Translate",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(bottom = 24.dp)
                .align(Alignment.CenterHorizontally)
        )

        // Description text
        Text(
            text = "Real-time screen translation",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray.copy(alpha = 0.7f),
            modifier = Modifier
                .padding(bottom = 32.dp)
                .align(Alignment.CenterHorizontally)
        )

        // Language selector
        LanguageSelector(
            selectedLanguage = targetLanguage,
            onLanguageSelected = { language ->
                viewModel.updateTargetLanguage(language)
            }
        )

        // LIVE toggle
        Box(
            modifier = Modifier
                .width(maxWidth)
                .height(80.dp)
                .padding(bottom = 24.dp)
                .background(
                    Color.LightGray.copy(alpha = 0.1f),
                    shape = MaterialTheme.shapes.large
                )
        ) {
            // LIVE toggle button
            Button(
                onClick = { viewModel.startTranslation() },
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isTranslating) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        shape = MaterialTheme.shapes.large
                    )
            ) {
                Text(
                    text = if (isTranslating) "STOP" else "LIVE",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                )
            }
        }

        // Translation status
        if (isTranslating) {
            Text(
                text = "Translating to $targetLanguage",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        // Settings button
        OutlinedButton(
            onClick = { /* Open settings */ },
            modifier = Modifier
                .width(maxWidth)
                .padding(top = 16.dp)
        ) {
            Text(text = "Settings")
        }

        // Floating button placeholder (will be shown when LIVE is active)
        AndroidView(
            factory = { ctx ->
                FloatingTranslatorButton(ctx)
            }
        )
    }
}