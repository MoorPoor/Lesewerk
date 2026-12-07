# LESEWERK 0.5.0 – experimentelle Android-App

LESEWERK liest PDF-, EPUB- und TXT-Dateien offline vor. Internet wird nur für Downloads benötigt, wenn eine Offline-Stimme ausgewählt ist.

## Installation

Lade `Lesewerk.apk` aus den GitHub Releases herunter und öffne die Datei auf Android (ab Android 8). Android kann eine Freigabe zur Installation aus dieser Quelle verlangen.

## Verwendung

Öffne ein Dokument. Unter dem Zahnrad findest du die Einstellungen: Wähle eine lokale KI-Stimme oder Android TTS, lade bei Bedarf ein KI-Modell herunter und wähle eine installierte Stimme. Mit der Hörprobe kannst du Stimmen vergleichen. Der Hörbuchmodus ergänzt Pausen zwischen Textabschnitten; das Tempo lässt sich einstellen. Die Leseposition wird gespeichert. Unter Software-Update kannst du nach neuen Versionen suchen.

## Entwicklungsstand

Experimentelle Vorabversion. Der Hörbuchmodus ist noch keine KI-Regie. Kontextabhängige Emotionen, Charakterstimmen und Geräusche sind noch nicht verfügbar. Gescannte PDFs ohne Textschicht benötigen zuvor OCR. Die aktuelle Version ist noch nicht auf Android verifiziert.

## Lizenz

Die öffentliche Veröffentlichung steht bis zur abschließenden Lizenzprüfung der eingebundenen Komponenten und Modelle aus.

## Experimentelle Hörbuchstimmen

Kokoro Martin kann direkt in der Modellverwaltung heruntergeladen werden. Die deutsche Aussprache kann bei einzelnen Lauten noch fehlerhaft sein. Pocket TTS lässt sich über den Einrichtungsdialog als separate Offline-Engine installieren und auswählen; die Modell-ZIPs werden in Pocket TTS importiert. Das größere 24L-Modell ist experimentell und kann erheblich mehr Arbeitsspeicher benötigen. Die App enthält noch keine KI-Regie.

Modellquellen: [Kokoro Martin](https://huggingface.co/miro-dietiker/kokoro-de-martin) (Apache-2.0 laut Modellkarte), [Pocket TTS Android](https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine) (separate Engine und Modelllizenzen).
