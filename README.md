<p align="center"><img src="app/src/main/res/drawable-xhdpi/banner.png" width="480" alt="NVR Viewer"></p>

# NVR Viewer for Android TV

**English** · [Slovensky](README.sk.md)

A simple Android TV app that shows **4 IP cameras in a 2×2 grid**.
It works with any RTSP stream: Reolink NVR, Hikvision, Dahua, standalone IP cameras and more.

The interface follows the TV's language: English, Slovak, Czech, German, Polish, Hungarian, French, Spanish and Italian (English for any other language).

## Download

👉 **[Latest APK in Releases](../../releases/latest)** – file `NVR-TV-Viewer.apk`

## Controls

| Button | Action |
|---|---|
| Arrows | select a camera (blue frame) |
| **OK** | show the selected camera full screen in full resolution (main stream) |
| **OK** or **Back** | return to the grid |
| **Hold OK** or **Menu** | stream settings |

The grid uses the **sub stream** (lower resolution) so the TV can handle 4 cameras at once.
Full screen uses the **main stream**, and the other cameras pause in the meantime.
If the connection drops, the stream reconnects automatically.

## Installing on a TV

1. Download `NVR-TV-Viewer.apk` and copy it to a USB stick, or send it to the TV with the *Send Files to TV* app.
2. On the TV, open the APK with a file manager (e.g. *File Commander*, *X-plore*).
3. Allow installing from unknown sources for that file manager.
4. On first launch, enter your stream addresses.

## Stream settings

Each camera has two fields: **Main** and **Sub**. When you type into one, the other is filled in automatically
(with the ending switched between `main` and `sub`), so you only need to check it.

### Reolink NVR

First enable RTSP on the NVR: *Settings → Network → Advanced → Port Settings → RTSP*.

```
rtsp://USER:PASSWORD@NVR_IP:554/Preview_01_main
rtsp://USER:PASSWORD@NVR_IP:554/Preview_01_sub
```

For the other cameras change the channel number: `Preview_02_…`, `Preview_03_…`, `Preview_04_…`.
Cameras plugged into the NVR's PoE ports don't have their own IP address on your network, so you always use the NVR's IP address.

### Other brands (examples)

```
Hikvision:  rtsp://user:password@IP:554/Streaming/Channels/101   (sub: 102)
Dahua:      rtsp://user:password@IP:554/cam/realmonitor?channel=1&subtype=0   (sub: subtype=1)
```

> Login details are stored only on the TV. Don't expose the RTSP port to the internet.

## Building from source

Every push to the `main` branch builds the APK automatically with GitHub Actions and publishes it in Releases.
Locally: open the project in Android Studio, or run `gradle assembleRelease` (Gradle 8.9, JDK 17).

## License

© 2026 David Martinko

This program is free software under the **GNU General Public License v3.0** – see [LICENSE](LICENSE).

The app uses **LibVLC** © VideoLAN (LGPL 2.1) and **AndroidX** libraries (Apache 2.0) –
details in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
