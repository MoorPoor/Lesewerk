# Drittanbieter-Komponenten

Diese Übersicht dokumentiert direkte Abhängigkeiten; sie ist noch kein vollständiges Lizenzinventar der APK.

| Komponente | Version | Lizenz / Quelle |
| --- | --- | --- |
| Sherpa-ONNX | 1.12.40 | Apache-2.0 im Hauptprojekt; GPL-Komponenten im nativen Runtime-Build prüfen: https://github.com/k2-fsa/sherpa-onnx/tree/v1.12.40 |
| eSpeak NG | genaue Version im AAR noch zu ermitteln | GPL-3.0-or-later: https://github.com/espeak-ng/espeak-ng |
| PDFBox Android | 2.0.27.0 | Apache-2.0: https://github.com/TomRoush/PdfBox-Android |
| Kotlin Standard Library | 2.1.20 | Apache-2.0: https://github.com/JetBrains/kotlin |
| Apache Commons Compress | 1.27.1 | Apache-2.0: https://commons.apache.org/proper/commons-compress/ |
| AndroidX Core | 1.13.1 | Apache-2.0: https://developer.android.com/jetpack/androidx |

Sherpa weist selbst auf GPL-Lizenzkonflikte mit eSpeak NG hin: https://github.com/k2-fsa/sherpa-onnx/issues/3731 . Vor öffentlicher APK-Verteilung müssen exakte native und transitive Abhängigkeiten, Lizenztexte, Urheberhinweise sowie vollständiger korrespondierender Quellcode einschließlich Build-Skripten für GPL-Komponenten ermittelt und bereitgestellt werden. Die GPL-Datei des eigenen Projekts allein genügt nicht. Externe Pocket-TTS-Engine wird nicht mit der APK ausgeliefert.
