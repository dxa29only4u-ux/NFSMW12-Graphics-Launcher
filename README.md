# NFSMW Graphics Menu

Pre-launch graphics settings project for the supplied NFS Most Wanted Android v1.0.9 APK.

## Current state

- Android launcher UI with Graphics Quality and FPS Limit selectors.
- Settings persist with SharedPreferences.
- Native JNI bridge targets the v1.0.9 ARM64 game library.
- Original game/Vulkan/DXVK libraries are extracted from a local base APK during build.
- **Not yet built or device-tested.** Treat this as experimental source, not a ready-to-install APK.

## Required base APK

The original APK is intentionally not committed to this repository because it is a ~38 MB binary and may be redistributed only if you have the right to do so.

Place your legally obtained file here:

`app/base/NFS_Most_Wanted_v1.0.9.apk`

## Build

Open the repository in Android Studio and install:
- Android SDK Platform 35
- Android Build Tools 35
- Android NDK
- CMake 3.22.1

Then run:

```bash
gradle :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Experimental native hooks

The project references `NgfxSetQuality(int)` and the v1.0.9 FPS-cap data location documented in `BUILD_NOTES.txt`. These hooks require validation on the target device. Do not use this build as a replacement for the original until it has passed launch, rendering, and gameplay tests.

The debug APK uses a different signing key from the original and cannot update it in place.
