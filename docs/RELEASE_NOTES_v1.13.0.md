# NexusAgent v1.13.0 — Minimal orb home, everything inside Settings

## A home screen with (almost) nothing on it

- The home screen is now a pure-black minimal surface: a rotating **dotted-sphere orb** in the centre, one small letter-spaced status line under it (`listening`, `working…`, `voice loop on — ready`, partial speech, errors…), and a quiet lowercase **"settings"** text link at the top right. No top bar, no bottom navigation, no input field, no cards.
- The sphere is built from ~420 Fibonacci-distributed dots rotating in 3D (front dots larger/brighter, back dots smaller/fainter, with a soft glow behind). It spins faster and pulses while Jarvis is listening, speaking, or working, and its colour follows the state: white idle/wake-ready violet, rose listening, amber working, mint speaking.
- Tapping the sphere still controls Jarvis exactly as before: start/stop listening, stop speaking, or stop the running task. If Accessibility is off, the status line says so and points to Settings.

## Everything else moved inside Settings

- Tapping "settings" opens a single Settings page with a liquid-glass segmented pill: **Chat | Modules | Settings**. Chat keeps its glass HUD panel (voice loop / system voice / abort), quick actions, command input, message history and execution traces; Modules and Config are unchanged from v1.12.
- Back (or "‹ home") returns to the orb home. The `ACTION_ASSIST` entry point also lands on the home orb.
- One deliberate exception on the home screen: when the agent is waiting for an **action approval**, a compact glass approval card appears at the bottom with Approve/Reject, so the agent never blocks silently off-screen.

## Notes

- Navigation/visual restructure only — no behavior, tool, voice, or AI-router changes.
- Version bumped to 1.13.0 (versionCode 14).

## Verification

- Compile-only APK workflow and unit tests are run via GitHub Actions. Device runtime testing of the installed APK is a separate manual step; see the device checklist in the release discussion.
