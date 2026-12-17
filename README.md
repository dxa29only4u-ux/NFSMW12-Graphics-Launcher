# NFSMW Graphics Menu

Pre-launch graphics settings project for the supplied NFS Most Wanted Android v1.0.9 APK.

## Features

- Quick profiles: Custom, Smooth 45 FPS, Balanced 60 FPS, Visual 60 FPS, and Battery Saver 30 FPS.
- Graphics Quality selector using the game's native quality setter.
- FPS Limit selector: 30, 45, 60, or Unlimited.
- Render Resolution Scale: 50%, 60%, 70%, 75%, 80%, 90%, and 100% (native).
- Settings persist with SharedPreferences and are applied before NativeActivity starts.

Render Scale hooks the game's ANativeWindow_setBuffersGeometry graphics path so the
Vulkan surface/swapchain is created with a smaller buffer extent. It does not change
the Android display resolution. The hook is tied to the supplied v1.0.9 ARM64 ELF
layout and must not be reused with a different base APK without re-analysis.

## Required base APK

The original APK is intentionally not committed to this repository because it is a
~38 MB binary and may be redistributed only if you have the right to do so.

Place your legally obtained file here:

app/base/NFS_Most_Wanted_v1.0.9.apk

Alternatively, provide the two repository base parts in app/base/.

## Build

Open the repository in Android Studio and install:
- Android SDK Platform 35
- Android Build Tools 35
- Android NDK 26.3.11579264
- CMake 3.22.1

Then run:

```bash
gradle :app:assembleDebug
```

Output: app/build/outputs/apk/debug/app-debug.apk

## Validation status

The native call path was inspected in the supplied v1.0.9 binary. The Render Scale
hook and resulting performance still require on-device validation. Use 100% as the
safe default until lower scales are tested for visual quality, aspect ratio, and
stability. The debug APK uses a different signing key from the original and cannot
update it in place.
