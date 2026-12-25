# NexusAgent v1.12.0 — Dark Liquid Glass UI

## True liquid-glass look (not just tinted cards)

- Replaced v1.11's solid Premium Dark surfaces with **translucent dark-glass materials** on every screen: chat bubbles, the Jarvis HUD panel, quick-action tiles and chips, the command bar, Modules cards, Settings section cards and chips, the floating bottom-navigation pill, and the Jarvis voice popup sheet all now use the shared `glassFinish` treatment.
- `glassFinish` now draws a **diagonal refraction sheen** across each panel, a **specular highlight along the top edge**, and a **gradient rim stroke** (bright top-left, fading around the edge) over a denser-at-the-top tint gradient — the light behaviour of thick glass.
- The backdrop is a **vibrant aurora**: large violet, blue, magenta and mint light pools slowly drift behind the panels, so the colour visibly glows through the translucent glass (this is what was missing in v1.10, where the glass finish only reached the Settings cards and navigation).
- Palette: near-black base (`GlassBase`), translucent fills (`GlassFill` / `GlassFillStrong` / `GlassFillSoft`), translucent-white strokes and highlights, brighter muted ink for readability over glass. Card corner radius increased to 26dp (small shapes 18dp) for the softer liquid look.
- Active bottom-tab pill and the send/save primary actions are tinted glass (violet/magenta with translucent alpha and a bright rim) instead of flat solid fills.

## Notes

- Visual redesign only — no behavior, tool, voice, or AI-router changes. Plain-language labels from v1.11 are kept.
- Version bumped to 1.12.0 (versionCode 13).

## Verification

- Compile-only APK workflow and unit tests are run via GitHub Actions. Device runtime testing of the installed APK is a separate manual step; see the device checklist in the release discussion.
