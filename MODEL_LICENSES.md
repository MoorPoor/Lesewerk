# Sprachmodelle

Die Modelle werden separat durch den Nutzer geladen und nicht mit der APK gebündelt. Die jeweiligen Modellkarten und Archivlizenzen gelten unabhängig von der App-Lizenz.

- Thorsten Low: https://huggingface.co/rhasspy/piper-voices/tree/main/de/de_DE/thorsten/low
- Thorsten High: https://huggingface.co/rhasspy/piper-voices/tree/main/de/de_DE/thorsten/high
- Kerstin Low: https://huggingface.co/rhasspy/piper-voices/tree/main/de/de_DE/kerstin/low
- Piper-Archive: https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models
- Kokoro Martin: https://huggingface.co/miro-dietiker/kokoro-de-martin (Modellkarte: Apache-2.0)
- Pocket TTS: https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine (separate Engine und Modellpakete)

CC0-Lizenzen von Trainingsdaten sind nicht automatisch Lizenzen der daraus trainierten Modellgewichte. Die konkreten Archive, ihre Herkunft, Lizenztexte und mögliche Einschränkungen müssen vor öffentlicher Freigabe vollständig geprüft werden.

## Pocket TTS Deutsch INT8 (0.6.0)

- Modell: Kyutai Pocket TTS, CC BY 4.0 laut Modellkarte: https://huggingface.co/kyutai/pocket-tts
- ONNX-Export / INT8-Quantisierung: Duf-1, https://huggingface.co/Duf-1/pocket-tts-sherpa-onnx (CC BY 4.0 laut Modellkarte).
- Referenzstimme Jürgen: Kyutai, de-DE-juergen.mp3, laut Export-Modellkarte CC BY 4.0.
- Lizenztext: https://creativecommons.org/licenses/by/4.0/
- Modellkarte enthält zusätzliche Nutzungsbedingungen; diese und die Herkunft der Referenzaufnahme sind vor öffentlicher Freigabe zu prüfen. Das Archiv wird nicht in der APK verteilt. Die älteren Piper/Kokoro-Modelle sind in 0.6.0 deaktiviert.

## Regie-Modell (0.6.2)

Qwen3-0.6B Q4_K_M, quantisiert durch Unsloth: https://huggingface.co/unsloth/Qwen3-0.6B-GGUF ; Original: https://huggingface.co/Qwen/Qwen3-0.6B . Apache-2.0 laut Modellkarte; separat geladen; experimentelle lokale Inferenz über llama.cpp seit 0.6.6.

### Optionaler Desktop-Generator (nicht in der APK)
Stable Audio Open Small: Stability AI Community License, zugangsbeschränkt; https://huggingface.co/stabilityai/stable-audio-open-small . Keine Gewichte werden mit LESEWERK verteilt. Nutzer müssen die Modellbedingungen und Nutzungsrechte ihrer importierten Klänge beachten.

## Fertige Stimmreferenzen (0.7.8)

Quelle: https://huggingface.co/kyutai/tts-voices (Modellkarte und dateispezifische Hinweise). Die Referenzen werden auf Wunsch direkt vom Originalanbieter geladen und nicht mit der APK verteilt.

- Alba MacKenna, voice acted recordings: `alba-mackenna/casual.wav`, `a-moment-by.wav`, `announcer.wav`; CC BY 4.0 laut Sammlung. https://creativecommons.org/licenses/by/4.0/
- Estelle (`unmute-prod-website/developpeuse-3.wav`) und Fabien (`unmute-prod-website/fabieng-enhanced-v2.wav`): Kyutai, CC0 laut Pocket-ONNX-Modellkarte. https://creativecommons.org/publicdomain/zero/1.0/
- LESEWERK nutzt die Referenzen zur lokalen Sprachkonditionierung; maximal 20 Sekunden der Aufnahme werden verwendet. Die Qualität der deutschen Aussprache ist experimentell.


## Experimental 24L
Optional German 24L INT8/FP32 packs downloaded from PocketTTS-Android-Engine release v0.5.5. Exact archive contents, checksum and model-specific license review pending; do not redistribute these model packs until verified.

### Additional language packs (0.9.1)
English, French and Spanish INT8 exports from https://huggingface.co/Duf-1/pocket-tts-sherpa-onnx (CC BY 4.0, same upstream Kyutai attribution as German). Default references: Alba, Estelle, Lola. Downloaded separately, not bundled. See upstream model card for voice attribution and export modifications.
