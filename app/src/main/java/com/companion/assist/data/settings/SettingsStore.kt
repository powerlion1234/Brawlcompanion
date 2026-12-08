package com.companion.assist.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "companion_settings")

class SettingsStore(private val context: Context) {
    private val overlayAlpha = floatPreferencesKey("overlay_alpha")
    private val cyanAccent = booleanPreferencesKey("cyan_accent")
    private val haptics = booleanPreferencesKey("haptics_enabled")

    val overlayAlphaFlow = context.settingsDataStore.data.map { it[overlayAlpha] ?: 0.94f }
    val cyanAccentFlow = context.settingsDataStore.data.map { it[cyanAccent] ?: true }
    val hapticsFlow = context.settingsDataStore.data.map { it[haptics] ?: true }

    suspend fun setOverlayAlpha(value: Float) {
        context.settingsDataStore.edit { it[overlayAlpha] = value.coerceIn(0.55f, 1f) }
    }
    suspend fun setCyanAccent(value: Boolean) {
        context.settingsDataStore.edit { it[cyanAccent] = value }
    }
    suspend fun setHaptics(value: Boolean) {
        context.settingsDataStore.edit { it[haptics] = value }
    }
}
