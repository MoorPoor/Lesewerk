# LESEWERK 0.1.0 – Android-Entwicklungsprototyp

Native Android-App (Java, Android 8+, Android SDK 35). Keine Internetberechtigung im Reader. Neuronale Synthese läuft über eine separat installierte Android-TTS-Engine, nicht über Google als Vorgabe. Ein Buch wird lokal gespeichert; zwei Abschnitte werden als temporäre WAV-Dateien vorbereitet. Pause startet den aktuellen Abschnitt neu. Beim Schließen wird die Abschnittsposition gespeichert.

## Installation
1. Auf Ubuntu Android Studio installieren, JDK 17 und Android SDK 35 bereitstellen.
2. Diesen Ordner in Android Studio öffnen, Gradle synchronisieren. Das Projekt verwendet AGP 8.7.3 / Gradle 8.9. Alternativ mit installiertem Gradle 8.9 `gradle :app:assembleDebug` ausführen. APK: `app/build/outputs/apk/debug/app-debug.apk`.
3. Pocket TTS Engine aus https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine installieren und gemäß deren Anleitung ein deutsches Modell importieren. Alternative: HayaiTTS https://github.com/HayaiApp/HayaiTTS mit deutscher Offline-Stimme. Nur vertrauenswürdige Releases installieren; Modelllizenzen separat prüfen.
4. Lesewerk installieren, „Stimme“ > „Sprach-Engine auswählen“ > die installierte neuronale Engine wählen. Danach deutsche Offline-Stimme auswählen und ein Buch öffnen. Flugmodus zum Offline-Test aktivieren.

## Umfang / Grenzen
- PDF mit Textschicht, DRM-freies EPUB (Spine-Reihenfolge), UTF-8 TXT.
- Ein zuletzt importiertes Buch, Abschnittsnavigation, Tempo, Fortschritt, Vorausberechnung eines Folgeabschnitts.
- Kein OCR, DRM, vollständige Bibliothek, Hintergrunddienst/MediaSession, exakter Zeitstempel, Linux-Port, KI-Regie, Figurenstimmen oder Soundkulisse.
- Die Engine muss Androids synthesizeToFile unterstützen und deutsche Offline-Voices melden. Tempo hängt von der Engine ab. Keine automatische Google-Fallback-Auswahl durch die App beabsichtigt.
- Dieser Stand wurde nicht mit Android SDK gebaut oder auf einem Telefon getestet. Gradle-Wrapper und fertige APK sind nicht enthalten. Android Studio bzw. Gradle muss Abhängigkeiten herunterladen. Prüfen: Import aller drei Formate, Offline-Audio, Wechsel der Engine, Pause/Sprung, Wiederöffnung, Akkulast und Echtzeitfaktor. Kein verlässlicher Hintergrundbetrieb bei gesperrtem Bildschirm zugesichert.

## APK mit GitHub Actions
Alle Dateien aus diesem Ordner (inklusive .github) in das Repository übertragen. Unter Actions > Android APK den Build öffnen; nach erfolgreichem Build unter Artifacts Lesewerk-APK herunterladen und entpacken. Debug-APKs verschiedener Build-Runner können unterschiedliche Signaturen haben; dann muss die alte App vor dem Update deinstalliert werden (lokale Daten gehen verloren).

## 0.2.0 – experimentelle integrierte Modelle
Unter KI / Stimme > KI-Modelle verwalten stehen drei deutsche Piper/VITS-Modelle zur Verfügung. Download in App, danach lokale Synthese über Sherpa-ONNX. Keine separate TTS-App erforderlich. Externe Engine bleibt optional. Keine Regie-LLM-Integration in dieser Version. Build lädt die gepinnte Sherpa-AAR mit SHA256-Prüfung. Modellarchive von https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models; Modelllizenzen siehe jeweilige Upstream-Modellkarten. Native Ausführung und Build noch nicht getestet. APK-Updates aus GitHub Actions können wegen wechselnder Debug-Signatur eine Deinstallation erfordern (dabei gehen lokale Daten verloren).
