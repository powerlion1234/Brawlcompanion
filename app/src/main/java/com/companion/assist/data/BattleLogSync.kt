package com.companion.assist.data

import org.json.JSONObject

data class SyncResult(val addedWins: Int, val addedLosses: Int, val message: String)

class BattleLogSync(
    private val api: BrawlApiClient,
    private val store: SettingsStore
) {
    suspend fun sync(settings: CompanionSettings): SyncResult {
        val log = api.battleLog(settings.playerTag, settings.apiToken)
        val items = log.optJSONArray("items") ?: return SyncResult(0, 0, "Keine Battlelog-Einträge gefunden.")
        var wins = 0
        var losses = 0
        var newest = settings.lastBattleTime
        for (i in 0 until items.length()) {
            val item = items.optJSONObject(i) ?: continue
            val time = item.optString("battleTime", "")
            if (time.isBlank() || (settings.lastBattleTime.isNotBlank() && time <= settings.lastBattleTime)) continue
            val battle = item.optJSONObject("battle") ?: JSONObject()
            when (battle.optString("result").lowercase()) {
                "victory" -> wins++
                "defeat" -> losses++
            }
            if (time > newest) newest = time
        }
        if (wins + losses > 0) store.addBattleResults(wins, losses, newest)
        return SyncResult(wins, losses, if (wins + losses == 0) "Keine neuen Siege oder Niederlagen im Battlelog." else "$wins Siege und $losses Niederlagen synchronisiert.")
    }
}
