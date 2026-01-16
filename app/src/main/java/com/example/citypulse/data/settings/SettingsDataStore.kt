package com.example.citypulse.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore("settings")

class SettingsDataStore(private val ctx: Context) {

    private val KEY_DARK = booleanPreferencesKey("dark_mode")

    val darkMode: Flow<Boolean> = ctx.ds.data.map { pref ->
        pref[KEY_DARK] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        ctx.ds.edit { it[KEY_DARK] = enabled }
    }
}
