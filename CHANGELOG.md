## 0.9.7
- Named local reference voices, audio/video import and microphone/system playback capture (Android 10+ for playback).
- Inline waveform crop, preview and peak normalization. Capture limited to 60 seconds; import to first five minutes.
- Device validation pending.

## 0.9.6
- Inline speech engine, reading language, narrator and app language choices; model downloads stay in setup with status feedback.
- Stepped sliders for CPU threads, synthesis steps, audio buffer, chapter lookahead and cache size.
- Persistent expanded sections within setup; only the selected settings category is built.
- Inline director model management; confirmation before deleting cached audio and models.
- Android build and device validation pending.

## 0.9.5
- Inline book lexicon, known-name detection, new scan markers and focused candidate extraction.
- Touch-controlled device-band EQ curve with boost warning colours (visual approximation).
- Simpler setup and greater header spacing.

## 0.9.4
- Compact expandable three-colour status strip, clearer setup header and direct voice/ tone settings.
- Two-control tone UI with optional device frequency bands; low-frequency attenuation remains an approximation.
- Conservative automatic pronunciation filter and experimental combined direction/lexicon request.
- Automatic signed releases on push when repository variable LESEWERK_AUTO_RELEASE is explicitly set to true; manual approval path remains.

## 0.9.3
- Automatic pronunciation analysis during playback on battery, independent of chapter audio preparation.
- One excerpt per task, persistent per-section markers, cooldown and audio-buffer/thermal/battery guards.
- Resume scheduling after analysis; no charging-only restriction for lexicon.
- Android build and device validation pending.

## 0.9.2
- Compact Buffer / Regie / Lexikon status indicators; separate Klang and Aussprache settings.
- Two energy modes, live playback loudness enhancement up to +12 dB where supported.
- Categorized settings with separate screens.
- Balanced energy mode (chapter lookahead only on charger), reduced live buffer on battery, temperature guard for optional preparation.
- Editable book pronunciation lexicon and experimental local Qwen suggestions for up to three excerpts, automatically during paused charging preparation; affected-section cache keys on lexicon changes.
- Full Android build and device validation pending.

## 0.9.1
- Compact reader with top EQ button; more spacing in settings.
- Live intensity labels; partial English UI translation with independent language selector.
- Optional English, French and Spanish Pocket TTS INT8 packs; language-specific fallback voices and previews.
- Non-German packs bypass German text normalization.

## 0.9.0
- Kapitelpause (3,5 s), globale Standardstimme, kompakte Einstellungen.
- Lokale Aussprachekorrekturen für ausgewählte englische Namen.
- Regulärer signierter Release ohne experimentelle HD-Laufzeit.

## 0.8.9 (experimental)

- STANDARD recommended; model parameters for temperature and EOS tail.
- Eight director moods, bounded temperature and gain modulation, contextual prompt.
- Invalidate old STANDARD audio and director plans.
- Existing EQ and HD engines retained; no workflow changes.

## 0.8.8 (experimental)

- Live playback EQ with Android device bands and bass attenuation (not a true high-pass).
- Separate HD/STUDIO temperature, steps, threads and EOS tail; cache keyed by settings.
- STANDARD unchanged. HD INT8 distortion unresolved.

## 0.8.7 (experimental)

- HD/STUDIO: bound final decoder queue drain and decode one latent frame at a time to investigate reported severe audio distortion. May be slower.
- Use one LSD step and at most three threads for HD; retain STANDARD settings.
- Separate HD audio and voice caches from previous versions; existing downloads and STANDARD cache remain usable.
- Android build and listening test pending. See upstream PocketTTS.cpp issues #10 and #13.

## 0.8.6 (experimental)

- Permit only the expected ELF BASE version name change when it shares DT_SONAME; reject any other version change with a detailed diff.
- Preserve the HD runtime binary during APK packaging and check byte identity in CI.
- Android build and playback pending.

## 0.8.5 (experimental)

- Rename HD ONNX SONAME in place, without patchelf or relocation of ELF metadata.
- Verify ELF version and dynamic tables before packaging; compare version tables in signed APK.
- Android runtime validation pending.

## 0.8.4 (experimental)

- Preserve native HD initialization errors and expose a copyable diagnostic dialog during playback.
- No change to model files or runtime versions.

## 0.8.3 (experimental)

- Verified HD runtime download cache, fallback Maven mirrors and bounded CI timeouts.

# 0.8.2 – HD-Linker-Korrektur

