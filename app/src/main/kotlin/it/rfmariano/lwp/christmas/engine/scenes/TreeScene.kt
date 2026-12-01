package it.rfmariano.lwp.christmas.engine.scenes

import android.opengl.Matrix
import it.rfmariano.lwp.christmas.engine.GeometryGenerators
import it.rfmariano.lwp.christmas.engine.ParticleBatch
import it.rfmariano.lwp.christmas.engine.RenderContext
import it.rfmariano.lwp.christmas.engine.SceneRenderer
import it.rfmariano.lwp.christmas.model.ColorPalette
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.TreeStyle
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import kotlin.math.cos
import kotlin.math.sin

class TreeScene : SceneRenderer {
    private var cachedStyle: TreeStyle? = null
    private var cachedParticleScale: Float = -1f
    private var cachedSnowScale: Float = -1f
    private var cachedHSpread: Float = -1f
    private var cachedVSpread: Float = -1f

    private var treeBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var lightsBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var floorBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var snowBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private val starBatch: ParticleBatch = ParticleBatch.fromParticles(GeometryGenerators.generateTreeStarTopper())

    private val modelMatrix = FloatArray(16)
    private val mvp = FloatArray(16)

    private fun ensureGeometry(ctx: RenderContext, settings: WallpaperSettings) {
        val style = settings.treeStyle
        val scale = settings.effectiveParticleScale()
        val snowScale = scale * settings.snowDensity.particleMultiplier
        val hSpread = ctx.camera.horizontalSpreadFactor
        val vSpread = ctx.camera.verticalSpreadFactor

        if (cachedStyle != style || cachedParticleScale != scale) {
            cachedStyle = style
            cachedParticleScale = scale
            treeBatch = ParticleBatch.fromParticles(GeometryGenerators.generateTreeParticles(style, scale))
            lightsBatch = ParticleBatch.fromParticles(GeometryGenerators.generateTreeLights(style, scale))
            floorBatch = ParticleBatch.fromParticles(GeometryGenerators.generateTreeFloorSparkles(scale))
        }

        if (cachedSnowScale != snowScale || cachedHSpread != hSpread || cachedVSpread != vSpread) {
            cachedSnowScale = snowScale
            cachedHSpread = hSpread
            cachedVSpread = vSpread
            snowBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateAmbientSnow(
                    count = (380 * snowScale * hSpread * vSpread).toInt(),
                    spreadX = 5.6f * hSpread,
                    baseY = -1.45f,
                ),
            )
        }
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

        // Volumetric spotlight backdrop
        ctx.drawSpotlightBackdrop(
            settings = settings,
            palette = palette,
            timeSeconds = timeSeconds,
            fadeAlpha = fadeAlpha,
            lightX = 0.48f + sin(timeSeconds * 0.25f) * 0.24f,
            lightY = 0.84f + cos(timeSeconds * 0.18f) * 0.06f,
        )

        ctx.camera.applyTreeCamera(
            modes = settings.orderedEnabledTreeCameras(),
            timeSeconds = timeSeconds,
            parallaxX = parallaxX,
        )

        renderTreeRig(
            ctx = ctx,
            settings = settings,
            palette = palette,
            timeSeconds = timeSeconds,
            fadeAlpha = fadeAlpha,
            offsetY = 0f,
            treeScale = 1f,
            includeFloor = true,
            includeSnow = true,
        )
    }

    fun renderTreeRig(
        ctx: RenderContext,
        settings: WallpaperSettings,
        palette: ResolvedScenePalette,
        timeSeconds: Float,
        fadeAlpha: Float,
        offsetY: Float,
        treeScale: Float,
        includeFloor: Boolean,
        includeSnow: Boolean,
    ) {
        ensureGeometry(ctx, settings)

        val qualityBoost = settings.renderQuality.sizeBoost
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, offsetY, 0f)
        Matrix.scaleM(modelMatrix, 0, treeScale, treeScale, treeScale)
        Matrix.rotateM(modelMatrix, 0, timeSeconds * 8f, 0f, 1f, 0f)
        ctx.camera.computeModelMvp(modelMatrix, mvp)

        // Subtle reflective floor sparkles beneath tree
        if (includeFloor) {
            ctx.drawSparkleBatch(
                batch = floorBatch,
                mvp = mvp,
                phase = timeSeconds * 2.2f,
                color1 = palette.primary.scaled(0.75f),
                color2 = palette.secondary.scaled(0.55f),
                alpha = fadeAlpha * 0.80f,
                sizeScale = qualityBoost * 0.9f,
                rainbow = palette.isRainbowSparkles,
                textureId = ctx.textures.softGlowTex,
            )
        }

        // Main sparkling 3D Christmas tree
        ctx.drawSparkleBatch(
            batch = treeBatch,
            mvp = mvp,
            phase = timeSeconds * 2.8f,
            color1 = palette.primary,
            color2 = palette.secondary,
            alpha = fadeAlpha,
            sizeScale = qualityBoost * 1.15f,
            rainbow = palette.isRainbowSparkles,
            textureId = ctx.textures.sparkleTex,
        )

        // Optional twinkling tree lights
        if (settings.showTreeLights) {
            val lightOpt = settings.treeLightsColor
            val (lc1, lc2) = ColorPalette.resolveTreeLightsColor(lightOpt)
            val brightness = lightOpt.brightnessMultiplier
            ctx.drawSparkleBatch(
                batch = lightsBatch,
                mvp = mvp,
                phase = timeSeconds * 3.2f * lightOpt.speedMultiplier,
                color1 = lc1.scaled(brightness),
                color2 = lc2.scaled(brightness),
                alpha = fadeAlpha,
                sizeScale = qualityBoost * (1.15f + if (brightness > 1.2f) 0.25f else 0f),
                rainbow = lightOpt.isMultiColor,
                textureId = ctx.textures.sparkleTex,
            )
        }

        // Brilliant star topper (pulsing gently)
        val starPulse = 0.92f + 0.16f * sin(timeSeconds * 3.6f)
        ctx.drawConstantBatch(
            batch = starBatch,
            mvp = mvp,
            color = RgbaColor(1f, 0.98f, 0.88f),
            alpha = fadeAlpha,
            sizeScale = qualityBoost * starPulse * 1.25f,
            textureId = ctx.textures.sparkleTex,
        )

        // Ambient falling snow sparkles
        if (includeSnow && settings.snowDensity.particleMultiplier > 0f) {
            ctx.drawAmbientSnow(
                batch = snowBatch,
                mvp = ctx.camera.mvpMatrix,
                phase = timeSeconds * settings.snowSpeed.multiplier,
                color = palette.secondary.lerp(RgbaColor(1f, 1f, 1f), 0.65f),
                alpha = fadeAlpha * 0.72f,
                sizeScale = qualityBoost,
            )
        }
    }
}
