Standalone Java text test (JDK 17, from repository root):

```sh
mkdir -p /tmp/lesewerk-test
javac -d /tmp/lesewerk-test app/src/main/java/de/lesewerk/reader/GermanSpeech.java app/src/main/java/de/lesewerk/reader/SpeechPacing.java tests/Test.java
java -cp /tmp/lesewerk-test de.lesewerk.reader.Test
```
