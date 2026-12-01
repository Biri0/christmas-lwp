package it.rfmariano.lwp.christmas.engine.scenes

import android.opengl.GLES20
import it.rfmariano.lwp.christmas.engine.GeometryGenerators
import it.rfmariano.lwp.christmas.engine.ParticleBatch
import it.rfmariano.lwp.christmas.engine.RenderContext
import it.rfmariano.lwp.christmas.engine.SceneRenderer
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.SkyColor
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import kotlin.math.sin

class SnowScene : SceneRenderer {
    private var cachedSnowScale: Float = -1f
    private var cachedHSpread: Float = -1f
    private var cachedVSpread: Float = -1f

    private var farFlakes: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var midFlakes: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var bokehFlakes: ParticleBatch = ParticleBatch.fromParticles(emptyList())

    private fun ensureGeometry(ctx: RenderContext, settings: WallpaperSettings) {
        val mult = settings.snowDensity.particleMultiplier * settings.effectiveParticleScale()
        val hSpread = ctx.camera.horizontalSpreadFactor
        val vSpread = ctx.camera.verticalSpreadFactor
        if (cachedSnowScale == mult && cachedHSpread == hSpread && cachedVSpread == vSpread) return
        cachedSnowScale = mult
        cachedHSpread = hSpread
        cachedVSpread = vSpread

        if (mult <= 0f) {
            farFlakes = ParticleBatch.fromParticles(emptyList())
            midFlakes = ParticleBatch.fromParticles(emptyList())
            bokehFlakes = ParticleBatch.fromParticles(emptyList())
            return
        }

        val areaMult = hSpread * vSpread
        farFlakes = ParticleBatch.fromParticles(
            GeometryGenerators.generateSuperSnowLayer(
                count = (720 * mult * areaMult).toInt().coerceIn(40, 4200),
                minSize = 0.018f,
                maxSize = 0.040f,
                spread = 7.5f,
                seed = 3001,
                spreadX = 7.5f * hSpread,
                spreadY = 2.0f * vSpread,
            ),
        )
        midFlakes = ParticleBatch.fromParticles(
            GeometryGenerators.generateSuperSnowLayer(
                count = (340 * mult * areaMult).toInt().coerceIn(20, 2200),
                minSize = 0.045f,
                maxSize = 0.095f,
                spread = 5.4f,
                seed = 3002,
                spreadX = 5.4f * hSpread,
                spreadY = 2.0f * vSpread,
            ),
        )
        bokehFlakes = ParticleBatch.fromParticles(
            GeometryGenerators.generateSuperSnowLayer(
                count = (36 * mult * areaMult).toInt().coerceIn(4, 240),
                minSize = 0.16f,
                maxSize = 0.34f,
                spread = 3.6f,
                seed = 3003,
                spreadX = 3.6f * hSpread,
                spreadY = 2.0f * vSpread,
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
        ensureGeometry(ctx, settings)

        // Custom sky gradient backdrop (Day / Night / Black / White)
        ctx.drawSkyBackdrop(settings.skyColor, fadeAlpha)

        // Subtle moonlight/sunlight top glow on Night/Day skies
        if (settings.skyColor == SkyColor.NIGHT || settings.skyColor == SkyColor.DAY) {
            val glowColor = if (settings.skyColor == SkyColor.NIGHT) {
                RgbaColor(0.32f, 0.52f, 0.85f)
            } else {
                RgbaColor(0.85f, 0.92f, 1.0f)
            }
            ctx.enableAdditiveBlending()
            val prog = ctx.shaders.spotlightSmooth
            prog.use()
            GLES20.glUniform4f(prog.uniform("uColor"), glowColor.r, glowColor.g, glowColor.b, 1f)
            GLES20.glUniform4f(prog.uniform("uBgColor"), 0f, 0f, 0f, 0f)
            GLES20.glUniform2f(prog.uniform("uLightPos"), 0.5f + sin(timeSeconds * 0.15f) * 0.12f, 0.96f)
            GLES20.glUniform1f(prog.uniform("uBrightness"), 0.55f * fadeAlpha)
            GLES20.glUniform1f(prog.uniform("uSoftGlow"), 0f)
            GLES20.glUniform1f(prog.uniform("uAspect"), ctx.camera.aspectRatio)
            GLES20.glUniform1f(prog.uniform("uPhase"), timeSeconds)
            ctx.fullScreenQuad.draw(prog)
        }

        ctx.camera.applySwayCamera(
            timeSeconds = timeSeconds,
            motionEnabled = true,
            parallaxX = parallaxX,
            distance = 4.5f,
            lookY = 0f,
        )

        val flakeColor = if (settings.skyColor == SkyColor.WHITE) {
            RgbaColor(0.55f, 0.68f, 0.82f)
        } else {
            RgbaColor(0.95f, 0.97f, 1.0f)
        }

        val speed = settings.snowSpeed.multiplier
        val quality = settings.renderQuality.sizeBoost
        val flutter = 0.85f + 0.35f * sin(timeSeconds * 0.6f)

        drawSuperSnowLayer(ctx, farFlakes, timeSeconds * speed * 0.65f, flutter * 0.7f, flakeColor, fadeAlpha * 0.68f, quality)
        drawSuperSnowLayer(ctx, midFlakes, timeSeconds * speed * 0.95f, flutter * 1.0f, flakeColor, fadeAlpha * 0.88f, quality)
        drawSuperSnowLayer(ctx, bokehFlakes, timeSeconds * speed * 1.25f, flutter * 1.35f, flakeColor, fadeAlpha * 0.34f, quality)
    }

    private fun drawSuperSnowLayer(
        ctx: RenderContext,
        batch: ParticleBatch,
        phase: Float,
        flutter: Float,
        color: RgbaColor,
        alpha: Float,
        sizeScale: Float,
    ) {
        if (batch.isEmpty || alpha <= 0.005f) return
        if (color.r < 0.7f) {
            ctx.enableAlphaBlending()
        } else {
            ctx.enableAdditiveBlending()
        }
        val prog = ctx.shaders.superSnow
        prog.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ctx.textures.softGlowTex)
        GLES20.glUniform1i(prog.uniform("uSampler"), 0)
        GLES20.glUniformMatrix4fv(prog.uniform("uMvp"), 1, false, ctx.camera.mvpMatrix, 0)
        GLES20.glUniform1f(prog.uniform("uPhase"), phase)
        GLES20.glUniform1f(prog.uniform("uFlutter"), flutter)
        GLES20.glUniform4f(prog.uniform("uColor"), color.r * alpha, color.g * alpha, color.b * alpha, alpha)
        GLES20.glUniform1f(prog.uniform("uAspectInv"), ctx.camera.aspectInv)
        GLES20.glUniform1f(prog.uniform("uSizeScale"), sizeScale * ctx.camera.particleSizeCompensation)
        batch.draw(prog)
    }
}
