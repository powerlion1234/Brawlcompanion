package com.companion.assist.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class LoadedDb(val db: MatchupDb?, val notice: String)

class MatchupSource(private val context: Context) {
    suspend fun load(remoteUrl: String): LoadedDb = withContext(Dispatchers.IO) {
        val url = remoteUrl.trim()
        var problem: String? = null
        if (url.isNotEmpty()) {
            when {
                !url.startsWith("https://", ignoreCase = true) -> problem = "URL ist keine HTTPS-Adresse"
                !isOnline() -> problem = "keine Internetverbindung"
                else -> {
                    val remote = runCatching { fetch(url) }
                    val parsed = remote.getOrNull()?.let { MatchupParser.parse(it) }
                    val onlineDb = parsed?.db
                    when {
                        remote.isFailure -> problem = "Download fehlgeschlagen"
                        parsed == null || onlineDb == null -> problem = "Online-Daten ungültig"
                        onlineDb.matchups.isEmpty() -> problem = "Online-Daten enthalten keine Einträge"
                        else -> return@withContext LoadedDb(onlineDb, notice("Online-Datenbank", onlineDb, parsed.warnings.size))
                    }
                }
            }
        }
        val local = runCatching { MatchupParser.parse(readLocal()) }.getOrNull()
        val localDb = local?.db
        if (local == null || localDb == null || localDb.matchups.isEmpty()) {
            return@withContext LoadedDb(null, "Keine Konterdaten verfügbar (lokale Datei fehlt oder ist ungültig).")
        }
        val label = if (problem == null) "Lokale Datenbank" else "Lokale Datenbank (Online nicht nutzbar: $problem)"
        LoadedDb(localDb, notice(label, localDb, local.warnings.size))
    }

    private fun notice(label: String, db: MatchupDb, warnings: Int): String {
        val skipped = if (warnings == 0) "" else ", $warnings Einträge übersprungen"
        return "Quelle: $label – ${db.matchups.size} Brawler$skipped"
    }

    private fun readLocal(): String =
        context.assets.open("matchup.json").bufferedReader().use { it.readText() }

    private fun fetch(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 9000
        c.readTimeout = 12000
        try {
            if (c.responseCode != HttpURLConnection.HTTP_OK) error("HTTP ${c.responseCode}")
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally { c.disconnect() }
    }

    private fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
