package knf.kuma.lite

import android.app.Activity
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.widget.ProgressBar

/** Equivalentes para Android 5 a 7 de llamadas que UKIKU usa con minSdk 26. */

fun canDrawOverlaysCompat(context: Context?): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

fun ProgressBar.setProgressCompat(value: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) setProgress(value, true) else progress = value
}

val Activity.isInPipCompat: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode
