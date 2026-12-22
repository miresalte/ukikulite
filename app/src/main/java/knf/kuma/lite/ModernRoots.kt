package knf.kuma.lite

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.util.Log
import knf.kuma.R
import okhttp3.internal.tls.OkHostnameVerifier
import java.net.URL
import java.security.KeyStore
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/** Agrega certificados raiz modernos a los del sistema en Android 5 a 7. La validacion sigue activa. */
object ModernRoots {
    @Volatile
    private var factory: SSLSocketFactory? = null

    /** Conexion HTTPS que valida con las raices del sistema mas las modernas. */
    fun open(url: String): HttpsURLConnection = (URL(url).openConnection() as HttpsURLConnection).apply {
        factory?.let { sslSocketFactory = it }
        hostnameVerifier = HostnameVerifier { host, session -> OkHostnameVerifier.verify(host, session) }
        connectTimeout = 10_000
        readTimeout = 10_000
    }

    /**
     * Para el WebView, que solo conoce los certificados del sistema. Repite la conexion validando la cadena
     * y el nombre del servidor con las raices modernas, y exige que el certificado sea el mismo que vio el WebView.
     * Hace red: no llamar desde el hilo principal.
     */
    fun isTrusted(host: String, port: Int, seen: X509Certificate): Boolean = try {
        val socket = factory?.createSocket(host, port) as? SSLSocket
        socket?.use {
            it.soTimeout = 10_000
            it.startHandshake()
            OkHostnameVerifier.verify(host, it.session) && it.session.peerCertificates.firstOrNull() == seen
        } ?: false
    } catch (e: Exception) {
        Log.w("UkikuLite", "Certificado no valido en $host: ${e.message}")
        false
    }

    fun install(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) return
        try {
            val store = KeyStore.getInstance(KeyStore.getDefaultType()).apply { load(null, null) }
            context.resources.openRawResource(R.raw.modern_roots).use { input ->
                CertificateFactory.getInstance("X.509").generateCertificates(input)
                    .forEachIndexed { i, cert -> store.setCertificateEntry("lite$i", cert) }
            }
            val ssl = SSLContext.getInstance("TLS")
            ssl.init(null, arrayOf<TrustManager>(Both(managerFor(null), managerFor(store))), null)
            factory = ssl.socketFactory
            HttpsURLConnection.setDefaultSSLSocketFactory(ssl.socketFactory)
            Log.i("UkikuLite", "Certificados raiz agregados: ${store.size()}")
        } catch (e: Exception) {
            CrashLog.recordException(e)
        }
    }

    private fun managerFor(store: KeyStore?): X509TrustManager =
        TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
            .apply { init(store) }.trustManagers.filterIsInstance<X509TrustManager>().first()

    @SuppressLint("CustomX509TrustManager")
    private class Both(private val system: X509TrustManager, private val extra: X509TrustManager) : X509TrustManager {
        override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) =
            system.checkClientTrusted(chain, authType)

        override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
            try {
                system.checkServerTrusted(chain, authType)
            } catch (e: CertificateException) {
                extra.checkServerTrusted(chain, authType)
            }
        }

        override fun getAcceptedIssuers(): Array<X509Certificate> = system.acceptedIssuers + extra.acceptedIssuers
    }
}
