# Prüfbericht matchup.json

Quelle: matchup_part1–4.json (je `schemaVersion: 1`). Ergebnis: `app/src/main/assets/matchup.json`.

| Prüfung | Ergebnis |
|---|---|
| JSON-Syntax aller 4 Teile | gültig |
| Gegner-Einträge | 28 + 28 + 28 + 25 = **109** |
| Konter-Einträge | 112 + 112 + 112 + 100 = **436** |
| Doppelte Gegner (auch ohne Groß/Klein) | keine |
| Doppelte Konter je Gegner | keine |
| Konter = Gegner selbst | keine |
| Score außerhalb 0–100 / fehlend | keine |
| Leere Begründung / leere Modi | keine |
| Konter-Namen, die nicht als Gegner existieren | keine |
| Reihenfolge | alphabetisch, über alle Teile durchgehend |
| Struktur | unverändert (`schemaVersion`, `matchups[].opponent`, `counters[].brawler/score/reason/modes/maps`) |

Es wurde nichts verändert, ergänzt oder entfernt.

## Auffälligkeiten (nicht verändert)
1. `maps` ist bei allen 436 Konter-Einträgen leer: Es gibt keine Map-Daten.
2. Es gibt nur 7 verschiedene `reason`-Texte (Archetyp-Textbausteine), keine matchup-spezifischen Begründungen.
3. Jeder Gegner hat exakt 4 Konter mit identischem Score-Muster 88/84/80/76.
4. Modi kommen auf Englisch vor: Gem Grab 392, Brawl Ball 272, Hot Zone 264, Knockout 224, Bounty 112, Wipeout 44. Jeder Konter hat genau 3 Modi.
5. Inhaltliche Richtigkeit der Konter und Brawler-Namen wurde nicht gegen das Spiel geprüft.
