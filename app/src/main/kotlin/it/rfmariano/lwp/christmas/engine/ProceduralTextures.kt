package it.rfmariano.lwp.christmas.engine

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.opengl.GLES20
import android.opengl.GLUtils
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class TextTexture(
    val textureId: Int,
    val aspectRatio: Float,
)

class ProceduralTextures {
    val sparkleTex: Int
    val softGlowTex: Int
    val flareRaysTex: Int
    val lanternTex: Int

    private val textCache = LinkedHashMap<String, TextTexture>()

    init {
        sparkleTex = uploadBitmap(createSparkleBitmap(256), clamp = true)
        softGlowTex = uploadBitmap(createSoftGlowBitmap(128), clamp = true)
        flareRaysTex = uploadBitmap(createFlareRaysBitmap(256), clamp = false)
        lanternTex = uploadBitmap(createLanternAtlasBitmap(512), clamp = true)
    }

    fun getOrCreateTextTexture(text: String, traditionalFont: Boolean = false): TextTexture {
        val key = "${if (traditionalFont) "T" else "S"}|$text"
        textCache[key]?.let { return it }

        if (textCache.size >= 16) {
            val oldestKey = textCache.keys.first()
            textCache.remove(oldestKey)?.let { deleteTex(it.textureId) }
        }

        val bmp = createTextBannerBitmap(text, traditionalFont)
        val aspect = bmp.width.toFloat() / bmp.height.toFloat()
        val id = uploadBitmap(bmp, clamp = true)
        return TextTexture(id, aspect).also { textCache[key] = it }
    }

    fun release() {
        deleteTex(sparkleTex)
        deleteTex(softGlowTex)
        deleteTex(flareRaysTex)
        deleteTex(lanternTex)
        textCache.values.forEach { deleteTex(it.textureId) }
        textCache.clear()
    }

    private fun deleteTex(id: Int) {
        if (id != 0) {
            GLES20.glDeleteTextures(1, intArrayOf(id), 0)
        }
    }

    private fun uploadBitmap(bitmap: Bitmap, clamp: Boolean): Int {
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        val texId = ids[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        val wrap = if (clamp) GLES20.GL_CLAMP_TO_EDGE else GLES20.GL_REPEAT
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, wrap)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
        bitmap.recycle()
        return texId
    }

