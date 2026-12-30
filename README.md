# Music Player Plus

An unofficial copy of [Fossify Music Player](https://github.com/FossifyOrg/Music-Player) that adds **Recently played** and **Most played** lists. Works offline, and the play history stays on your phone.

**[Download the APK](https://github.com/hookseye/Music-Player-Plus/releases/latest)** (Android 8 or newer)

> Modified from Fossify Music Player 1.8.6 on 31 December 2026. The Fossify team does not make or support this version, so please report problems [here](https://github.com/hookseye/Music-Player-Plus/issues), not to them.

## How the lists work

- Both are at the top of the **Playlists** tab and hold up to 100 songs each.
- A song counts once you have listened to 30 seconds of it, or half of it if it is shorter than a minute. Skipped songs don't count, and each repeat counts again.
- To empty both lists and reset the counts, open either one and choose **Clear play history** from the menu.
- Counting starts when you install this app. Moving or renaming a file outside the app starts its count again.

## Moving from the original app

It has its own app ID, so it sits beside the original player and your music files are not touched. To bring a playlist over, open it in the original app and choose **Export playlist**, then use **Import playlist** in the Playlists tab here.

## What is different

- The two lists and the play history behind them
- Its own name and app ID (`org.fossify.musicplayer.plus`)
- About no longer links to the Fossify bug tracker, and its FAQ says this is a modified version

There are no automatic updates. Tested on an Android 16 emulator only.

## Build

Needs JDK 17 or newer and the Android SDK (platform 36). For a signed APK, first copy `keystore.properties_sample` to `keystore.properties` and fill it in.

```
./gradlew :app:assembleFossRelease
```

The changes are on the `plus` branch, on top of the `1.8.6` tag.

## License

[GPL-3.0](LICENSE), like the original. All credit for the player goes to [Fossify](https://www.fossify.org) and its contributors.
