package it.rfmariano.lwp.christmas.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val MidnightObsidian = Color(0xFF0E0B14)
val MidnightSurfaceLow = Color(0xFF171320)
val MidnightSurface = Color(0xFF1E192A)
val MidnightSurfaceHigh = Color(0xFF282236)
val MidnightSurfaceHighest = Color(0xFF342C45)

val FestiveGold = Color(0xFFFFCA62)
val FestiveGoldDeep = Color(0xFF432C00)
val FestiveGoldContainer = Color(0xFF604100)
val FestiveGoldOnContainer = Color(0xFFFFDEA6)

val FestiveCranberry = Color(0xFFFFB2BD)
val FestiveCranberryDeep = Color(0xFF561D29)
val FestiveCranberryContainer = Color(0xFF72333F)
val FestiveCranberryOnContainer = Color(0xFFFFD9DE)

val FestivePine = Color(0xFF7DDD9D)
val FestivePineDeep = Color(0xFF00391D)
val FestivePineContainer = Color(0xFF00522C)
val FestivePineOnContainer = Color(0xFF99FAB7)

val StarlightWhite = Color(0xFFF3EDF7)
val StarlightMuted = Color(0xFFCBC4D4)
val StarlightOutline = Color(0xFF494358)

val FestiveDarkColorScheme = darkColorScheme(
    primary = FestiveGold,
    onPrimary = FestiveGoldDeep,
    primaryContainer = FestiveGoldContainer,
    onPrimaryContainer = FestiveGoldOnContainer,
    secondary = FestiveCranberry,
    onSecondary = FestiveCranberryDeep,
    secondaryContainer = FestiveCranberryContainer,
    onSecondaryContainer = FestiveCranberryOnContainer,
    tertiary = FestivePine,
    onTertiary = FestivePineDeep,
    tertiaryContainer = FestivePineContainer,
    onTertiaryContainer = FestivePineOnContainer,
    background = MidnightObsidian,
    onBackground = StarlightWhite,
    surface = MidnightObsidian,
    onSurface = StarlightWhite,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = StarlightMuted,
    surfaceContainerLowest = Color(0xFF09070E),
    surfaceContainerLow = MidnightSurfaceLow,
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = MidnightSurfaceHighest,
    outline = StarlightOutline,
    outlineVariant = Color(0xFF332D41),
)
