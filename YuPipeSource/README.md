# YuPipeSource

This folder is the YuPipe app workspace.

## What's inside

- YumaPlayer-based multi-module Android project, rebranded as **YuPipe**.
- rameworks/newpipe/ contains the full NewPipe source as the second framework reference/codebase.
- eferences/ contains the original source zip files.

## Identity

- App name: YuPipe
- Application ID: `com.neui.yupipe`e.muwmix.yupipe
- Namespace: e.muwmix.yuma (kept for source-package compatibility)
- Version: 0.1.0 (1)

## Frameworks

### 1) YumaPlayer (base)
- Kotlin + Jetpack Compose
- Media3 playback
- Modular architecture (core, database, designsystem, lyrics providers, Spotify/FLAC/canvas/etc.)

### 2) NewPipe (integrated framework reference)
- NewPipe app source at rameworks/newpipe/
- NewPipe Extractor dependency already used by core/innertube (com.github.TeamNewPipe:NewPipeExtractor)

## Build

`ash
./gradlew :app:assembleDebug
`

Requirements:
- JDK 21
- Android SDK platform 35 + build-tools 35.0.0
- Android NDK + CMake (project builds native libs yuma_analysis and yumapass)
