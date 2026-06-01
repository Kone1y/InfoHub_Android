package com.example.infohub.viewmodel

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode(val label: String) {
    SYSTEM("跟随系统"),
    LIGHT("浅色模式"),
    DARK("深色模式")
}

class ProfileViewModel(context: Context) {

    private val dataStore = context.themeDataStore

    val themeMode: Flow<ThemeMode> = dataStore.data.map { prefs ->
        val value = prefs[THEME_MODE_KEY] ?: ThemeMode.SYSTEM.ordinal
        ThemeMode.values().getOrElse(value) { ThemeMode.SYSTEM }
    }

    val nickname: Flow<String> = dataStore.data.map { prefs ->
        prefs[NICKNAME_KEY] ?: "InfoHub 用户"
    }

    val language: Flow<String> = dataStore.data.map { prefs ->
        prefs[LANGUAGE_KEY] ?: "zh"
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[THEME_MODE_KEY] = mode.ordinal
        }
    }

    suspend fun setNickname(name: String) {
        dataStore.edit { prefs ->
            prefs[NICKNAME_KEY] = name
        }
    }

    suspend fun setLanguage(lang: String) {
        dataStore.edit { prefs ->
            prefs[LANGUAGE_KEY] = lang
        }
    }

    companion object {
        private val THEME_MODE_KEY = intPreferencesKey("theme_mode")
        private val NICKNAME_KEY = stringPreferencesKey("nickname")
        private val LANGUAGE_KEY = stringPreferencesKey("language")
    }
}
