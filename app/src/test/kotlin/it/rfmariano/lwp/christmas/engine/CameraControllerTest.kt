package it.rfmariano.lwp.christmas.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraControllerTest {

    @Test
    fun classicNineBySixteenUsesBaseFovAndUnitCompensation() {
        val m = CameraController.computeProjectionMetrics(1080, 1920)
        assertEquals(9f / 16f, m.aspectRatio, 0.001f)
        assertEquals(CameraController.BASE_FOV_Y_DEG, m.effectiveFovYDeg, 0.01f)
        assertEquals(1.0f, m.particleSizeCompensation, 0.001f)
        assertEquals(1.0f, m.horizontalSpreadFactor, 0.001f)
        assertEquals(1.0f, m.verticalSpreadFactor, 0.001f)
    }

    @Test
    fun tallPhonesPreserveHorizontalFramingAndPixelParticleSize() {
        val ref = CameraController.computeProjectionMetrics(1080, 1920)
        val refHalfWidth = 5.4f * ref.tanHalfFovY * ref.aspectRatio

        val tallResolutions = listOf(
            1080 to 2340, // 19.5:9
            1080 to 2400, // 20:9
            1080 to 2520, // 21:9
            904 to 2316,  // ~23:9 cover screen
        )

        for ((w, h) in tallResolutions) {
            val m = CameraController.computeProjectionMetrics(w, h)
            val halfWidth = 5.4f * m.tanHalfFovY * m.aspectRatio
            assertEquals("Horizontal visible width should match 9:16 for ${w}x$h", refHalfWidth, halfWidth, 0.005f)
            assertTrue("Vertical FOV should widen for tall phone ${w}x$h", m.effectiveFovYDeg > CameraController.BASE_FOV_Y_DEG)
            assertTrue("Particle size compensation should shrink for tall phone ${w}x$h", m.particleSizeCompensation < 1f)
            // Pixel height of particle (proportional to particleSizeCompensation * h) should match 9:16 for same width
            if (w == 1080) {
                assertEquals(1920f, m.particleSizeCompensation * h, 1.0f)
            }
            assertTrue("Vertical spread should increase for tall phone ${w}x$h", m.verticalSpreadFactor >= 1.25f)
        }
    }

    @Test
    fun wideFoldablesTabletsAndLandscapeKeepBaseVerticalFovAndExpandHorizontalSpread() {
        val wideResolutions = listOf(
            1812 to 2176, // Unfolded foldable (~5:6)
            2000 to 2000, // 1:1 square
            1920 to 1080, // 16:9 landscape
            2400 to 1080, // 20:9 landscape
        )

        for ((w, h) in wideResolutions) {
            val m = CameraController.computeProjectionMetrics(w, h)
            assertEquals(CameraController.BASE_FOV_Y_DEG, m.effectiveFovYDeg, 0.01f)
            assertEquals(1.0f, m.particleSizeCompensation, 0.001f)
            assertEquals(1.0f, m.verticalSpreadFactor, 0.001f)
            assertTrue("Horizontal spread should expand for ${w}x$h", m.horizontalSpreadFactor >= 1.5f)
        }
    }

    @Test
    fun extremeNarrowAspectClampsFovSafely() {
        val m = CameraController.computeProjectionMetrics(200, 2000)
        assertEquals(CameraController.MAX_FOV_Y_DEG, m.effectiveFovYDeg, 0.01f)
        assertTrue(m.particleSizeCompensation > 0f && m.particleSizeCompensation.isFinite())
    }
}
