package com.liskovsoft.smartyoutubetv2.common.utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build.VERSION;

import com.liskovsoft.smartyoutubetv2.common.R;

/**
 * MOD (phone build): detects whether phone-specific tweaks should be applied.
 * Active only in the phone flavor, and only on touch devices that aren't Android TV.
 */
public final class PhoneMode {
    private static Boolean sIsEnabled;

    private PhoneMode() {
    }

    public static boolean isEnabled(Context context) {
        if (sIsEnabled == null) {
            if (context == null) {
                return false;
            }

            boolean flavorEnabled;

            try {
                flavorEnabled = context.getResources().getBoolean(R.bool.phone_mode_enabled);
            } catch (Exception e) {
                flavorEnabled = false;
            }

            PackageManager pm = context.getPackageManager();
            boolean isTouch = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN);
            boolean isTV = VERSION.SDK_INT >= 21 && pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK);

            sIsEnabled = flavorEnabled && isTouch && !isTV;
        }

        return sIsEnabled;
    }
}
