package com.podlingua.tvalarm

import android.content.Context
import android.content.Intent

/**
 * Fire TV note: Pluto TV's Android package name is normally the same across the Google
 * Play Store and the Amazon Appstore build. If launching fails on your device, confirm
 * the real package name with:
 *   adb shell pm list packages | grep -i pluto
 * and update PACKAGE_NAME below to match (also update the <queries> entry in
 * AndroidManifest.xml, or Android 11+ will hide the app from us entirely).
 */
object PlutoTv {
    const val PACKAGE_NAME = "tv.pluto.android"

    /** True if Pluto TV is installed and exposes a launchable activity. */
    fun isInstalled(context: Context): Boolean {
        return context.packageManager.getLaunchIntentForPackage(PACKAGE_NAME) != null
    }

    /**
     * Attempts to launch Pluto TV. Relies on Pluto TV itself resuming the last channel the
     * user was watching -- this app does not select or remember a specific channel.
     *
     * Returns true if a launch Intent was sent, false if Pluto TV isn't installed (the
     * caller is responsible for showing a fallback message/screen in that case).
     */
    fun launch(context: Context): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(PACKAGE_NAME)
            ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        return true
    }
}
