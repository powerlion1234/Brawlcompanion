package com.companion.assist.data

import android.content.Context

data class CounterPick(
    val brawler: String,
    val score: Int,
    val reason: String,
    val modes: List<String>,
    val maps: List<String>,
    val modeVerified: Boolean,
    val mapVerified: Boolean
)

data class CounterResult(val picks: List<CounterPick>, val notes: List<String>)

class CounterRepository(context: Context) {
    private val source = MatchupSource(context.applicationContext)

    suspend fun load(remoteUrl: String): LoadedDb = source.load(remoteUrl)

    fun recommend(db: MatchupDb, opponent: String, map: String, mode: String): CounterResult {
        val name = opponent.trim()
        if (name.isEmpty()) return CounterResult(emptyList(), listOf("Bitte einen gegnerischen Brawler eingeben."))
        val matchup = db.find(name)
            ?: return CounterResult(emptyList(), listOf("\"$name\" ist nicht in der Datenbank."))
        val wantMode = mode.trim()
        val wantMap = map.trim()
        val mapActive = wantMap.isNotEmpty() && db.hasMapData
        val notes = mutableListOf<String>()
        if (wantMap.isNotEmpty() && !db.hasMapData) {
            notes += "Die Datenbank enthält keine Map-Daten – die Map wird nicht berücksichtigt."
        }
        var hidden = 0
        val picks = matchup.counters.mapNotNull { c ->
            val modeOk = wantMode.isEmpty() || c.modes.isEmpty() || c.modes.any { it.equals(wantMode, true) }
            val mapOk = !mapActive || c.maps.isEmpty() || c.maps.any { it.equals(wantMap, true) }
            if (!modeOk || !mapOk) {
                hidden++
                null
            } else {
                CounterPick(
                    brawler = c.brawler, score = c.score, reason = c.reason, modes = c.modes, maps = c.maps,
                    modeVerified = wantMode.isNotEmpty() && c.modes.isNotEmpty(),
                    mapVerified = mapActive && c.maps.isNotEmpty()
                )
            }
        }.sortedWith(compareByDescending<CounterPick> { it.score }.thenBy { it.brawler })
        if (hidden > 0) notes += "$hidden Konter wegen Modus/Map ausgeblendet."
        if (picks.isEmpty()) notes += "Keine Konter für diese Kombination gefunden."
        return CounterResult(picks, notes)
    }
}
