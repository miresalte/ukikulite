package knf.kuma

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.common.GooglePlayServicesNotAvailableException
import com.google.android.gms.common.GooglePlayServicesRepairableException
import com.google.android.gms.security.ProviderInstaller
import knf.kuma.lite.ModernRoots
import knf.kuma.achievements.AchievementManager
import knf.kuma.ads.SubscriptionReceiver
import knf.kuma.commons.BypassUtil
import knf.kuma.commons.DesignUtils
import knf.kuma.commons.PrefsUtil
import knf.kuma.custom.GenericActivity
import knf.kuma.database.CacheDB
import knf.kuma.explorer.ExplorerCreator
import knf.kuma.migration.MigrationActivity
import knf.kuma.tv.ui.TVMain
import knf.tools.signatures.getSignatures
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xdroid.toaster.Toaster
import kotlin.time.Duration.Companion.seconds


class SplashActivity : GenericActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blank)
        AchievementManager.onAppStart()
        SubscriptionReceiver.check(intent)
        printSignatures()
        route()
    }

    private fun route() {
        when {
            !PrefsUtil.isAV1DataMigrated -> {
                checkNeedMigration()
            }
            resources.getBoolean(R.bool.isTv) -> {
                startActivity(Intent(this, TVMain::class.java))
                finish()
            }
            else -> {
                startApp()
            }
        }
    }

    private fun checkNeedMigration() {
        lifecycleScope.launch(Dispatchers.IO) {
            val favs = CacheDB.INSTANCE.favsDAO().count
            val history = CacheDB.INSTANCE.recordsDAO().count
            val seen = CacheDB.INSTANCE.seenDAO().count
            val seeing = CacheDB.INSTANCE.seeingDAO().countAll
            if (favs > 0 || history > 0 || seen > 0 || seeing > 0) {
                startActivity(Intent(this@SplashActivity, MigrationActivity::class.java))
                finish()
            } else {
                PrefsUtil.isAV1DataMigrated = true
                delay(1.seconds)
                withContext(Dispatchers.Main) {
                    route()
                }
            }
        }
    }

    private fun doBlockTests(): Boolean {
        var blockCount = 0
        repeat(3) {
            if (BypassUtil.isCloudflareActiveRandom())
                blockCount++
            if (blockCount >= 2)
                return true
        }
        return blockCount >= 2
    }

    private fun printSignatures() {
        if (BuildConfig.DEBUG) {
            getSignatures().signatures.forEach {
                Log.e("Signature", it.encoded)
            }
        }
    }

    private suspend fun installSecurityProvider() {
        withContext(Dispatchers.IO) {
            try {
                ProviderInstaller.installIfNeeded(this@SplashActivity)
                PrefsUtil.isSecurityUpdated = true
                PrefsUtil.spErrorType = null
            } catch (e: GooglePlayServicesRepairableException) {
                PrefsUtil.isSecurityUpdated = false
                PrefsUtil.spErrorType = "Gplay services deshabilitado o desactualizado"
                e.printStackTrace()
            } catch (e: GooglePlayServicesNotAvailableException) {
                PrefsUtil.isSecurityUpdated = false
                PrefsUtil.spErrorType = "GPlay services no esta disponible"
                e.printStackTrace()
            } catch (e: Exception) {
                PrefsUtil.isSecurityUpdated = false
                Toaster.toastLong("SProvider: Unknown error, ${e.message}")
                PrefsUtil.spErrorType = "Error desconocido: ${e.message}"
                e.printStackTrace()
            }
            // Play Services reemplaza la fabrica SSL: se vuelven a agregar los certificados raiz.
            ModernRoots.install(this@SplashActivity)
            if (!PrefsUtil.isSecurityUpdated) {
                PrefsUtil.spProtectionEnabled = true
                Toaster.toastLong("Proteccion de SP reactivada")

            }
        }
    }

    private fun startApp() {
        ExplorerCreator.migrateDownloads()
        lifecycleScope.launch(Dispatchers.Main) {
            if (PrefsUtil.mayUseRandomUA)
                PrefsUtil.alwaysGenerateUA = !withContext(Dispatchers.IO) { doBlockTests() }
            else
                PrefsUtil.alwaysGenerateUA = false
            installSecurityProvider()
            DesignUtils.change(this@SplashActivity, start = false)
            startActivity(Intent(this@SplashActivity, DesignUtils.mainClass))
            finish()
        }
    }
}
