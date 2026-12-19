# NexusAgent for Android

NexusAgent is a personal Android assistant built with Kotlin and Jetpack Compose. It combines voice commands, an AI task loop, Android accessibility controls, and device tools. This is an experimental sideloaded app, not a Play Store release.

## Download

Download the latest APK from [GitHub Releases](https://github.com/jagdish1992max/NexusAgent-Android/releases/latest). On Android, allow installation for the browser or file manager you use, then open the APK to install it.

## Features

- English, Hindi, and Hinglish voice input with continuous Jarvis listening while its foreground notification is active.
- Optional local “Jarvis” wake-word detection with Picovoice Porcupine. Say “Jarvis,” wait for the spoken acknowledgement, then give the command.
- Multi-step tasks using Google Gemini or an OpenAI-compatible endpoint such as a local Ollama server.
- Optional accessibility control to inspect visible UI and interact with apps.
- Built-in app launching, web search, YouTube and Maps shortcuts, battery/time checks, flashlight, volume, alarms, clipboard, and saved memories.
- Confirmation before the dedicated call, SMS draft, and WhatsApp draft tools proceed. SMS and WhatsApp drafts still need to be sent by the user in the destination app.
- Configurable system or Gemini text-to-speech voice.

## First-time setup

1. Install and open NexusAgent.
2. In **Config**, enter your own Gemini API key, or configure an OpenAI-compatible server. The app does not include a shared AI key. If you want the optional wake phrase, add your own Picovoice AccessKey and enable it in **Config**.
3. In **Modules / Setup**, grant only the permissions and services you plan to use. Accessibility permission enables reading and controlling visible app screens. Overlay permission enables the floating orb.
4. Grant microphone and notification permission, then start Jarvis from the main screen. Its ongoing notification shows that background listening is active. With wake-word mode enabled, say “Jarvis,” wait for “Yes, Boss?”, then give your command. Say “stop Jarvis” or use the notification Stop button to end the loop.
5. For calls and messages, review the recipient and content in the app and choose **Approve** or **Reject**. The SMS and WhatsApp tools open drafts; you make the final send action yourself.

Android may restrict background microphone use or sideloaded accessibility services. Keep the ongoing notification enabled and follow the Android prompts shown on your device.

## Privacy and permissions

- Your Gemini/OpenAI-compatible API key is saved in the app's local preferences. It is not included in this repository. Preferences are stored in the app's private storage, but this build does not encrypt them.
- Prompts and tool results are sent to the AI provider configured in Settings. If you ask NexusAgent to inspect the screen, visible screen text and supported screenshots can be included in that request.
- Voice recognition uses Android's selected speech-recognition service; that service may process audio according to its own privacy policy.
- The optional wake-word detector checks audio on-device. After the wake phrase, Android's selected speech recognizer handles the command and may process it online. Wake-word mode requires a Picovoice AccessKey, which is stored in app preferences and is not included in this repository.
- Accessibility access can read visible screen content and perform UI actions across apps. Enable it only if you understand and accept that access.
- Microphone use is shown by Android's foreground-service notification. Stop Jarvis when you do not want it listening.

## Build from source

Requirements: JDK 17, Android SDK Platform 35, and Gradle 8.9.

```sh
gradle testDebugUnitTest
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions also runs the unit tests and uploads a build artifact for each main-branch update.

## Project walkthrough and reel script

See [`docs/REEL_SCRIPT_HINGLISH.md`](docs/REEL_SCRIPT_HINGLISH.md) for a scene-by-scene script covering the project from the initial idea through the Android build and demo.

## License

No open-source license has been selected yet. The source is visible for review; reuse, modification, and redistribution rights have not been granted by a license.
