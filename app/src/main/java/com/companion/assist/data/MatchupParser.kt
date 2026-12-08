package com.companion.assist.data

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class ParseResult(val db: MatchupDb?, val warnings: List<String>)

object MatchupParser {
    fun parse(json: String): ParseResult {
        val warnings = mutableListOf<String>()
        val root = try { JSONObject(json) } catch (e: JSONException) {
            return ParseResult(null, listOf("Ungültiges JSON: ${e.message}"))
        }
        val rows = root.optJSONArray("matchups")
            ?: return ParseResult(null, listOf("Feld \"matchups\" fehlt"))
        val result = mutableListOf<Matchup>()
        for (i in 0 until rows.length()) {
            val row = rows.optJSONObject(i)
            if (row == null) { warnings += "Eintrag $i ist kein Objekt"; continue }
            val opponent = row.optString("opponent", "").trim()
            if (opponent.isEmpty()) { warnings += "Eintrag $i ohne Gegner"; continue }
            if (result.any { it.opponent.equals(opponent, true) }) {
                warnings += "Doppelter Gegner \"$opponent\" ignoriert"; continue
            }
            result += Matchup(opponent, parseCounters(opponent, row.optJSONArray("counters"), warnings))
        }
        return ParseResult(MatchupDb(result), warnings)
    }

    private fun parseCounters(opponent: String, array: JSONArray?, warnings: MutableList<String>): List<CounterEntry> {
        val list = mutableListOf<CounterEntry>()
        if (array == null) return list
        for (j in 0 until array.length()) {
            val item = array.optJSONObject(j)
            val name = item?.optString("brawler", "")?.trim().orEmpty()
            if (item == null || name.isEmpty()) { warnings += "$opponent: Konter $j ungültig"; continue }
            if (list.any { it.brawler.equals(name, true) }) {
                warnings += "$opponent: doppelter Konter \"$name\" ignoriert"; continue
            }
            val score = item.optInt("score", -1)
            if (score !in 0..100) { warnings += "$opponent/$name: Score fehlt oder ungültig"; continue }
            list += CounterEntry(
                brawler = name,
                score = score,
                reason = item.optString("reason", "").trim(),
                modes = strings(item.optJSONArray("modes")),
                maps = strings(item.optJSONArray("maps"))
            )
        }
        return list
    }

    private fun strings(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return (0 until array.length()).map { array.optString(it, "").trim() }.filter { it.isNotEmpty() }
    }
}
