package knf.kuma.lite

import android.annotation.SuppressLint
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import knf.kuma.BuildConfig

/**
 * Quita efectos visuales caros de las paginas con reproductor web. Medido en la Lenovo Tab 2 A7-30HC:
 * un desenfoque a pantalla completa sobre un video de 720p baja el dibujo de 24 a 2 cuadros por segundo.
 *
 * El WebView 95 (el ultimo para Android 5) no admite DOCUMENT_START_SCRIPT y alli solo se alcanza la pagina
 * principal. Dentro de los marcos actua LiteWebViewClient, que limpia las hojas de estilo.
 */
object LiteWebTweaks {
    private const val SCRIPT = """
(function () {
  if (window.__lite) return; window.__lite = true;
  var css = '*,*::before,*::after{backdrop-filter:none!important;-webkit-backdrop-filter:none!important;' +
    'filter:none!important;box-shadow:none!important;text-shadow:none!important;mix-blend-mode:normal!important;' +
    'animation-duration:1ms!important;animation-delay:0s!important;animation-iteration-count:1!important;' +
    'transition-duration:0s!important;transition-delay:0s!important;will-change:auto!important}';
  function heavy() {
    var n = {filtro: 0, mezcla: 0, capas: 0};
    document.querySelectorAll('*').forEach(function (e) {
      var s = getComputedStyle(e);
      if ((s.backdropFilter && s.backdropFilter !== 'none') || s.filter !== 'none') n.filtro++;
      if (s.mixBlendMode !== 'normal') n.mezcla++;
      if (s.willChange !== 'auto' || s.transform !== 'none') n.capas++;
    });
    n.animaciones = document.getAnimations ? document.getAnimations().length : -1;
    n.lienzos = document.querySelectorAll('canvas').length;
    return JSON.stringify(n);
  }
  function apply() {
    var st = document.createElement('style');
    st.textContent = css;
    (document.head || document.documentElement).appendChild(st);
  }
  function start() {
    var before = heavy();
    apply();
    if (window.innerWidth > 200) console.log('LITE efectos ' + location.hostname + ' antes=' + before + ' despues=' + heavy());
  }
  if (document.readyState === 'complete') start(); else window.addEventListener('load', start);
  var last = 0, lastDrop = 0;
  setInterval(function () {
    var v = document.querySelector('video');
    if (!v || v.paused || !v.videoWidth) return;
    var q = v.getVideoPlaybackQuality();
    console.log('LITE video ' + v.videoWidth + 'x' + v.videoHeight + ' t=' + v.currentTime.toFixed(0) +
      ' cuadros=' + (q.totalVideoFrames - last) + ' perdidos=' + (q.droppedVideoFrames - lastDrop) + ' ' + heavy());
    last = q.totalVideoFrames; lastDrop = q.droppedVideoFrames;
  }, 10000);
})();
"""

    @SuppressLint("RequiresFeature")
    fun install(webView: WebView) {
        if (BuildConfig.DEBUG) WebView.setWebContentsDebuggingEnabled(true)
        webView.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                if (message.message().startsWith("LITE")) Log.i("UkikuWeb", message.message())
                return true
            }
        }
        // Se aplica tambien dentro de los marcos (iframe), donde estos sitios ponen el reproductor.
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT))
            WebViewCompat.addDocumentStartJavaScript(webView, SCRIPT, setOf("*"))
        else
            Log.i("UkikuWeb", "Sin DOCUMENT_START_SCRIPT: solo pagina principal")
    }

    /** Respaldo para WebView antiguos: se llama al terminar de cargar cada pagina. */
    fun onPageFinished(webView: WebView?) {
        webView?.evaluateJavascript(SCRIPT, null)
    }
}
