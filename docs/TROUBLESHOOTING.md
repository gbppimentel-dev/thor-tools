# Troubleshooting

- **No blue border:** check the app's accessibility service and Blue Focus Border switch. The current pulse preference is independent of the removed dots. Firmware must expose the expected focus setting/signals.
- **Border repeats:** report firmware, focus mode and reproduction steps. Normal polling should not replay an unchanged display.
- **Wrong keyboard:** select Compact Keyboard explicitly, or select standalone Thor Keyboard if installed. Installing an APK never changes Android's IME selection by itself.
- **Keyboard cannot move screens:** check overlay access and the accessibility host; fallbacks can stay on the editor screen.
- **A dashboard app shortcut fails:** it may target an optional package not installed on your device. Quiet focus helpers are built separately under `helpers/`.
- **Guide behavior does not pause a game:** the helper is scoped to the documented RetroArch/guide arrangement and is not general process suspension.
- **Install update fails:** Android requires the same package/signature. A newly generated debug key differs from an existing production/local key.

No persistent side dots are implemented in the current version. Do not enable unrelated services or change global Android animations merely to troubleshoot this app.
