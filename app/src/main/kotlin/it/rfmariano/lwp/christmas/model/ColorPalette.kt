package it.rfmariano.lwp.christmas.model

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class RgbaColor(
    val r: Float,
    val g: Float,
    val b: Float,
    val a: Float = 1f,
) {
    fun scaled(factor: Float): RgbaColor = RgbaColor(
        r = (r * factor).coerceAtLeast(0f),
        g = (g * factor).coerceAtLeast(0f),
        b = (b * factor).coerceAtLeast(0f),
        a = a,
    )

    fun withSaturation(saturation: Float): RgbaColor {
        val luma = 0.2126f * r + 0.7152f * g + 0.0722f * b
        return RgbaColor(
            r = (luma + (r - luma) * saturation).coerceIn(0f, 1.8f),
            g = (luma + (g - luma) * saturation).coerceIn(0f, 1.8f),
            b = (luma + (b - luma) * saturation).coerceIn(0f, 1.8f),
            a = a,
        )
    }

    fun toArgbInt(): Int {
        val ai = (a.coerceIn(0f, 1f) * 255f).toInt()
        val ri = (r.coerceIn(0f, 1f) * 255f).toInt()
        val gi = (g.coerceIn(0f, 1f) * 255f).toInt()
        val bi = (b.coerceIn(0f, 1f) * 255f).toInt()
        return (ai shl 24) or (ri shl 16) or (gi shl 8) or bi
    }

    fun lerp(other: RgbaColor, t: Float): RgbaColor {
        val k = t.coerceIn(0f, 1f)
        return RgbaColor(
            r = r + (other.r - r) * k,
            g = g + (other.g - g) * k,
            b = b + (other.b - b) * k,
            a = a + (other.a - a) * k,
        )
    }
}

data class ResolvedScenePalette(
    val primary: RgbaColor,
    val secondary: RgbaColor,
    val background: RgbaColor,
    val spotlight: RgbaColor,
    val isRainbowSparkles: Boolean = false,
)

object ColorPalette {

    private val cycleStops: List<SceneColorPreset> = listOf(
        SceneColorPreset.SUNSET_ORANGE,
        SceneColorPreset.FIRE_RED,
        SceneColorPreset.MAGENTA,
        SceneColorPreset.VIOLET,
        SceneColorPreset.DEEP_BLUE,
        SceneColorPreset.ELECTRIC_BLUE,
        SceneColorPreset.SEA_BLUE,
        SceneColorPreset.DARK_GREEN,
        SceneColorPreset.LIME_GREEN,
        SceneColorPreset.SUNSHINE_YELLOW,
        SceneColorPreset.PURPLE_GOLD,
        SceneColorPreset.SILVER_BLUE,
    )

