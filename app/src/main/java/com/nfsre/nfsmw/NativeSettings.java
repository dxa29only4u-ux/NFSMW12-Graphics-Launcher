package com.nfsre.nfsmw;

/** JNI bridge to settings exposed by the v1.0.9 native game library. */
final class NativeSettings {
    private NativeSettings() {}

    static native boolean applyNative(int quality, int fpsCap, int renderScalePercent);
}
