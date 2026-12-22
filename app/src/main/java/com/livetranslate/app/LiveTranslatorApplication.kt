package com.livetranslate.app

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import com.livetranslate.app.repository.SettingsRepository
import com.livetranslate.app.viewmodel.TranslationViewModel
import com.store.datastore.datastore

class LiveTranslatorApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize any global components here
    }
}