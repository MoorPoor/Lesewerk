# Entwicklung und Releases – 0.7.2

Java 17, Android SDK 35, Gradle 8.9. Der Workflow lädt die Sherpa-ONNX-AAR mit Prüfsummenprüfung. Lokal muss sie unter app/libs/sherpa-onnx-2.0.1.aar vorliegen. Build ohne Schlüssel: `gradle --no-daemon :app:assembleDebug`.

GitHub Actions nutzt die bestehenden Secrets `LESEWERK_KEYSTORE_B64` und `LESEWERK_KEY_PASSWORD`. Der PKCS12-Schlüssel mit Alias `lesewerk` bleibt unverändert. Der Workflow validiert den Schlüssel, baut eine unsignierte Release-APK, richtet sie aus und signiert separat mit apksigner. Keine Secrets in Dateien oder Logs veröffentlichen. Nur vertrauenswürdigen Code auf main ausführen lassen; Änderungen an Workflow und Buildskripten prüfen.

Zum Testen: Actions → Android APK → erfolgreicher Build → Lesewerk-APK. Die Signatur muss zur bisherigen stabil signierten Installation passen. Keine Neuinstallation erforderlich, wenn Signatur, Paket-ID und Versionscode stimmen. Bei einem Fehler den ersten fehlschlagenden Schritt und die tiefste `Caused by`-Meldung senden (ohne Geheimnisse).

Vor Veröffentlichung: vollständige Lizenzprüfung, korrespondierenden GPL-Quellcode und Hinweise bereitstellen, Modelllizenzen prüfen, Geheimnisse auch in der Git-Historie ausschließen. Zwei aufeinanderfolgende signierte Versionen auf Android testen. Erst danach Actions → Run workflow → publish und license_reviewed aktivieren. Das öffentliche Release heißt v0.7.2; der APK-Dateiname muss Lesewerk.apk bleiben. Der Updater verwendet /releases/latest und benötigt ein öffentliches reguläres Release. Ein bestehender Tag wird nicht überschrieben.

Dieser Stand wurde nicht mit Android SDK gebaut oder auf Android getestet. Die AAR-Prüfsumme stammt aus den veröffentlichten GitHub-Release-Assets von Sherpa-ONNX 2.0.1; die AAR wurde hier nicht heruntergeladen. Modellarchiv und tatsächliche Laufzeit müssen auf Android geprüft werden. Teste zunächst die Hörprobe, dann längere Lesung mit 1/3/6 Abschnitten. Alte Modelle sind absichtlich deaktiviert, da dataDir in 2.0.1 nicht mehr als Phonemizer genutzt wird. Keine öffentliche APK-Freigabe ohne abschließende Lizenzprüfung.

## Native Regie (0.6.6)

ARM64, NDK 27.2.12479018 und CMake 3.22.1. CMake bezieht llama.cpp b6000. Der Workflow installiert die Werkzeuge. Der APK-Build wurde noch nicht auf Android geprüft.
