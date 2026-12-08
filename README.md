# Brawl Companion – Complete Project

Eigenständige Android-Companion-App. Kein Eingriff in den Brawl-Stars-Spielclient, keine Speicher-/Datei-/Netzwerkmanipulation.

## Enthalten
- Compose-Dashboard und Navigation
- Draft-Notizen (Room)
- Eigene Konter-Datenbank mit Suchfunktion (Room)
- Session-Tracker mit Summen und Verlauf (Room)
- Android-Mediensteuerung über Media-Key-Ereignisse
- Glassmorphism-Overlay mit WindowManager, Swipe öffnen/schließen
- DataStore-Einstellungen: Transparenz und Cyan-/Lila-Akzent werden im Overlay angewendet; Haptik-Präferenz wird gespeichert
- Overlay starten/stoppen und Berechtigungsseite
- Brawler-/Map-/Gamemode-Stammdaten-Synchronisierung über BrawlAPI
- Live-Event-Anzeige als eingebettete Brawlify-Webansicht
- WorkManager-Synchronisierung bei Netzwerkverfügbarkeit
- GitHub Actions Debug-APK-Build

## Datenquellen und Aktualität
BrawlAPI (`https://api.brawlapi.com`) stellt statische JSON-Spieldaten bereit; insbesondere ist dessen `/v1/events`-Endpunkt laut Dokumentation nur ein leerer Platzhalter. Deshalb wird die Event-Rotation nicht fälschlich aus diesem Endpunkt geladen. Stattdessen zeigt die App `https://brawlify.com/events` in einer WebView an. Brawlify beschreibt dort aktive und kommende Events sowie statistische Pick-/Winrate-Auswertungen. Verfügbarkeit und Aktualisierungsfrequenz hängen vom Drittanbieter ab.
Quellen: https://brawlapi.com/ und https://brawlify.com/events

## Konter-Empfehlungen – ehrliche Funktionsweise
Die App enthält eine persönliche, lokal gespeicherte Konter-Datenbank: Du trägst Gegner, deinen bewährten Pick und den Grund ein. Anschließend kannst du Gegner suchen und passende eigene Einträge anzeigen. Es werden keine unbelegten universellen Konter oder erfundenen Live-Winrates angezeigt. Automatisch statistisch validierte Konter für jede Map/Mode-Kombination sind nicht Bestandteil dieser Ausgabe, weil dafür eine stabile, dokumentierte Datenquelle mit passenden Matchdaten benötigt wird.

## Adaptive Synchronisierung
WorkManager prüft alle 6 Stunden, sofern Netzwerk verfügbar und Akku nicht im Niedrigstand ist. Android entscheidet über den genauen Ausführungszeitpunkt; das ist keine Echtzeitgarantie. Manuelle Synchronisierung ist in Einstellungen verfügbar. BrawlAPI-JSON wird in Room als letzter erfolgreicher Datenstand gespeichert.

## GitHub Actions Build
1. ZIP entpacken und in ein GitHub-Repository pushen.
2. GitHub → Actions → Android APK Build öffnen.
3. Den Workflow-Lauf öffnen und `brawl-companion-debug` unter Artifacts herunterladen.
4. APK auf Android installieren.

Workflow: JDK 17, Gradle 8.9, `./gradlew assembleDebug`. Der Wrapper wird im Workflow erzeugt.

## Termux
```bash
pkg update
pkg install git unzip
unzip BrawlCompanion_Complete.zip
cd BrawlCompanion_Complete
git init
git add .
git commit -m "Add complete Brawl Companion project"
git branch -M main
git remote add origin https://github.com/DEIN-ACCOUNT/DEIN-REPO.git
git push -u origin main
```

## Overlay
In der App über das Overlay-Symbol bzw. Einstellungen die Android-Berechtigung erteilen und das Overlay starten. Am Griff rechts nach links wischen; im Panel nach rechts wischen oder Schließen tippen. Overlay-Verhalten kann je nach Android-Hersteller und Systemnavigation variieren. Der Dienst ist in dieser Ausgabe kein Foreground Service und kann vom System beendet werden; für dauerhaftes Hintergrundverhalten ist ein gerätespezifischer Test und ggf. Foreground-Service-Anpassung nötig.

## Hinweise
Dies ist ein vollständiges Quellprojekt mit implementierten Kernfunktionen, aber keine auf realen Geräten verifizierte Release-APK. Die Live-Event-Webansicht benötigt Internet und die Website muss WebView unterstützen. Die Mediensteuerung hängt von der aktiven Player-App ab. Die Konter-Datenbank ist nutzergepflegt, kein automatisches Meta-Ranking. Bitte GitHub-Actions-Build prüfen und anschließend auf dem eigenen Gerät testen.

Brawl Stars ist Eigentum von Supercell. Diese unabhängige Fan-Companion-App ist nicht mit Supercell verbunden oder von Supercell unterstützt. Keine geschützten Supercell-Grafiken oder Original-Audios sind enthalten.
