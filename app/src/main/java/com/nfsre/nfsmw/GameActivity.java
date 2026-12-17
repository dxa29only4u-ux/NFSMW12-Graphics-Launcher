package com.nfsre.nfsmw;

import android.app.NativeActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

/** Applies saved settings before NativeActivity starts the game. */
public final class GameActivity extends NativeActivity {
    private static final String TAG = "NFSMW-Graphics";
    private static final String PREFS = "nfsmw_graphics";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        int quality = Math.max(0, Math.min(2, prefs.getInt("quality", 2)));
        int fpsCap = prefs.getInt("fps_cap", 60);
        if (!(fpsCap == 0 || fpsCap == 30 || fpsCap == 45 || fpsCap == 60)) fpsCap = 60;
        try {
            System.loadLibrary("nfsmw");
            System.loadLibrary("nfsmw_menu");
            if (!NativeSettings.applyNative(quality, fpsCap)) {
                Log.e(TAG, "Native settings bridge failed for v1.0.9.");
            }
        } catch (Throwable error) {
            Log.e(TAG, "Could not apply settings before game startup.", error);
        }
        super.onCreate(savedInstanceState);
    }
}
