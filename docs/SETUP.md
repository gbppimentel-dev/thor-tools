# Thor Tools setup

## Focus border

Enable Thor Tools in Android Accessibility settings, then turn on **Blue Focus Border**. It uses its own `focus_border_pulse` preference; the legacy shared dot/indicator preference is ignored. The blue pulse lasts about 1.1 seconds after the overlay is laid out, then its window is removed. No persistent dots or corner marks remain. No app-content or guide failure should prevent the independent pulse loop from checking focus.

The helper reads AYN firmware's `screen_focus_lock` (1 top, 2 bottom, 0 automatic) and observes `focus_change` as an update signal. In automatic mode, the border reads InputDispatcher's global `FocusedDisplayId` through AYN's privileged firmware bridge using a fixed read-only query. Each screen can report its own focused window, so per-display accessibility focus flags are unsuitable. The read runs off the UI thread and never writes focus or injects input. Unsupported/missing readings keep the previous confirmed target without flashing. A new target must remain stable for at least 250 ms (sampled every 500 ms); connecting or re-enabling the service establishes a silent baseline.

## Bundled keyboard

Enable/select **Compact Keyboard** in Android and allow an overlay for typing on the other screen. Thor Tools' accessibility service can host a trusted accessibility overlay when enabled. For keyboard-only use, choose [the standalone project](https://github.com/gbppimentel-dev/thor-keyboard) instead.

## Wayfinder

[Wayfinder](https://github.com/Thor-Wayfinder/thor-wayfinder) remains responsible for its own screen movement, controller focus, custom combos and keyboard/trackpad deck. Thor Tools does not replace its source or app. Shortcut examples in the dashboard describe the original user's configuration, not universal Wayfinder defaults.

Two optional original quiet focus helpers are supplied under `helpers/`. Build/install each separately if using the dashboard's focus shortcuts or a Wayfinder binding that launches them:

```sh
python3 helpers/controller-focus/build.py
python3 helpers/controller-focus-toggle/build.py
```

The fixed helper chooses top/bottom from the display where it is launched and writes the firmware focus-lock setting through AYN's PServer binder. The toggle switches between locked and automatic focus. These are firmware-specific helpers, not general Android commands; they do not expose an arbitrary command input.

## Guide pause

Keep it off unless needed. The supported arrangement is RetroArch (`com.retroarch.aarch64`) on top and a supported guide/Thor Tools companion on bottom. It works through focus/overlay behavior and does not freeze another process. It is not a universal pause mechanism for GameNative or other emulators.

Installing or building these projects does not automatically change your selected keyboard or Wayfinder bindings.

### Silent helper pulse requests

Helper version 1.1 sends an explicit pulse request after each successful focus command, even if the display was already selected. Thor Tools 1.33 accepts these requests only from packages holding its signature-level `dev.gbppimentel.thortools.permission.FOCUS_PULSE` permission. Sign Thor Tools and both helpers with the same certificate. Automatic global-focus monitoring remains independent of the helper route.
