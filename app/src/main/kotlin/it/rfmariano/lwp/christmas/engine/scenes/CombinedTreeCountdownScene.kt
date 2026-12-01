package it.rfmariano.lwp.christmas.engine.scenes

import android.opengl.Matrix
import it.rfmariano.lwp.christmas.engine.GeometryGenerators
import it.rfmariano.lwp.christmas.engine.ParticleBatch
import it.rfmariano.lwp.christmas.engine.RenderContext
import it.rfmariano.lwp.christmas.engine.SceneRenderer
import it.rfmariano.lwp.christmas.model.CountdownCalculator
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import kotlin.math.sin

class CombinedTreeCountdownScene(
    private val treeScene: TreeScene,
) : SceneRenderer {
    private var lastDaysStr: String = ""
    private var lastHmsStr: String = ""
    private var cachedParticleScale: Float = -1f
    private var daysBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var hmsBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())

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
        ctx.drawSpotlightBackdrop(
            settings = settings,
            palette = palette,
            timeSeconds = timeSeconds,
            fadeAlpha = fadeAlpha,
            lightX = 0.50f,
            lightY = 0.88f,
        )

        ctx.camera.applySwayCamera(
            timeSeconds = timeSeconds,
            motionEnabled = settings.countdownCameraMotion,
            parallaxX = parallaxX,
            distance = 5.6f,
            lookY = 0.05f,
        )

        // Upper sparkling 3D Christmas tree
        treeScene.renderTreeRig(
            ctx = ctx,
            settings = settings,
            palette = palette,
            timeSeconds = timeSeconds,
            fadeAlpha = fadeAlpha,
            offsetY = 0.68f,
            treeScale = 0.72f,
            includeFloor = false,
            includeSnow = true,
        )

        // Lower sparkling countdown readout
        val state = CountdownCalculator.compute(
            event = settings.countdownEvent,
            customEpochDay = settings.customCountdownEpochDay,
            daysOnly = settings.daysOnly,
        )
        val daysStr = state.days.toString()
        val hmsStr = if (settings.daysOnly || state.isCelebrationDay) "" else state.formattedHms()
        val density = settings.effectiveParticleScale()

        if (cachedParticleScale != density) {
            cachedParticleScale = density
            lastDaysStr = ""
            lastHmsStr = ""
        }

        if (daysStr != lastDaysStr) {
            lastDaysStr = daysStr
            daysBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateParticleString(
                    text = daysStr,
                    scale = 0.68f,
                    centerY = -0.92f,
                    density = density,
                ),
            )
        }
        if (hmsStr != lastHmsStr) {
            lastHmsStr = hmsStr
            hmsBatch = if (hmsStr.isEmpty()) {
                ParticleBatch.fromParticles(emptyList())
            } else {
                ParticleBatch.fromParticles(
                    GeometryGenerators.generateParticleString(
                        text = hmsStr,
                        scale = 0.30f,
                        centerY = -1.62f,
                        density = density,
                    ),
                )
            }
        }

        val yShift = settings.countdownVerticalPosition * 0.8f
        val zoom = settings.countdownZoom.coerceIn(0.75f, 1.25f)
        val quality = settings.renderQuality.sizeBoost

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, yShift, 0.3f)
        Matrix.scaleM(modelMatrix, 0, zoom, zoom, zoom)
        ctx.camera.computeModelMvp(modelMatrix, mvp)

        ctx.drawSparkleBatch(
            batch = daysBatch,
            mvp = mvp,
            phase = timeSeconds * 3.0f,
            color1 = palette.primary,
            color2 = palette.secondary,
            alpha = fadeAlpha,
            sizeScale = quality * 1.05f * zoom,
            rainbow = palette.isRainbowSparkles,
            textureId = ctx.textures.sparkleTex,
        )

        if (!hmsBatch.isEmpty) {
            ctx.drawSparkleBatch(
                batch = hmsBatch,
                mvp = mvp,
                phase = timeSeconds * 2.6f,
                color1 = palette.secondary,
                color2 = RgbaColor(1f, 0.98f, 0.90f),
                alpha = fadeAlpha * 0.92f,
                sizeScale = quality * 0.88f * zoom,
                rainbow = palette.isRainbowSparkles,
                textureId = ctx.textures.sparkleTex,
            )
        }

        val (banner, traditional) = settings.activeCountdownBanner()
        ctx.drawTextBanner(
            text = banner,
            traditionalFont = traditional,
            centerX = 0f,
            centerY = -1.96f * zoom + yShift + sin(timeSeconds * 0.5f) * 0.02f,
            centerZ = 0.3f,
            widthWorld = 2.25f * zoom,
            color = palette.secondary.lerp(RgbaColor(1f, 0.98f, 0.92f), 0.7f),
            alpha = fadeAlpha * 0.88f,
        )
    }
}
