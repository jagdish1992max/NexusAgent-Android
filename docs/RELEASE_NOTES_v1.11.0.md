# NexusAgent v1.11.0 — Premium Dark redesign

## Complete look change

- Replaced the terminal/cyberpunk presentation (and the interim liquid-glass styling) with a clean **premium dark** design: deep navy background, solid elevated cards with soft borders, and a soft violet primary accent with mint/rose/amber status colors.
- All terminal-style copy removed from the interface: `//` headings, `[01]` section numbers, `>_ ` input prefix, `USER >/NEXUS //` bubble labels, `EXEC //`, `THINK:`/`OBS:` trace labels, and `AUDIO:RX`-style HUD codes are now plain human labels ("You", "Nexus Agent", "Step 1 · …", "Listening", "Ready", …).
- Chat bubbles restyled: your messages are solid violet bubbles on the right; Nexus replies are dark cards on the left.
- Bottom navigation keeps the floating pill layout, but the active tab is now a solid violet pill with white icon and label.
- Primary actions (Save configuration, send button) use the violet accent; the voice popup sheet and HUD panel use the same solid dark surfaces.
- Settings sections renamed to plain titles ("AI provider", "Gemini", "Voice replies", "Local fallback", "Agent", "Wake word"); Modules headings likewise ("Accessibility", "Floating Jarvis orb", "App permissions", "Available tools").
- Hindi UI strings updated for the renamed labels (listening prompt, saved confirmation, empty-memory message); untranslated technical strings still fall back to English as before.

## Notes

- Visual redesign only — no behavior, tool, voice, or AI-router changes.
- Version bumped to 1.11.0 (versionCode 12).

## Verification

- Compile-only APK workflow and unit tests are run via GitHub Actions. Device runtime testing of the installed APK is a separate manual step; see the device checklist in the release discussion.
