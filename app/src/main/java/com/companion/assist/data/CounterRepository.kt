package com.companion.assist.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CounterPick(val brawler: String, val score: Int, val reason: String)
data class CounterResult(val picks: List<CounterPick>, val source: String)

class CounterRepository {
    suspend fun recommend(opponent: String, map: String, mode: String, remoteUrl: String): CounterResult =
        withContext(Dispatchers.IO) {
            require(opponent.isNotBlank()) { "Bitte einen gegnerischen Brawler eingeben." }
            val json = if (remoteUrl.isNotBlank()) {
                try {
                    val c = URL(remoteUrl).openConnection() as HttpURLConnection
                    c.connectTimeout = 9000
                    c.readTimeout = 12000
                    try { c.inputStream.bufferedReader().use { it.readText() } } finally { c.disconnect() }
                } catch (_: Exception) { null }
            } else null

            if (json == null) return@withContext CounterResult(emptyList(), "Keine Online-Daten verfügbar")
            val root = JSONObject(json)
            val rows = root.optJSONArray("matchups") ?: return@withContext CounterResult(emptyList(), "Datenformat ungültig")
            val picks = mutableListOf<CounterPick>()
            for (i in 0 until rows.length()) {
                val row = rows.optJSONObject(i) ?: continue
                if (!row.optString("opponent").equals(opponent.trim(), true)) continue
                val counters = row.optJSONArray("counters") ?: continue
                for (j in 0 until counters.length()) {
                    val item = counters.optJSONObject(j) ?: continue
                    val modes = item.optJSONArray("modes")
                    val maps = item.optJSONArray("maps")
                    val modeMatch = modes == null || modes.length() == 0 || containsIgnoreCase(modes, mode)
                    val mapMatch = maps == null || maps.length() == 0 || containsIgnoreCase(maps, map)
                    val base = item.optInt("score", 50).coerceIn(0, 100)
                    val score = (base + (if (modeMatch && mode.isNotBlank()) 5 else 0) +
                        (if (mapMatch && map.isNotBlank()) 5 else 0)).coerceAtMost(100)
                    picks += CounterPick(item.optString("brawler", "Unbekannt"), score, item.optString("reason", "Matchup-Datenbank"))
                }
            }
            CounterResult(picks.sortedByDescending { it.score }.take(5), "Online-Matchup-Datenbank")
        }

    private fun containsIgnoreCase(array: org.json.JSONArray, value: String): Boolean {
        if (value.isBlank()) return true
        for (i in 0 until array.length()) if (array.optString(i).equals(value, true)) return true
        return false
    }
}
