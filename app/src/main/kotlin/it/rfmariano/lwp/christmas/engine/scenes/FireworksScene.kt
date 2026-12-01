package it.rfmariano.lwp.christmas.engine.scenes

import android.opengl.GLES20
import android.opengl.Matrix
import it.rfmariano.lwp.christmas.engine.GeometryGenerators
import it.rfmariano.lwp.christmas.engine.ParticleBatch
import it.rfmariano.lwp.christmas.engine.RenderContext
import it.rfmariano.lwp.christmas.engine.SceneRenderer
import it.rfmariano.lwp.christmas.model.ColorPalette
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.SkyColor
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import kotlin.math.pow
import kotlin.math.sin

class FireworksScene : SceneRenderer {
    private var cachedShellScale: Float = -1f
    private var cachedStarScale: Float = -1f
    private var cachedHSpread: Float = -1f
    private var cachedVSpread: Float = -1f
    private var shellBatches: List<ParticleBatch> = emptyList()
    private var starfieldBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())

    private val modelMatrix = FloatArray(16)
    private val mvp = FloatArray(16)

    private data class ShellConfig(
        val offsetTime: Float,
        val period: Float,
        val baseX: Float,
        val baseY: Float,
        val baseZ: Float,
        val maxRadius: Float,
        val hue: Float,
    )

    private val shells = listOf(
        ShellConfig(0.0f, 3.8f, -0.78f, 0.72f, -0.6f, 1.35f, 0.08f), // Gold
        ShellConfig(0.7f, 4.1f, 0.85f, 0.95f, -1.1f, 1.48f, 0.56f),  // Cyan-blue
        ShellConfig(1.4f, 3.6f, 0.05f, 1.15f, -0.4f, 1.30f, 0.86f),  // Magenta-pink
        ShellConfig(2.1f, 4.3f, -0.52f, -0.10f, -1.4f, 1.42f, 0.34f), // Emerald
        ShellConfig(2.8f, 3.9f, 0.62f, 0.15f, -0.9f, 1.28f, 0.02f),  // Crimson-orange
        ShellConfig(3.3f, 4.5f, -0.10f, 0.52f, -1.7f, 1.55f, 0.72f), // Violet
    )

    private fun ensureShellGeometry(particleScale: Float) {
        if (cachedShellScale == particleScale) return
        cachedShellScale = particleScale
        val sparks = (110 * particleScale).toInt().coerceIn(28, 420)
        shellBatches = List(shells.size) { idx ->
            ParticleBatch.fromParticles(GeometryGenerators.generateFireworkShell(sparks, seed = 6000 + idx * 97))
        }
    }

    private fun ensureStarfieldGeometry(ctx: RenderContext, particleScale: Float) {
        val hSpread = ctx.camera.horizontalSpreadFactor
        val vSpread = ctx.camera.verticalSpreadFactor
        if (cachedStarScale == particleScale && cachedHSpread == hSpread && cachedVSpread == vSpread) return
        cachedStarScale = particleScale
        cachedHSpread = hSpread
        cachedVSpread = vSpread
        starfieldBatch = ParticleBatch.fromParticles(
            GeometryGenerators.generateSuperSnowLayer(
                count = (220 * particleScale * hSpread * vSpread).toInt().coerceIn(40, 1200),
                minSize = 0.022f,
                maxSize = 0.075f,
                spread = 7.5f,
                seed = 6999,
                spreadX = 7.5f * hSpread,
                spreadY = 2.6f * vSpread,
            ),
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
        ensureShellGeometry(particleScale)
        ensureStarfieldGeometry(ctx, particleScale)
        ctx.drawSkyBackdrop(SkyColor.NIGHT, fadeAlpha)

        ctx.camera.applySwayCamera(
            timeSeconds = timeSeconds,
            motionEnabled = true,
            parallaxX = parallaxX,
            distance = 5.4f,
            lookY = 0.35f,
        )

        // Twinkling night sky stars
        ctx.drawSparkleBatch(
            batch = starfieldBatch,
            mvp = ctx.camera.mvpMatrix,
            phase = timeSeconds * 2.1f,
            color1 = RgbaColor(0.65f, 0.82f, 1.0f),
            color2 = RgbaColor(1.0f, 0.94f, 0.78f),
            alpha = fadeAlpha * 0.65f,
            sizeScale = settings.renderQuality.sizeBoost * 0.9f,
            rainbow = false,
            textureId = ctx.textures.sparkleTex,
        )

        renderBurstShells(
            ctx = ctx,
            particleScale = particleScale,
            quality = settings.renderQuality.sizeBoost,
            timeSeconds = timeSeconds,
            alpha = fadeAlpha,
            yBias = 0f,
            scaleMult = 1.0f,
        )
    }

    fun renderBurstShells(
        ctx: RenderContext,
        particleScale: Float,
        quality: Float,
        timeSeconds: Float,
        alpha: Float,
        yBias: Float = 0f,
        scaleMult: Float = 1f,
        maxShells: Int = shells.size,
    ) {
        ensureShellGeometry(particleScale)
        ctx.enableAdditiveBlending()
        val prog = ctx.shaders.fireworks
        prog.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ctx.textures.sparkleTex)
        GLES20.glUniform1i(prog.uniform("uSampler"), 0)
        GLES20.glUniform1f(prog.uniform("uAspectInv"), ctx.camera.aspectInv)

        val xSpread = (ctx.camera.aspectRatio / 0.75f).coerceIn(1f, 1.8f)
        val sizeComp = ctx.camera.particleSizeCompensation
        val count = maxShells.coerceAtMost(shells.size)
        for (i in 0 until count) {
            val cfg = shells[i]
            val tRaw = (timeSeconds + cfg.offsetTime) % cfg.period
            val cycleIdx = ((timeSeconds + cfg.offsetTime) / cfg.period).toInt()
            val life = (tRaw / cfg.period).coerceIn(0f, 1f)
            if (life > 0.92f) continue

            val expand = 1f - (1f - life).pow(2.4f)
            val radius = cfg.maxRadius * scaleMult * expand
            val droop = life * life * 0.58f * scaleMult
            val fade = when {
                life < 0.08f -> life / 0.08f
                life > 0.55f -> ((0.92f - life) / 0.37f).coerceIn(0f, 1f)
                else -> 1f
            } * alpha

            val driftX = sin(cycleIdx * 2.13f + i) * 0.55f * xSpread
            val driftY = sin(cycleIdx * 1.47f + i * 1.7f) * 0.32f
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, cfg.baseX * xSpread + driftX, cfg.baseY + yBias + driftY, cfg.baseZ)
            ctx.camera.computeModelMvp(modelMatrix, mvp)

            val hue = (cfg.hue + cycleIdx * 0.19f) % 1f
            val burstCol = ColorPalette.hsvToRgb(hue, 0.78f, 1.0f)

            GLES20.glUniformMatrix4fv(prog.uniform("uMvp"), 1, false, mvp, 0)
            GLES20.glUniform1f(prog.uniform("uPhase"), timeSeconds + i * 1.7f)
            GLES20.glUniform1f(prog.uniform("uRadius"), radius)
            GLES20.glUniform1f(prog.uniform("uDroop"), droop)
            GLES20.glUniform1f(prog.uniform("uParticleSize"), (1.15f - life * 0.35f) * quality * scaleMult * sizeComp)
            GLES20.glUniform4f(
                prog.uniform("uColor"),
                burstCol.r * fade * 1.35f,
                burstCol.g * fade * 1.35f,
                burstCol.b * fade * 1.35f,
                fade,
            )
            shellBatches[i].draw(prog)
        }
    }
}
