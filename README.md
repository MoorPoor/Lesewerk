# LESEWERK

**Offline-KI-Vorlese-App für Android · 0.5.1 (experimentelle Beta)**

LESEWERK verwandelt Bücher und Dokumente in gesprochene Lesungen. Das Ziel ist eine natürliche Hörbuchstimme, ohne Cloud-Dienst oder Abonnement.

## Funktionen

- PDF mit Textschicht, DRM-freies EPUB und TXT öffnen.
- Lokale neuronale Stimmen herunterladen, auswählen und offline verwenden.
- Alternativ eine installierte Android-Text-in-Sprache-Engine nutzen.
- Stimmen mit einer Hörprobe vergleichen, Tempo einstellen und Leseposition speichern.
- Experimenteller Hörbuchmodus mit zusätzlichen Absatzpausen.
- Software-Updates aus öffentlichen GitHub-Releases herunterladen.

## Installation

Voraussetzung: Android 8 oder neuer. Lade `Lesewerk.apk` aus den [Releases](https://github.com/MoorPoor/Lesewerk/releases) herunter, sobald ein öffentliches Release verfügbar ist. Öffne die APK und bestätige gegebenenfalls die Installation aus dieser Quelle. Für Updates muss die Signatur mit der installierten App übereinstimmen.

## Ein Buch hören

1. Öffne ein Dokument in LESEWERK.
2. Öffne über das Zahnrad die Einstellungen und wähle lokale KI oder Android-TTS.
3. Lade bei lokaler KI eine Stimme über die Modellverwaltung herunter und wähle sie aus.
4. Nutze die Hörprobe und passe das Tempo an. Starte die Wiedergabe.

Die lokalen Modelle benötigen Speicherplatz und je nach Smartphone unterschiedlich viel Rechenleistung. Nach dem Download ist für diese Stimmen kein Internet erforderlich.

## Stimmen

| Stimme | Beschreibung |
| --- | --- |
| Thorsten Low / High | Deutsche männliche Piper-Stimmen, kompakt bzw. höher aufgelöst |
| Kerstin Low | Deutsche weibliche Piper-Stimme |
| Kokoro Martin | Experimentelle deutsche Stimme; Aussprachefehler möglich |
| Pocket TTS | Optional über eine separat installierte Android-Engine |

## Datenschutz und Grenzen

Die integrierte Sprachsynthese verarbeitet Text auf dem Gerät. Internet wird für Modell- und Softwaredownloads benötigt. Externe Android-TTS-Engines können eigene Datenschutzregeln haben. Siehe [Datenschutz](PRIVACY.md).

LESEWERK befindet sich in Entwicklung. Gescannte PDFs benötigen eine Textschicht (OCR ist nicht integriert). Kontextabhängige Emotionen, Charakterstimmen und Geräuschkulissen sind noch Zukunftsziele. Hintergrundwiedergabe ist noch nicht zuverlässig gewährleistet.

## Lizenz und Feedback

Der eigene LESEWERK-Quellcode steht unter [GNU GPL v3](LICENSE). Bibliotheken und Modelle haben eigene Lizenzbedingungen: [Bibliotheken](THIRD_PARTY_LICENSES.md), [Modelle](MODEL_LICENSES.md). Fehler und Ideen können über [GitHub Issues](https://github.com/MoorPoor/Lesewerk/issues) gemeldet werden. [Versionsverlauf](CHANGELOG.md).
