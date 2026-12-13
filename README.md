<img src="assets/icon.svg" width="64" height="64" alt="">

# hatv

A headless link handler for Android TV 8.0 and later. It has no launcher
entry, service, permissions or network access.

## Home Assistant

Pass a package name such as `org.example.player` as the Android TV Remote
`remote.turn_on` activity. The integration sends
`market://launch?id=org.example.player`. You can also pass
`hatv://launch/org.example.player` directly. Both forms look for a TV
launcher first, then a regular launcher in the same package.

For live TV, use one of the activities below. If iPlayer is already playing,
switching channels directly can leave a grey screen. Send HOME first and
wait for the launcher to appear. One second worked on the test Chromecast.
Allow more time when waking the device from standby.

| Activity | Channel |
| --- | --- |
| `hatv://iplayer/live/bbc_one` | BBC One London |
| `hatv://iplayer/live/bbc_two` | BBC Two England |
| `hatv://iplayer/live/bbc_news` | BBC News |
| `hatv://iplayer/live/bbc_parliament` | BBC Parliament |

For a specific episode, use `hatv://iplayer/episode/<id>`. Copy the eight
lowercase letters or digits immediately after `/iplayer/episode/` in the BBC
episode URL. For example, `hatv://iplayer/episode/m0035b6r` opens University
Challenge (SOAS v Emmanuel College, Cambridge). iPlayer may show a trailer
before playback. The link stays on that episode. Series pages and automatic
selection of the latest episode are unsupported.

hatv sends playback links directly to `bbc.iplayer.android`.
Playback depends on iPlayer setup and availability. Other channels and
arbitrary URLs are unsupported.

Any app can send these links. Invalid requests and missing apps are ignored.
If another app handles the same market link, use the explicit `hatv` scheme.

## Build and install

Use JDK 17, Android SDK platform 36 and build tools 36.0.0. Set
`ANDROID_HOME` to the SDK directory. With a device connected via ADB,
run the following for a development install.

```sh
./gradlew installDebug
adb shell am start -a android.intent.action.VIEW -c android.intent.category.BROWSABLE -d hatv://launch/org.example.player
```

Replace the example package with an installed app. For a release, run
`./gradlew assembleRelease` and sign
`build/outputs/apk/release/hatv-release-unsigned.apk` with the SDK's
`apksigner` before installing with `adb install -r`. Keep the keystore
outside the checkout and back it up securely. Updates require the original
signing key, so a debug build cannot update a release install.

Created in [styal](https://github.com/incognitojam/styal).
