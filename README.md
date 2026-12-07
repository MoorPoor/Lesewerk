# LESEWERK

**Offline-KI-Vorlese-App für Android · 0.6.6 (experimentelle Beta)**

LESEWERK verwandelt Bücher und Dokumente in gesprochene Lesungen. Das Ziel ist eine natürliche Hörbuchstimme, ohne Cloud-Dienst oder Abonnement.

## Funktionen

- PDF mit Textschicht, DRM-freies EPUB und TXT öffnen.
- Lokale neuronale Stimmen herunterladen, auswählen und offline verwenden.
- Alternativ eine installierte Android-Text-in-Sprache-Engine nutzen.
- Stimmen mit einer Hörprobe vergleichen und Tempo einstellen.
- Bibliothek mit automatischer Leseposition pro Buch und manuellen Lesezeichen.
- Einstellbare Satz- und Teilpausen bei Pocket TTS, Abschnittspausen im Hörbuchmodus, Stimmenlautstärke und einstellbarer Vorausberechnung (1, 3 oder 6 Abschnitte).
- Software-Updates aus öffentlichen GitHub-Releases herunterladen.

## Installation

Voraussetzung: Android 8 oder neuer, ARM64 (arm64-v8a). Lade `Lesewerk.apk` aus den [Releases](https://github.com/MoorPoor/Lesewerk/releases) herunter, sobald ein öffentliches Release verfügbar ist. Öffne die APK und bestätige gegebenenfalls die Installation aus dieser Quelle. Für Updates muss die Signatur mit der installierten App übereinstimmen.

## Ein Buch hören

1. Öffne ein Dokument in LESEWERK.
2. Öffne über das Zahnrad die Einstellungen und wähle Pocket TTS oder Android-TTS.
3. Lade bei Pocket TTS die Stimme direkt in den Einstellungen herunter und wähle sie aus.
4. Nutze die Hörprobe und passe das Tempo an. Starte die Wiedergabe.

Die lokalen Modelle benötigen Speicherplatz und je nach Smartphone unterschiedlich viel Rechenleistung. Nach dem Download ist für diese Stimmen kein Internet erforderlich.

Beim Öffnen eines Buches aus der Bibliothek wird der zuletzt gehörte Abschnitt wiederhergestellt. Lesezeichen lassen sich zusätzlich manuell speichern, aufrufen und löschen. Eine exakte Zeitposition innerhalb eines Abschnitts wird noch nicht gespeichert.

## Stimmen

| Stimme | Beschreibung |
| --- | --- |
| Pocket TTS · Jürgen | Deutsche INT8-Stimme, ca. 120 MB Download; direkt integriert, experimentell |
| Android TTS | Installierte Systemstimmen, einschließlich externer Pocket-TTS-Engine |

Die neue integrierte Runtime unterstützt die alten Piper-/Kokoro-Modelle in dieser Version nicht. Ihre Dateien werden beim Update nicht gelöscht. Stattdessen kannst du Pocket TTS oder Android-TTS auswählen. Für die integrierte Stimme ist keine weitere App erforderlich.

Unter Einstellungen → Audiopuffer kannst du 1, 3 oder 6 fertige Abschnitte als Startpuffer einstellen. Größere Puffer verlängern den Start, können aber Rechenpausen während des Hörens reduzieren. Bis zu zwölf Abschnitte werden im Voraus berechnet, auch über Abschnittsgrenzen hinweg. Der temporäre Audiopuffer wird während der Wiedergabe verbraucht und beim Stoppen verworfen. Die Zahl der CPU-Threads ist einstellbar. Dauerhafte Hörbuchdateien und Export sind noch nicht verfügbar.

## Datenschutz und Grenzen

Die integrierte Sprachsynthese verarbeitet Text auf dem Gerät. Internet wird für Modell- und Softwaredownloads benötigt. Externe Android-TTS-Engines können eigene Datenschutzregeln haben. Siehe [Datenschutz](PRIVACY.md).

LESEWERK befindet sich in Entwicklung. Gescannte PDFs benötigen eine Textschicht (OCR ist nicht integriert). Kontextabhängige Emotionen, Charakterstimmen und Geräuschkulissen sind noch Zukunftsziele. Hintergrundwiedergabe ist noch nicht zuverlässig gewährleistet.

## Lizenz und Feedback

Der eigene LESEWERK-Quellcode steht unter [GNU GPL v3](LICENSE). Bibliotheken und Modelle haben eigene Lizenzbedingungen: [Bibliotheken](THIRD_PARTY_LICENSES.md), [Modelle](MODEL_LICENSES.md). Fehler und Ideen können über [GitHub Issues](https://github.com/MoorPoor/Lesewerk/issues) gemeldet werden. [Versionsverlauf](CHANGELOG.md).

## Experimentelle Regie und Updates

Unter Einstellungen → Regie lässt sich Qwen3 0.6B als GGUF-Modell herunterladen und löschen. Aktiviere Qwen-Regie und stelle die Regie-Intensität über null ein. Die experimentelle lokale Analyse klassifiziert den aktuellen Absatz mit vorherigem Absatz als Kontext und steuert Tempo und Pausen bei Pocket TTS. Bei fehlendem Modell oder einem erkannten Laufzeitfehler greifen die bisherigen Regeln. Der native Android-Build und die Sprachqualität sind noch nicht getestet. Zahlen werden vor der Synthese in deutsche Wörter umgewandelt; Jahreszahlen werden heuristisch erkannt. Der angezeigte Buchtext bleibt unverändert. Der Download ist optional. Unter Software kann eine bereits heruntergeladene, neuere APK mit identischer Signatur ausgewählt und installiert werden. Online-Updates benötigen ein öffentliches GitHub-Release mit `Lesewerk.apk`.
