package com.fincalc.nativeapp

import androidx.compose.ui.graphics.Color

enum class AppThemeId(val key: String, val displayName: String) {
  LIGHT("light", "Classic Light"),
  DARK("dark", "Midnight Dark"),
  AMOLED("amoled", "AMOLED Black"),
  WARM("warm", "Warm Paper"),
  OCEAN("ocean", "Ocean Slate"),
  MINT("mint", "Mint Fresh");

  fun next(): AppThemeId {
    val all = entries
    return all[(ordinal + 1) % all.size]
  }

  companion object {
    fun fromKey(key: String?): AppThemeId =
      entries.firstOrNull { it.key == key } ?: LIGHT
  }
}

data class AppThemePalette(
  val id: AppThemeId,
  val isDark: Boolean,
  val surface: Color,
  val surfaceVariant: Color,
  val onSurface: Color,
  val onSurfaceVariant: Color,
  val outline: Color,
  val tabPillBg: Color,
  val resultStripe: Color,
  val xRing: Color,
  val swatchPreviewBg: Color,
  val swatchDotColor: Color
)

data class MfsAccentPalette(
  val primary: Color,
  val primaryContainer: Color,
  val onPrimaryContainer: Color
)

object AppThemes {
  val palettes: Map<AppThemeId, AppThemePalette> = mapOf(
    AppThemeId.LIGHT to AppThemePalette(
      id = AppThemeId.LIGHT,
      isDark = false,
      surface = Color(0xFFFFFFFF),
      surfaceVariant = Color(0xFFF8F9FA),
      onSurface = Color(0xFF1A1C1E),
      onSurfaceVariant = Color(0xFF4A4A4A),
      outline = Color(0xFFE0E0E0),
      tabPillBg = Color(0xFFFFFFFF),
      resultStripe = Color(0x1FFFFFFF),
      xRing = Color.Transparent,
      swatchPreviewBg = Color(0xFFFFFFFF),
      swatchDotColor = Color(0xFFE2136E)
    ),
    AppThemeId.DARK to AppThemePalette(
      id = AppThemeId.DARK,
      isDark = true,
      surface = Color(0xFF111318),
      surfaceVariant = Color(0xFF1C1F27),
      onSurface = Color(0xFFF1F3F7),
      onSurfaceVariant = Color(0xFF9CA3B5),
      outline = Color(0xFF2B303D),
      tabPillBg = Color(0xFF272C38),
      resultStripe = Color(0x08FFFFFF),
      xRing = Color(0x38FFFFFF),
      swatchPreviewBg = Color(0xFF111318),
      swatchDotColor = Color(0xFFFF408E)
    ),
    AppThemeId.AMOLED to AppThemePalette(
      id = AppThemeId.AMOLED,
      isDark = true,
      surface = Color(0xFF000000),
      surfaceVariant = Color(0xFF121215),
      onSurface = Color(0xFFF5F5F7),
      onSurfaceVariant = Color(0xFF9A9AA6),
      outline = Color(0xFF24242B),
      tabPillBg = Color(0xFF1E1E24),
      resultStripe = Color(0x08FFFFFF),
      xRing = Color(0x47FFFFFF),
      swatchPreviewBg = Color(0xFF000000),
      swatchDotColor = Color(0xFFFF408E)
    ),
    AppThemeId.WARM to AppThemePalette(
      id = AppThemeId.WARM,
      isDark = false,
      surface = Color(0xFFFAF6F0),
      surfaceVariant = Color(0xFFF0E9DE),
      onSurface = Color(0xFF25201B),
      onSurfaceVariant = Color(0xFF63594F),
      outline = Color(0xFFE2D7C7),
      tabPillBg = Color(0xFFFFFDF9),
      resultStripe = Color(0x38FFFFFF),
      xRing = Color.Transparent,
      swatchPreviewBg = Color(0xFFFAF6F0),
      swatchDotColor = Color(0xFFE2136E)
    ),
    AppThemeId.OCEAN to AppThemePalette(
      id = AppThemeId.OCEAN,
      isDark = true,
      surface = Color(0xFF0B1623),
      surfaceVariant = Color(0xFF132438),
      onSurface = Color(0xFFEAF2FB),
      onSurfaceVariant = Color(0xFF8EA7C4),
      outline = Color(0xFF213954),
      tabPillBg = Color(0xFF1C334D),
      resultStripe = Color(0x08FFFFFF),
      xRing = Color(0x38FFFFFF),
      swatchPreviewBg = Color(0xFF0B1623),
      swatchDotColor = Color(0xFFFF408E)
    ),
    AppThemeId.MINT to AppThemePalette(
      id = AppThemeId.MINT,
      isDark = false,
      surface = Color(0xFFF3FAF7),
      surfaceVariant = Color(0xFFE4F2EB),
      onSurface = Color(0xFF14261F),
      onSurfaceVariant = Color(0xFF4B665B),
      outline = Color(0xFFCCE2D7),
      tabPillBg = Color(0xFFFFFFFF),
      resultStripe = Color(0x38FFFFFF),
      xRing = Color.Transparent,
      swatchPreviewBg = Color(0xFFF3FAF7),
      swatchDotColor = Color(0xFFE2136E)
    )
  )

  fun paletteFor(id: AppThemeId): AppThemePalette =
    palettes[id] ?: palettes.getValue(AppThemeId.LIGHT)

  fun accentFor(provider: MfsProvider, isDark: Boolean): MfsAccentPalette = when (provider) {
    MfsProvider.BKASH -> if (isDark) {
      MfsAccentPalette(Color(0xFFFF408E), Color(0xFF321424), Color(0xFFFFD6E7))
    } else {
      MfsAccentPalette(Color(0xFFE2136E), Color(0xFFFFF0F5), Color(0xFF900040))
    }
    MfsProvider.NAGAD -> if (isDark) {
      MfsAccentPalette(Color(0xFFFF6B3D), Color(0xFF331B11), Color(0xFFFFE0D1))
    } else {
      MfsAccentPalette(Color(0xFFF05023), Color(0xFFFFF3E0), Color(0xFFBF360C))
    }
    MfsProvider.ROCKET -> if (isDark) {
      MfsAccentPalette(Color(0xFFC06CE6), Color(0xFF281533), Color(0xFFF0D9FF))
    } else {
      MfsAccentPalette(Color(0xFF8C3494), Color(0xFFF8EFFA), Color(0xFF4A148C))
    }
  }
}
