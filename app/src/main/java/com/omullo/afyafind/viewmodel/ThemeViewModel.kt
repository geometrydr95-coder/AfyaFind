package com.omullo.afyafind.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omullo.afyafind.data.preferences.AppPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ThemeViewModel(private val prefs: AppPreferences) : ViewModel() {

    val appTheme: StateFlow<String> = prefs.appTheme.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        "light"
    )

    val appLanguage: StateFlow<String> = prefs.appLanguage.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        "en"
    )

    fun setTheme(theme: String) {
        viewModelScope.launch {
            prefs.setAppTheme(theme)
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            prefs.setAppLanguage(language)
        }
    }
}
