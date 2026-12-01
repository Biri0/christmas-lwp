package it.rfmariano.lwp.christmas.engine.scenes

import android.opengl.GLES20
import android.opengl.Matrix
import it.rfmariano.lwp.christmas.engine.GeometryGenerators
import it.rfmariano.lwp.christmas.engine.ParticleBatch
import it.rfmariano.lwp.christmas.engine.RenderContext
import it.rfmariano.lwp.christmas.engine.SceneRenderer
import it.rfmariano.lwp.christmas.model.CountdownCalculator
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

class CountdownScene : SceneRenderer {
    private var lastDaysStr: String = ""
    private var lastHmsStr: String = ""
    private var cachedParticleScale: Float = -1f
    private var cachedSnowScale: Float = -1f
    private var cachedHSpread: Float = -1f
    private var cachedVSpread: Float = -1f

    private var daysBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var hmsBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var snowBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())

    private val santaBatch: ParticleBatch =
        ParticleBatch.fromMorphParticles(GeometryGenerators.generateSantaReindeerParticles())
    private var trailBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())

    private val modelMatrix = FloatArray(16)
    private val mvp = FloatArray(16)

    private fun ensureGeometry(ctx: RenderContext, settings: WallpaperSettings) {
        val particleScale = settings.effectiveParticleScale()
        val snowScale = particleScale * settings.snowDensity.particleMultiplier
        val hSpread = ctx.camera.horizontalSpreadFactor
        val vSpread = ctx.camera.verticalSpreadFactor

        if (cachedParticleScale != particleScale) {
            cachedParticleScale = particleScale
            lastDaysStr = ""
            lastHmsStr = ""
            trailBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateTrailParticles((180 * particleScale).toInt()),
            )
        }

        if (cachedSnowScale != snowScale || cachedHSpread != hSpread || cachedVSpread != vSpread) {
            cachedSnowScale = snowScale
            cachedHSpread = hSpread
            cachedVSpread = vSpread
            snowBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateAmbientSnow(
                    count = (320 * snowScale * hSpread * vSpread).toInt(),
                    spreadX = 5.6f * hSpread,
                    baseY = -2.6f * vSpread,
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

        ctx.drawSpotlightBackdrop(
            settings = settings,
            palette = palette,
            timeSeconds = timeSeconds,
            fadeAlpha = fadeAlpha,
            lightX = 0.50f + sin(timeSeconds * 0.2f) * 0.14f,
            lightY = 0.90f,
        )

        ctx.camera.applySwayCamera(
            timeSeconds = timeSeconds,
            motionEnabled = settings.countdownCameraMotion,
            parallaxX = parallaxX,
            distance = 5.6f,
            lookY = 0f,
        )

        val state = CountdownCalculator.compute(
            event = settings.countdownEvent,
            customEpochDay = settings.customCountdownEpochDay,
            daysOnly = settings.daysOnly,
        )

        val daysStr = state.days.toString()
        val hmsStr = if (settings.daysOnly || state.isCelebrationDay) "" else state.formattedHms()
        val density = settings.effectiveParticleScale()

        if (daysStr != lastDaysStr) {
            lastDaysStr = daysStr
            val digitScale = when {
                daysStr.length >= 3 -> 0.85f
                daysStr.length == 2 -> 1.15f
                else -> 1.30f
            }
            daysBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateParticleString(
                    text = daysStr,
                    scale = digitScale,
                    centerY = 0.18f,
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
                        scale = 0.36f,
                        centerY = -0.88f,
                        density = density,
                    ),
                )
            }
        }

        val yOff = settings.countdownVerticalPosition * 2.2f
        val zoom = settings.countdownZoom
        val quality = settings.renderQuality.sizeBoost

        // Script banner title above the days number
        val (bannerText, traditional) = settings.activeCountdownBanner()
        ctx.drawTextBanner(
            text = bannerText,
            traditionalFont = traditional,
            centerX = 0f,
            centerY = yOff + 1.24f * zoom,
            centerZ = 0f,
            widthWorld = 2.58f * zoom,
            color = palette.secondary.lerp(RgbaColor(1f, 0.97f, 0.90f), 0.72f),
            alpha = fadeAlpha * 0.96f,
        )

        // Small "Days" label beside the big days counter
        val daysWord = if (state.days == 1L) "Day" else "Days"
        ctx.drawTextBanner(
            text = daysWord,
            traditionalFont = false,
            centerX = 0.96f * zoom,
            centerY = yOff - 0.44f * zoom,
            centerZ = 0f,
            widthWorld = 0.88f * zoom,
            color = palette.secondary.lerp(RgbaColor(1f, 0.95f, 0.85f), 0.55f),
            alpha = fadeAlpha * 0.88f,
        )

        // Sparkling particle numbers
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, yOff, 0f)
        Matrix.scaleM(modelMatrix, 0, zoom, zoom, zoom)
        ctx.camera.computeModelMvp(modelMatrix, mvp)

        ctx.drawSparkleBatch(
            batch = daysBatch,
            mvp = mvp,
            phase = timeSeconds * 3.1f,
            color1 = palette.primary,
            color2 = palette.secondary,
            alpha = fadeAlpha,
            sizeScale = quality * 1.2f * zoom,
            rainbow = palette.isRainbowSparkles,
            textureId = ctx.textures.sparkleTex,
        )

        if (!hmsBatch.isEmpty) {
            ctx.drawSparkleBatch(
                batch = hmsBatch,
                mvp = mvp,
                phase = timeSeconds * 2.7f,
                color1 = palette.primary.lerp(palette.secondary, 0.3f),
                color2 = palette.secondary.lerp(RgbaColor(1f, 1f, 1f), 0.25f),
                alpha = fadeAlpha * 0.94f,
                sizeScale = quality * 0.92f * zoom,
                rainbow = palette.isRainbowSparkles,
                textureId = ctx.textures.sparkleTex,
            )
        }

        // Flying Santa sleigh + reindeer silhouette & stardust trail
        if (settings.showSanta) {
            drawFlyingSanta(ctx, palette, timeSeconds, fadeAlpha, quality)
        }

        if (settings.snowDensity.particleMultiplier > 0f) {
            ctx.drawAmbientSnow(
                batch = snowBatch,
                mvp = ctx.camera.mvpMatrix,
                phase = timeSeconds * settings.snowSpeed.multiplier,
                color = palette.secondary.lerp(RgbaColor(1f, 1f, 1f), 0.7f),
                alpha = fadeAlpha * 0.65f,
                sizeScale = quality,
                fallHeight = 5.6f * ctx.camera.verticalSpreadFactor,
            )
        }
    }

    private fun drawFlyingSanta(
        ctx: RenderContext,
        palette: ResolvedScenePalette,
        timeSeconds: Float,
        fadeAlpha: Float,
        quality: Float,
    ) {
        val cyclePeriod = 15f
        val localT = (timeSeconds % cyclePeriod) / cyclePeriod
        // Santa flies across during the first 68% of the cycle
        if (localT > 0.68f) return
        val u = localT / 0.68f
        val envAlpha = sin(u * PI.toFloat()).coerceIn(0f, 1f) * fadeAlpha

        val halfSpan = max(3.4f, ctx.camera.visibleHalfWidthAt(5.95f) + 1.1f)
        val xPos = -halfSpan + u * (halfSpan * 2f)
        val yPos = 1.72f + sin(u * PI.toFloat()) * 0.52f
        val tiltDeg = (0.5f - u) * 16f
        val sizeComp = ctx.camera.particleSizeCompensation

        // Shimmering stardust trail behind the sleigh
        ctx.enableAdditiveBlending()
        val trailProg = ctx.shaders.trail
        trailProg.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ctx.textures.sparkleTex)
        GLES20.glUniform1i(trailProg.uniform("uSampler"), 0)
        GLES20.glUniformMatrix4fv(trailProg.uniform("uMvp"), 1, false, ctx.camera.mvpMatrix, 0)
        GLES20.glUniform1f(trailProg.uniform("uPhase"), timeSeconds * 2.4f)
        GLES20.glUniform1f(trailProg.uniform("uPhaseCycle"), (timeSeconds * 0.45f) % 1f)
        GLES20.glUniform4f(trailProg.uniform("uTrailPos"), xPos - 0.55f, yPos - 0.06f, xPos - 2.35f, yPos - 0.36f)
        GLES20.glUniform4f(
            trailProg.uniform("uColor1"),
            palette.secondary.r * envAlpha,
            palette.secondary.g * envAlpha,
            palette.secondary.b * envAlpha,
            envAlpha,
        )
        GLES20.glUniform4f(
            trailProg.uniform("uColor2"),
            palette.primary.r * envAlpha * 0.5f,
            palette.primary.g * envAlpha * 0.5f,
            palette.primary.b * envAlpha * 0.5f,
            envAlpha * 0.5f,
        )
        GLES20.glUniform1f(trailProg.uniform("uAspectInv"), ctx.camera.aspectInv)
        GLES20.glUniform1f(trailProg.uniform("uSizeScale"), quality * 0.95f * sizeComp)
        trailBatch.draw(trailProg, mixExtraAttrName = null)

        // Animated morphing reindeer + sleigh silhouette
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, xPos, yPos, -0.35f)
        Matrix.rotateM(modelMatrix, 0, tiltDeg, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, 0.72f, 0.72f, 0.72f)
        ctx.camera.computeModelMvp(modelMatrix, mvp)

        val gallop = 0.5f + 0.5f * sin(timeSeconds * 8.5f)
        val rProg = ctx.shaders.reindeer
        rProg.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ctx.textures.sparkleTex)
        GLES20.glUniform1i(rProg.uniform("uSampler"), 0)
        GLES20.glUniformMatrix4fv(rProg.uniform("uMvp"), 1, false, mvp, 0)
        GLES20.glUniform1f(rProg.uniform("uPhase"), timeSeconds * 3.0f)
        GLES20.glUniform1f(rProg.uniform("uInterp"), gallop)
        GLES20.glUniform4f(
            rProg.uniform("uColor1"),
            palette.secondary.r * envAlpha,
            palette.secondary.g * envAlpha,
            palette.secondary.b * envAlpha,
            envAlpha,
        )
        GLES20.glUniform4f(
            rProg.uniform("uColor2"),
            1f * envAlpha,
            0.96f * envAlpha,
            0.85f * envAlpha,
            envAlpha,
        )
        GLES20.glUniform1f(rProg.uniform("uAspectInv"), ctx.camera.aspectInv)
        GLES20.glUniform1f(rProg.uniform("uSizeScale"), quality * 0.9f * sizeComp)
        santaBatch.draw(
            program = rProg,
            posAttrName = "aPosPair",
            offsetUvAttrName = "aOffsetUv",
            mixExtraAttrName = "aMixPhase",
        )
    }
}
