# YuPipeSource

This folder is the YuPipe app workspace.

## What's inside

- YuPipe-based multi-module Android project (rebranded/renamed to YuPipe).
- `frameworks/newpipe/` contains the full NewPipe source as the second framework reference/codebase.
- `references/` contains the original source zip files.

## Identity

- App name: YuPipe
- Application ID: `com.neui.yupipe`
- Namespace: `com.neui.yupipe`
- Version: 0.1.0 (1)

## Frameworks

### 1) YuPipe (base)
- Kotlin + Jetpack Compose
- Media3 playback
- Modular architecture (`core`, `database`, `designsystem`, lyrics providers, Spotify/FLAC/canvas/etc.)

### 2) NewPipe (integrated framework reference)
- NewPipe app source at `frameworks/newpipe/`
- NewPipe Extractor dependency already used by `core/innertube` (`com.github.TeamNewPipe:NewPipeExtractor`)

## Build

```bash
./gradlew :app:assembleDebug
```

Requirements:
- JDK 21
- Android SDK platform 37 + build-tools
- Android NDK + CMake (project builds native libs `yupipe_analysis` and `yupipe_media`)