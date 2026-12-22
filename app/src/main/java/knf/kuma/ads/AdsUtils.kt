package knf.kuma.ads

import android.app.Activity
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import knf.kuma.lite.LocalConfig
import knf.kuma.pojos.Achievement
import knf.kuma.pojos.FavoriteObject
import knf.kuma.pojos.av1.BaseRecentAV1

// UKIKU Lite no incluye anuncios. Se conserva la API para no tocar las pantallas que la usan.

enum class AdsType {
    RECENT_BANNER,
    RECENT_BANNER2,
    FAVORITE_BANNER,
    FAVORITE_BANNER2,
    DIRECTORY_BANNER,
    HOME_BANNER,
    HOME_BANNER2,
    EMISSION_BANNER,
    SEEING_BANNER,
    RECOMMEND_BANNER,
    QUEUE_BANNER,
    RECORD_BANNER,
    NEWS_BANNER,
    RANDOM_BANNER,
    INFO_BANNER,
    ACHIEVEMENT_BANNER,
    EXPLORER_BANNER,
    CAST_BANNER,
    REWARDED,
    INTERSTITIAL
}

object AdsUtils {
    val remoteConfigs = LocalConfig
    const val isRemoteAdsEnabled = false
}

fun MutableList<BaseRecentAV1>.implAdsRecent() {}

fun MutableList<FavoriteObject>.implAdsFavorite() {}

fun MutableList<Achievement>.implAdsAchievement() {}

fun ViewGroup.implBannerCast() {}

fun ViewGroup.implBanner(unitID: String, isSmart: Boolean = false) {}

fun ViewGroup.implBanner(unitID: AdsType, isSmart: Boolean = false) {}

fun getFAdLoaderRewarded(context: Activity, onUpdate: () -> Unit = {}): FullscreenAdLoader = NoAds

fun getFAdLoaderInterstitial(context: Activity, onUpdate: () -> Unit = {}): FullscreenAdLoader = NoAds

fun showRandomInterstitial(context: AppCompatActivity, probability: Float = 0f) {}

interface FullscreenAdLoader {
    fun load()
    fun show()
}

private object NoAds : FullscreenAdLoader {
    override fun load() {}
    override fun show() {}
}
