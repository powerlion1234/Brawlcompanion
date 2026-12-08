# Brawl Companion 2.0

Eigenständige Android-Companion-App. Sie liest oder verändert keine Spieldateien, keinen Spielspeicher und keine Spielnetzwerkpakete.

## Funktionen
- Compose-Oberfläche mit Navigation für Übersicht, Konter, Events, Statistik, Musik und Einstellungen.
- Konter-Finder nutzt die mitgelieferte Offline-Datenbank (`assets/matchup.json`, 109 Brawler / 436 Konter) oder optional eine HTTPS-JSON-URL; ohne Internet oder bei Fehlern greift die lokale Datenbank. Filter nach Gegner, Spielmodus und (falls in den Daten vorhanden) Map; der Score wird unverändert angezeigt.
- Battlelog-Synchronisierung über die offizielle Brawl-Stars-API mit Spieler-Tag und API-Schlüssel.
- Hintergrund-Synchronisierung über WorkManager (mindestens 30-Minuten-Intervall; Android kann sie verzögern).
- Event-Rotation über den offiziellen API-Endpunkt.
- Overlay-Seitenpanel über Android `SYSTEM_ALERT_WINDOW`.
- Mediensteuerung über die aktive Android-Mediensitzung.

## Wichtige Grenzen
- Das Battlelog ist nicht live. Ergebnisse erscheinen erst, wenn Supercells API sie bereitstellt; WorkManager garantiert keine exakte Ausführungszeit.
- Automatisches Tracking erfasst nur Siege und Niederlagen, die neu im Battlelog erscheinen. Frühere Daten werden nicht rückwirkend importiert.
- Die offizielle API benötigt einen API-Schlüssel. API-Zugang und Limits unterliegen Supercells Bedingungen.
- Der Event-Endpunkt kann je nach API-Zugang/Antwortformat variieren. Die App zeigt einen Fehler an, statt Events zu erfinden.
- Die Konterdatenbank ist bewusst konfigurierbar: Es gibt keine seriöse universelle Konterliste, die ohne gepflegte Matchup-Daten zuverlässig wäre. Die Beispiel-JSON ist nur ein Schema-Beispiel und keine echte Empfehlung.
- Der API-Schlüssel wird in den privaten App-Einstellungen gespeichert, nicht in die Konterdatenbank hochgeladen. Die App implementiert keine zusätzliche Verschlüsselung der Preferences.

## Online-Konterdatenbank
Lege eine `matchup.json` auf einem HTTPS-Host ab (z. B. als GitHub Raw-Datei) und trage die direkte URL in Einstellungen ein.

Schema:
```json
{
  "schemaVersion": 1,
  "matchups": [
    {
      "opponent": "Shelly",
      "counters": [
        {
          "brawler": "Piper",
          "score": 82,
          "reason": "Begründung für das Matchup",
          "modes": ["Knockout"],
          "maps": ["Open Field"]
        }
      ]
    }
  ]
}
```
`modes` und `maps` dürfen fehlen oder leere Arrays sein, wenn der Eintrag unabhängig davon gilt. `score` ist ein redaktioneller Basiswert von 0 bis 100. Modus und Map dienen als Filter (leere Listen = keine Einschränkung); der Score wird nicht verändert. Pflege die Werte anhand nachvollziehbarer Matchup-Tests und aktualisiere die Datei online.

## Bauen in Termux
Ein Android-SDK-Build direkt in Termux kann je nach Gerät/SDK-Setup schwierig sein. Am zuverlässigsten ist eine Ubuntu-Umgebung in `proot-distro`, in der JDK 17, Android SDK und Gradle eingerichtet sind.

1. ZIP entpacken.
2. JDK 17, Android SDK Platform 35 und Build Tools 35 installieren und `ANDROID_HOME` setzen.
3. Im Projektordner Gradle 8.9 oder kompatible Version installieren.
4. Ausführen:
   ```bash
   gradle :app:assembleDebug
   ```
5. APK liegt danach unter `app/build/outputs/apk/debug/app-debug.apk`.

Dieses Archiv enthält absichtlich keinen Wrapper-JAR und keine vorgefertigte APK. Es wurde als Quellprojekt erstellt; ein tatsächlicher Android-Build muss in deiner Termux/SDK-Umgebung ausgeführt werden.

## API-Verbindung
- Spieler-Tag und API-Schlüssel in den App-Einstellungen eintragen.
- API-Schlüssel nur über den offiziellen Supercell-Entwicklerzugang beziehen.
- Keine Zugangsdaten in Git committen.
