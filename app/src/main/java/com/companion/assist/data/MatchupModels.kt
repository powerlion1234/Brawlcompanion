package com.companion.assist.data

data class CounterEntry(
    val brawler: String,
    val score: Int,
    val reason: String,
    val modes: List<String>,
    val maps: List<String>
)

data class Matchup(val opponent: String, val counters: List<CounterEntry>)

data class MatchupDb(val matchups: List<Matchup>) {
    val brawlerNames: List<String> by lazy { matchups.map { it.opponent }.sortedBy { it.lowercase() } }
    val modes: List<String> by lazy {
        matchups.flatMap { m -> m.counters.flatMap { it.modes } }.distinct().sortedBy { it.lowercase() }
    }
    val hasMapData: Boolean by lazy { matchups.any { m -> m.counters.any { it.maps.isNotEmpty() } } }

    fun find(name: String): Matchup? = matchups.firstOrNull { it.opponent.equals(name.trim(), ignoreCase = true) }
}
