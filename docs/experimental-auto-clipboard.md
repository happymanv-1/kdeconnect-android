# Experimental automatic clipboard handoff

This branch adds an opt-in Accessibility service that looks for accessibility click events whose labels match a known Copy command. When a match is found, it asks KDE Connect's existing `ClipboardFloatingActivity` to take focus briefly and use the existing clipboard listener/network path.

## Enable it on Android

1. Install the debug APK built from this branch.
2. Open Android Settings → Accessibility → Installed apps (wording may differ by device).
3. Enable **KDE Connect automatic clipboard**.
4. Open Settings → Apps → Special access → **Appear on top / Display over other apps** and allow KDE Connect. Android may require this permission for the brief background activity handoff.
5. In KDE Connect, make sure Clipboard sync is enabled for the paired desktop.
6. In the Clipboard sync plugin settings, enable **Skip sensitive clipboard sync** for a safer default when apps mark copied content as sensitive.

Disable the Accessibility service at any time from Android's Accessibility settings. Disabling it stops the automatic trigger; the normal manual Send Clipboard action remains available.

## Build locally

From the repository root:

```bash
./gradlew --no-daemon assembleDebug
```

The debug build uses the existing `.debug` application ID suffix, so it can be installed alongside the store/F-Droid build. The Android 17 platform package is `platforms;android-37.0` (preview channel). The APK is written under `build/outputs/apk/debug/`.

## Diagnostics

The service deliberately does not log event text or clipboard content. It logs package/class metadata and the number of labels for click events, plus a clear message when a Copy label is recognized:

```bash
adb logcat -s KdeConnectAutoClipboard:V
```

## Current limitations

- The detector uses exact normalized action labels (not arbitrary text beginning with Copy) and recognizes a small set of Copy labels (English, Arabic, Russian, German, French, Spanish, and Dutch). Other localizations can be added after observing the UI wording.
- Some apps and system selection toolbars do not expose their Copy action as a click event. Those cases will not trigger automatic sending yet.
- Android can reject a background activity launch even when the service detects Copy. The log will show whether the handoff was requested or rejected.
- This is an experimental personal-build feature. It has not yet been validated on Samsung Android 17 hardware; device testing is required before calling it reliable.
- The service is separate from KDE Connect's existing remote-input Accessibility service and requests no window-content retrieval or gesture capability.

## Android 17 handoff regression changes

- Copy events are coalesced over 180 ms rather than dropping every event for 900 ms. The service cancels pending callbacks on interrupt or destruction.
- The handoff has its own task and does not clear KDE Connect's main task. It reads only while focused, retries unavailable reads at most three times, and finishes within approximately 1.2 seconds if focus or clipboard access is unavailable.
- ClipboardManager is initialized synchronously, and the read reports whether clipboard contents were available. A completed read is not proof of desktop delivery.
- Logs distinguish detection, activity request, focus, completed read and timeout; no copied content is logged.
- This does not add Shizuku, grant hidden permissions, or guarantee background clipboard access on Android 17. Some apps do not expose a Copy accessibility event. Manual Send Clipboard remains available.

Test using non-sensitive text in several apps, English and Arabic Copy labels, two consecutive copies, desktop-to-phone sync, and an open KDE Connect screen. Disable the accessibility service and verify no automatic handoff is triggered. Check the device's clipboard privacy settings before using real data.
