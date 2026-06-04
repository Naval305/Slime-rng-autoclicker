# Auto Hold

Minimal Android 9/10/16 accessibility touch-hold app for one required hold
coordinate, two optional reset-window tap coordinates, and an optional
15-minute Roblox leave/rejoin reset cycle with favorite-button restart taps.

Test targets:

- Acer One T4-82L tablet on Android 10 / API 29.
- Asus Zenfone Max Pro M1 phone on Android 9 / API 28.
- iQOO 12 (`I2220`) phone on Android 16 / API 36.

## What It Does

The setup screen saves one required absolute landscape hold location and two
optional single-tap locations:

- `HOLD`: the button that remains held for firing.
- `TAP 1`: optional position for accepting a friend request.
- `TAP 2`: optional position for reconnecting after a network error.
- `RESET`: optional 15-minute leave/rejoin cycle for low-RAM devices.
- `LOOK DOWN`: optional swipe-down start point used before holding resumes after reset.
- `FAV 1` through `FAV 5`: optional Roblox favorite/start positions used after leaving.
- `MENU`: Roblox menu button for the reset cycle.
- `LEAVE`: first Roblox leave button for the reset cycle.
- `CONFIRM`: second leave confirmation button for the reset cycle.

Each optional tap has its own `ON` switch. Coordinates may be left unused
while their switch is off.

`RESET` has its own `ON` switch. Keep it off on the iQOO unless needed. When
`RESET` is off, `MENU`, `LEAVE`, `CONFIRM`, and the favorite coordinates may
be left blank and the app keeps the existing hold behavior.

The Quick Settings tile is the start/stop control. When started, the shade closes,
the app waits 5 seconds, optionally swipes down from the saved `LOOK DOWN`
coordinate, then an enabled Android Accessibility Service injects a single-finger
touch at the saved hold coordinate.

The touch cycle is:

```text
hold for about 59.9 seconds
release for 3 seconds, tapping enabled optional positions once
hold again for about 59.9 seconds
repeat until stopped
```

Android limits the length of a single accessibility gesture. The 3-second
release ensures a fresh press is created about once per minute if a hold ever
stops being recognized.

Enabled optional taps run unconditionally during every 3-second release
window, approximately once per minute. If both are enabled, `TAP 1` is sent
first and `TAP 2` follows shortly after it. The app does not detect whether a
friend request or reconnect dialog is actually present, so an enabled tap will
touch whatever is currently at that coordinate.

When `RESET` is on, the app also runs this fixed cycle:

```text
hold normally for 15 minutes
release the hold
tap MENU
wait 5 seconds
tap LEAVE
wait 5 seconds
tap CONFIRM
wait 30 seconds
tap configured favorite positions in order, 15 seconds apart
wait 60 seconds
resume normal holding
repeat until stopped
```

During this reset sequence, `TAP 1` and `TAP 2` do not run. `MENU`, `LEAVE`,
`CONFIRM`, and configured favorites are unconditional coordinate taps, so they
will tap whatever is at those saved screen positions. Blank favorites are
skipped and do not consume a 15-second interval. If `LOOK DOWN` is configured,
the app swipes down before holding starts and before holding resumes after each
reset. Manual stop from Quick Settings cancels the active hold, optional taps,
pending re-hold, favorite taps, and the reset sequence.

The Acer tablet cancels a perfectly motionless injected hold, so each held
gesture moves back and forth by only one pixel over its entire 59.9-second
duration. This behaves as a continuous press at the target location and is
also used on the Android 9 phone build.

The app does not detect Roblox, inspect the foreground app, read screen
content, click repeatedly, use root, or keep a polling loop running. It holds
wherever the saved coordinate is visible when the 5-second delay ends.

## Build

Install Java 17 and Android SDK Platform 29, then run:

```powershell
.\gradlew.bat assembleDebug
```

## Install

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Device Setup

1. Open Auto Hold in landscape.
2. Enter the `HOLD` X and Y coordinates for that device.
3. Enter `TAP 1` and/or `TAP 2` coordinates and turn on only the optional taps needed.
4. For low-RAM devices only, enter `MENU`, `LEAVE`, `CONFIRM`, and any needed `FAV` coordinates, then turn `RESET` on.
5. Tap SAVE.
6. Open Android Settings > Accessibility.
7. Enable Auto Hold.
8. Add the Auto Hold tile to Quick Settings.
9. Open Roblox and enter the game in landscape.
10. Tap the tile; holding starts after 5 seconds.
11. Tap the tile again to stop.

The tablet and phone use separate local saved coordinates. Set the coordinate
individually on each device because their landscape screen sizes and Roblox UI
positions can differ.

The iQOO 12 was validated with the same APK and does not require a separate
build. Leave `RESET` off there unless Roblox starts leaking enough memory to
need the periodic leave/rejoin cycle.

## Source Map

- `MainActivity.kt`: saves the hold coordinate, optional tap settings, and reset settings.
- `HoldTileService.kt`: handles the Quick Settings start/stop tile.
- `StartHoldActivity.kt`: collapses Quick Settings and waits 5 seconds.
- `HoldAccessibilityService.kt`: injects the held touch, optional gap taps, and optional reset cycle.

## Manual Reset Test

No device was connected when the reset cycle was added. Manual test later:

1. Save real Roblox `HOLD`, `MENU`, `LEAVE`, `CONFIRM`, and at least one `FAV` coordinate.
2. Turn `RESET` on and tap SAVE.
3. Start Auto Hold from Quick Settings.
4. Confirm normal hold works.
5. Wait 15 minutes.
6. Confirm the app taps menu, taps leave, taps confirm, waits 30 seconds, taps configured favorites 15 seconds apart, then resumes holding 60 seconds after the last favorite tap.
7. Confirm Quick Settings stop cancels everything immediately.

Edit source files under `app/src/main`; files under `app/bin` are generated
copies and are not used as the source of the APK.
