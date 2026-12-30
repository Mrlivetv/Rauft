# Rauft Keyboard

Small, private Android keyboard with a dark-teal Rauft theme.

## Features

- Real Android Input Method Service (`com.mostak.Rauft`)
- One-tap path to Android keyboard settings
- Input-method picker shortcut
- QWERTY, number row, space, delete and punctuation
- English, বাংলা and Banglish modes
- Voice typing with partial-result composing and native Bengali speech mode
- No network permission and no third-party dependencies

Install the release APK, open **Rauft**, tap **ALLOW MICROPHONE FOR VOICE TYPING**, then tap **ENABLE RAUFT** and select Rauft in Android's keyboard settings. In the keyboard toolbar, tap the language label to cycle `English → বাংলা → Banglish`; tap 🎙 to start or stop voice typing.

Banglish keeps the Latin phonetic result (for example, “ami bhalo achi”), while বাংলা asks the Android speech provider for native Bengali script. Voice availability and accuracy depend on the speech service installed on the device.

The repository includes a GitHub Actions release build because the project intentionally has no external runtime dependencies.
