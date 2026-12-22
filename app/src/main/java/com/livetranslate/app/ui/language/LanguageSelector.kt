package com.livetranslate.app.ui.language

import androidx.compose.foundation.MultiSelectBox
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberSelection
import androidx.compose.foundation.text.KeyboardShortcuts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.livetranslate.app.R
import com.livetranslate.app.model.Language
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectAsState
import kotlinx.coroutines.flow.map

@Composable
fun LanguageSelector(
    selectedLanguage: Flow<String>,
    onLanguageSelected: (String) -> Unit
) {
    val languageOptions = listOf(
        Language("en", "English"),
        Language("zh", "Chinese"),
        Language("ja", "Japanese"),
        Language("es", "Spanish"),
        Language("fr", "French"),
        Language("de", "German"),
        Language("ru", "Russian"),
        Language("ar", "Arabic"),
        Language("pt", "Portuguese"),
        Language("it", "Italian"),
        Language("ko", "Korean"),
        Language("hi", "Hindi"),
        Language("tr", "Turkish"),
        Language("vi", "Vietnamese"),
        Language("nl", "Dutch"),
        Language("pl", "Polish")
    )

    var selected by rememberSelection { selectedLanguage.collectAsState() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.Start,
        horizontalAlignment = Alignment.Start
    ) {
        // Language search field
        OutlinedTextField(
            label = { Text("Search language") },
            value = selected,
            onValueChange = { selected = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            supportedIcons = {
                Icons.Default.Search
            }
        )

        // Language list
        ScrollableColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            verticalArrangement = Arrangement.Start,
            horizontalAlignment = Alignment.Start
        ) {
            languageOptions.forEach { language ->
                val isSelected = selected == language.code
                OutlinedButton(
                    onClick = {
                        onLanguageSelected(language.code)
                        selected = language.code
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    selected = isSelected
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        // Language flag/icon
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    if (language.iso639.length > 2) {
                                        // Use language-specific resource
                                        Color.LightGray
                                    } else {
                                        Color.Transparent
                                    }
                                )
                        )

                        // Language name
                        Text(
                            text = language.name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .weight(1f)
                        )

                        // Check icon if selected
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Data class for language options
data class Language(
    val code: String,
    val name: String,
    val iso639: List<String> = listOf()
)