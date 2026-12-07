# LESEWERK 0.3.0 – Android-Entwicklungsprototyp

Native Android-App (Java, Android 8+, SDK 35). PDF mit Textschicht, DRM-freies EPUB und UTF-8 TXT. Ein Buch, gespeicherte Abschnittsposition, Tempo, Vorausberechnung. Deutsche Piper/VITS-Modelle über Sherpa-ONNX direkt in der App herunterladen; externe Android-TTS-Engine optional. Internet für Downloads und Updates, Lesen danach offline. Keine KI-Regie, OCR, Hintergrunddienst oder Linux-Version bisher.

## GitHub aktualisieren
ZIP entpacken und alle Dateien auf der Ebene von README.md in das bestehende Repository hochladen; Commit direkt auf main. Den versteckten Workflow unbedingt separat ersetzen: .github/workflows/android.yml öffnen, Stift, Inhalt aus der neuen Datei vollständig einfügen, Commit. Der Schritt „Neural runtime“ muss vor „Build APK“ stehen. Actions > Android APK > erfolgreicher Lauf > Artifacts > Lesewerk-APK. ZIP entpacken und APK öffnen.

## Einmalige dauerhafte Signierung (Ubuntu)
JDK 17 mit keytool installieren, falls noch nicht vorhanden (`sudo apt install openjdk-17-jdk`). Im Terminal:

```sh
keytool -genkeypair -keystore "$HOME/lesewerk.p12" -storetype PKCS12 -alias lesewerk -keyalg RSA -keysize 3072 -validity 10000
base64 -w0 "$HOME/lesewerk.p12" > "$HOME/lesewerk-key.b64"
```

Ein starkes Passwort wählen. Keystore und Passwort sicher und separat sichern, niemals ins Repository hochladen. In GitHub unter Settings > Secrets and variables > Actions > New repository secret zwei Secrets anlegen:
- LESEWERK_KEYSTORE_B64: vollständiger Inhalt von lesewerk-key.b64 (lokal öffnen und kopieren).
- LESEWERK_KEY_PASSWORD: das Keystore-Passwort.

Die Base64-Datei nach dem Einrichten löschen; sie ist genauso sensibel wie der Schlüssel. Schlüssel nicht wechseln. Ohne Secrets entstehen weiterhin gewöhnliche Debug-APKs, nicht zuverlässig updatefähig. Die erste stabil signierte APK erfordert möglicherweise Deinstallation der alten Version (Datenverlust); danach bleibt die Signatur gleich.

## Releases und Updates
Der eingebaute Updater nutzt öffentliche Releases von MoorPoor/Lesewerk. Für ein privates Repository funktioniert der automatische Download ohne Anmeldung nicht; nicht öffentlich schalten, wenn Quellcode privat bleiben soll. In diesem Fall vorerst APK manuell installieren (mit gleicher Signatur bleiben Daten erhalten). Keine Tokens in der App hinterlegen.

Mit eingerichteten Secrets: Actions > Android APK > Run workflow > main > publish aktivieren > Run workflow. Der Workflow erstellt ein GitHub Release mit Lesewerk.apk. Jede neue Veröffentlichung benötigt eine höhere versionCode und versionName in app/build.gradle; bereits vorhandene Release-Tags werden nicht überschrieben. In der App KI / Stimme > Software-Update öffnen. Nach Download prüft die App Paketname, Versionscode und Signatur und öffnet den Android-Installer. Android verlangt ggf. Erlaubnis für unbekannte Apps und Bestätigung. Nach Erteilung der Erlaubnis Update erneut starten.

## Grenzen und Tests
Build und Android-Laufzeit nicht getestet. Modellarchive und AAR kommen von https://github.com/k2-fsa/sherpa-onnx/releases ; jeweilige Modelllizenzen beachten. AAR-Prüfsumme aus 0.2.0 übernommen, nicht erneut verifiziert. Modellverwaltung, Audio und Update mit zwei aufeinanderfolgenden stabil signierten Versionen testen. Pause beginnt den Abschnitt erneut. Kein garantierter Hintergrundbetrieb. Entwicklerstand ohne fertige APK.
