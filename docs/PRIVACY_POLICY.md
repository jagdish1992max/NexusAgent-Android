# NexusAgent Privacy Policy

Last updated: 2026-12-22

NexusAgent is an experimental, sideloaded personal Android assistant. This policy describes what the app reads, where data goes, and how to control it. The app has no backend server operated by the project and does not include a shared AI key.

## Data the app processes

- **Voice audio:** When you start Jarvis or tap the microphone, Android's selected speech-recognition service listens. That service may process audio on-device or online according to its own privacy policy. When optional wake-word detection is enabled, Picovoice Porcupine checks audio on-device for the wake phrase; after detection, Android's speech recognizer handles your command.
- **Commands, prompts, and AI responses:** Your commands, tool results, and (when enabled) visible screen text or screenshots from `get_screen_ui` are sent to the AI provider you configure in Settings: Google Gemini or an OpenAI-compatible endpoint such as a local Ollama server. Data handling follows that provider's own policy. If you use a local endpoint, requests stay on your network.
- **Contacts:** When you ask to call or draft a message to a contact name, the app queries the contacts you name to resolve a phone number. Contacts are not uploaded as a list.
- **Clipboard:** The `get_clipboard` / `set_clipboard` tools read or write clipboard text only when requested by a command.
- **Saved configuration and memories:** Your API keys, Picovoice AccessKey, speech settings, and saved memory entries are stored in the app's private Preferences DataStore on your device. This build does not encrypt local preferences.
- **Device status:** Tools may read battery level, current time, and volume, and control flashlight, alarms, or app launching on request.

## What the app does not do

- It does not send SMS or WhatsApp messages automatically: those tools open a prefilled draft, and you tap Send in the destination app.
- Call, SMS draft, and WhatsApp draft tools require your **Approve** action first.
- The project does not collect analytics, crash reports, or telemetry, and does not receive your API keys.

## Permissions and controls

| Capability | Why it is used | How to turn it off |
| --- | --- | --- |
| Microphone / microphone foreground service | Voice commands and continuous background listening, indicated by an ongoing notification | Say "stop Jarvis", tap Stop in the notification, or revoke microphone permission |
| Accessibility service (optional) | Inspect visible screen content and perform taps, typing, scrolling, and navigation for your requests | Android Settings → Accessibility → NexusAgent |
| Overlay (optional) | Floating Jarvis orb | Config → Floating Stop Overlay Pill, or revoke overlay permission |
| Contacts (optional) | Resolve a contact name when you request a call or message draft | Revoke Contacts permission |

## Retention and deletion

NexusAgent keeps configuration and saved memories in its private app storage until you edit or delete them, or uninstall the app. To delete all saved data, clear the app's storage or uninstall NexusAgent. Requests to third-party AI providers and speech-recognition services are retained according to those providers' policies.

## Children

NexusAgent is not intended for children under 13.

## Contact

For privacy questions, open an issue at https://github.com/jagdish1992max/NexusAgent-Android/issues.

> Play Store note: a Google Play submission requires a publicly reachable HTTPS URL for this policy (for example, a GitHub Pages site) and accurate Data Safety, Accessibility API, and foreground-service declarations in Play Console.
