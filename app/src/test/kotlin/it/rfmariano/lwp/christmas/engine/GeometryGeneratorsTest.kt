package it.rfmariano.lwp.christmas.engine

import it.rfmariano.lwp.christmas.model.TreeStyle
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
}