    fun staticPalette(preset: SceneColorPreset): ResolvedScenePalette = when (preset) {
        SceneColorPreset.SUNSET_ORANGE -> ResolvedScenePalette(
            primary = RgbaColor(1.00f, 0.56f, 0.08f),
            secondary = RgbaColor(1.00f, 0.85f, 0.25f),
            background = RgbaColor(0.11f, 0.035f, 0.005f),
            spotlight = RgbaColor(1.00f, 0.45f, 0.06f),
        )
        SceneColorPreset.DARK_GREEN -> ResolvedScenePalette(
            primary = RgbaColor(0.10f, 0.88f, 0.22f),
            secondary = RgbaColor(0.55f, 1.00f, 0.35f),
            background = RgbaColor(0.01f, 0.08f, 0.015f),
            spotlight = RgbaColor(0.12f, 0.90f, 0.20f),
        )
        SceneColorPreset.FIRE_RED -> ResolvedScenePalette(
            primary = RgbaColor(1.00f, 0.22f, 0.06f),
            secondary = RgbaColor(1.00f, 0.68f, 0.14f),
            background = RgbaColor(0.12f, 0.015f, 0.005f),
            spotlight = RgbaColor(1.00f, 0.26f, 0.06f),
        )
        SceneColorPreset.DEEP_RED -> ResolvedScenePalette(
            primary = RgbaColor(0.95f, 0.08f, 0.14f),
            secondary = RgbaColor(1.00f, 0.36f, 0.26f),
            background = RgbaColor(0.10f, 0.008f, 0.015f),
            spotlight = RgbaColor(0.92f, 0.10f, 0.16f),
        )
        SceneColorPreset.DEEP_BLUE -> ResolvedScenePalette(
            primary = RgbaColor(0.12f, 0.46f, 1.00f),
            secondary = RgbaColor(0.45f, 0.78f, 1.00f),
            background = RgbaColor(0.008f, 0.025f, 0.10f),
            spotlight = RgbaColor(0.14f, 0.48f, 1.00f),
        )
        SceneColorPreset.SILVER_BLUE -> ResolvedScenePalette(
            primary = RgbaColor(0.84f, 0.92f, 1.00f),
            secondary = RgbaColor(0.24f, 0.62f, 1.00f),
            background = RgbaColor(0.012f, 0.032f, 0.085f),
            spotlight = RgbaColor(0.38f, 0.70f, 1.00f),
        )
        SceneColorPreset.SILVER_RED -> ResolvedScenePalette(
            primary = RgbaColor(0.96f, 0.94f, 0.95f),
            secondary = RgbaColor(1.00f, 0.18f, 0.20f),
            background = RgbaColor(0.09f, 0.012f, 0.02f),
            spotlight = RgbaColor(0.96f, 0.24f, 0.26f),
        )
        SceneColorPreset.PURPLE_GOLD -> ResolvedScenePalette(
            primary = RgbaColor(0.76f, 0.20f, 0.98f),
            secondary = RgbaColor(1.00f, 0.80f, 0.20f),
            background = RgbaColor(0.07f, 0.012f, 0.10f),
            spotlight = RgbaColor(0.82f, 0.28f, 0.96f),
        )
        SceneColorPreset.SUNSHINE_YELLOW -> ResolvedScenePalette(
            primary = RgbaColor(1.00f, 0.86f, 0.14f),
            secondary = RgbaColor(1.00f, 0.97f, 0.58f),
            background = RgbaColor(0.10f, 0.075f, 0.008f),
            spotlight = RgbaColor(1.00f, 0.84f, 0.16f),
        )
        SceneColorPreset.LIME_GREEN -> ResolvedScenePalette(
            primary = RgbaColor(0.56f, 1.00f, 0.12f),
            secondary = RgbaColor(0.86f, 1.00f, 0.42f),
            background = RgbaColor(0.035f, 0.09f, 0.008f),
            spotlight = RgbaColor(0.54f, 0.96f, 0.14f),
        )
        SceneColorPreset.SEA_BLUE -> ResolvedScenePalette(
            primary = RgbaColor(0.06f, 0.84f, 0.92f),
            secondary = RgbaColor(0.42f, 0.98f, 1.00f),
            background = RgbaColor(0.005f, 0.06f, 0.09f),
            spotlight = RgbaColor(0.08f, 0.80f, 0.95f),
        )
        SceneColorPreset.ELECTRIC_BLUE -> ResolvedScenePalette(
            primary = RgbaColor(0.10f, 0.72f, 1.00f),
            secondary = RgbaColor(0.55f, 0.92f, 1.00f),
            background = RgbaColor(0.008f, 0.045f, 0.11f),
            spotlight = RgbaColor(0.12f, 0.72f, 1.00f),
        )
        SceneColorPreset.VIOLET -> ResolvedScenePalette(
            primary = RgbaColor(0.64f, 0.16f, 1.00f),
            secondary = RgbaColor(0.90f, 0.50f, 1.00f),
            background = RgbaColor(0.06f, 0.01f, 0.11f),
            spotlight = RgbaColor(0.68f, 0.20f, 1.00f),
        )
        SceneColorPreset.MAGENTA -> ResolvedScenePalette(
            primary = RgbaColor(1.00f, 0.14f, 0.74f),
            secondary = RgbaColor(1.00f, 0.56f, 0.88f),
            background = RgbaColor(0.10f, 0.008f, 0.075f),
            spotlight = RgbaColor(1.00f, 0.18f, 0.78f),
        )
        SceneColorPreset.RAINBOW_SPARKLES -> ResolvedScenePalette(
            primary = RgbaColor(1.00f, 0.50f, 0.25f),
            secondary = RgbaColor(0.25f, 0.85f, 1.00f),
            background = RgbaColor(0.03f, 0.02f, 0.07f),
            spotlight = RgbaColor(0.75f, 0.42f, 1.00f),
            isRainbowSparkles = true,
        )
        SceneColorPreset.AUTO_CYCLE -> staticPalette(SceneColorPreset.SUNSET_ORANGE)
    }

    fun resolve(
        preset: SceneColorPreset,
        timeSeconds: Float,
        sweepSpeed: ColorSweepSpeed,
        saturation: Float,
    ): ResolvedScenePalette {
        val raw = when (preset) {
            SceneColorPreset.AUTO_CYCLE -> {
                val progress = (timeSeconds * sweepSpeed.speed * 0.045f) % cycleStops.size
                val positive = if (progress < 0f) progress + cycleStops.size else progress
                val idxA = positive.toInt() % cycleStops.size
                val idxB = (idxA + 1) % cycleStops.size
                val frac = positive - idxA
                val a = staticPalette(cycleStops[idxA])
                val b = staticPalette(cycleStops[idxB])
                ResolvedScenePalette(
                    primary = a.primary.lerp(b.primary, frac),
                    secondary = a.secondary.lerp(b.secondary, frac),
                    background = a.background.lerp(b.background, frac),
                    spotlight = a.spotlight.lerp(b.spotlight, frac),
                )
            }
            SceneColorPreset.RAINBOW_SPARKLES -> {
                val hue = ((timeSeconds * 0.08f) % 1f + 1f) % 1f
                val spot = hsvToRgb(hue, 0.85f, 0.95f)
                val bg = hsvToRgb(hue, 0.85f, 0.10f)
                ResolvedScenePalette(
                    primary = hsvToRgb(hue, 0.90f, 1.0f),
                    secondary = hsvToRgb((hue + 0.35f) % 1f, 0.90f, 1.0f),
                    background = bg,
                    spotlight = spot,
                    isRainbowSparkles = true,
                )
            }
            else -> staticPalette(preset)
        }

        val sat = saturation.coerceIn(0.3f, 1.6f)
        return ResolvedScenePalette(
            primary = raw.primary.withSaturation(sat),
            secondary = raw.secondary.withSaturation(sat),
            background = raw.background.withSaturation(sat),
            spotlight = raw.spotlight.withSaturation(sat),
            isRainbowSparkles = raw.isRainbowSparkles,
        )
    }

