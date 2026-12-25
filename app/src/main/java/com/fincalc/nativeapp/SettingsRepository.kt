package com.fincalc.nativeapp

import android.content.Context

data class AppSettings(
  val themeId: AppThemeId = AppThemeId.LIGHT,
  val bkashStandard: Double = 18.5,
  val bkashPriyo: Double = 13.95,
  val nagadUssd: Double = 15.0,
  val nagadApp: Double = 12.99,
  val rocketGeneral: Double = 16.7,
  val rocketSalary: Double = 9.0,
  val facebook: String = "https://www.facebook.com/romanzayn/",
  val whatsapp: String = "https://wa.me/8801719589487",
  val messenger: String = "https://m.me/romanzayn",
  val instagram: String = "https://www.instagram.com/romanzayn02/",
  val x: String = "https://x.com/romanzayn01",
  val telegram: String = "https://t.me/+8801719589487",
  val linkedin: String = "https://www.linkedin.com/in/romanzayn02/"
)

object SettingsRepository {
  private const val PREFS_NAME = "fincalc_native_prefs"

  fun load(context: Context): AppSettings {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val defaults = AppSettings()

    fun readRate(key: String, fallback: Double): Double {
      val raw = prefs.getString(key, null) ?: return fallback
      val parsed = raw.toDoubleOrNull()
      return if (parsed != null && parsed >= 0.0) parsed else fallback
    }

    fun readUrl(key: String, fallback: String): String {
      if (!prefs.contains(key)) return fallback
      return FeeCalculator.sanitizeHttpUrl(prefs.getString(key, "") ?: "")
    }

    return AppSettings(
      themeId = AppThemeId.fromKey(prefs.getString("theme_id", defaults.themeId.key)),
      bkashStandard = readRate("rate_bkash_std", defaults.bkashStandard),
      bkashPriyo = readRate("rate_bkash_priyo", defaults.bkashPriyo),
      nagadUssd = readRate("rate_nagad_ussd", defaults.nagadUssd),
      nagadApp = readRate("rate_nagad_app", defaults.nagadApp),
      rocketGeneral = readRate("rate_rocket_gen", defaults.rocketGeneral),
      rocketSalary = readRate("rate_rocket_sal", defaults.rocketSalary),
      facebook = readUrl("link_fb", defaults.facebook),
      whatsapp = readUrl("link_wa", defaults.whatsapp),
      messenger = readUrl("link_msgr", defaults.messenger),
      instagram = readUrl("link_ig", defaults.instagram),
      x = readUrl("link_x", defaults.x),
      telegram = readUrl("link_tg", defaults.telegram),
      linkedin = readUrl("link_in", defaults.linkedin)
    )
  }

  fun save(context: Context, settings: AppSettings) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
      .putString("theme_id", settings.themeId.key)
      .putString("rate_bkash_std", settings.bkashStandard.toString())
      .putString("rate_bkash_priyo", settings.bkashPriyo.toString())
      .putString("rate_nagad_ussd", settings.nagadUssd.toString())
      .putString("rate_nagad_app", settings.nagadApp.toString())
      .putString("rate_rocket_gen", settings.rocketGeneral.toString())
      .putString("rate_rocket_sal", settings.rocketSalary.toString())
      .putString("link_fb", FeeCalculator.sanitizeHttpUrl(settings.facebook))
      .putString("link_wa", FeeCalculator.sanitizeHttpUrl(settings.whatsapp))
      .putString("link_msgr", FeeCalculator.sanitizeHttpUrl(settings.messenger))
      .putString("link_ig", FeeCalculator.sanitizeHttpUrl(settings.instagram))
      .putString("link_x", FeeCalculator.sanitizeHttpUrl(settings.x))
      .putString("link_tg", FeeCalculator.sanitizeHttpUrl(settings.telegram))
      .putString("link_in", FeeCalculator.sanitizeHttpUrl(settings.linkedin))
      .apply()
  }
}
