package it.rfmariano.lwp.christmas.engine.scenes

import android.text.format.DateFormat
import it.rfmariano.lwp.christmas.engine.GeometryGenerators
import it.rfmariano.lwp.christmas.engine.ParticleBatch
import it.rfmariano.lwp.christmas.engine.RenderContext
import it.rfmariano.lwp.christmas.engine.SceneRenderer
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.sin

class ClockScene : SceneRenderer {
    private var lastTimeText: String = ""
    private var lastDateText: String = ""
    private var lastShowDate: Boolean? = null
    private var cachedParticleScale: Float = -1f
    private var cachedSnowScale: Float = -1f
    private var cachedHSpread: Float = -1f
    private var cachedVSpread: Float = -1f

    private var timeBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var dateBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())
    private var snowBatch: ParticleBatch = ParticleBatch.fromParticles(emptyList())

    private val fmt24 = DateTimeFormatter.ofPattern("HH:mm")
    private val fmt12 = DateTimeFormatter.ofPattern("h:mm")
    private val fmtDate = DateTimeFormatter.ofPattern("dd/MM/yy")

    override fun render(
        ctx: RenderContext,
        settings: WallpaperSettings,
        palette: ResolvedScenePalette,
        timeSeconds: Float,
        parallaxX: Float,
        fadeAlpha: Float,
    ) {
        val density = settings.effectiveParticleScale()
        val snowScale = density * settings.snowDensity.particleMultiplier
        val hSpread = ctx.camera.horizontalSpreadFactor
        val vSpread = ctx.camera.verticalSpreadFactor

        if (cachedParticleScale != density || lastShowDate != settings.showDateOnClock) {
            cachedParticleScale = density
            lastShowDate = settings.showDateOnClock
            lastTimeText = ""
            lastDateText = ""
        }

        if (cachedSnowScale != snowScale || cachedHSpread != hSpread || cachedVSpread != vSpread) {
            cachedSnowScale = snowScale
            cachedHSpread = hSpread
            cachedVSpread = vSpread
            snowBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateAmbientSnow(
                    count = (300 * snowScale * hSpread * vSpread).toInt(),
                    spreadX = 5.6f * hSpread,
                    baseY = -2.6f * vSpread,
                ),
            )
        }

        ctx.drawSpotlightBackdrop(
            settings = settings,
            palette = palette,
            timeSeconds = timeSeconds,
            fadeAlpha = fadeAlpha,
            lightX = 0.50f + sin(timeSeconds * 0.18f) * 0.10f,
            lightY = 0.94f,
        )

        ctx.camera.applySwayCamera(
            timeSeconds = timeSeconds,
            motionEnabled = settings.clockCameraMotion,
            parallaxX = parallaxX,
            distance = 5.5f,
            lookY = 0f,
        )

        val now = ZonedDateTime.now()
        val is24h = DateFormat.is24HourFormat(ctx.appContext)
        val timeText = now.format(if (is24h) fmt24 else fmt12)
        val dateText = if (settings.showDateOnClock) now.format(fmtDate) else ""

        if (timeText != lastTimeText) {
            lastTimeText = timeText
            timeBatch = ParticleBatch.fromParticles(
                GeometryGenerators.generateParticleString(
                    text = timeText,
                    scale = 0.64f,
                    centerY = if (settings.showDateOnClock) 0.28f else 0.05f,
                    density = density,
                ),
            )
        }

        if (dateText != lastDateText) {
            lastDateText = dateText
            dateBatch = if (dateText.isEmpty()) {
                ParticleBatch.fromParticles(emptyList())
            } else {
                ParticleBatch.fromParticles(
                    GeometryGenerators.generateParticleString(
                        text = dateText,
                        scale = 0.30f,
                        centerY = -0.58f,
                        density = density,
                    ),
                )
            }
        }

        val quality = settings.renderQuality.sizeBoost
        ctx.drawSparkleBatch(
            batch = timeBatch,
            mvp = ctx.camera.mvpMatrix,
            phase = timeSeconds * 3.0f,
            color1 = palette.primary,
            color2 = palette.secondary,
            alpha = fadeAlpha,
            sizeScale = quality * 1.18f,
            rainbow = palette.isRainbowSparkles,
            textureId = ctx.textures.sparkleTex,
        )

        if (!dateBatch.isEmpty) {
            ctx.drawSparkleBatch(
                batch = dateBatch,
                mvp = ctx.camera.mvpMatrix,
                phase = timeSeconds * 2.5f,
                color1 = palette.secondary,
                color2 = RgbaColor(1f, 0.98f, 0.95f),
                alpha = fadeAlpha * 0.92f,
                sizeScale = quality * 0.92f,
                rainbow = palette.isRainbowSparkles,
                textureId = ctx.textures.sparkleTex,
            )
        }

        if (settings.snowDensity.particleMultiplier > 0f) {
            ctx.drawAmbientSnow(
                batch = snowBatch,
                mvp = ctx.camera.mvpMatrix,
                phase = timeSeconds * settings.snowSpeed.multiplier,
                color = palette.secondary.lerp(RgbaColor(1f, 1f, 1f), 0.72f),
                alpha = fadeAlpha * 0.64f,
                sizeScale = quality,
                fallHeight = 5.6f * vSpread,
            )
        }
    }
}
