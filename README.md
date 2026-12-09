# LESEWERK

**Offline-KI-Hörbuchreader für Android · 0.9.4 · Beta**

Neu / New: Aufgeräumte Einstellungen, Kapitelpause, Standardstimme und erste Aussprachekorrekturen. Die experimentellen 24L-Modelle sind in dieser regulären Version nicht verfügbar. / Simplified settings, chapter pause, default voice and initial pronunciation corrections. Experimental 24-layer models are not available in this release.

LESEWERK liest Bücher und Dokumente mit lokalen neuronalen Stimmen vor. Ziel ist eine natürliche, verständliche Hörbuchlesung ohne Cloud, Konto oder Abonnement.

[**APK herunterladen / Download**](https://github.com/MoorPoor/Lesewerk/releases) · [Fehler melden](https://github.com/MoorPoor/Lesewerk/issues) · [Versionsverlauf](CHANGELOG.md)

Die Releases enthalten signierte APKs, sobald die jeweilige Version zur Veröffentlichung freigegeben ist.
- Automatischer Audiovorrat: aktuelles Kapitel plus 1, 3 oder 5 weitere Kapitel oder ganzes Buch; optional bei Pause und am Ladegerät weiterberechnen. Nur integrierte Stimme. Bei fehlenden Kapitelmarken werden je Zielkapitel 30 Abschnitte angenommen. Die aktive Sitzung muss erhalten bleiben; kein automatischer Neustart nach Beenden der App.

## Funktionen

- Geräuschinszenierung vorübergehend deaktiviert, bis eine überzeugende automatische Lösung direkt auf Android verfügbar ist.

- PDF mit Textschicht, DRM-freies EPUB und TXT.
- Deutsche Pocket-TTS-Stimme Jürgen (INT8, ca. 120 MB Download), direkt in der App installierbar; alternativ Android-TTS.
- Fünf zusätzliche fertige Stimmreferenzen (Alba in drei Varianten, Estelle, Fabien), direkt aus der App ladbar. Experimentelle deutsche Aussprache mit dem bestehenden Pocket-TTS-Modell. Auswahl pro Buch; die zuletzt gewählte Stimme wird Standard für neue Bücher.
- Ein gemeinsamer Pausenregler mit einklappbaren Detailreglern; Tempo, Lautstärke und Sprachqualität. Häufige deutsche Abkürzungen werden vor dem Vorlesen ausgeschrieben.
- Experimentelle lokale Regie mit Qwen3 0.6B (optional, ca. 397 MB); regelbasierte Alternative. Automatische Regie-Voranalyse bei ausreichendem Audiopuffer bzw. erlaubter Vorbereitung in Pause; manuelle Analyse weiterhin möglich.
- Bibliothek, automatische Hörposition pro Buch, manuelle Lesezeichen und Kapitelübersicht.
- WAV-Cache 512 MB bis 10 GB; einzelne Kapitel vorberechnen und erneut anhören.
- Vordergrunddienst für Wiedergabe und Vorausberechnung bei ausgeschaltetem Bildschirm (experimentell).
- Signierte Updates aus öffentlichen Releases; alternativ APK-Datei importieren.

## Installation und Bedienung

Android 8 oder neuer, ARM64. Lade `Lesewerk.apk` aus den Releases, öffne die Datei und bestätige gegebenenfalls die Installation aus dieser Quelle. Updates müssen dieselbe Signatur besitzen.

Öffne ein Buch, wähle unter Einstellungen → Lesen → Sprach-Engine Pocket TTS und lade die Stimme herunter. Teste die Hörprobe und drücke Lesen. Nach dem Download funktioniert die integrierte Stimme offline. Unter Inhalt kannst du Kapitel auswählen oder vorberechnen. Bereits früher importierte EPUBs einmal erneut öffnen, um das Inhaltsverzeichnis zu übernehmen. Die Hörposition wird abschnittsgenau gespeichert.

## Inszenierung (experimentell)

Unter Inhalt → Regieplan vorbereiten / ansehen kann Qwen das aktuelle Kapitel oder das ganze Buch abschnittsweise analysieren. Die Analyse läuft getrennt von der Wiedergabe, lässt sich abbrechen und fortsetzen. Fertige Abschnitte werden bei aktivierter Qwen-Regie wiederverwendet, auch bei einem RTF über 0,9. Die Analyse kann bei langen Büchern erheblich dauern. Sie bewertet acht Stimmungen anhand kurzer Textausschnitte; keine vollständige Handlungs- oder Charakteranalyse. Geräuschplanung bleibt intern erhalten, die Wiedergabe synthetischer Testgeräusche ist deaktiviert.

Unter Einstellungen → Lesestimme → Erzähler kannst du eine fertige Stimme auswählen. Fehlende Referenzen werden automatisch heruntergeladen. Mit der Hörprobe vergleichst du die Stimmen anhand desselben Textes. Bereits importierte eigene Referenzen bleiben gespeichert.

## Leistung und Hintergrundbetrieb

Unter Leistung kannst du 1, 2 oder 5 Generierungsschritte wählen. Weniger Schritte können die Generierung beschleunigen, aber die Sprachqualität verändern. Die Anzeige RTF beschreibt das Verhältnis von Berechnungszeit zu Audiolänge: unter 1 bedeutet schneller als Echtzeit. Ohne gespeicherten Regieplan wird bei langsamer Generierung die Qwen-Regie während der Live-Lesung zugunsten der Regelregie ausgesetzt. Für vorberechnete Kapitel kann sie weiterhin verwendet werden.

Unter Einstellungen → Vorausberechnung lässt sich der Zielvorrat wählen (Standard: aktuelles plus drei weitere Kapitel). Die unmittelbare Wiedergabewarteschlange hat Vorrang. Beim Drücken von Pause kann eine aktive Sitzung weiter Audio vorbereiten, auch am Ladegerät, wenn die Option aktiviert ist. Die Berechnung stoppt bei erreichter Cache-Grenze oder Akku-Untergrenze; am Ladegerät ist die Akku-Untergrenze ausgesetzt. Für noch nicht analysierte Passagen nutzt die automatische Vorausberechnung die Regelregie. Die Minutenanzeige ist eine Schätzung ohne zusätzliche Absatzpausen. Die Vorausberechnung läuft während der Wiedergabe. Ist die Synthese dauerhaft langsamer als Echtzeit, kann der Puffer allein Aussetzer nicht verhindern. Kapitel vorberechnen oder Android-TTS verwenden kann dann helfen.

Der Vordergrunddienst mit CPU-Wake-Lock unterstützt Wiedergabe und Kapitelvorbereitung im Hintergrund. Android kann die App trotzdem beenden oder drosseln. Das Beenden der App beendet die Lesung; eine vollständige Wiederherstellung eines laufenden Players ist noch nicht implementiert. Erlaube bei Bedarf Wiedergabe-Benachrichtigungen in den Einstellungen. Der Bildschirm muss nicht eingeschaltet bleiben.

Der optionale Schnellmodus bündelt kurze Sätze, um weniger separate Modellaufrufe zu benötigen. Innerhalb solcher Gruppen sind die Satzpausen nicht exakt einstellbar. Die automatische Update-Suche beim Start lässt sich unter Software aktivieren. Lizenztexte sind unter Software → Open-Source-Lizenzen einsehbar.

## Grenzen und Datenschutz

LESEWERK ist eine experimentelle Beta. OCR, DRM, echte Charakterstimmen und KI-generierte Geräuschkulissen sind nicht integriert. Die Regie beeinflusst Tempo und Pausen, keine echte emotionale Stimmsteuerung. PDF-Kapitel werden nur soweit erkennbar übernommen. Alte Piper-/Kokoro-Modelle sind mit der aktuellen Engine nicht verfügbar. Externe TTS-Engines haben eigene Datenschutzbedingungen. Integrierte Modelle verarbeiten Text lokal; Internet dient Modell- und Softwaredownloads. [Datenschutz](PRIVACY.md).

## English

LESEWERK is an experimental offline audiobook reader for Android (Android 8+, ARM64). Open PDF files with a text layer, DRM-free EPUB or TXT, download the German Pocket TTS voice in Settings, and listen. The app includes bookmarks, chapter navigation, adjustable pauses and speed, local audio caching and optional experimental Qwen-based pacing. Background playback is experimental and may be restricted by Android. Signed APKs will be available from [Releases](https://github.com/MoorPoor/Lesewerk/releases) after release review. No cloud account is needed for integrated local voices after download.

## Lizenz / License

LESEWERK source: [GNU GPL v3](LICENSE). Pocket TTS by Kyutai, ONNX export by Duf-1, reference voice Jürgen (CC BY 4.0 as documented by the model provider); Qwen3 by Qwen, GGUF by Unsloth. See [model licenses](MODEL_LICENSES.md) and [third-party components](THIRD_PARTY_LICENSES.md). Third-party libraries and downloadable models retain their respective licenses. The distribution includes available license texts and source references. Some precompiled native dependencies have incomplete provenance documentation; see [release review](RELEASE_REVIEW.md). This notice does not replace applicable license obligations. Please report missing attribution via Issues.

### Lesestil / Reading style
Das Tempo der integrierten Stimme wird bei der Wiedergabe mit Tonhöhenkorrektur eingestellt. Im Schnellmodus gelten künstliche Satzpausen zwischen Gruppen; für exakte Pausen den Schnellmodus ausschalten. Die Buchanalyse mit individuellen Geräuschen ist geplant, noch nicht enthalten.

Integrated voice playback uses pitch-preserving speed control. Fast mode inserts pauses between sentence groups; disable it for precise sentence pauses. Book-wide sound planning is not yet implemented.


### Klang / Sound (0.8.8)
Der Klangdialog im Player verändert die Wiedergabe ohne neue Synthese. Androids gerätespezifischer Equalizer bietet Bassabsenkung als Low-Cut-Näherung, Wärme, Klarheit und Brillanz. HD/STUDIO haben getrennte Generierungsparameter. / The player sound dialog applies device-dependent EQ without resynthesis. Bass attenuation approximates a low cut; it is not a dedicated high-pass filter. HD/STUDIO have separate synthesis parameters. HD INT8 distortion is still unresolved.

### Dramaturgie / 0.8.9
STANDARD empfohlen. Acht Regie-Stimmungen, Temperatur und Satzendennachlauf über Modellparameter, Stimm-Ausdruck unter Regie. Alte Regiepläne werden neu aufgebaut. HD/STUDIO bleiben experimentell. Android-Test ausstehend.

### Kapitelpause und Aussprache / Chapter pause and pronunciation
Die Kapitelpause beträgt standardmäßig 3,5 Sekunden und lässt sich unter den erweiterten Pauseneinstellungen ändern. Ein kleines festes Aussprachelexikon korrigiert ausgewählte englische Orts- und Personennamen im Synthesetext. Unbekannte Namen werden noch nicht automatisch erkannt. / The default 3.5-second chapter pause is adjustable. A small fixed dictionary adjusts selected English proper names in synthesized speech only; automatic detection is not yet available.
