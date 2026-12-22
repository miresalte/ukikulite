package knf.kuma.lite

import android.net.Uri
import android.util.Log
import java.util.Collections

/**
 * Filtro de publicidad del reproductor web. En una tablet con 1 GB de RAM los anuncios compiten con el video.
 * Solo bloquea recursos de terceros: nunca la pagina abierta ni los archivos de su mismo dominio.
 */
object LiteAdFilter {
    // Vistos en Voe y Byse, mas redes publicitarias y de rastreo conocidas.
    private val hosts = setOf(
        "bittenjuxtaposition.com", "luugy.com", "llvpn.com", "ads-twitter.com", "id5-sync.com",
        "doubleclick.net", "googlesyndication.com", "googleadservices.com", "adnxs.com", "adsrvr.org",
        "exoclick.com", "exosrv.com", "popads.net", "popcash.net", "propellerads.com", "adsterra.com",
        "juicyads.com", "trafficjunky.net", "taboola.com", "outbrain.com", "criteo.com", "hilltopads.net"
    )

    // Rutas de los avisos flotantes ("notificaciones") que cambian de dominio a menudo.
    private val paths = listOf("/sb/notifications/", "/custom-banner/")

    private val seen = Collections.synchronizedSet(mutableSetOf<String>())

    fun newPage() = seen.clear()

    fun isAd(url: Uri, pageHost: String?): Boolean {
        val host = url.host ?: return false
        if (host == pageHost) return false
        val ad = hosts.any { host == it || host.endsWith(".$it") } || paths.any { url.path?.contains(it) == true }
        if (seen.add(host)) Log.i("UkikuWeb", (if (ad) "Publicidad bloqueada: " else "Tercero permitido: ") + host)
        return ad
    }
}
