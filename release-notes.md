**Download the `ELRS-Telemetry-v….apk` file below and install it on your Android phone or tablet (Android 10+).**

Ground station for ExpressLRS telemetry: the radio's TX Backpack (firmware 1.5.8+, *Telemetry = WiFi*)
sends the telemetry over WiFi; DJI Goggles N3 video comes in over USB-C. See the
[README](https://github.com/savas8008/elrs-telemetry-view#readme) for setup.

### Upgrading from an earlier test build
Earlier test builds were signed with a temporary key. **Uninstall the old app once** before installing
this version (Android shows "App not installed" otherwise). From this version on, new releases
install as normal updates and keep your settings.

### New in 1.8
- **Video as a window over the map**: a second video layout. The map keeps the whole screen and the
  video floats over it: **drag** the video to move it, **pinch** it with two fingers or drag its **◢ corner**
  to resize it. Position and size are remembered. The layout button on the video (next to ✕) switches
  between *next to the map* and *window*; the choice is also in ⚙ Settings › Goggles video › Video layout.
  The side-by-side layout with the divider stays as it was.

### New in 1.7
- **DJI FPV Goggles V2 video over USB** (experimental): plug the goggles in (OTG adapter if needed),
  choose ELRS Telemetry and allow the USB access; the video opens next to the map like the N3 video.
  The V2 video has no OSD, so the telemetry panel stays visible. Protocol found by DigiView / fpv.wtf.
- **Analog video from an AV-to-USB capture device**: connect it to your video receiver and the phone,
  choose ELRS Telemetry and allow the camera permission (Android requires it for USB video devices)
  and the USB access; the video opens next to the map.
- **Copy video log** in Settings → Goggles video: copies the Goggles V2 and capture device connection
  messages, to paste into a problem report.

### New in 1.6
- Follow mode is switched only with the follow button. Moving or zooming the map no longer turns it
  off; it is on when the app starts.

### New in 1.5
- **Video and map side by side**: they never overlap and the aircraft stays in the middle of the visible
  map. Drag the bar between them to choose the ratio (remembered). The video opens by itself when the
  goggles connect; without goggles video, or after closing the video, the map fills the whole screen.
- **One telemetry panel** on the left instead of two; it is hidden when the goggles connect (the goggles'
  OSD shows the telemetry) and the telemetry button slides it in from the left.
- Fix: the "Receiving MAVLink — set Link Mode = Normal" notice appeared during flights although CRSF
  telemetry was arriving. It now appears only when MAVLink arrives and no CRSF telemetry does.
- Follow mode: on at the first GPS fix; taps and two-finger zooming on the map no longer turn it off.

### New in 1.4
- Fix: after using the offline map screen, the map did not follow the aircraft any more until the
  follow button was pressed. Follow mode is now restored when the offline map screen is closed.

### New in 1.3
- Offline maps: the panel shows how much of the framed area is already downloaded. Downloading again
  fetches only the missing tiles (**Download missing**); earlier downloads are never deleted.

### New in 1.2
- Settings: the keyboard shows **Done** for every value; it closes the keyboard instead of jumping
  through all the other inputs.

### New in 1.1
- **In-app updates**: the app checks GitHub for new versions when internet is available and offers
  to install them (never during a flight). Android asks once to allow "Install unknown apps" for
  ELRS Telemetry. ⚙ Settings › Updates › *Check now* checks manually.
- Install 1.1 manually once; later versions can be installed from inside the app.

### Highlights
- Live map with aircraft, track and home; attitude, altitude, speed, battery and link panels
- Alarms (altitude, speed, battery, link quality, telemetry lost) with voice and vibration
- Offline maps: search a place, frame your flying field and download it at home
- DJI Goggles N3 video over USB next to the map (drag the bar between them to set the ratio)
- Flight log (CSV), works in the background with the screen off
- Smooth display at every telemetry ratio (1:2 … 1:128)

Experimental, unofficial software — never rely on it for flight safety.