    private fun createSparkleBitmap(size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(size * size)
        val half = (size - 1) * 0.5f
        for (y in 0 until size) {
            val ny = (y - half) / half
            for (x in 0 until size) {
                val nx = (x - half) / half
                val r = sqrt(nx * nx + ny * ny)
                if (r >= 1.0f) {
                    pixels[y * size + x] = 0
                    continue
                }
                val edgeFade = (1f - r).pow(1.6f)
                val core = exp(-r * r * 14f)
                val halo = exp(-r * 3.4f) * 0.65f
                val hSpike = exp(-abs(ny) * 26f) * exp(-abs(nx) * 2.8f) * 0.85f
                val vSpike = exp(-abs(nx) * 26f) * exp(-abs(ny) * 2.8f) * 0.85f
                val d1 = abs(nx + ny) * 0.7071f
                val d2 = abs(nx - ny) * 0.7071f
                val diagSpike = (exp(-d1 * 34f) + exp(-d2 * 34f)) * exp(-r * 4.5f) * 0.40f
                val intensity = ((core + halo + hSpike + vSpike + diagSpike) * edgeFade).coerceIn(0f, 1f)
                val v = (intensity * 255f).toInt()
                pixels[y * size + x] = Color.argb(v, v, v, v)
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createSoftGlowBitmap(size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(size * size)
        val half = (size - 1) * 0.5f
        for (y in 0 until size) {
            val ny = (y - half) / half
            for (x in 0 until size) {
                val nx = (x - half) / half
                val r = sqrt(nx * nx + ny * ny)
                if (r >= 1.0f) {
                    pixels[y * size + x] = 0
                    continue
                }
                val falloff = ((1f - r * r).pow(2.2f) * (0.75f + 0.25f * exp(-r * r * 8f))).coerceIn(0f, 1f)
                val v = (falloff * 255f).toInt()
                pixels[y * size + x] = Color.argb(v, v, v, v)
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createFlareRaysBitmap(size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            val radial = y.toFloat() / (size - 1)
            val radialDecay = (1f - radial).pow(1.25f)
            for (x in 0 until size) {
                val theta = (x.toFloat() / size) * (2.0 * PI)
                val rayA = 0.5 + 0.5 * sin(theta * 11.0 + 0.4)
                val rayB = 0.5 + 0.5 * sin(theta * 23.0 - 1.1)
                val rayC = 0.5 + 0.5 * cos(theta * 37.0 + 2.3)
                val combined = (rayA.pow(2.0) * 0.50 + rayB.pow(3.0) * 0.32 + rayC.pow(4.0) * 0.18).toFloat()
                val intensity = (combined * radialDecay).coerceIn(0f, 1f)
                val v = (intensity * 255f).toInt()
                pixels[y * size + x] = Color.argb(255, v, v, v)
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createLanternAtlasBitmap(size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val half = size / 2f
        val chars = listOf("新", "年", "快", "樂")

        for (quad in 0 until 4) {
            val qx = (quad % 2) * half
            val qy = (quad / 2) * half

            // Warm lantern paper gradient from deep crimson top to glowing amber-white bottom
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    qx,
                    qy,
                    qx,
                    qy + half,
                    intArrayOf(
                        Color.rgb(62, 6, 4),
                        Color.rgb(175, 18, 10),
                        Color.rgb(245, 72, 16),
                        Color.rgb(255, 224, 150),
                    ),
                    floatArrayOf(0f, 0.35f, 0.72f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(qx, qy, qx + half, qy + half, bgPaint)

            // Candle inner hotspot near bottom center
            val flamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    qx + half * 0.5f,
                    qy + half * 0.84f,
                    half * 0.42f,
                    intArrayOf(
                        Color.argb(245, 255, 252, 224),
                        Color.argb(180, 255, 195, 70),
                        Color.argb(0, 255, 120, 20),
                    ),
                    floatArrayOf(0f, 0.48f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(qx, qy, qx + half, qy + half, flamePaint)

            // Subtle horizontal bamboo paper ribs
            val ribPaint = Paint().apply {
                color = Color.argb(42, 48, 6, 0)
                strokeWidth = 1.5f
            }
            var ry = qy + 8f
            while (ry < qy + half) {
                canvas.drawLine(qx, ry, qx + half, ry, ribPaint)
                ry += 9f
            }

            // Golden traditional calligraphy glyph with dark outline
            val textY = qy + half * 0.64f
            val textX = qx + half * 0.5f
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = half * 0.56f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                style = Paint.Style.STROKE
                strokeWidth = half * 0.032f
                color = Color.argb(215, 72, 12, 4)
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = half * 0.56f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                shader = LinearGradient(
                    qx,
                    qy + half * 0.22f,
                    qx,
                    qy + half * 0.72f,
                    intArrayOf(
                        Color.rgb(255, 130, 25),
                        Color.rgb(255, 210, 64),
                        Color.rgb(255, 244, 170),
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawText(chars[quad], textX, textY, strokePaint)
            canvas.drawText(chars[quad], textX, textY, fillPaint)
        }
        return bmp
    }

    private fun createTextBannerBitmap(text: String, traditionalFont: Boolean): Bitmap {
        val width = 768
        val height = 144
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val typeface = if (traditionalFont) {
            Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        } else {
            Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }

        val measurePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 74f
            textSkewX = if (traditionalFont) -0.18f else -0.24f
        }
        val measured = measurePaint.measureText(text).coerceAtLeast(1f)
        val fitScale = minOf(1f, (width - 72f) / measured)
        val finalSize = (74f * fitScale).coerceIn(28f, 76f)

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = finalSize
            textSkewX = measurePaint.textSkewX
            textAlign = Paint.Align.CENTER
            color = Color.argb(190, 255, 240, 200)
            maskFilter = BlurMaskFilter(12f, BlurMaskFilter.Blur.NORMAL)
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = finalSize
            textSkewX = measurePaint.textSkewX
            textAlign = Paint.Align.CENTER
            color = Color.WHITE
        }

        val fm = textPaint.fontMetrics
        val baseline = height * 0.5f - (fm.ascent + fm.descent) * 0.5f
        canvas.drawText(text, width * 0.5f, baseline, glowPaint)
        canvas.drawText(text, width * 0.5f, baseline, textPaint)
        return bmp
    }
}
