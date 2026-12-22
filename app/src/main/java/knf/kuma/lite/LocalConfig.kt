package knf.kuma.lite

/** Sustituto local de Firebase Remote Config: valores fijos dentro de la app. */
object LocalConfig {
    private val values = mapOf<String, Any>(
        "ads_forced" to false,
        "min_version" to 0L,
        "samsung_disable_foreground" to false,
        "bypass_max_tries" to 3L,
        "rewarded_percent" to 0.0,
        "interstitial_percent" to 0.0,
        "full_show_extra_probability" to 0.0,
        "full_show_probability" to 0.0
    )

    fun getBoolean(key: String) = values[key] as? Boolean ?: false
    fun getLong(key: String) = (values[key] as? Number)?.toLong() ?: 0L
    fun getDouble(key: String) = (values[key] as? Number)?.toDouble() ?: 0.0
}
