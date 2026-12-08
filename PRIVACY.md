# Datenschutz

LESEWERK verarbeitet importierte Dokumente und die integrierte Sprachsynthese lokal auf dem Android-Gerät. Lesepositionen, Einstellungen und Modelle werden im App-Speicher abgelegt. Es ist kein LESEWERK-Konto erforderlich; der vorliegende Quellcode enthält keine eigene Analyse- oder Werbeplattform.

Beim Modell-Download werden GitHub bzw. Hugging Face kontaktiert, bei der Update-Suche GitHub. Diese Dienste erhalten die üblichen Verbindungsdaten (z. B. IP-Adresse). Beim Öffnen externer Links gelten die Datenschutzregeln des jeweiligen Anbieters. Externe Android-TTS-Engines erhalten den vorzulesenden Text und können ihn je nach Engine auch online verarbeiten. Für rein lokale Verarbeitung eine integrierte Stimme auswählen.

Modelle können in der Modellverwaltung gelöscht werden. Die Android-Funktion zum Löschen der App-Daten entfernt auch lokale Einstellungen und Lesepositionen. Originaldateien außerhalb der App bleiben davon unberührt.

Diese Beschreibung ist auf den aktuellen Prototyp bezogen; keine abschließende rechtliche Datenschutzerklärung.

Die Bibliothek speichert extrahierten Buchtext, Titel, Abschnittsposition und manuelle Lesezeichen lokal im privaten App-Speicher. Qwen analysiert Text lokal; eine Cloud-Anfrage ist dafür nicht vorgesehen.

Der Audiocache speichert lokal erzeugte Sprachdateien im privaten App-Speicher (einstellbar: 512 MB bis 10 GB). Er kann in den Einstellungen gelöscht werden.

Importierte WAV-Stimmreferenzen bleiben im privaten App-Speicher; es erfolgt kein Upload.

Regiepläne und archivierte WAV-Stimmreferenzen werden lokal im privaten App-Speicher gespeichert. Die Buchanalyse sendet keinen Text an einen Server.

Eigene Geräuschdateien werden lokal im privaten App-Speicher gespeichert. Die Funktion zum Teilen der Generierungsprompts öffnet den Android-Teiledialog; es werden nur vorgefertigte englische Prompts, kein Buchtext, übergeben. Der optionale Desktop-Generator lädt separat Modellgewichte herunter.

Fertige Stimmreferenzen werden auf Wunsch direkt von Hugging Face heruntergeladen und lokal gespeichert. Beim Download wird kein Buchtext übertragen. Die Stimmreferenz und die Auswahl pro Buch bleiben lokal. Geräuschwiedergabe und Klangimport sind in 0.7.8 in der normalen Bedienung deaktiviert.

Optional 24L model downloads contact GitHub release servers; synthesis itself is local.
