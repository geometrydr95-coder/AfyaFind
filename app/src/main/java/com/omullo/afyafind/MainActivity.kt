package com.omullo.afyafind

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.omullo.afyafind.data.preferences.AppPreferences
import com.omullo.afyafind.navigation.NavGraph
import com.omullo.afyafind.ui.theme.AfyaFindTheme
import com.omullo.afyafind.viewmodel.ThemeViewModel
import java.util.Locale

class MainActivity : ComponentActivity(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(this.cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.02)
                    .build()
            }
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }

    override fun attachBaseContext(newBase: Context) {
        val prefs = AppPreferences(newBase)
        // Note: Blocking call in attachBaseContext is generally bad, but for locale it's often necessary
        // In a real app, use a more robust solution like a Custom ContextWrapper
        // For simplicity, we'll use the default for now and handle restart in ViewModel
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val prefs = AppPreferences(applicationContext)
        val viewModel = ThemeViewModel(prefs)

        setContent {
            val theme by viewModel.appTheme.collectAsState()
            val language by viewModel.appLanguage.collectAsState()
            
            // Apply language
            LaunchedEffect(language) {
                updateLocale(language)
            }

            AfyaFindTheme(darkTheme = theme == "dark") {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }

    private fun updateLocale(language: String) {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
        
        // If language actually changed, we might need to recreate the activity
        // But in Compose, stringResource() often reacts to configuration changes
    }
}
