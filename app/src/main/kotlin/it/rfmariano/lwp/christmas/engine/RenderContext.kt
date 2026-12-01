package it.rfmariano.lwp.christmas.engine

import android.content.Context
import android.opengl.GLES20
import android.opengl.Matrix
import it.rfmariano.lwp.christmas.model.ColorPalette
import it.rfmariano.lwp.christmas.model.ResolvedScenePalette
import it.rfmariano.lwp.christmas.model.RgbaColor
import it.rfmariano.lwp.christmas.model.SkyColor
import it.rfmariano.lwp.christmas.model.SpotlightType
import it.rfmariano.lwp.christmas.model.WallpaperSettings
import kotlin.math.cos
import kotlin.math.sin

class RenderContext(
    val appContext: Context,
    val shaders: ShaderLibrary,
    val textures: ProceduralTextures,
    val camera: CameraController,
    val fullScreenQuad: SimpleMesh,
    val unitQuad3D: SimpleMesh,
) {
    private val tempModel = FloatArray(16)
    private val tempMvp = FloatArray(16)

    fun enableAdditiveBlending() {
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        GLES20.glDepthMask(false)
    }

    fun enableAlphaBlending() {
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDepthMask(false)
    }

    fun drawSpotlightBackdrop(
        settings: WallpaperSettings,
        palette: ResolvedScenePalette,
        timeSeconds: Float,
        fadeAlpha: Float,
        lightX: Float = 0.5f + sin(timeSeconds * 0.22f) * 0.22f,
        lightY: Float = 0.86f + cos(timeSeconds * 0.19f) * 0.06f,
    ) {
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_BLEND)

        val bg = palette.background.scaled(fadeAlpha)
        if (settings.spotlightType == SpotlightType.OFF || settings.spotlightBrightness <= 0.01f) {
            val skyProg = shaders.sky
            skyProg.use()
            GLES20.glUniform4f(skyProg.uniform("uTopColor"), bg.r * 0.7f, bg.g * 0.7f, bg.b * 0.7f, 1f)
            GLES20.glUniform4f(skyProg.uniform("uBottomColor"), bg.r * 1.4f, bg.g * 1.4f, bg.b * 1.4f, 1f)
            GLES20.glUniform1f(skyProg.uniform("uAlpha"), 1f)
            fullScreenQuad.draw(skyProg)
            return
        }

        val brightness = settings.spotlightBrightness * fadeAlpha
        when (settings.spotlightType) {
            SpotlightType.RADIANT_FLARE -> {
                val prog = shaders.spotlightFlare
                prog.use()
                GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures.flareRaysTex)
                GLES20.glUniform1i(prog.uniform("uSampler"), 0)
                GLES20.glUniform4f(prog.uniform("uColor"), palette.spotlight.r, palette.spotlight.g, palette.spotlight.b, 1f)
                GLES20.glUniform4f(prog.uniform("uBgColor"), bg.r, bg.g, bg.b, 1f)
                GLES20.glUniform2f(prog.uniform("uLightPos"), lightX, lightY)
                GLES20.glUniform1f(prog.uniform("uBrightness"), brightness)
                GLES20.glUniform1f(prog.uniform("uAspect"), camera.aspectRatio)
                GLES20.glUniform1f(prog.uniform("uPhase"), timeSeconds)
                fullScreenQuad.draw(prog)
            }
            SpotlightType.SMOOTH, SpotlightType.SOFT_UNDERWATER_GLOW -> {
                val prog = shaders.spotlightSmooth
                prog.use()
                GLES20.glUniform4f(prog.uniform("uColor"), palette.spotlight.r, palette.spotlight.g, palette.spotlight.b, 1f)
                GLES20.glUniform4f(prog.uniform("uBgColor"), bg.r, bg.g, bg.b, 1f)
                GLES20.glUniform2f(prog.uniform("uLightPos"), lightX, lightY)
                GLES20.glUniform1f(prog.uniform("uBrightness"), brightness)
                GLES20.glUniform1f(
                    prog.uniform("uSoftGlow"),
                    if (settings.spotlightType == SpotlightType.SOFT_UNDERWATER_GLOW) 1f else 0f,
                )
                GLES20.glUniform1f(prog.uniform("uAspect"), camera.aspectRatio)
                GLES20.glUniform1f(prog.uniform("uPhase"), timeSeconds)
                fullScreenQuad.draw(prog)
            }
            SpotlightType.OFF -> Unit
        }
    }

    fun drawSkyBackdrop(skyColor: SkyColor, fadeAlpha: Float) {
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_BLEND)
        val (top, bottom) = ColorPalette.skyColors(skyColor)
        val prog = shaders.sky
        prog.use()
        GLES20.glUniform4f(prog.uniform("uTopColor"), top.r, top.g, top.b, 1f)
        GLES20.glUniform4f(prog.uniform("uBottomColor"), bottom.r, bottom.g, bottom.b, 1f)
        GLES20.glUniform1f(prog.uniform("uAlpha"), fadeAlpha)
        fullScreenQuad.draw(prog)
    }

    fun drawSparkleBatch(
        batch: ParticleBatch,
        mvp: FloatArray,
        phase: Float,
        color1: RgbaColor,
        color2: RgbaColor,
        alpha: Float,
        sizeScale: Float = 1f,
        rainbow: Boolean = false,
        textureId: Int = textures.sparkleTex,
    ) {
        if (batch.isEmpty || alpha <= 0.005f) return
        enableAdditiveBlending()
        val prog = if (rainbow) shaders.sparkleRainbow else shaders.sparkle
        prog.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(prog.uniform("uSampler"), 0)
        GLES20.glUniformMatrix4fv(prog.uniform("uMvp"), 1, false, mvp, 0)
        GLES20.glUniform1f(prog.uniform("uPhase"), phase)
        GLES20.glUniform4f(prog.uniform("uColor1"), color1.r * alpha, color1.g * alpha, color1.b * alpha, alpha)
        if (!rainbow) {
            GLES20.glUniform4f(prog.uniform("uColor2"), color2.r * alpha, color2.g * alpha, color2.b * alpha, alpha)
        }
        GLES20.glUniform1f(prog.uniform("uAspectInv"), camera.aspectInv)
        GLES20.glUniform1f(prog.uniform("uSizeScale"), sizeScale * camera.particleSizeCompensation)
        batch.draw(prog)
    }

    fun drawConstantBatch(
        batch: ParticleBatch,
        mvp: FloatArray,
        color: RgbaColor,
        alpha: Float,
        sizeScale: Float = 1f,
        textureId: Int = textures.sparkleTex,
    ) {
        if (batch.isEmpty || alpha <= 0.005f) return
        enableAdditiveBlending()
        val prog = shaders.constantParticle
        prog.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(prog.uniform("uSampler"), 0)
        GLES20.glUniformMatrix4fv(prog.uniform("uMvp"), 1, false, mvp, 0)
        GLES20.glUniform4f(prog.uniform("uColor"), color.r * alpha, color.g * alpha, color.b * alpha, alpha)
        GLES20.glUniform1f(prog.uniform("uAspectInv"), camera.aspectInv)
        GLES20.glUniform1f(prog.uniform("uSizeScale"), sizeScale * camera.particleSizeCompensation)
        batch.draw(prog, mixExtraAttrName = null)
    }

    fun drawAmbientSnow(
        batch: ParticleBatch,
        mvp: FloatArray,
        phase: Float,
        color: RgbaColor,
        alpha: Float,
        sizeScale: Float = 1f,
        fallHeight: Float = 5.2f * camera.verticalSpreadFactor,
    ) {
        if (batch.isEmpty || alpha <= 0.005f) return
        enableAdditiveBlending()
        val prog = shaders.snow
        prog.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures.softGlowTex)
        GLES20.glUniform1i(prog.uniform("uSampler"), 0)
        GLES20.glUniformMatrix4fv(prog.uniform("uMvp"), 1, false, mvp, 0)
        GLES20.glUniform1f(prog.uniform("uPhase"), phase)
        GLES20.glUniform4f(prog.uniform("uColor"), color.r * alpha, color.g * alpha, color.b * alpha, alpha)
        GLES20.glUniform1f(prog.uniform("uAspectInv"), camera.aspectInv)
        GLES20.glUniform1f(prog.uniform("uSizeScale"), sizeScale * camera.particleSizeCompensation)
        GLES20.glUniform1f(prog.uniform("uFallHeight"), fallHeight)
        batch.draw(prog)
    }

    fun drawTextBanner(
        text: String,
        traditionalFont: Boolean,
        centerX: Float,
        centerY: Float,
        centerZ: Float,
        widthWorld: Float,
        color: RgbaColor,
        alpha: Float,
    ) {
        if (text.isBlank() || alpha <= 0.005f) return
        val tex = textures.getOrCreateTextTexture(text, traditionalFont)
        val heightWorld = widthWorld / tex.aspectRatio

        Matrix.setIdentityM(tempModel, 0)
        Matrix.translateM(tempModel, 0, centerX, centerY, centerZ)
        Matrix.scaleM(tempModel, 0, widthWorld, heightWorld, 1f)
        camera.computeModelMvp(tempModel, tempMvp)

        enableAlphaBlending()
        val prog = shaders.textQuad
        prog.use()
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex.textureId)
        GLES20.glUniform1i(prog.uniform("uSampler"), 0)
        GLES20.glUniformMatrix4fv(prog.uniform("uMvp"), 1, false, tempMvp, 0)
        GLES20.glUniform4f(prog.uniform("uColor"), color.r, color.g, color.b, alpha)
        unitQuad3D.draw(prog)
    }
}

interface SceneRenderer {
    fun render(
        ctx: RenderContext,
        settings: WallpaperSettings,
        palette: ResolvedScenePalette,
        timeSeconds: Float,
        parallaxX: Float,
        fadeAlpha: Float,
    )
}
