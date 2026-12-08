# Architecture

| Component | Responsibility |
| --- | --- |
| `MainActivity` | Dashboard, explicit keyboard setup, height preference, focus-border switch and reference |
| `GuideFocusService` | Independent focus-pulse loop, firmware setting observers, optional guide gate and accessibility overlay host |
| `KeyboardBase` | IME connection, display overlays, layouts, character actions and window lifecycle |
| `CompactKeyboard` | Controller selection, Shift/Caps, badges, sound routing and top-only split selection |
| `ImmediateKeyView` | Synchronous touch gestures, preview drawing, cancellation, long-press and Delete repeat |
| `ControllerHints` | Vector controller badges and key symbols |
| `KeyboardSounds` | Short bundled WAV cues on Android's sonification stream |

The keyboard remains an Android `InputMethodService` attached to the editor. Its interactive panel can be rendered through an overlay on display 0 or 4. An empty, zero-height anchor remains in the system IME window; it reserves no game/editor space and has no touch region. The input connection still targets the original editor. Failed overlays fall back to the editor screen.

The focus border has its own polling runnable and direct focus observers. It does not share the old dot flag or depend on guide-pause content processing. `FocusBorderTracker` separates border state from guide/touch `lastDisplay`. It requires a stable target for 250 ms, rejects missing/unsupported global focused-display readings, and establishes a silent initial baseline. Animation cleanup retains the last display ID so polling does not repeatedly flash an unchanged screen.

InputDispatcher focus is read on a dedicated worker using the fixed AYN bridge query; no accessibility active-window or per-display focused-window heuristic chooses the border target.

The standalone keyboard repository extracts the keyboard classes, replaces the guide service reference with a minimal overlay host, and adds its own setup activity/package. It does not implement a focus border or RetroArch integration.
