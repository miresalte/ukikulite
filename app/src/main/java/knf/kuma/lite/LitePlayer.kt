package knf.kuma.lite

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer

/** Precarga pensada para equipos con 1 GB de RAM: arranca con 5 s listos y no pasa de 24 MB. */
object LitePlayer {
    private const val MAX_BYTES = 24 * 1024 * 1024

    @OptIn(UnstableApi::class)
    fun loadControl(): DefaultLoadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(20_000, 50_000, 5_000, 8_000)
        .setTargetBufferBytes(MAX_BYTES)
        .setPrioritizeTimeOverSizeThresholds(false)
        .build()

    @OptIn(UnstableApi::class)
    fun builder(context: Context): ExoPlayer.Builder =
        ExoPlayer.Builder(context).setLoadControl(loadControl())
}
