# YuPipe

YuPipe is a combined Android app project built from two frameworks:

- **YumaPlayer** (Kotlin/Compose, Media3, modular music client) — base app/framework
- **NewPipe** (Java/Kotlin, NewPipeExtractor-based streaming front-end) — second framework/reference integration

## Repo layout

- NewPipe-dev/ — NewPipe source (extracted framework)
- YumaPlayer-main/ — YumaPlayer source (extracted framework)
- YuPipeSource/ — YuPipe app source (merged workspace: YumaPlayer base rebranded to YuPipe + NewPipe framework under rameworks/newpipe/)

## Build (YuPipeSource)

`ash
cd YuPipeSource
# requires Android SDK (platform 35), JDK 21, and Android NDK/CMake for native modules
./gradlew :app:assembleDebug
`

## Notes

- App id: `com.neui.yupipe`e.muwmix.yupipe
- Name: YuPipe
- Min SDK: 26 / Target SDK: 35
- Native modules (yuma_analysis, yumapass) require NDK + CMake installed in Android SDK.
