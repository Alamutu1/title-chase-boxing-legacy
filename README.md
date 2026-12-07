# Title Chase: Boxing Legacy

An original boxing career and stable management sim for Android, built with
native Kotlin and Jetpack Compose.

**Real historical boxers:** like the original game, this sim uses real
historical heavyweights and trainers (Muhammad Ali, Sonny Liston, Henry
Cooper, Angelo Dundee and more). No copied text, art or code from any other
game — only the names and historical facts the genre uses.

## What it is

- Create a boxer (12 attributes: Power, Killer Instinct, Speed, Accuracy,
  Counterpunching, Stamina, Defence, Chin, Durability, Recovery, Heart,
  Clinch) and fight from prospect to undisputed champion.
- Advance Month career loop, fight arranging, rankings, earnings, energy and
  followers.
- Playable amateur career with the Olympics, gym/stable management, dynasty
  and family continuation, a simple 2D fight view, and proper file-based
  saves with multiple slots.
- Free full career. Offline. Tiny download (target under 10 MB).

## Build

Free CI on GitHub Actions (`.github/workflows/android.yml`): every push to
`main` builds a debug APK and publishes it to the `dev` prerelease.

Local build (needs JDK 17, Android SDK 34, Gradle 8.7):

```sh
gradle assembleDebug
```

The APK lands at `app/build/outputs/apk/debug/app-debug.apk`.

## Status

Phase 1: hello-world verification build (proves the Kotlin + GitHub Actions
route and measures the APK size). See `BUILD-LOG.md`.
