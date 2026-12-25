# NexusAgent for Android

NexusAgent is a personal Android assistant built with Kotlin and Jetpack Compose. It combines voice commands, an AI task loop, Android accessibility controls, and device tools. This is an experimental sideloaded app, not a Play Store release.

## Download

Download the latest APK from [GitHub Releases](https://github.com/jagdish1992max/NexusAgent-Android/releases/latest). On Android, allow installation for the browser or file manager you use, then open the APK to install it.

## Features

- 34 common speech locales plus a custom BCP-47 locale tag. AI replies follow the selected locale; recognition and system TTS support depends on the Android providers installed on the device.
- App menus and setup text can follow the voice language automatically, or be set explicitly to English, Hindi, Bengali, Gujarati, Kannada, Malayalam, Marathi, Punjabi, Tamil, Telugu, or Urdu.
- Optional local wake-word detection with Picovoice Porcupine. Use built-in “Jarvis” or import a custom Android `.ppn` model. Say the phrase, wait for the spoken acknowledgement, then give the command.
- Multi-step tasks using Google Gemini or an OpenAI-compatible endpoint such as a local Ollama server.
- Optional accessibility control to inspect visible UI and interact with apps.
- Built-in app launching, web search, YouTube and Maps shortcuts, battery/time checks, flashlight, volume, alarms, clipboard, and saved memories.
- Confirmation before the dedicated call, SMS draft, and WhatsApp draft tools proceed. SMS and WhatsApp accept saved contact names or phone numbers and open drafts; the user reviews and taps Send in the destination app.
- Managed voice retry backoff and a foreground notification that reports listening, processing, and speech states.
- Configurable system or Gemini text-to-speech voice.
- Minimal orb home + Dark Liquid Glass interface (v1.13): the home screen is just a rotating dotted-sphere orb on black with a small status line and a quiet "settings" link; chat, modules, and config live inside Settings behind a glass segmented pill. Inside, screens keep the dark liquid-glass look — translucent panels with specular highlights over a slowly drifting aurora backdrop, soft violet accent, and rounded glass chat bubbles.

## First-time setup

1. Install and open NexusAgent.
2. In **Config**, enter your own Gemini API key, or configure an OpenAI-compatible server. The app does not include a shared AI key. Select a speech locale from the list or enter a BCP-47 tag. For wake detection, add your own Picovoice AccessKey and enable it. To use a custom phrase, create an Android `.ppn` model in Picovoice Console and import it in Config.
3. In **Modules / Setup**, grant only the permissions and services you plan to use. Accessibility permission enables reading and controlling visible app screens. Overlay permission enables the floating orb.
4. Grant microphone and notification permission, then start Jarvis from the main screen. Its ongoing notification shows that background listening is active. With wake-word mode enabled, say “Jarvis,” wait for “Yes, Boss?”, then give your command. Say “stop Jarvis” or use the notification Stop button to end the loop.
5. For calls and messages, review the recipient and content in the app and choose **Approve** or **Reject**. The SMS and WhatsApp tools open drafts; you make the final send action yourself.

Android and some device makers may restrict background microphone use. Keep the ongoing notification enabled and check NexusAgent's app battery/background settings if listening stops after screen-off.

## Privacy and permissions

- Your Gemini/OpenAI-compatible API key is saved in the app's local preferences. It is not included in this repository. Preferences are stored in the app's private storage, but this build does not encrypt them.
- Prompts and tool results are sent to the AI provider configured in Settings. If you ask NexusAgent to inspect the screen, visible screen text and supported screenshots can be included in that request.
- Voice recognition uses Android's selected speech-recognition service; that service may process audio according to its own privacy policy.
- Selecting a speech locale does not install a speech or TTS voice. Recognition/TTS availability depends on the Android provider and its installed language packs. AI language output also depends on the configured AI provider.
- The optional wake-word detector checks audio on-device. After the wake phrase, Android's selected speech recognizer handles the command and may process it online. Wake-word mode requires a Picovoice AccessKey, which is stored in app preferences and is not included in this repository.
- Imported Porcupine `.ppn` files are copied into NexusAgent's private app storage and used for local wake matching.
- Accessibility access can read visible screen content and perform UI actions across apps. Enable it only if you understand and accept that access.
- Microphone use is shown by Android's foreground-service notification. Stop Jarvis when you do not want it listening.

## Build from source

Requirements: JDK 17, Android SDK Platform 35, and Gradle 8.9. This app currently targets API 35; Google Play submissions require API 36 or higher as of August 31, 2026.

```sh
gradle testDebugUnitTest
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The `build.yml` workflow runs unit tests and assembles a debug APK on normal main-branch pushes. The manual `package-release-apk.yml` workflow compiles and uploads a debug APK artifact without running test tasks.

## Project walkthrough and reel script

See [`docs/REEL_SCRIPT_HINGLISH.md`](docs/REEL_SCRIPT_HINGLISH.md) for the build-in-public reel script, [`docs/PRIVACY_POLICY.md`](docs/PRIVACY_POLICY.md) for data handling, [`docs/DEVICE_TEST_CHECKLIST.md`](docs/DEVICE_TEST_CHECKLIST.md) for manual phone verification, and [`docs/RELEASE_NOTES_v1.9.0.md`](docs/RELEASE_NOTES_v1.9.0.md) for the latest update.

## Google Play status

This is an experimental sideloaded build, not a Play Store release. The general-purpose app currently gives an AI planner AccessibilityService UI controls, which is a Play policy blocker. See [`docs/PLAY_STORE_READINESS.md`](docs/PLAY_STORE_READINESS.md) before planning a Play-specific version.

## License

MIT — see [LICENSE](LICENSE). Third-party components retain their own licenses; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