- Versionsabfrage verwendet dieselbe dynamisch geladene ONNX-API wie die HD-Engine; kein direkter OrtGetApiBase-Link mehr.
- Workflow und Signierung unverändert. Android-Build ausstehend.

# 0.8.1 – HD-Build-Korrektur

- Explizite Prüfung der ONNX-1.20-Header und Bibliothek vor Gradle und in CMake.
- CI stellt fehlende Header vor dem Build erneut bereit. Experimentelle Veröffentlichung bleibt gesperrt.
- Keine Änderung an Modellen, Signierung oder Wiedergabe.

# 0.8.0 – experimentelle 24L-Engine

- Optionale HD (INT8) und STUDIO (FP32) Modellpakete; STANDARD unverändert verfügbar.
- Separate native PocketTTS.cpp-Engine mit umbenannter ONNX Runtime 1.20.0.
- Automatischer Modellpaket-Download, vorhandene Referenzstimmen, RTF-Hörprobe.
- Android-Build und Laufzeit noch nicht validiert; zunächst CI-Artefakt testen.

## 0.7.9

- Automatische inkrementelle Qwen-Regie für kommende, noch nicht vorberechnete Abschnitte bei ausreichendem Wiedergabepuffer oder erlaubter Pausenvorbereitung.
- Keine Qwen-Inferenz mehr im unmittelbaren Live-Audiopfad; vorhandene Regiepläne werden genutzt.
- Bei knappen Ressourcen bleibt Regelregie aktiv. Keine neue Modelllaufzeit.

## 0.7.8

- Fertige Pocket-TTS-Stimmreferenzen direkt herunterladen; Auswahl pro Buch.
- Experimentell: Alba (drei Varianten), Estelle, Fabien.
- Synthetische Geräusche und manueller Klangimport aus der Bedienung entfernt; bestehende Daten bleiben erhalten.
- Keine neue native Laufzeit oder Signierungsänderung.

## 0.7.7
- Eigene kurze Geräusche je Buch oder global importieren, probehören und entfernen.
- Englische Audio-KI-Prompts teilen; optionaler lokaler Desktop-Generator. Keine integrierte Audio-KI.

## 0.7.6
- Automatische, inkrementelle Audiovorausberechnung mit Vorrang für die Wiedergabewarteschlange.
- Einstellbare Kapitelziele, Cache-Grenze, Akkuschwelle und Vorbereitung bei Pause.
- Audiovorrat in Minuten; vorhandene Regiepläne werden genutzt.

## 0.7.5
- Optionale sparsame Geräuschinszenierung auf separatem Audioplayer.
- Acht prozedurale Testgeräusche, Hörproben, Lautstärke und Dichte.
- Regelbasierte Einsätze mit Mindestabstand; keine zusätzliche KI-Inferenz.
- Versionsanzeige in Einstellungen korrigiert.

## 0.7.4
- Lokaler, fortsetzbarer Qwen-Regieplan pro Buch oder Kapitel, getrennt von Sprachsynthese.
- Gespeicherte Stimmungen bei Wiedergabe und Kapitelvorbereitung nutzen; getrennte Cache-Schlüssel.
- Regelbasierte, sparsame Geräuschideen als Vorschau; noch keine Wiedergabe.
- Drei Stimmarchiv-Plätze für eigene WAV-Referenzen.

## 0.7.3
- Gemeinsamer Pausenregler und einklappbare Detail- und Leistungseinstellungen.
- Tempo der integrierten Stimme direkt bei der Wiedergabe; Regie relativ zum Grundtempo.
- Häufige deutsche Abkürzungen ausschreiben; Audiocache-Version aktualisiert.
- Keine Änderung am Release-Workflow.

## 0.7.2
- Release documentation and improved collection of third-party notices.
- ONNX Runtime package checksum and ARM64 binary comparison during CI.
- No changes to speech synthesis, playback, signing or saved data.

## 0.7.1

- Deutsche ausgeschriebene Datumsangaben und Bereinigung von Klammern/Sonderzeichen.
- Eigene lokale WAV-Stimmreferenz; Rückkehr zu Jürgen.
- Schnellmodus berücksichtigt Teilpausen und kürzere Gruppen bei Regie.
- Zwei CPU-Threads als Standard für Neuinstallationen; Regie-Status im Player.
- Audio-Cache-Schlüssel aktualisiert.

## 0.7.0

- Optionaler Schnellmodus mit Satzgruppen und zusätzlichen CPU-Thread-Einstellungen.
- Automatische Update-Suche (optional).
- Lizenzansicht und erweiterte Sammlung von Drittanbieterhinweisen und Quellarchiven im Build.
- Öffentliche Freigabe weiterhin erst nach vollständiger Prüfung.

