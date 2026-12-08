package com.companion.assist.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class BrawlApiClient {
    private suspend fun get(url: String, token: String? = null): String = withContext(Dispatchers.IO) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 15000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            if (!token.isNullOrBlank()) setRequestProperty("Authorization", "Bearer $token")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) error("API-Fehler $code: ${body.take(220)}")
            body
        } finally {
            connection.disconnect()
        }
    }

    suspend fun battleLog(playerTag: String, token: String): JSONObject {
        val safeTag = playerTag.trim().removePrefix("#").uppercase()
        require(safeTag.isNotBlank()) { "Bitte zuerst deinen Spieler-Tag eintragen." }
        require(token.isNotBlank()) { "Bitte zuerst deinen API-Schlüssel eintragen." }
        return JSONObject(get("https://api.brawlstars.com/v1/players/%23$safeTag/battlelog", token))
    }

    suspend fun eventRotation(): List<EventItem> {
        val root = JSONObject(get("https://api.brawlstars.com/v1/events/rotation"))
        val items = root.optJSONArray("items") ?: root.optJSONArray("events")
        val result = mutableListOf<EventItem>()
        if (items != null) {
            for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                val event = item.optJSONObject("event") ?: item
                val map = event.optJSONObject("map")
                result += EventItem(
                    mode = event.optString("mode", event.optString("gameMode", "Spielmodus unbekannt")),
                    map = map?.optString("name").orEmpty().ifBlank { event.optString("map", "Map unbekannt") },
                    start = item.optString("startTime", ""),
                    end = item.optString("endTime", "")
                )
            }
        }
        return result
    }
}

data class EventItem(val mode: String, val map: String, val start: String, val end: String)
