# Entwicklung und Releases – 0.7.2

Java 17, Android SDK 35, Gradle 8.9. Der Workflow lädt die Sherpa-ONNX-AAR mit Prüfsummenprüfung. Lokal muss sie unter app/libs/sherpa-onnx-2.0.1.aar vorliegen. Build ohne Schlüssel: `gradle --no-daemon :app:assembleDebug`.

GitHub Actions nutzt die bestehenden Secrets `LESEWERK_KEYSTORE_B64` und `LESEWERK_KEY_PASSWORD`. Der PKCS12-Schlüssel mit Alias `lesewerk` bleibt unverändert. Der Workflow validiert den Schlüssel, baut eine unsignierte Release-APK, richtet sie aus und signiert separat mit apksigner. Keine Secrets in Dateien oder Logs veröffentlichen. Nur vertrauenswürdigen Code auf main ausführen lassen; Änderungen an Workflow und Buildskripten prüfen.

Zum Testen: Actions → Android APK → erfolgreicher Build → Lesewerk-APK. Die Signatur muss zur bisherigen stabil signierten Installation passen. Keine Neuinstallation erforderlich, wenn Signatur, Paket-ID und Versionscode stimmen. Bei einem Fehler den ersten fehlschlagenden Schritt und die tiefste `Caused by`-Meldung senden (ohne Geheimnisse).

Vor Veröffentlichung: vollständige Lizenzprüfung, korrespondierenden GPL-Quellcode und Hinweise bereitstellen, Modelllizenzen prüfen, Geheimnisse auch in der Git-Historie ausschließen. Zwei aufeinanderfolgende signierte Versionen auf Android testen. Erst danach Actions → Run workflow → publish und publish_acknowledged aktivieren. Das öffentliche Release heißt v0.7.2; der APK-Dateiname muss Lesewerk.apk bleiben. Der Updater verwendet /releases/latest und benötigt ein öffentliches reguläres Release. Ein bestehender Tag wird nicht überschrieben.

Dieser Stand wurde nicht mit Android SDK gebaut oder auf Android getestet. Die AAR-Prüfsumme stammt aus den veröffentlichten GitHub-Release-Assets von Sherpa-ONNX 2.0.1; die AAR wurde hier nicht heruntergeladen. Modellarchiv und tatsächliche Laufzeit müssen auf Android geprüft werden. Teste zunächst die Hörprobe, dann längere Lesung mit 1/3/6 Abschnitten. Alte Modelle sind absichtlich deaktiviert, da dataDir in 2.0.1 nicht mehr als Phonemizer genutzt wird. Die Entscheidung zur öffentlichen Verteilung liegt beim Betreiber; offene Lizenzpflichten werden dadurch nicht aufgehoben.

## Native Regie (0.6.6)

ARM64, NDK 27.2.12479018 und CMake 3.22.1. CMake bezieht llama.cpp b6000. Der Workflow installiert die Werkzeuge. Der APK-Build wurde noch nicht auf Android geprüft.

Publication: after testing the signed APK and checking repository history for secrets, the maintainer may select publish and publish_acknowledged if satisfied that redistribution obligations are met. The second input does not certify compliance. The release is regular (not prerelease) for the existing updater.

### Optionaler Audio-KI-Generator auf Linux
Stable Audio Open Small ist ein separat bezogenes Modell unter der Stability AI Community License, nicht Bestandteil der APK. Zugang und Bedingungen unter https://huggingface.co/stabilityai/stable-audio-open-small prüfen und akzeptieren. In einer eigenen Python-Umgebung `stable-audio-tools`, kompatible PyTorch/CUDA-Pakete und `huggingface_hub` gemäß Upstream-Anleitung installieren und `hf auth login` ausführen. Dann `python scripts/generate_sounds.py --cue whale --out generated-sounds` (oder `--cue all`). Die WAV-Datei auf Android übertragen und dem passenden Geräusch zuordnen. Das Hilfsskript ist experimentell und die Modellinferenz wurde hier nicht ausgeführt. Android-Integration erfordert gesonderte konvertierte Modellteile und native Laufzeit; siehe https://learn.arm.com/learning-paths/mobile-graphics-and-gaming/run-stable-audio-with-executorch/.


## Experimental 24L integration
Run `bash scripts/prepare_hd.sh` (requires Python 3, readelf (binutils), curl, unzip) before native build. ORT 1.20.0 is renamed in place with an equal-length SONAME and checked with readelf; it is separately named and dynamically loaded using its own API table; Sherpa remains unchanged. This is not process isolation. Native build, device stability, 16 KiB page compatibility and model quality must be validated before public release. The upstream model archives are fetched at runtime from release v0.5.5; their exact hashes and license contents have not yet been verified. No model weights are distributed in this source ZIP.

### Automatic release (0.9.4)
Pushes to main already build signed APK artifacts. To opt in to public automatic releases after reviewing RELEASE_REVIEW.md, set repository Actions variable `LESEWERK_AUTO_RELEASE` to `true`. Existing versions are not republished. Manual publication still requires both confirmations.
