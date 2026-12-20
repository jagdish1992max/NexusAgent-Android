# NexusAgent v1.8.0

## Multilingual voice

- Added 34 common speech locales across Indian and world languages.
- Added a custom BCP-47 locale field so users can try additional language-region tags.
- The selected speech locale is passed to Android speech recognition and system TTS, and the AI prompt asks the configured provider to answer in that language.
- If the selected system TTS language is not installed, NexusAgent reports that clearly and continues the voice loop.

## Provider support

Recognition and system speech depend on the speech/TTS services installed on each Android device. A locale in the picker does not guarantee that a device provider supports it. Gemini or another configured AI provider must also support the requested response language.

This release changes voice language options; the app's menus and settings are still in English.
