package knf.kuma.lite

import android.net.http.SslError
import android.util.Log
import android.webkit.SslErrorHandler
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.net.toUri
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import kotlin.concurrent.thread

/** WebViewClient que acepta un sitio solo si su certificado es valido con las raices modernas. */
open class LiteWebViewClient : WebViewClient() {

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

    private fun certificateOf(error: SslError): X509Certificate? = try {
        android.net.http.SslCertificate.saveState(error.certificate)?.getByteArray("x509-certificate")?.let {
            CertificateFactory.getInstance("X.509").generateCertificate(it.inputStream()) as X509Certificate
        }
    } catch (e: Exception) {
        null
    }
}
