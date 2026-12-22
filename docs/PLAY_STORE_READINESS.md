# Google Play readiness review

Status: **not ready to submit**. This is a technical preparation checklist, not a claim of Play approval.

## Policy blocker: autonomous AccessibilityService use

The current app exposes screen inspection and UI actions (`get_screen_ui`, taps, typing, scrolling, and navigation) to an AI planner. Google Play's current Accessibility API policy prohibits apps from using AccessibilityService for an app that autonomously initiates, plans, and executes actions. A general-purpose assistant cannot mark itself as `isAccessibilityTool` unless its primary purpose is helping people with disabilities. A disclosure alone does not resolve this restriction.

Before a Play submission, create and review a Play-specific build that removes autonomous AccessibilityService planning and execution. Keep only clearly user-directed, narrow actions using Android APIs that do not require AccessibilityService where possible. If any permitted AccessibilityService use remains, complete the Play Console declaration and use prominent in-app disclosure and affirmative consent. Do not claim accessibility-tool status without changing the app's primary purpose and establishing eligibility.

## Current technical checks

- The app currently targets API 35. Starting August 31, 2026, new apps and updates must target API 36 or higher; migrate and review Android 16 behavior before submission.
- Foreground services declare microphone and data-sync types. The Play build needs valid use cases, user-visible ongoing notification and a Stop action, plus the Play Console foreground-service declaration.
- The wake-word listener starts from a visible user action and uses a microphone foreground service. Android 14+ also enforces microphone foreground-service start restrictions.
- SMS and WhatsApp actions open a prefilled draft. The user reviews and presses Send in the selected app; NexusAgent does not send these messages directly.
- The manifest should request only permissions needed by the final Play flavor. `SEND_SMS` and `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` are not needed by the current draft-opening flow and are omitted.
- The current GitHub release is a debug APK. A Play submission needs a release-signed Android App Bundle (`.aab`) and a deliberate Play App Signing/upload-key setup.

## Privacy and review materials to prepare

1. Host a complete, public HTTPS privacy policy and link it inside the app and in Play Console. A draft is in [`docs/PRIVACY_POLICY.md`](docs/PRIVACY_POLICY.md), covering contact lookup, screen/UI data, microphone use, API keys, prompts, screenshots, AI providers, Picovoice wake-word detection, retention, and deletion. Publish it at a dedicated HTTPS URL (for example, GitHub Pages) and re-check it against the final Play-specific code before submission.
2. Complete Data safety, Accessibility API, foreground-service, and any other permission declarations accurately in Play Console.
3. Add a clear store-listing explanation of any permitted accessibility-related behavior, microphone/background listening behavior, and third-party AI processing.
4. Provide reviewer instructions, working test credentials where needed, and a reproducible demo of every declared feature.
5. Build and inspect the Play-specific AAB, verify signing, test on supported Android versions, and review merged-manifest permissions before uploading to an internal test track.

## Official references

- [Google Play AccessibilityService policy](https://support.google.com/googleplay/android-developer/answer/10964491)
- [Google Play Developer Program Policy](https://support.google.com/googleplay/android-developer/answer/18977446)
- [Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878)
- [Prominent disclosure and consent](https://support.google.com/googleplay/android-developer/answer/11150561)
- [User Data policy and privacy policy requirements](https://support.google.com/googleplay/android-developer/answer/10144311)
- [Foreground service and full-screen intent requirements](https://support.google.com/googleplay/android-developer/answer/13392821)
