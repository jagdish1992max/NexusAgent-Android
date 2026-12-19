# NexusAgent v1.6.0

## Highlights

- Optional “Jarvis” wake-word mode using on-device Picovoice Porcupine detection.
- Voice wake mode is off by default. Enable it in Config, enter your own Picovoice AccessKey, save, then start Jarvis from the main screen.
- Say “Jarvis,” wait for “Yes, Boss?”, and then speak the command. The command is handled by Android's selected speech-recognition service.
- Existing continuous voice mode remains available without wake-word mode.

## Install

Download `NexusAgent-v1.6.0-debug.apk` from this GitHub Release. It updates the previous official NexusAgent APK. Android may ask you to allow installation from the browser or file manager.

## Privacy and requirements

- Wake-word matching runs on-device. Picovoice requires an AccessKey from its console; enter your own key in Config. Do not put personal keys in source code or share them in screenshots.
- After the wake phrase, Android's speech recognizer captures the command; its network and privacy behavior depends on the recognizer service selected on the device.
- Background wake listening uses the microphone and keeps an Android foreground-service notification visible. The feature is off by default.
