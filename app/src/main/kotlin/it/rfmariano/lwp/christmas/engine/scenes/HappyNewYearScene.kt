package it.rfmariano.lwp.christmas.engine.scenes

import it.rfmariano.lwp.christmas.engine.GeometryGenerators
import it.rfmariano.lwp.christmas.engine.ParticleBatch
import it.rfmariano.lwp.christmas.engine.RenderContext
import it.rfmariano.lwp.christmas.engine.SceneRenderer
import it.rfmariano.lwp.christmas.model.CountdownCalculator
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import kotlin.math.sin

class HappyNewYearScene(
    private val fireworksScene: FireworksScene,
) : SceneRenderer {
    private var cachedYear: Int = -1
    private var cachedParticleScale: Float = -1f
    private var cachedSnowScale: Float = -1f
    private var yearBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var snowBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())

    override fun render(
        ctx: RenderContext,
        settings: WallpaperSettings,
        palette: ResolvedScenePalette,
        timeSeconds: Float,
        parallaxX: Float,
        fadeAlpha: Float,
    ) {
        val displayYear = CountdownCalculator.happyNewYearDisplayYear()
        val particleScale = settings.effectiveParticleScale()
        val snowScale = particleScale * settings.snowDensity.particleMultiplier
        if (displayYear != cachedYear || particleScale != cachedParticleScale) {
            cachedYear = displayYear
            cachedParticleScale = particleScale
            yearBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateParticleString(
                    text = displayYear.toString(),
                    scale = 0.78f,
                    centerY = -0.35f,
                    density = particleScale,
                ),
            )
        }
        if (snowScale != cachedSnowScale) {
            cachedSnowScale = snowScale
            snowBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateAmbientSnow((280 * snowScale).toInt()),
            )
        }

        ctx.drawSpotlightBackdrop(
            settings = settings,
            palette = palette,
            timeSeconds = timeSeconds,
            fadeAlpha = fadeAlpha,
            lightX = 0.34f + sin(timeSeconds * 0.24f) * 0.16f,
            lightY = 0.84f,
        )

        ctx.camera.applySwayCamera(
            timeSeconds = timeSeconds,
            motionEnabled = true,
            parallaxX = parallaxX,
            distance = 5.4f,
            lookY = 0.05f,
        )

        // Celebratory fireworks bursting behind the year
        fireworksScene.renderBurstShells(
            ctx = ctx,
            particleScale = particleScale,
            quality = settings.renderQuality.sizeBoost,
            timeSeconds = timeSeconds,
            alpha = fadeAlpha * 0.85f,
            yBias = 0.45f,
            scaleMult = 0.82f,
            maxShells = 4,
        )

        // Glowing script "Happy New Year!" banner
        ctx.drawTextBanner(
            text = "Happy New Year!",
            traditionalFont = false,
            centerX = 0f,
            centerY = 0.38f,
            centerZ = 0.2f,
            widthWorld = 2.75f,
            color = palette.secondary.lerp(RgbaColor(1f, 0.96f, 0.98f), 0.75f),
            alpha = fadeAlpha * 0.96f,
        )

        // Big sparkling 4-digit year
        ctx.drawSparkleBatch(
            batch = yearBatch,
            mvp = ctx.camera.mvpMatrix,
            phase = timeSeconds * 3.2f,
            color1 = palette.primary,
            color2 = palette.secondary,
            alpha = fadeAlpha,
            sizeScale = settings.renderQuality.sizeBoost * 1.18f,
            rainbow = palette.isRainbowSparkles,
            textureId = ctx.textures.sparkleTex,
        )

        if (settings.snowDensity.particleMultiplier > 0f) {
            ctx.drawAmbientSnow(
                batch = snowBatch,
                mvp = ctx.camera.mvpMatrix,
                phase = timeSeconds * settings.snowSpeed.multiplier,
                color = palette.secondary.lerp(RgbaColor(1f, 1f, 1f), 0.7f),
                alpha = fadeAlpha * 0.58f,
                sizeScale = settings.renderQuality.sizeBoost,
            )
        }
    }
}
