# NexusAgent Reel Script — Hinglish

**Format:** 9:16 vertical · **Length:** about 2 minutes · **Style:** build-in-public, screen recordings, quick cuts

| Time | Visual / shot | Voiceover |
|---|---|---|
| 0:00–0:07 | Phone screen. Tap the Jarvis orb; cut to the app responding. | “Socho, phone ko bas bolo: ‘Jarvis, YouTube par lofi chalao’—aur woh khud steps complete kare. Maine apna Android AI agent, NexusAgent, isi idea se banana shuru kiya.” |
| 0:07–0:17 | Show project folders and Kotlin files in the editor. | “Step one: Android app ka base banaya Kotlin aur Jetpack Compose mein. Chat screen, settings, tools setup, aur voice controls—sab app ke andar.” |
| 0:17–0:29 | Highlight `AgentRuntime`, `AgentEngine`, and a short task trace. | “Step two: agent ka brain. User command AI ko jaati hai; agent decide karta hai next action kya ho, tool chalata hai, result dekhta hai, aur kaam poora hone tak loop karta hai.” |
| 0:29–0:41 | Show accessibility settings, then screen UI IDs and a controlled tap. | “Step three: phone se interaction. Android Accessibility Service se Jarvis visible screen samajh sakta hai, text type kar sakta hai, aur buttons tap kar sakta hai—permission dene ke baad.” |
| 0:41–0:52 | Settings screen with API key blurred; show provider and speech-locale selector. | “Step four: AI aur language. Gemini ya local server choose karo, aur 34 speech locales mein se apni language select karo. Apni API key khud add karni hoti hai—video mein key kabhi mat dikhana.” |
| 0:52–1:04 | Show Settings wake-word switch, custom `.ppn` import, say the selected phrase, wait for the acknowledgement, then speak. | “Step five: optional local wake phrase. Built-in Jarvis use karo ya Picovoice Console se apna phrase model bana ke import karo. Wake match device par hota hai; uske baad Android speech service command sunta hai.” |
| 1:04–1:16 | Show foreground notification and switch to another app while orb remains. | “Step six: background mode. Jarvis active ho to Android notification dikhata hai. Notification se ya ‘Stop Jarvis’ bolkar listening band kar sakte ho.” |
| 1:16–1:29 | Demo call confirmation card, then reject; show SMS draft with message. | “Step seven: communication par safety check. Call, SMS draft, ya WhatsApp draft kholne se pehle recipient aur message review karke approve ya reject karo. SMS aur WhatsApp message send karne ke liye final tap tumhara hai.” |
| 1:29–1:41 | Show the “Package NexusAgent release APK” GitHub Actions run and uploaded artifact. | “Step eight: release packaging. Compile-only GitHub workflow Android APK banata hai aur artifact upload karta hai.” |
| 1:41–1:53 | Show APK install, setup permissions, then live demo on phone. | “Last step: APK install karo, apni AI key set karo, sirf zaroori permissions enable karo, aur simple command se shuru karo—jaise battery check ya YouTube search.” |
| 1:53–2:00 | End card with NexusAgent name and GitHub URL. | “Ye hai NexusAgent—idea se working Android agent tak. Source code aur latest APK ke liye GitHub par NexusAgent-Android search karo.” |

## On-screen text

- `IDEA → ANDROID APP → AGENT LOOP → PHONE TOOLS → VOICE → APK`
- Blur API keys, phone numbers, contact names, notifications, and any personal screen content.
- Keep the Android microphone/foreground-service indicator visible during the background-listening shot.
- Wake detection needs a Picovoice AccessKey. Blur it in settings. A custom phrase also needs its Android `.ppn` model. Wait for Jarvis's “Yes, Boss?” acknowledgement before speaking the demo command.
- Speech language selection controls the Android recognition/TTS locale and the AI response-language instruction. Actual speech support depends on the installed Android provider.
- v1.7.0 is distributed as a GitHub APK. Do not call this a Google Play release: the Play readiness document lists the Accessibility API blocker and required redesign.
- Show a rejection once in the confirmation demo, so viewers understand that approval is optional.

## Reel caption

Maine apna Android voice agent NexusAgent banaya—Kotlin, Jetpack Compose, AI task loop, custom local wake phrase, voice aur GitHub APK release ke saath. Calls aur message drafts se pehle confirmation aata hai. Ye abhi Play Store app nahi hai. Source aur APK: GitHub par **NexusAgent-Android** search karein. #Android #AI #Kotlin #BuildInPublic #Jarvis

## Cover text

**Maine Android ke liye apna Jarvis banaya**

## Recording notes

- Record the app on a test device/account. Use dummy contacts and sample message text.
- Blur API keys and personal content in every settings, notification, and screen-capture shot.
- Do not claim that the agent can safely or reliably perform every phone task; show the exact supported demo.
- For a shorter 60-second cut, keep shots 0:00–0:07, 0:17–0:29, 0:29–0:41, 0:52–1:16, 1:16–1:29, and 1:41–2:00; tighten each to 5–7 seconds.
