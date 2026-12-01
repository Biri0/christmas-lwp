package it.rfmariano.lwp.christmas.engine.scenes

import android.opengl.GLES20
import android.opengl.Matrix
import it.rfmariano.lwp.christmas.engine.GeometryGenerators
import it.rfmariano.lwp.christmas.engine.ParticleBatch
import it.rfmariano.lwp.christmas.engine.ParticleSpec
import it.rfmariano.lwp.christmas.engine.RenderContext
import it.rfmariano.lwp.christmas.engine.SceneRenderer
import it.rfmariano.lwp.christmas.engine.SimpleMesh
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import kotlin.math.cos
import kotlin.math.sin

class SkyLanternsScene(
    private val fireworksScene: FireworksScene,
) : SceneRenderer {
    private val lanternMesh: SimpleMesh
    private val flameGlowBatch: ParticleBatch
    private var embersBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var cachedParticleScale: Float = -1f
    private var cachedHSpread: Float = -1f
    private var cachedVSpread: Float = -1f

    private val modelMatrix = FloatArray(16)
    private val mvp = FloatArray(16)

    private data class LanternSpec(
        val quadrant: Int,
        val baseX: Float,
        val baseY: Float,
        val baseZ: Float,
        val scale: Float,
        val swayFreq: Float,
        val phase: Float,
        val riseSpeed: Float,
    )

    private val lanterns = listOf(
        // 4 hero lanterns spelling 新 年 快 樂 diagonally across the frame
        LanternSpec(0, -0.82f, 1.10f, -0.8f, 0.58f, 0.55f, 0.0f, 0.14f),
        LanternSpec(1, -0.24f, 0.35f, -0.35f, 0.68f, 0.48f, 1.4f, 0.16f),
        LanternSpec(2, 0.36f, -0.20f, 0.10f, 0.74f, 0.60f, 2.7f, 0.15f),
        LanternSpec(3, 0.94f, -0.42f, 0.35f, 0.78f, 0.52f, 4.1f, 0.17f),
        // 2 distant background lanterns for depth
        LanternSpec(0, -1.25f, -0.60f, -2.1f, 0.36f, 0.42f, 2.2f, 0.12f),
        LanternSpec(2, 1.10f, 1.25f, -2.4f, 0.34f, 0.46f, 5.0f, 0.11f),
    )

    init {
        val data = GeometryGenerators.generateLanternMesh(segments = 18, rings = 12)
        lanternMesh = SimpleMesh(data.vertices, data.indices, posComponents = 3)
        flameGlowBatch = ParticleBatch.fromParticles(
            listOf(ParticleSpec(0f, -0.45f, 0f, size = 0.38f, phaseOffset = 0f)),
        )
    }

    override fun render(
        ctx: RenderContext,
        settings: WallpaperSettings,
        palette: ResolvedScenePalette,
        timeSeconds: Float,
        parallaxX: Float,
        fadeAlpha: Float,
    ) {
        val particleScale = settings.effectiveParticleScale()
        val hSpread = ctx.camera.horizontalSpreadFactor
        val vSpread = ctx.camera.verticalSpreadFactor
        if (cachedParticleScale != particleScale || cachedHSpread != hSpread || cachedVSpread != vSpread) {
            cachedParticleScale = particleScale
            cachedHSpread = hSpread
            cachedVSpread = vSpread
            embersBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateAmbientSnow(
                    count = (220 * particleScale * hSpread * vSpread).toInt(),
                    spreadX = 5.6f * hSpread,
                    baseY = -2.6f * vSpread,
                ),
            )
        }

        // Warm festive red-amber spotlight backdrop
        val lanternPalette = ResolvedScenePalette(
            primary = RgbaColor(1.0f, 0.36f, 0.08f),
            secondary = RgbaColor(1.0f, 0.80f, 0.25f),
            background = RgbaColor(0.11f, 0.02f, 0.005f),
            spotlight = RgbaColor(0.95f, 0.32f, 0.06f),
        )
        ctx.drawSpotlightBackdrop(
            settings = settings,
            palette = lanternPalette,
            timeSeconds = timeSeconds,
            fadeAlpha = fadeAlpha,
            lightX = 0.50f,
            lightY = 0.96f,
        )

        ctx.camera.applySwayCamera(
            timeSeconds = timeSeconds,
            motionEnabled = true,
            parallaxX = parallaxX,
            distance = 5.7f,
            lookY = 0.15f,
        )

        // Subtle celebratory fireworks high in the background
        fireworksScene.renderBurstShells(
            ctx = ctx,
            particleScale = particleScale,
            quality = settings.renderQuality.sizeBoost,
            timeSeconds = timeSeconds * 0.85f,
            alpha = fadeAlpha * 0.60f,
            yBias = 0.95f,
            scaleMult = 0.62f,
            maxShells = 3,
        )

        // Draw 3D illuminated paper lanterns (sorted back-to-front by Z)
        val sorted = lanterns.sortedBy { it.baseZ }
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(true)
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT)
        ctx.enableAlphaBlending()
        GLES20.glDepthMask(true)

        val lProg = ctx.shaders.lantern
        lProg.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ctx.textures.lanternTex)
        GLES20.glUniform1i(lProg.uniform("uSampler"), 0)

        for (spec in sorted) {
            val bobY = sin(timeSeconds * spec.swayFreq + spec.phase) * 0.22f
            val swayX = cos(timeSeconds * spec.swayFreq * 0.7f + spec.phase) * 0.14f
            val tiltZ = sin(timeSeconds * spec.swayFreq + spec.phase) * 6.5f
            val rotY = -90f + sin(timeSeconds * 0.32f + spec.phase) * 18f
            val flicker = 0.92f + 0.10f * sin(timeSeconds * 7.3f + spec.phase)

            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, spec.baseX + swayX, spec.baseY + bobY, spec.baseZ)
            Matrix.rotateM(modelMatrix, 0, tiltZ, 0f, 0f, 1f)
            Matrix.rotateM(modelMatrix, 0, rotY, 0f, 1f, 0f)
            Matrix.scaleM(modelMatrix, 0, spec.scale, spec.scale, spec.scale)
            ctx.camera.computeModelMvp(modelMatrix, mvp)

            val qx = (spec.quadrant % 2) * 0.5f
            val qy = (spec.quadrant / 2) * 0.5f

            lProg.use()
            GLES20.glUniformMatrix4fv(lProg.uniform("uMvp"), 1, false, mvp, 0)
            GLES20.glUniform2f(lProg.uniform("uTexOffset"), qx, qy)
            GLES20.glUniform4f(lProg.uniform("uColor"), flicker, flicker, flicker, fadeAlpha)
            lanternMesh.draw(lProg)

            // Warm additive candle halo at the base of each lantern
            GLES20.glDisable(GLES20.GL_DEPTH_TEST)
            ctx.drawConstantBatch(
                batch = flameGlowBatch,
                mvp = mvp,
                color = RgbaColor(1.0f, 0.78f, 0.32f),
                alpha = fadeAlpha * 0.52f * flicker,
                sizeScale = spec.scale * 1.45f,
                textureId = ctx.textures.softGlowTex,
            )
            GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        }

        GLES20.glDisable(GLES20.GL_DEPTH_TEST)

        // Floating golden embers / sparkles
        ctx.drawAmbientSnow(
            batch = embersBatch,
            mvp = ctx.camera.mvpMatrix,
            phase = -timeSeconds * 0.45f,
            color = RgbaColor(1.0f, 0.75f, 0.35f),
            alpha = fadeAlpha * 0.60f,
            sizeScale = settings.renderQuality.sizeBoost * 0.85f,
            fallHeight = 5.6f * vSpread,
        )
    }
}
