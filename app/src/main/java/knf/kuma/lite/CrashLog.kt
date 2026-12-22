package knf.kuma.lite

import android.util.Log

/** Sustituto local de Crashlytics: los errores solo van al logcat. */
object CrashLog {
    @JvmStatic
    fun recordException(e: Throwable) {
        Log.e("UkikuLite", e.message ?: "Error", e)
    }
}
