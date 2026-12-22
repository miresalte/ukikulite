package knf.kuma.lite

import android.content.Context
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.util.EventLogger
import xdroid.toaster.Toaster

/** Reproductor pensado para equipos con 1 GB de RAM: arranca con 5 s listos y no pasa de 24 MB. */
object LitePlayer {
    private const val MAX_BYTES = 24 * 1024 * 1024

    @OptIn(UnstableApi::class)
    fun loadControl(): DefaultLoadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(20_000, 50_000, 5_000, 8_000)
        .setTargetBufferBytes(MAX_BYTES)
        .setPrioritizeTimeOverSizeThresholds(false)
        .build()

    @OptIn(UnstableApi::class)
    fun build(context: Context): ExoPlayer {
        // Si el decodificador del equipo falla al iniciar, se intenta con el siguiente disponible.
        val renderers = DefaultRenderersFactory(context).setEnableDecoderFallback(true)
        return ExoPlayer.Builder(context, renderers).setLoadControl(loadControl()).build().apply {
            addAnalyticsListener(EventLogger("UkikuVideo"))
            addListener(UnsupportedVideoNotice)
        }
    }

    /** Avisa cuando el video supera lo que el equipo decodifica (por ejemplo, 10 bits): suena sin imagen. */
    private object UnsupportedVideoNotice : Player.Listener {
        @OptIn(UnstableApi::class)
        override fun onTracksChanged(tracks: Tracks) {
            val video = tracks.groups.firstOrNull { it.type == C.TRACK_TYPE_VIDEO } ?: return
            if (tracks.isTypeSupported(C.TRACK_TYPE_VIDEO)) return
            val format = video.getTrackFormat(0)
            Log.w("UkikuVideo", "Video no soportado: $format")
            Toaster.toastLong("Este equipo quizá no muestre la imagen de este video (${format.codecs ?: format.sampleMimeType}). Prueba otro servidor.")
        }
    }
}
