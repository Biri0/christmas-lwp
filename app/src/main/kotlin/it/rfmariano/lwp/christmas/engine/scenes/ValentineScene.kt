package it.rfmariano.lwp.christmas.engine.scenes

import android.opengl.Matrix
import it.rfmariano.lwp.christmas.engine.GeometryGenerators
import it.rfmariano.lwp.christmas.engine.ParticleBatch
import it.rfmariano.lwp.christmas.engine.RenderContext
import it.rfmariano.lwp.christmas.engine.SceneRenderer
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import kotlin.math.sin

class ValentineScene : SceneRenderer {
    private var cachedParticleScale: Float = -1f
    private var cachedSnowScale: Float = -1f
    private var cachedHSpread: Float = -1f
    private var cachedVSpread: Float = -1f
    private var heartBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var snowBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())

    private val modelMatrix = FloatArray(16)
    private val mvp = FloatArray(16)

    override fun render(
        ctx: RenderContext,
        settings: WallpaperSettings,
        palette: ResolvedScenePalette,
        timeSeconds: Float,
        parallaxX: Float,
        fadeAlpha: Float,
    ) {
        val particleScale = settings.effectiveParticleScale()
        val snowScale = particleScale * settings.snowDensity.particleMultiplier
        val hSpread = ctx.camera.horizontalSpreadFactor
        val vSpread = ctx.camera.verticalSpreadFactor

        if (cachedParticleScale != particleScale) {
            cachedParticleScale = particleScale
            heartBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateValentineHeart(particleScale),
            )
        }

        if (cachedSnowScale != snowScale || cachedHSpread != hSpread || cachedVSpread != vSpread) {
            cachedSnowScale = snowScale
            cachedHSpread = hSpread
            cachedVSpread = vSpread
            snowBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateAmbientSnow(
                    count = (280 * snowScale * hSpread * vSpread).toInt(),
                    spreadX = 5.6f * hSpread,
                    baseY = -2.6f * vSpread,
                ),
            )
        }

        val heartPalette = if (palette.isRainbowSparkles) {
            palette
        } else {
            ResolvedScenePalette(
                primary = palette.primary.lerp(RgbaColor(1.0f, 0.14f, 0.72f), 0.55f),
                secondary = palette.secondary.lerp(RgbaColor(1.0f, 0.55f, 0.88f), 0.55f),
                background = palette.background.lerp(RgbaColor(0.09f, 0.008f, 0.08f), 0.60f),
                spotlight = palette.spotlight.lerp(RgbaColor(0.95f, 0.16f, 0.78f), 0.60f),
            )
        }

        ctx.drawSpotlightBackdrop(
            settings = settings,
            palette = heartPalette,
            timeSeconds = timeSeconds,
            fadeAlpha = fadeAlpha,
            lightX = 0.50f + sin(timeSeconds * 0.25f) * 0.10f,
            lightY = 0.94f,
        )

        ctx.camera.applySwayCamera(
            timeSeconds = timeSeconds,
            motionEnabled = true,
            parallaxX = parallaxX,
            distance = 5.35f,
            lookY = 0.08f,
        )

        val heartbeat = 1.0f + 0.045f * sin(timeSeconds * 3.0f) + 0.02f * sin(timeSeconds * 6.0f)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, sin(timeSeconds * 0.45f) * 24f, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, heartbeat, heartbeat, heartbeat)
        ctx.camera.computeModelMvp(modelMatrix, mvp)

        ctx.drawSparkleBatch(
            batch = heartBatch,
            mvp = mvp,
            phase = timeSeconds * 3.1f,
            color1 = heartPalette.primary,
            color2 = heartPalette.secondary,
            alpha = fadeAlpha,
            sizeScale = settings.renderQuality.sizeBoost * 1.15f,
            rainbow = palette.isRainbowSparkles,
            textureId = ctx.textures.sparkleTex,
        )

        if (settings.snowDensity.particleMultiplier > 0f) {
            ctx.drawAmbientSnow(
                batch = snowBatch,
                mvp = ctx.camera.mvpMatrix,
                phase = timeSeconds * settings.snowSpeed.multiplier * 0.75f,
                color = heartPalette.secondary.lerp(RgbaColor(1f, 0.92f, 0.98f), 0.65f),
                alpha = fadeAlpha * 0.65f,
                sizeScale = settings.renderQuality.sizeBoost,
                fallHeight = 5.6f * vSpread,
            )
        }
    }
}
