package com.livetranslate.app.model

data class Language(
    val code: String,
    val name: String,
    val isDownloaded: Boolean = false,
    val isInstalling: Boolean = false
) {
    companion object {
        val defaultLanguage = Language("en", "English")
    }
}