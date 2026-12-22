package knf.kuma.lite

import android.net.http.SslError
import android.util.Log
import android.webkit.SslErrorHandler
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.net.toUri
import java.io.ByteArrayInputStream
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import kotlin.concurrent.thread

/**
 * WebViewClient para Android 5 a 7:
 * - acepta un sitio solo si su certificado es valido con las raices modernas;
 * - bloquea la publicidad de terceros (LiteAdFilter);
 * - quita de las hojas de estilo la mezcla y el desenfoque de capas, que frenan el video.
 *   En Byse, una textura con mix-blend-mode sobre el video bajaba el dibujo de 24 a 10 cuadros por segundo.
 */
open class LiteWebViewClient : WebViewClient() {

    @Volatile
    private var pageHost: String? = null

    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
        val url = request.url
        if (request.isForMainFrame) {
            pageHost = url.host
            LiteAdFilter.newPage()
        } else if (LiteAdFilter.isAd(url, pageHost)) {
            return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
        }
        if (request.method != "GET" || url.scheme != "https" || url.path?.endsWith(".css") != true) return null
        return try {
            val connection = ModernRoots.open(url.toString())
            request.requestHeaders.filterKeys { !it.equals("Accept-Encoding", true) }
                .forEach { (key, value) -> connection.setRequestProperty(key, value) }
            if (connection.responseCode != 200) return null
            val css = connection.inputStream.bufferedReader().use { it.readText() }
            val clean = css.replace(BLEND, "mix-blend-mode:normal").replace(BACKDROP, "backdrop-filter:none")
            if (clean != css) Log.i("UkikuWeb", "Efectos quitados en ${url.host}${url.path}")
            val headers = mutableMapOf<String, String>()
            connection.getHeaderField("Access-Control-Allow-Origin")?.let { headers["Access-Control-Allow-Origin"] = it }
            WebResourceResponse("text/css", "utf-8", 200, "OK", headers, clean.byteInputStream())
        } catch (e: Exception) {
            null // Ante cualquier fallo, el WebView la carga por su cuenta.
        }
    }

    override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
        val uri = error.url.toUri()
        val host = uri.host
        val seen = certificateOf(error)
        // Solo se revisa el caso "raiz desconocida"; vencidos o con otro nombre se rechazan siempre.
        if (host == null || seen == null || error.primaryError != SslError.SSL_UNTRUSTED) {
            Log.w("UkikuWeb", "Rechazado $host, error ${error.primaryError}")
            handler.cancel()
            return
        }
        thread {
            val ok = ModernRoots.isTrusted(host, if (uri.port > 0) uri.port else 443, seen)
            Log.i("UkikuWeb", "Certificado de $host valido: $ok")
            view.post { if (ok) handler.proceed() else handler.cancel() }
        }
    }

    private companion object {
        val BLEND = Regex("mix-blend-mode\\s*:\\s*[^;}]+")
        val BACKDROP = Regex("backdrop-filter\\s*:\\s*[^;}]+")
    }

    private fun certificateOf(error: SslError): X509Certificate? = try {
        android.net.http.SslCertificate.saveState(error.certificate)?.getByteArray("x509-certificate")?.let {
            CertificateFactory.getInstance("X.509").generateCertificate(it.inputStream()) as X509Certificate
        }
    } catch (e: Exception) {
        null
    }
}
