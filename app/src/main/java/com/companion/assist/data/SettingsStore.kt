package com.companion.assist.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "companion_settings")

data class CompanionSettings(
    val playerTag: String = "",
    val apiToken: String = "",
    val counterUrl: String = "",
    val wins: Int = 0,
    val losses: Int = 0,
    val lastBattleTime: String = ""
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val playerTag = stringPreferencesKey("player_tag")
        val apiToken = stringPreferencesKey("api_token")
        val counterUrl = stringPreferencesKey("counter_url")
        val wins = intPreferencesKey("wins")
        val losses = intPreferencesKey("losses")
        val lastBattleTime = stringPreferencesKey("last_battle_time")
    }

    val settings: Flow<CompanionSettings> = context.dataStore.data.map { p ->
        CompanionSettings(
            playerTag = p[Keys.playerTag] ?: "",
            apiToken = p[Keys.apiToken] ?: "",
            counterUrl = p[Keys.counterUrl] ?: "",
            wins = p[Keys.wins] ?: 0,
            losses = p[Keys.losses] ?: 0,
            lastBattleTime = p[Keys.lastBattleTime] ?: ""
        )
    }

    suspend fun saveConnection(tag: String, token: String, counterUrl: String) {
        context.dataStore.edit { p ->
            p[Keys.playerTag] = tag.trim().removePrefix("#").uppercase()
            p[Keys.apiToken] = token.trim()
            p[Keys.counterUrl] = counterUrl.trim()
        }
    }

    suspend fun addBattleResults(wins: Int, losses: Int, newestTime: String) {
        context.dataStore.edit { p ->
            p[Keys.wins] = (p[Keys.wins] ?: 0) + wins
            p[Keys.losses] = (p[Keys.losses] ?: 0) + losses
            if (newestTime.isNotBlank()) p[Keys.lastBattleTime] = newestTime
        }
    }

    suspend fun resetStats() {
        context.dataStore.edit { p ->
            p[Keys.wins] = 0
            p[Keys.losses] = 0
            p[Keys.lastBattleTime] = ""
        }
    }
}
