package it.rfmariano.lwp.christmas.engine

import it.rfmariano.lwp.christmas.model.DetailLevel
import it.rfmariano.lwp.christmas.model.TreeStyle
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import org.junit.Assert.assertTrue
import org.junit.Test

class GeometryGeneratorsTest {

    @Test
    fun allTreeStylesGenerateValidFiniteParticles() {
        for (style in TreeStyle.entries) {
            val particles = GeometryGenerators.generateTreeParticles(style, 1.0f)
            assertTrue("Tree style $style should generate particles", particles.size >= 700)
            particles.forEach { p ->
                assertTrue(p.x.isFinite() && p.y.isFinite() && p.z.isFinite())
                assertTrue(p.size > 0f && p.size.isFinite())
            }
        }
    }

    @Test
    fun particleDigitsGenerateParticlesForAllCharacters() {
        val text = "0123456789:/-."
        val particles = GeometryGenerators.generateParticleString(text, scale = 0.8f, density = 1.0f)
        assertTrue("Expected dense particles for digit string", particles.size > 200)
        particles.forEach { p ->
            assertTrue(p.x.isFinite() && p.y.isFinite() && p.z.isFinite())
            assertTrue(p.size > 0f)
        }
    }

    @Test
    fun heartLanternFireworksAndSantaGenerateValidGeometry() {
        val heart = GeometryGenerators.generateValentineHeart(1.0f)
        assertTrue(heart.size >= 500)

        val shell = GeometryGenerators.generateFireworkShell(100, seed = 42)
        assertTrue(shell.size == 300)

        val santa = GeometryGenerators.generateSantaReindeerParticles()
        assertTrue(santa.size > 100)

        val lantern = GeometryGenerators.generateLanternMesh(segments = 16, rings = 10)
        assertTrue(lantern.vertices.isNotEmpty())
        assertTrue(lantern.indices.isNotEmpty())
        assertTrue(lantern.vertices.all { it.isFinite() })
    }

    @Test
    fun particleDensityScalesParticleCountsMonotonically() {
        val sparseSettings = WallpaperSettings(detailLevel = DetailLevel.HIGH, particleDensity = 0.25f)
        val defaultSettings = WallpaperSettings(detailLevel = DetailLevel.HIGH, particleDensity = 1.0f)
        val denseSettings = WallpaperSettings(detailLevel = DetailLevel.HIGH, particleDensity = 2.0f)

        val sparseTree = GeometryGenerators.generateTreeParticles(TreeStyle.CIRCULAR_SPIRAL, sparseSettings.effectiveParticleScale())
        val defaultTree = GeometryGenerators.generateTreeParticles(TreeStyle.CIRCULAR_SPIRAL, defaultSettings.effectiveParticleScale())
        val denseTree = GeometryGenerators.generateTreeParticles(TreeStyle.CIRCULAR_SPIRAL, denseSettings.effectiveParticleScale())

        assertTrue(sparseTree.size < defaultTree.size)
        assertTrue(defaultTree.size < denseTree.size)

        val sparseHeart = GeometryGenerators.generateValentineHeart(sparseSettings.effectiveParticleScale())
        val denseHeart = GeometryGenerators.generateValentineHeart(denseSettings.effectiveParticleScale())
        assertTrue(sparseHeart.size < denseHeart.size)

        val sparseText = GeometryGenerators.generateParticleString("25", scale = 1.0f, density = sparseSettings.effectiveParticleScale())
        val defaultText = GeometryGenerators.generateParticleString("25", scale = 1.0f, density = defaultSettings.effectiveParticleScale())
        val denseText = GeometryGenerators.generateParticleString("25", scale = 1.0f, density = denseSettings.effectiveParticleScale())
        assertTrue(sparseText.size < defaultText.size)
        assertTrue(defaultText.size < denseText.size)
    }

    @Test
    fun clockDigitsScaleProportionallyWithDensityLikeTree() {
        val sparseScale = WallpaperSettings(detailLevel = DetailLevel.HIGH, particleDensity = 0.25f).effectiveParticleScale()
        val defaultScale = WallpaperSettings(detailLevel = DetailLevel.HIGH, particleDensity = 1.0f).effectiveParticleScale()
        val denseScale = WallpaperSettings(detailLevel = DetailLevel.HIGH, particleDensity = 2.0f).effectiveParticleScale()

        val treeSparse = GeometryGenerators.generateTreeParticles(TreeStyle.CIRCULAR_SPIRAL, sparseScale).size
        val treeDefault = GeometryGenerators.generateTreeParticles(TreeStyle.CIRCULAR_SPIRAL, defaultScale).size
        val treeDense = GeometryGenerators.generateTreeParticles(TreeStyle.CIRCULAR_SPIRAL, denseScale).size

        val treeLowRatio = treeSparse.toFloat() / treeDefault
        val treeHighRatio = treeDense.toFloat() / treeDefault

        // Curved digits and colons must scale linearly across the full density range without stalling
        for (sample in listOf("00:00", "18:08", "10:58", "01/12/26", "23")) {
            val sparse = GeometryGenerators.generateParticleString(sample, scale = 0.64f, density = sparseScale).size
            val default = GeometryGenerators.generateParticleString(sample, scale = 0.64f, density = defaultScale).size
            val dense = GeometryGenerators.generateParticleString(sample, scale = 0.64f, density = denseScale).size

            assertTrue("Expected sparse < default for $sample ($sparse vs $default)", sparse < default)
            assertTrue("Expected default < dense for $sample ($default vs $dense)", default < dense)

            val lowRatio = sparse.toFloat() / default
            val highRatio = dense.toFloat() / default
            assertTrue(
                "Low density ratio for $sample ($lowRatio) should match tree ($treeLowRatio)",
                kotlin.math.abs(lowRatio - treeLowRatio) < 0.05f,
            )
            assertTrue(
                "High density ratio for $sample ($highRatio) should match tree ($treeHighRatio)",
                kotlin.math.abs(highRatio - treeHighRatio) < 0.05f,
            )
        }
    }
}
