# Changelog

## 1.35 — 2026-12-09
- Add an 8 ms vibration on touch key-down and physical key actions.
- Keep D-pad/stick navigation silent to the vibration motor.
- Respect Android touch-feedback settings and tolerate missing vibrator hardware.
- Include the earlier game-screen status-bar removal.


## 1.34 — 2026-12-04
- Remove the remote-keyboard status strip from the editor/game display.
- Use a zero-height, non-touchable IME anchor with no content/visible inset while the overlay keyboard is active.
- Keep normal keyboard height/insets if overlay creation fails.

## 1.33 — local shortcut correction
- Matching signed silent helpers send a signature-protected pulse request after a focus command, including commands for the already-focused display.
- Retain global focus polling for other focus changes, independent of ordinary accessibility activity.
- Border-only display capture confirms visible blue rendering; normal shortcut confirmation pending.
- Device Wayfinder HOME+L1/R1/R3 bindings restored to silent helpers; focus_lock and focus_sticky disabled without launching activities or injecting input.

## 1.31 — local render correction
- Use an accessibility window context for the target display.
- Start frame-driven rendering from attachment instead of relying on a layout callback registered after attachment.
- Expose pulse request/frame/error diagnostics; preserve nonfocusable, nontouchable overlays.
- Visible focus-switch confirmation pending.

## 1.30 — local
- Correct the 1.29 regression where both displays report focused application windows.
- Read InputDispatcher's global focused display through a fixed, read-only AYN firmware query on a background worker.
- Keep stability filtering and add service-dump diagnostics; no input or focus changes are sent.

## 1.29 — superseded
- Separate focus-border targeting from guide/touch accessibility activity.
- Ignore ambiguous application focus and transient changes; require 250 ms stability.
- Establish a silent baseline on service start and re-enable.
- Host regression checks cover idle, rapid alternation, uncertainty and genuine swaps. Device validation is pending.

## 1.28 — 2026-11-25
- Independent Blue Focus Border preference/update loop and firmware focus observers.
- Start the 1.1-second border animation after layout; remove the window after fading.
- Persistent corner dots remain removed.

## Earlier keyboard milestones
- 1.26: top-only split thumb layout with dual Space keys; normal bottom layout.
- 1.25: synchronous touch feedback and enlarged character previews; separate touch/controller highlight state.
- 1.16: Caps Lock remains consistent after numbers and punctuation.
- 1.11–1.13: distinct local action cues, quiet navigation and clearer Space sound.
- 1.4: opposite-screen keyboard routing.

Public repository preparation removes private signing paths/history, updates permission descriptions to the implemented behavior and supplies a portable build script. No device settings are changed by repository preparation.