## 0.6.9

- Mehr Abstand zwischen Player-Bedienelementen und neues App-Icon.
- Pocket TTS mit 1/2/5 Generierungsschritten, Cache nach Qualitätsstufe getrennt, RTF-Anzeige.
- Adaptive Live-Regie bei langsamer Synthese, einstellbare Vorausberechnung.
- Experimenteller Vordergrunddienst und CPU-Wake-Lock für Lesen und Kapitelvorbereitung.
- Öffentliche zweisprachige README, Release-Prüfunterlagen.

## 0.6.8

- EPUB-Inhaltsverzeichnis (NAV/NCX), Kapitelnavigation, PDF-Lesezeichen (best effort), heuristische Überschriften für PDF/TXT.
- Lokaler WAV-Cache (512 MB, älteste Dateien zuerst), Kapitel vorberechnen und Fortschritt anzeigen.
- Vorausberechnung auf zwölf Abschnitte erweitert.

## 0.6.7

- Schnellstart nach einem fertigen Abschnitt und nach Pufferleerlauf.
- Regie-Aufrufe reduziert, kürzere Kontexttexte.
- Typografische Anführungszeichen für TTS bereinigt.

## 0.6.6

- Experimentelle lokale Qwen-Regie via llama.cpp (ARM64), Kontextklassifikation für Tempo und Pausen.
- Audiovorausberechnung bis zu zwölf Abschnitten.
- Bibliothek, automatische Position pro Buch und manuelle Lesezeichen.
- Native Build-Werkzeuge im Workflow; Android-Build noch nicht getestet.

## 0.6.5

- EPUB: Android-kompatibler XML-Pull-Parser, Kapitelpfade mit Leerzeichen und URL-Kodierung.
- Sichtbarer Fehlerdialog bei fehlgeschlagenem Dateiimport.

## 0.6.4

- Deutsche Zahlen, Jahreszahlen, Dezimalzahlen und numerische Datumsangaben vor der Sprachsynthese ausschreiben.
- Optionale regelbasierte Leseregie mit einstellbarer Stärke für Pocket TTS. Qwen-Inferenz weiterhin offen.
- Hörprobe mit Zahlen.

## 0.6.3

- Pocket TTS: getrennte Satzsynthese mit einstellbaren echten Audiopausen; optionale Teilpausen bei langen Sätzen.
- Einstellbare Abschnittspause und Stimmenlautstärke, Hörprobe und Reset.
- Lesepositionen und Signierung unverändert; Regie-Inferenz noch offen.

## 0.6.2

- Regie-Modell: neue Downloadquelle (Unsloth Qwen3 0.6B Q4_K_M), SHA-256-Prüfung.
- Gradle-Heap auf 4 GB erhöht, maximal zwei Worker.
- Regie-Inferenz weiterhin nicht integriert.

## 0.6.1

- Vollbild-Einstellungen, eindeutige Pocket-TTS-Auswahl und verständliche Systemstimmen.
- Optionaler Regie-Modell-Download (noch keine Inferenz).
- Signaturgeprüfter APK-Dateiimport für Updates.

# Versionsverlauf

## 0.6.0

- Experimentelle lokale Pocket-TTS-Stimme Jürgen (Deutsch, INT8), direkt herunterladbar.
- Sherpa-ONNX 2.0.1; alte Piper/Kokoro-Modelle vorläufig deaktiviert, Dateien bleiben erhalten.
- Bis zu sechs vorausberechnete Abschnitte; wählbarer Start-/Wiederanlaufpuffer und CPU-Threads.
- Kurze Ein-/Ausblendung lokaler PCM-Daten gegen Übergangsknackser.
- Signierung unverändert; Workflow aktualisiert.

## 0.5.1
- Release-Build und APK-Signierung getrennt; Schlüsselprüfung und ausführliche Build-Diagnose.
- Öffentliche README, GPL-v3-Lizenz für eigenen Quellcode, Datenschutz- und Lizenzübersichten.
- Keine Änderung an den Sprachmodellen oder der Wiedergabe gegenüber 0.5.0.

## 0.5.0
- Experimentelles Kokoro Martin Modell zum direkten Download.
- Pocket TTS Einrichtungsdialog mit externer Engine und deutschen Modellpaketen.

## 0.4.0
- Überarbeitete Bedienoberfläche, Hörprobe und experimenteller Hörbuchmodus.
