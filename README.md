# ELRS Telemetry View — Android GCS

A ground control station (GCS) for Android phones and tablets that shows your ExpressLRS
radio's telemetry **on a map**. No MAVLink needed: it reads the CRSF telemetry that the
**TX Backpack** broadcasts over WiFi when **Telemetry = WiFi** is selected.

> [!IMPORTANT]
> **If the backpack WiFi does not come up after selecting "Telemetry = WiFi", update the TX Backpack firmware.**
> This mode does not work on Backpack **1.5.7 and older**; the fix shipped in **1.5.8**
> (Backpack repository, commit `2c863af` "Fix Normal TLM mode wifi"). Install at least **1.5.8**,
> preferably the latest release. Confirmed working on a RadioMaster TX15 after updating.
>
> Check your version: ELRS Lua → **Backpack → Version**.
> Update: **ExpressLRS Configurator → Backpack** tab → your manufacturer and module
> (e.g. *RadioMaster TX15 2.4/900 TX*) → method **EdgeTX Passthrough** (radio connected over USB
> in "USB Serial (VCP)" mode) or WiFi.

> [!NOTE]
> **The backpack WiFi has no internet.** While the phone is connected to it, the map can only show
> tiles stored on the device. **Download your flying area before you go** (see
> [Offline maps](#offline-maps)). Everything else — telemetry, alarms, voice, logging — works
> without internet.

## Features

- **Full-screen map**: Satellite, Topographic, Street (Esri) or OpenStreetMap
- **Offline maps**: search a place, frame your flying field on the map and download it at home, without the radio
- **Aircraft icon** rotated to heading, **flight track**, **home** marker and a line to home
- **Follow mode**: on when the app starts; the map tracks the aircraft. Only the follow button turns it
  off and on again — moving or zooming the map does not
- **Artificial horizon** with compass tape
- **All telemetry on one screen**: altitude, vario, speed, distance and direction to home, GPS altitude,
  voltage, cell voltage, current, consumed mAh, power, LQ, RSSI, SNR, TX power, downlink, antenna,
  RF mode, satellites, flight mode, arm state
- **Altitude and voltage charts** (last 5 minutes)
- **Configurable alarms** with on-screen banner, voice and vibration (see [Alarms](#alarms))
- **Live goggles video straight from DJI Goggles N3 over USB** — no DJI Fly needed — side by side with the
  map at the ratio you choose, never overlapping, or as a movable, resizable window over the map;
  without goggles video the map fills the screen
  (see [Goggles video](#goggles-video-dji-goggles-n3-over-usb)); **DJI FPV Goggles V2** work too
  (see [Goggles V2](#goggles-video-dji-fpv-goggles-v2-over-usb))
- **Analog video** through an AV-to-USB capture device connected to your video receiver, shown the same
  way next to the map (see [Analog video](#analog-video-usb-capture-device))
- **Flight log (CSV)**: on by default, starts automatically when telemetry arrives
- **Flight summary**: duration, max altitude, max distance, max speed/current, min cell voltage
- Landscape, full screen, screen stays on

## Quick start

1. **Install the APK**: download the latest `ELRS-Telemetry-*.apk` from this repository's **Releases**
   and open it (allow "install unknown apps"). Requires Android 10 or newer.
2. **Download offline maps** for your flying area while you still have internet (*Offline maps* on the waiting screen).
3. On the radio, set **Link Mode = Normal** (not MAVLink).
4. ELRS Lua → **Backpack → Telemetry → WiFi**. If it already shows WiFi, set it to Off and back to WiFi.
   The backpack restarts; wait a few seconds.
5. Connect the phone/tablet to the WiFi network **`ExpressLRS TX Backpack XXXXXX`**, password **`expresslrs`**.
   When Android warns that the network has no internet, choose to **stay connected**.
6. Open the app. Until telemetry arrives, the app shows only a **Waiting for connection** screen with
   the WiFi to join, a button to open Android's WiFi settings, and ⚙ Settings. As soon as telemetry
   arrives the full ground station appears. If the link is lost later, the ground station stays visible
   with the *Telemetry lost* alarm and the last known position.

## Offline maps

The phone is on the backpack WiFi during flight, so there is no internet for map tiles.

No radio or goggles are needed for this — do it at home before the flight:

1. Open the app on a network **with internet** (home WiFi or mobile data, not the backpack WiFi).
2. On the *Waiting for connection* screen tap **Offline maps**
   (or ⚙ **Settings → Map & offline maps → Choose area on map…**).
3. Type a place name in the search box, or paste coordinates such as `37.0742, 36.2464`
   (e.g. copied from Google Maps). Then pan and zoom until your flying field fills the
   **dashed frame** — the framed area is what gets downloaded.
4. Pick the layer (Satellite, Topographic, Street) and the **detail level** (max zoom 15–18).
   The panel shows the number of tiles and the approximate size.
5. Tap **Download area**. Progress is shown in the panel; you can leave with **Done** and the
   download continues. Repeat for other fields — every downloaded area stays in the cache.

Downloads only add to the cache: nothing downloaded before is deleted, and tiles that are already
on the device are skipped. The panel shows how much of the framed area is already downloaded
("1,200 of 5,000 tiles already downloaded — 3,800 missing"); the button then reads **Download missing**,
or **Downloaded ✓** when the area is complete. So you can enlarge an area, add a neighbouring field
or raise the detail level and only the missing tiles are fetched.

Each download also includes the zoom levels from 8 upward, so a zoomed-out overview of the
area is available offline too.

Notes:
- Downloads are limited to 30,000 tiles per area; zoom in or lower the detail level for larger areas.
- The cache holds up to 2 GB and is kept for a year. Only when it grows beyond 2 GB are the oldest
  tiles removed to make room. Delete it via Android Settings › Apps ›
  ELRS Telemetry › Storage › Clear storage.
- Satellite, Topographic and Street (Esri) can be downloaded. The **OpenStreetMap** layer is
  **online only** because the OpenStreetMap tile policy forbids bulk downloads.
- If mobile data happens to be available while on the backpack WiFi, the app uses it for map tiles
  automatically. The top bar shows the source: `map: mobile data`, `map: offline cache` or `map: WiFi internet`.

## Goggles video (DJI Goggles N3 over USB)

The app shows the live video directly from **DJI Goggles N3** over a USB-C cable — no DJI Fly, no
network streaming.

1. Connect the goggles; the video opens by itself next to the map. Without goggles video the map
   fills the whole screen.
2. To connect:
   - Turn on the goggles and link them to the aircraft (live view on the goggles).
   - Connect the goggles to this phone/tablet with a **USB-C data cable** (not charge-only).
   - When Android asks which app to open for the DJI accessory, choose **ELRS Telemetry**
     (tick "always" to skip the question next time). If the app is already open it connects automatically.
3. The video appears on the right, the map on the left; they never overlap and the aircraft stays in the
   middle of the visible map. **Drag the bar between them** sideways to choose how much of the screen
   each one gets (15–85 %, default video 30 %). The position is remembered.
   **Or as a window over the map:** press the layout button on the video (next to ✕) or choose
   ⚙ Settings › Goggles video › *Video layout* › *Window over the map*. The map then keeps the whole
   screen and the video floats over it: **drag** it to move it, **pinch** it with two fingers (keeps
   the 16:9 shape) or drag the **◢ corner** to resize it. It stays between the top bar and the buttons;
   position and size are remembered. The same button docks it next to the map again.
4. When the goggles connect, the telemetry panel is hidden (the goggles' OSD already shows the
   telemetry). The **telemetry** button slides it back in from the left.

Controls:
- The **goggles** button in the bottom bar switches the video on/off (blue = on). While it is on, the
  video is shown whenever the goggles stream; when the stream ends the map takes the whole screen again.
- Top-right of the video: the **layout** button switches between *next to the map* and *window over
  the map*; **✕** = close. A closed video gives the map the whole screen and stays closed,
  even when the goggles reconnect, until the goggles button opens it again.

Telemetry still comes from the backpack WiFi, so one device does everything: WiFi for telemetry,
USB for video.

- ⚙ **Settings → Goggles video** shows the USB status and the goggles' identity, with a **Connect** button.
- If the video stops, the app resends the subscription after 3 s and reopens the USB connection after 8 s.
  The panel turns black (the last frame is never left on screen) and says what is happening.
- **Keep running in the background** (on by default) keeps video, telemetry, spoken alarms and logging
  running while the screen is off or another app is in front; use **Exit** in the notification to close the app.
- While this app uses the goggles' USB connection, DJI Fly cannot use it at the same time.
- Other goggles (Goggles 3, Goggles 2, Integra) are untested.

> [!WARNING]
> **Unofficial and experimental.** This uses the reverse-engineered N3 mobile USB protocol from the
> open-source project [DJI Unchained VOC](https://github.com/jtm2kfpv-git/DJI-Unchained-VOC)
> (Apache-2.0, based on [samuelsadok/dji_protocol](https://github.com/samuelsadok/dji_protocol)).
> Confirmed working with Goggles N3 + O4 Air Unit Lite; the original project tested N3 + O4 Air Unit Pro /
> Avata 2. A DJI firmware update may change the protocol. Never rely on it for flight safety.
> Not affiliated with DJI.

## Goggles video (DJI FPV Goggles V2 over USB)

**DJI FPV Goggles V2** (and V1) also send their live video over USB. No extra wtfos package on the
goggles is needed for the video.

1. Turn on the goggles and link them to the aircraft (live view on the goggles).
2. Connect the goggles' USB-C port to this phone/tablet. Here the phone is the USB **host**: use a
   USB-C data cable, or an **OTG adapter** if a plain USB-C to USB-C cable is not detected. On some phones
   OTG must be switched on in Android's settings first.
3. When Android asks which app to open for the USB device, choose **ELRS Telemetry**, then **allow** the
   USB access (tick "always" to skip both next time).
4. The video opens next to the map, exactly as with the N3. The goggles button, the ✕ and the divider
   work the same.

Differences to the N3:
- **No OSD in the phone video.** The goggles send the air unit's video as it is; their OSD (stock or
  MSP-OSD) is drawn on the goggles' screen only. That is why the **telemetry panel stays visible** when
  the V2 video starts.
- If the video stops, the app sends the goggles' start packet again after 3 s and reopens the USB
  connection after 8 s. DigiView users report the most stable stream in the goggles' 50 Mbps mode.

> [!WARNING]
> **Unofficial and experimental.** The V2 USB protocol (the `RMVT` start packet on USB interface 3) was
> found by [DigiView](https://github.com/fpvout/DigiView-Android) (MIT) and [fpv.wtf](https://fpv.wtf/).
> Never rely on it for flight safety. Not affiliated with DJI.

## Analog video (USB capture device)

Analog FPV video can be shown through an **AV-to-USB capture device**: a small USB video (UVC) dongle
connected to the AV output of your video receiver or analog goggles.

1. Connect the receiver's AV output to the capture device, and the capture device to this phone/tablet
   (directly or through an **OTG adapter**). As with the Goggles V2, the phone is the USB **host**.
2. When Android asks which app to open for the USB device, choose **ELRS Telemetry**.
3. The first time, Android asks for the **camera permission**. Android requires it for every USB video
   device; the app does not use the phone's own cameras. Then **allow** the USB access.
4. The video opens next to the map, as with the goggles. The goggles button, the ✕ and the divider
   work the same.

Notes:
- The app picks the largest picture the device offers, up to 1080p. Analog video is shown at 4:3.
- The telemetry panel stays visible when the video starts; the **telemetry** button slides it out.
- If the video stops, check the cables and the receiver, then press **Connect** in
  ⚙ **Settings → Goggles video**.
- Tested with a generic USB 2.0 capture device (640×480 at 25 fps). Devices that need their own
  driver or app are not UVC devices and do not work.

## Screen

| Area | Content |
|---|---|
| Top bar | Flight mode, arm state, flight time, LQ, RSSI, satellites, logging state (tap to toggle), source IP, packet rate, map source |
| Telemetry panel (left, scrolls) | Artificial horizon + compass, altitude, vario, ground speed, home distance, direction to home (arrow relative to the nose), GPS altitude; battery gauge, cell voltage, current, consumed mAh, power; SNR, TX power, downlink, antenna/RF; altitude and voltage charts; coordinates, log file, download and video status |
| Right (while the goggles stream) | Goggles video; drag the bar between map and video to resize |
| Top centre | Alarms (red) and notices — **tap to mute alarms for 2 minutes** |
| Bottom | Buttons |

Buttons (left to right): follow · map layer · reset home · clear track ·
goggles video · telemetry panel (slides in/out from the left) · flight summary · settings

- **Altitude**: barometric altitude if the FC sends it (zeroed at arming), otherwise GPS altitude minus home altitude.
- **Home**: taken automatically at the first GPS fix with 6 or more satellites.
- **Arm state**: Betaflight/INAV append `*` to the flight mode while disarmed. Flight controllers that
  don't do this show "ARM ?", and flight time runs while telemetry is received.
- Values turn grey when they stop updating. The timeout adapts to the **telemetry ratio**: at 1:2–1:8
  each sensor arrives several times a second (timeout 3 s); at 1:32 and lower the sensors share very
  little bandwidth and each may arrive only every few seconds, so the timeout grows with the observed
  interval (up to 20 s). For a lively display use 1:2–1:8 if your link budget allows it.

## Alarms

Every alarm can be switched on/off and has an adjustable threshold in ⚙ **Settings → Alarms**.
An active alarm turns the related value red, shows a red banner, is spoken (on-device TTS, no
internet needed) and vibrates. It repeats at the configured interval (default 15 s).

| Alarm | Default | Triggers when |
|---|---|---|
| Low cell voltage | **on**, 3.50 V | cell voltage < threshold |
| Low battery capacity | **on**, 20 % | remaining % < threshold (only if the FC reports it) |
| Low link quality | **on**, 50 % | LQ < threshold |
| Low RSSI | off, −100 dBm | best antenna RSSI < threshold |
| Telemetry lost | **on**, 3 s | no telemetry for longer than the threshold |
| Minimum altitude | off, 20 m | altitude < threshold, after having been above it in flight |
| Maximum altitude | **on**, 120 m | altitude > threshold |
| Minimum speed | off, 25 km/h | ground speed < threshold, after having been above it in flight |
| Maximum speed | off, 150 km/h | ground speed > threshold |
| Maximum distance | off, 1000 m | distance from home > threshold |
| Low GPS satellites | **on**, 6 | satellites < threshold |

- A small hysteresis band prevents alarms from flickering around the threshold.
- Minimum altitude and minimum speed **arm only after the value has been above the threshold** during
  the current flight, so they stay quiet on the ground and reset when you disarm.
- **Reset alarms** in the settings screen restores the defaults.

## Flight log

Logs are written to **Downloads / ELRS-Telemetry** as `flight_YYYYMMDD_HHMMSS.csv` (no storage
permission needed). Open them with a file manager or import them into a spreadsheet.

- Logging starts **automatically** when telemetry arrives; the file is closed after 30 s without data
  and a new file is opened when data resumes.
- Tap **REC** in the top bar to stop/start logging manually.
- Columns: time, lat, lon, GPS/relative/baro altitude, vario, speed, heading, satellites,
  pitch/roll/yaw, voltage, cell voltage, current, mAh, remaining %, power, RSSI 1/2, LQ, SNR,
  TX power, downlink RSSI/LQ, flight mode, home distance, home bearing, active alarms.

## Default settings

| Setting | Default |
|---|---|
| Map layer | Satellite |
| Offline detail level | zoom 17 |
| Automatic logging | on |
| Log rate | 5 Hz (1 / 2 / 5 / 10 Hz) |
| Spoken alarms | on |
| Vibrate on alarm | on |
| Alarm repeat interval | 15 s |
| UDP port | 14550 |
| Goggles video | opens when the goggles connect, 30 % of the width |
| Keep running in the background | on |

**Settings → Show raw UDP data** shows incoming packets for troubleshooting.

## Updates

Download the APK from the [latest release](https://github.com/savas8008/elrs-telemetry-view/releases/latest).
From version 1.1 the app updates itself: when internet is available it checks the GitHub releases
(at most every 6 hours) and, if a newer version exists, asks to install it — never while flying.
The APK is downloaded and handed to Android's installer, which only accepts it if it is signed with
the same key as the installed app. The first time, Android asks to allow **Install unknown apps**
for ELRS Telemetry. ⚙ **Settings › Updates**: automatic check on/off, **Check now**.

Builds before v1.0 were signed with temporary keys: uninstall such a build once before installing v1.0+.

## Troubleshooting

| Symptom | Fix |
|---|---|
| Backpack WiFi network does not appear | Backpack firmware must be 1.5.8+ (see the note at the top). Set Telemetry Off → WiFi and wait a few seconds. |
| "Waiting for telemetry" | Is the device connected to the backpack WiFi? Android may have dropped it ("stay connected"). |
| WiFi keeps disconnecting and reconnecting | See [WiFi keeps dropping](#wifi-keeps-dropping) below. |
| "Receiving MAVLink" | Set Link Mode to **Normal** on the radio. |
| Map is empty/grey | The area was not downloaded. Download it before connecting to the backpack WiFi. |
| No position | Is GPS enabled on the aircraft with GPS telemetry, with enough satellites? |
| No voice | Install/enable an English voice in Android's text-to-speech settings. |
| No goggles video | Goggles linked to the aircraft? Data cable (not charge-only)? Choose ELRS Telemetry when Android asks; check ⚙ Settings → Goggles video → Status, then **Connect**. Close DJI Fly so it does not hold the USB connection. |
| No video from a capture device | Is it a UVC device (works on a computer without installing anything)? Camera permission allowed (Android Settings › Apps › ELRS Telemetry › Permissions)? Check ⚙ Settings → Goggles video → Status, then **Connect**. |

### Video connection log

If the Goggles V2 or capture device video does not start, a log helps when you report the problem.
The app writes short connection messages (device name, connection steps, errors) to Android's
system log. They stay on your device; the app does not send them anywhere.

To add them to a problem report: ⚙ **Settings → Goggles video → Copy video log**, then paste the text
into your report or message. It starts with the app version, Android version and phone model, and you
can read it before sending. With USB debugging on, `adb logcat -s V2Usb Uvc` shows the same messages
on a computer.

### WiFi keeps dropping

The backpack has no internet and answers Android's internet check with a redirect to its own web
page, so Android treats it as a "sign-in" (captive portal) network without internet. Some phones then
leave it or switch to mobile data / another saved WiFi. The app already asks Android to keep the
network, keeps the WiFi radio out of power saving and re-binds automatically after a drop. On the phone:

1. When connecting, choose **Stay connected / Keep WiFi connection** ("Yes, don't ask again") on the
   *no internet* prompt. If a **Sign in to network** notification appears, open it and pick
   **Use this network as is**.
2. Turn off automatic switching for poor WiFi: *Switch to mobile data automatically* / *Adaptive Wi-Fi* /
   *Intelligent Wi-Fi* (Samsung: Settings › Connections › Wi-Fi › ⋮ › Intelligent Wi-Fi;
   Xiaomi: *Wi-Fi assistant*). Names differ by brand.
3. Forget (or turn off auto-connect for) other saved WiFi networks in range of the flying field.
4. Exclude the app from battery optimisation (Android Settings › Apps › ELRS Telemetry › Battery › Unrestricted).

The top bar shows `drops N/M` once something happens: **N** = times the WiFi itself was lost,
**M** = telemetry pauses longer than 3 s. Pauses without WiFi drops point to the radio/backpack side
(range, telemetry ratio, backpack), not the phone.

## Technical details (verified against the source code)

- **ELRS TX 3.5.0+**: the `Off;ESPNOW;WiFi` Lua option and forwarding CRSF telemetry to the backpack
  (`devBackpack.cpp`, `sendCRSFTelemetryToBackpack`). No CRSF is forwarded when Link Mode is MAVLink.
- **Backpack 1.5.8+**: selecting WiFi stores the setting and reboots the backpack, which starts WiFi as an
  access point (or joins a configured home network) and sends every CRSF frame inside MSP v2
  (`$X<`, function `0x0011`) as a **UDP broadcast** to port **14550**.
- Network name `ExpressLRS TX Backpack XXXXXX` (XXXXXX = last 3 bytes of the bind-phrase UID), password
  `expresslrs`, backpack IP `10.0.0.1`.

## Building

- **GitHub Actions**: every push to `main` runs the tests, builds the APK, renders screenshots and
  publishes them to **Releases**.
- **Android Studio**: open the folder and press ▶ Run.
- Tests: `./gradlew testDebugUnitTest` (the goggles video pipeline test pushes a real H.264 stream through
  the USB framing and decodes the result with ffmpeg; it is skipped if ffmpeg is not installed)

## Code layout

| File | Purpose |
|---|---|
| `CrsfParser.java` | CRSF frame scanning, CRC8 (0xD5), telemetry decoding |
| `TelemetryState.java` | Latest values, home position, distance/bearing |
| `AlarmSet.java` | Threshold alarms with hysteresis and arm-after-crossing logic |
| `FlightStats.java` | Flight time, min/max values, chart history |
| `FlightLogger.java` | CSV logging (MediaStore → Downloads) |
| `Updater.java` | In-app updates from GitHub releases (check, download, package installer) |
| `GcsMap.java`, `PlaneOverlay.java` | osmdroid map, layers, offline downloads, track, aircraft/home drawing |
| `OfflineMapPlanner.java` | offline map screen: place search, download frame, layer/detail choice, progress |
| `NetRouter.java` | Binds telemetry to WiFi and routes map traffic to mobile data when available |
| `HorizonView.java`, `BatteryView.java`, `SparklineView.java` | Instruments |
| `Alerts.java` | Spoken alarms and vibration |
| `VideoPanel.java` | MediaCodec decoding of the goggles video onto a TextureView; Connect overlay |
| `VideoWindow.java` | Floating video window: drag to move, corner handle to resize, FULL/✕ buttons |
| `n3/*.java` | Goggles N3 USB video: logiclink decoder, H.264 access-unit assembler, subscription packets, USB accessory session (adapted from DJI Unchained VOC, Apache-2.0) |
| `goggles/*.java` | One interface for every USB video source; status and controls go to the one that is streaming or plugged in; "Copy video log" |
| `v2/V2UsbLink.java` | Goggles V2 USB video: USB permission, `RMVT` start packet, read thread, stall watchdog |
| `uvc/UvcLink.java` | USB capture devices (UVC) through the UVCAndroid library: permissions, video mode choice, drawing into the video panel |
| `TelemetryService.java` | Foreground service that keeps the app running while another app is in front |
| `SettingsDialog.java` | Settings screen |
| `MainActivity.java` | UDP receiver and GCS screen |
| `tools/icons.py` | Generates the app's line-icon set and launcher icon (`res/drawable/ic_*.xml`); edit the generator, not the XML |

## Third-party code and licences

- `app/src/main/java/com/elrstelemetri/n3/` is adapted from
  [DJI Unchained VOC](https://github.com/jtm2kfpv-git/DJI-Unchained-VOC), Copyright 2026 JTM2k FPV,
  Apache License 2.0 — see [NOTICE](NOTICE) and [LICENSE-APACHE-2.0.txt](LICENSE-APACHE-2.0.txt).
- [osmdroid](https://github.com/osmdroid/osmdroid), Apache License 2.0.
- [UVCAndroid](https://github.com/shiyinghan/UVCAndroid) (USB capture devices, includes libuvc and
  libusb), Apache License 2.0.
- The Goggles V2 USB protocol follows [DigiView-Android](https://github.com/fpvout/DigiView-Android) (MIT)
  and [fpv.wtf](https://fpv.wtf/); no code is copied — see [NOTICE](NOTICE).

## Map data

Map library: [osmdroid](https://github.com/osmdroid/osmdroid) (Apache 2.0).
Satellite imagery © Esri, Maxar, Earthstar Geographics; topographic and street maps © Esri and
contributors; OpenStreetMap © OpenStreetMap contributors. Tile servers have their own terms of use;
this app is meant for personal, low-volume use and limits the size of offline downloads.
