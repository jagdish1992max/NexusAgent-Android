# NexusAgent v1.5.0

First public-ready release snapshot of the Android assistant.

## Highlights

- Voice-driven multi-step agent for Android.
- English, Hindi, and Hinglish speech input; configurable voice output.
- Optional accessibility-based screen reading and UI actions.
- Gemini and OpenAI-compatible AI provider settings.
- Continuous Jarvis voice loop with an Android foreground notification.
- Confirmation card for calls, SMS drafts, and WhatsApp drafts.

## Install

Download `NexusAgent-v1.5.0-debug.apk` from this GitHub Release and install it on Android. This is a debug-signed sideloaded build; Android will ask you to allow installs from the browser or file manager. Configure your own AI provider key in the app.

## Known limitations

- Android version, speech-recognition provider, permissions, and device battery controls affect background operation.
- Accessibility-based actions depend on the app's visible UI and can vary by device or app version.
- SMS and WhatsApp integrations open a draft; NexusAgent does not send those messages automatically.
- Screen content and prompts can be sent to the configured AI provider when needed for a task.
