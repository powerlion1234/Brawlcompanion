package com.companion.assist.data.remote

import org.json.JSONTokener
import java.net.HttpURLConnection
import java.net.URL

data class RemoteSnapshot(
    val brawlersJson: String,
    val mapsJson: String,
    val modesJson: String,
    val fetchedAt: Long = System.currentTimeMillis()
)

class BrawlApi {
    private fun get(path: String): String {
        val connection = URL("https://api.brawlapi.com$path").openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 12_000
        connection.readTimeout = 18_000
        connection.setRequestProperty("Accept", "application/json")
        return try {
            val status = connection.responseCode
            if (status !in 200..299) error("HTTP $status")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    fun fetchSnapshot(): RemoteSnapshot {
        val brawlers = get("/v1/brawlers")
        val maps = get("/v1/maps")
        val modes = get("/v1/gamemodes")
        JSONTokener(brawlers).nextValue()
        JSONTokener(maps).nextValue()
        JSONTokener(modes).nextValue()
        return RemoteSnapshot(brawlers, maps, modes)
    }
}
