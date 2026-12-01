package it.rfmariano.lwp.christmas.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPaletteTest {

    @Test
    fun allSixteenSceneColorPresetsResolveToFiniteNonNegativeColors() {
        for (preset in SceneColorPreset.entries) {
            val resolved = ColorPalette.resolve(
                preset = preset,
                timeSeconds = 12.5f,
                sweepSpeed = ColorSweepSpeed.FAST,
                saturation = 1.0f,
            )
            listOf(resolved.primary, resolved.secondary, resolved.background, resolved.spotlight).forEach { c ->
                assertTrue(c.r.isFinite() && c.r >= 0f)
                assertTrue(c.g.isFinite() && c.g >= 0f)
                assertTrue(c.b.isFinite() && c.b >= 0f)
            }
            if (preset == SceneColorPreset.RAINBOW_SPARKLES) {
                assertTrue(resolved.isRainbowSparkles)
            } else {
                assertFalse(resolved.isRainbowSparkles)
            }
        }
    }

    @Test
    fun autoCycleSmoothlyTransitionsOverTime() {
        val t0 = ColorPalette.resolve(SceneColorPreset.AUTO_CYCLE, 0f, ColorSweepSpeed.MEDIUM, 1.0f)
        val tLater = ColorPalette.resolve(SceneColorPreset.AUTO_CYCLE, 25f, ColorSweepSpeed.MEDIUM, 1.0f)
        val diff = kotlin.math.abs(t0.primary.r - tLater.primary.r) +
            kotlin.math.abs(t0.primary.g - tLater.primary.g) +
            kotlin.math.abs(t0.primary.b - tLater.primary.b)
        assertTrue("Expected auto-cycle color to shift over time", diff > 0.05f)
    }

    @Test
    fun allFourteenTreeLightModesResolveCleanly() {
        for (light in TreeLightsColor.entries) {
            val (c1, c2) = ColorPalette.resolveTreeLightsColor(light)
            assertTrue(c1.r.isFinite() && c1.g.isFinite() && c1.b.isFinite())
            assertTrue(c2.r.isFinite() && c2.g.isFinite() && c2.b.isFinite())
            assertTrue(light.speedMultiplier > 0f)
            assertTrue(light.brightnessMultiplier > 0f)
        }
    }
}