    fun resolveTreeLightsColor(option: TreeLightsColor): Pair<RgbaColor, RgbaColor> = when (option) {
        TreeLightsColor.WHITE -> RgbaColor(1.0f, 0.98f, 0.94f) to RgbaColor(0.92f, 0.96f, 1.0f)
        TreeLightsColor.MULTI_COLOR,
        TreeLightsColor.MULTI_COLOR_FASTER,
        TreeLightsColor.MULTI_COLOR_BRIGHTER,
        TreeLightsColor.MULTI_COLOR_FASTER_BRIGHTER,
        -> RgbaColor(1.0f, 0.35f, 0.20f) to RgbaColor(0.20f, 0.85f, 1.0f)

        TreeLightsColor.FIERY_RED -> RgbaColor(1.0f, 0.25f, 0.08f) to RgbaColor(1.0f, 0.65f, 0.15f)
        TreeLightsColor.DEEP_BLUE -> RgbaColor(0.15f, 0.45f, 1.0f) to RgbaColor(0.45f, 0.78f, 1.0f)
        TreeLightsColor.DEEP_RED -> RgbaColor(0.95f, 0.08f, 0.15f) to RgbaColor(1.0f, 0.35f, 0.25f)
        TreeLightsColor.SUNSHINE_YELLOW -> RgbaColor(1.0f, 0.90f, 0.18f) to RgbaColor(1.0f, 0.98f, 0.65f)
        TreeLightsColor.LIME_GREEN -> RgbaColor(0.50f, 1.0f, 0.15f) to RgbaColor(0.85f, 1.0f, 0.45f)
        TreeLightsColor.SEA_BLUE -> RgbaColor(0.08f, 0.88f, 0.92f) to RgbaColor(0.50f, 1.0f, 1.0f)
        TreeLightsColor.ELECTRIC_BLUE -> RgbaColor(0.12f, 0.72f, 1.0f) to RgbaColor(0.65f, 0.95f, 1.0f)
        TreeLightsColor.VIOLET -> RgbaColor(0.68f, 0.18f, 1.0f) to RgbaColor(0.92f, 0.55f, 1.0f)
        TreeLightsColor.MAGENTA -> RgbaColor(1.0f, 0.18f, 0.78f) to RgbaColor(1.0f, 0.60f, 0.90f)
    }

    fun swatchPreviewColors(preset: SceneColorPreset): Pair<Int, Int> = when (preset) {
        SceneColorPreset.AUTO_CYCLE -> 0xFFFF8A00.toInt() to 0xFF00C2FF.toInt()
        SceneColorPreset.RAINBOW_SPARKLES -> 0xFFFF2A85.toInt() to 0xFF2EFF7B.toInt()
        else -> {
            val p = staticPalette(preset)
            p.primary.toArgbInt() to p.secondary.toArgbInt()
        }
    }

    fun skyColors(sky: SkyColor): Pair<RgbaColor, RgbaColor> = when (sky) {
        SkyColor.DAY -> RgbaColor(0.14f, 0.38f, 0.70f) to RgbaColor(0.56f, 0.76f, 0.93f)
        SkyColor.NIGHT -> RgbaColor(0.02f, 0.05f, 0.12f) to RgbaColor(0.08f, 0.14f, 0.25f)
        SkyColor.BLACK -> RgbaColor(0.00f, 0.00f, 0.00f) to RgbaColor(0.03f, 0.03f, 0.05f)
        SkyColor.WHITE -> RgbaColor(0.76f, 0.82f, 0.89f) to RgbaColor(0.94f, 0.96f, 0.99f)
    }

    fun hsvToRgb(h: Float, s: Float, v: Float): RgbaColor {
        val hh = ((h % 1f) + 1f) % 1f * 6f
        val c = v * s
        val x = c * (1f - abs(hh % 2f - 1f))
        val m = v - c
        val (r1, g1, b1) = when (hh.toInt()) {
            0 -> Triple(c, x, 0f)
            1 -> Triple(x, c, 0f)
            2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c)
            4 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return RgbaColor(
            r = min(1f, max(0f, r1 + m)),
            g = min(1f, max(0f, g1 + m)),
            b = min(1f, max(0f, b1 + m)),
        )
    }
}
