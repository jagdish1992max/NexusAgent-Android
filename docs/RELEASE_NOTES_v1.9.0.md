# NexusAgent v1.9.0 — UI languages, license, and voice reliability

## App menu localization

- Added **UI Language** in Config: `Follow voice language (Auto)` (default), English, हिन्दी, বাংলা, ગુજરાતી, ಕನ್ನಡ, മലയാളം, मराठी, ਪੰਜਾਬੀ, தமிழ், తెలుగు, and اردو.
- In Auto mode, menus follow your selected voice language when a UI translation exists; other locales and untranslated technical/HUD strings stay in English.
- Voice greetings for the **Test Voice** button and "stop Jarvis" phrases now cover the same Indian languages.

## Voice reliability fixes

- System TTS now handles an immediate `TextToSpeech.speak()` error and still fires the loop continuation callback, so Jarvis does not get stuck after a failed spoken reply.
- Added unit tests for language resolution and translation fallback (`UiLocalizationTest`).

## Repository changes

- Added [MIT License](../LICENSE) and [Privacy Policy](PRIVACY_POLICY.md); updated [third-party notices](../THIRD_PARTY_NOTICES.md).

## Verification

- Compile-only APK workflow and unit tests are run via GitHub Actions. Device runtime testing of the installed APK is a separate manual step; see the device checklist in the release discussion.
