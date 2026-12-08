# Drittanbieter-Komponenten

Diese Übersicht dokumentiert direkte Abhängigkeiten; sie ist noch kein vollständiges Lizenzinventar der APK.

| Komponente | Version | Lizenz / Quelle |
| --- | --- | --- |
| Sherpa-ONNX | 2.0.1 | Apache-2.0 im Hauptprojekt; native Abhängigkeiten prüfen: https://github.com/k2-fsa/sherpa-onnx/tree/v2.0.1 |
| PDFBox Android | 2.0.27.0 | Apache-2.0: https://github.com/TomRoush/PdfBox-Android |
| Kotlin Standard Library | 2.1.20 | Apache-2.0: https://github.com/JetBrains/kotlin |
| Apache Commons Compress | 1.27.1 | Apache-2.0: https://commons.apache.org/proper/commons-compress/ |
| AndroidX Core | 1.13.1 | Apache-2.0: https://developer.android.com/jetpack/androidx |

Sherpa weist selbst auf GPL-Lizenzkonflikte mit eSpeak NG hin: https://github.com/k2-fsa/sherpa-onnx/issues/3731 . Vor öffentlicher APK-Verteilung müssen exakte native und transitive Abhängigkeiten, Lizenztexte, Urheberhinweise sowie vollständiger korrespondierender Quellcode einschließlich Build-Skripten für GPL-Komponenten ermittelt und bereitgestellt werden. Die GPL-Datei des eigenen Projekts allein genügt nicht. Externe Pocket-TTS-Engine wird nicht mit der APK ausgeliefert.

Die neue 2.0.1-Kotlin-API markiert dataDir als ignoriert; das frühere eSpeak-Backend ist nicht mehr vorgesehen. Das tatsächliche native AAR-Lizenzinventar muss dennoch überprüft werden. Frühere Releases bleiben gesondert prüfpflichtig.

## llama.cpp

Native experimentelle Regie: [llama.cpp b6000](https://github.com/ggml-org/llama.cpp/tree/b6000), MIT-Lizenz ([Lizenztext](https://github.com/ggml-org/llama.cpp/blob/b6000/LICENSE)). Die Lizenz- und Quellcodepflichten des vollständigen APK-Builds bleiben vor öffentlicher Verteilung zu prüfen.

## Release-Prüfung 0.6.9

Die Entfernung von eSpeak NG und Piper-Phonemize ist für 2.x upstream dokumentiert: https://github.com/k2-fsa/sherpa-onnx/issues/4257 . Das ist keine Zertifizierung des Android-AAR. ONNX Runtime und dessen genaue native/transitive Lizenztexte müssen anhand des ausgelieferten Artefakts geprüft werden. Siehe RELEASE_REVIEW.md.

## Resolved runtime inventory (0.6.9 review)
Bouncy Castle bcprov, bcpkix, bcutil 1.72 (Bouncy Castle license); Commons Codec 1.17.1, Commons IO 2.16.1, Commons Lang 3.16.0 (Apache-2.0); JetBrains annotations 13.0 and kotlinx coroutines 1.6.4 (Apache-2.0); AndroidX core, annotation, collection, concurrent, interpolator, lifecycle, arch core, profileinstaller, startup, tracing, versionedparcelable (Apache-2.0); Guava listenablefuture 1.0 (Apache-2.0). Native ONNX Runtime (MIT project, exact version and third-party notices pending). See resolved dependency report for exact versions.

## 0.7.2 native runtime evidence

The Sherpa v2.0.1 ARM64 shared-runtime CMake configuration identifies the supplier archive `onnxruntime-android-1.28.2.zip` (SHA-256 `01518867f78241138b6aa25925802e843a4fa9085af8d303d49e35bbb52aff4d`). CI downloads it, verifies its checksum, compares the ARM64 runtime byte-for-byte by SHA-256 with the AAR, and extracts available notices. It also packages upstream ONNX Runtime license and third-party notices, with the selected reference recorded. Upstream reference texts do not establish the exact supplier source revision or complete native dependency inventory. Bouncy Castle 1.72 license and llama.cpp b6000 bundled notices are collected separately.

Sources: https://github.com/csukuangfj/onnxruntime-libs/tree/v1.28.2 ; https://github.com/microsoft/onnxruntime ; https://github.com/bcgit/bc-java/tree/r1rv72 .

## Java license supplement
The APK includes the Apache-2.0 license and Java-dependencies.txt attribution, plus PDFBox LICENSE/NOTICE, Kotlin and coroutines license texts downloaded by CI from versioned upstream sources. See the review bundle for the resolved versions.

## Geräuschbibliothek
Die Ogg-Testgeräusche sind eigens prozedural erzeugt (keine externen Samples). Erzeugungsskript: `scripts/generate_sounds.py`; mit dem Projekt unter GPLv3 bereitgestellt.


## Experimental HD
PocketTTS.cpp (MIT, VolgaGerm) and JNI bridge (MIT, Pocket TTS Android Engine contributors), sources supplied in the uploaded upstream snapshot; notices in `app/src/main/cpp/pocket`. ONNX Runtime 1.20.0 (MIT), SentencePiece v0.2.1 (Apache-2.0), dr_libs pinned commit (MIT-0/public-domain choice): build script collects upstream notices. Native dependency and redistribution review remains open for this additional engine.
