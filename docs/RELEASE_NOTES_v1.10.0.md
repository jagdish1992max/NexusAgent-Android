# NexusAgent v1.10.0 — Liquid Glass UI redesign

## Interface

- Replaced the cyberpunk terminal look (monospace type, cut-corner panels, hard grid background) with a dark **liquid glass** design: translucent frosted panels with a soft top highlight and hairline border over a diffused cyan/indigo glow backdrop.
- New floating glass pill bottom navigation (Jarvis / Modules / Config) replaces the solid navigation bar.
- Chat screen, HUD core panel, quick-action tiles, approval card, and the voice popup sheet now use the same glass surfaces, rounded shapes, and sans-serif typography.
- Settings section cards and the Save button use the shared `GlassCard` / glass button styles from the new `ui/theme/Glass.kt`.

## Notes

- No behavior, tool, voice, or AI-router changes in this release — visual redesign only. Legacy `Cyber*` / `Neon*` theme names remain as aliases of the glass palette so existing components keep working.
- Version bumped to 1.10.0 (versionCode 11); the chat header now shows `NEXUS_OS v1.10`.

## Verification

- Compile-only APK workflow and unit tests are run via GitHub Actions. Device runtime testing of the installed APK is a separate manual step; see the device checklist in the release discussion.
