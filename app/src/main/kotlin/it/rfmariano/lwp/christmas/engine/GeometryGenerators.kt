package it.rfmariano.lwp.christmas.engine

import it.rfmariano.lwp.christmas.model.TreeStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class MeshData(
    val vertices: FloatArray,
    val indices: ShortArray,
)

object GeometryGenerators {

    fun generateTreeParticles(style: TreeStyle, detailScale: Float): List<ParticleSpec> {
        val rng = Random(420711)
        val baseCount = (2200 * detailScale).toInt().coerceIn(250, 9000)
        val out = ArrayList<ParticleSpec>(baseCount + 128)
        val height = 3.1f
        val baseY = -1.35f
        val maxRadius = 1.22f

        when (style) {
            TreeStyle.CIRCULAR_SPIRAL -> {
                val turns = 9.5f
                for (i in 0 until baseCount) {
                    val u = i.toFloat() / baseCount
                    val radius = maxRadius * (1f - u).pow(0.92f)
                    val angle = u * turns * (2f * PI.toFloat())
                    val scatterR = (rng.nextFloat() - 0.5f) * 0.14f * (1f - u * 0.5f)
                    val scatterY = (rng.nextFloat() - 0.5f) * 0.08f
                    val r = (radius + scatterR).coerceAtLeast(0.01f)
                    val x = cos(angle) * r
                    val z = sin(angle) * r
                    val y = baseY + u * height + scatterY
                    val size = (0.045f + rng.nextFloat() * 0.075f) * (1.1f - u * 0.3f)
                    out.add(
                        ParticleSpec(
                            x = x,
                            y = y,
                            z = z,
                            size = size,
                            phaseOffset = rng.nextFloat() * 6.283f,
                            colorMix = (u * 0.65f + rng.nextFloat() * 0.35f).coerceIn(0f, 1f),
                        ),
                    )
                }
            }

            TreeStyle.INTERLACED_SPIRALS -> {
                val strands = 3
                val turns = 6.5f
                for (i in 0 until baseCount) {
                    val strand = i % strands
                    val u = i.toFloat() / baseCount
                    val dir = if (strand % 2 == 0) 1f else -1f
                    val phaseShift = strand * (2f * PI.toFloat() / strands)
                    val radius = maxRadius * (1f - u).pow(0.90f)
                    val angle = dir * u * turns * (2f * PI.toFloat()) + phaseShift
                    val scatter = (rng.nextFloat() - 0.5f) * 0.10f * (1f - u * 0.4f)
                    val r = (radius + scatter).coerceAtLeast(0.01f)
                    out.add(
                        ParticleSpec(
                            x = cos(angle) * r,
                            y = baseY + u * height + (rng.nextFloat() - 0.5f) * 0.06f,
                            z = sin(angle) * r,
                            size = (0.045f + rng.nextFloat() * 0.072f),
                            phaseOffset = rng.nextFloat() * 6.283f,
                            colorMix = if (strand == 1) 0.85f else (u * 0.5f + rng.nextFloat() * 0.3f),
                        ),
                    )
                }
            }

            TreeStyle.FIR_TREE -> {
                val tiers = 8
                val perTier = baseCount / tiers
                for (tier in 0 until tiers) {
                    val tierU = tier.toFloat() / tiers
                    val tierY = baseY + tierU * height * 0.94f
                    val tierMaxR = maxRadius * (1f - tierU * 0.88f)
                    val branches = 7 + (tiers - tier)
                    for (j in 0 until perTier) {
                        val b = j % branches
                        val along = rng.nextFloat()
                        val bAngle = (b.toFloat() / branches) * (2f * PI.toFloat()) + tier * 0.42f +
                            (rng.nextFloat() - 0.5f) * 0.28f
                        val r = tierMaxR * (0.12f + 0.88f * along)
                        val droop = -along * along * 0.24f * (1f - tierU * 0.5f)
                        val lift = (1f - along) * 0.22f
                        out.add(
                            ParticleSpec(
                                x = cos(bAngle) * r,
                                y = tierY + lift + droop + (rng.nextFloat() - 0.5f) * 0.06f,
                                z = sin(bAngle) * r,
                                size = (0.042f + rng.nextFloat() * 0.068f),
                                phaseOffset = rng.nextFloat() * 6.283f,
                                colorMix = (along * 0.7f + rng.nextFloat() * 0.3f).coerceIn(0f, 1f),
                            ),
                        )
                    }
                }
            }

            TreeStyle.OUTLINE_TREE -> {
                for (i in 0 until baseCount) {
                    val u = rng.nextFloat().pow(0.75f)
                    val isRib = i % 5 == 0
                    val angle = if (isRib) {
                        val ribIdx = i % 8
                        ribIdx * (2f * PI.toFloat() / 8f) + u * 0.45f
                    } else {
                        rng.nextFloat() * (2f * PI.toFloat())
                    }
                    val radius = maxRadius * (1f - u)
                    out.add(
                        ParticleSpec(
                            x = cos(angle) * radius,
                            y = baseY + u * height,
                            z = sin(angle) * radius,
                            size = if (isRib) 0.075f + rng.nextFloat() * 0.055f else 0.040f + rng.nextFloat() * 0.055f,
                            phaseOffset = rng.nextFloat() * 6.283f,
                            colorMix = (u * 0.8f + rng.nextFloat() * 0.2f).coerceIn(0f, 1f),
                        ),
                    )
                }
            }
        }
        return out
    }

    fun generateTreeLights(style: TreeStyle, detailScale: Float): List<ParticleSpec> {
        val rng = Random(918273)
        val count = (120 * detailScale).toInt().coerceIn(24, 520)
        val out = ArrayList<ParticleSpec>(count)
        val height = 2.95f
        val baseY = -1.30f
        val maxRadius = 1.24f
        val turns = if (style == TreeStyle.INTERLACED_SPIRALS) 6.5f else 8.5f

        for (i in 0 until count) {
            val u = (i + 0.5f) / count
            val r = maxRadius * (1f - u).pow(0.92f) + 0.04f
            val angle = u * turns * (2f * PI.toFloat()) + (rng.nextFloat() - 0.5f) * 0.5f
            out.add(
                ParticleSpec(
                    x = cos(angle) * r,
                    y = baseY + u * height,
                    z = sin(angle) * r,
                    size = 0.095f + rng.nextFloat() * 0.065f,
                    phaseOffset = rng.nextFloat() * 6.283f,
                    colorMix = rng.nextFloat(),
                ),
            )
        }
        return out
    }

    fun generateTreeStarTopper(): List<ParticleSpec> {
        val rng = Random(314159)
        val out = ArrayList<ParticleSpec>(24)
        val topY = 1.84f
        out.add(ParticleSpec(0f, topY, 0f, size = 0.42f, phaseOffset = 0f, colorMix = 1f))
        out.add(ParticleSpec(0f, topY, 0f, size = 0.24f, phaseOffset = 1.4f, colorMix = 0.5f))
        for (i in 0 until 18) {
            val a = (i.toFloat() / 18f) * (2f * PI.toFloat())
            val rad = 0.04f + rng.nextFloat() * 0.14f
            out.add(
                ParticleSpec(
                    x = cos(a) * rad,
                    y = topY + sin(a) * rad,
                    z = (rng.nextFloat() - 0.5f) * 0.08f,
                    size = 0.06f + rng.nextFloat() * 0.06f,
                    phaseOffset = rng.nextFloat() * 6.283f,
                    colorMix = 1f,
                ),
            )
        }
        return out
    }

    fun generateTreeFloorSparkles(detailScale: Float): List<ParticleSpec> {
        val rng = Random(771122)
        val count = (320 * detailScale).toInt().coerceIn(40, 1400)
        val out = ArrayList<ParticleSpec>(count)
        for (i in 0 until count) {
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val rad = sqrt(rng.nextFloat()) * 2.4f
            out.add(
                ParticleSpec(
                    x = cos(angle) * rad,
                    y = -1.42f + (rng.nextFloat() - 0.5f) * 0.04f,
                    z = sin(angle) * rad,
                    size = 0.04f + rng.nextFloat() * 0.065f,
                    phaseOffset = rng.nextFloat() * 6.283f,
                    colorMix = (rad / 2.4f).coerceIn(0f, 1f),
                ),
            )
        }
        return out
    }

    fun generateAmbientSnow(
        count: Int,
        spreadX: Float = 5.6f,
        baseY: Float = -1.45f,
        spreadZ: Float = 5.6f,
    ): List<ParticleSpec> {
        val rng = Random(101010)
        val safeCount = count.coerceIn(0, 5000)
        return List(safeCount) {
            ParticleSpec(
                x = (rng.nextFloat() - 0.5f) * spreadX,
                y = baseY,
                z = (rng.nextFloat() - 0.5f) * spreadZ,
                size = 0.032f + rng.nextFloat() * 0.046f,
                phaseOffset = rng.nextFloat() * 6.283f,
                colorMix = rng.nextFloat(), // normalized [0, 1) fall cycle offset p2
            )
        }
    }

    fun generateSuperSnowLayer(
        count: Int,
        minSize: Float,
        maxSize: Float,
        spread: Float,
        seed: Int,
        spreadX: Float = spread,
        spreadY: Float = 2.0f,
    ): List<ParticleSpec> {
        val rng = Random(seed)
        val safeCount = count.coerceIn(0, 6000)
        return List(safeCount) {
            ParticleSpec(
                x = (rng.nextFloat() - 0.5f) * spreadX,
                y = (rng.nextFloat() - 0.5f) * spreadY,
                z = (rng.nextFloat() - 0.5f) * spread,
                size = minSize + rng.nextFloat() * (maxSize - minSize),
                phaseOffset = rng.nextFloat() * 6.283f,
                colorMix = rng.nextFloat() * 5.6f,
            )
        }
    }

    fun generateFireworkShell(sparks: Int, seed: Int): List<ParticleSpec> {
        val rng = Random(seed)
        val count = sparks.coerceIn(24, 520)
        val out = ArrayList<ParticleSpec>(count * 3)
        for (i in 0 until count) {
            // Uniform sphere distribution
            val z = rng.nextFloat() * 2f - 1f
            val theta = rng.nextFloat() * 2f * PI.toFloat()
            val rxy = sqrt((1f - z * z).coerceAtLeast(0f))
            val dirX = rxy * cos(theta)
            val dirY = z
            val dirZ = rxy * sin(theta)
            val speedVar = 0.72f + rng.nextFloat() * 0.36f
            val phase = rng.nextFloat() * 6.283f

            // Head spark + 2 trailing embers along the same ray
            out.add(ParticleSpec(dirX, dirY, dirZ, size = 0.085f, phaseOffset = phase, colorMix = speedVar, extra = 1.0f))
            out.add(ParticleSpec(dirX, dirY, dirZ, size = 0.055f, phaseOffset = phase + 0.8f, colorMix = speedVar * 0.84f, extra = 0.72f))
            out.add(ParticleSpec(dirX, dirY, dirZ, size = 0.038f, phaseOffset = phase + 1.6f, colorMix = speedVar * 0.68f, extra = 0.48f))
        }
        return out
    }

    fun generateLanternMesh(segments: Int = 18, rings: Int = 12): MeshData {
        val verts = ArrayList<Float>((segments + 1) * (rings + 1) * 5)
        val indices = ArrayList<Short>(segments * rings * 6)

        for (r in 0..rings) {
            val v = r.toFloat() / rings
            // Rounded sky-lantern profile (narrow bottom opening, full domed top)
            val y = (0.5f - v) * 1.18f
            val profile = when {
                v < 0.18f -> sin((v / 0.18f) * (PI.toFloat() * 0.5f)) * 0.42f + 0.04f
                v > 0.82f -> 0.44f - ((v - 0.82f) / 0.18f) * 0.15f
                else -> 0.44f + sin(((v - 0.18f) / 0.64f) * PI.toFloat()) * 0.04f
            }
            for (s in 0..segments) {
                val u = s.toFloat() / segments
                val angle = u * 2f * PI.toFloat()
                verts.add(cos(angle) * profile)
                verts.add(y)
                verts.add(sin(angle) * profile)
                verts.add(u)
                verts.add(v)
            }
        }

        val stride = segments + 1
        for (r in 0 until rings) {
            for (s in 0 until segments) {
                val a = (r * stride + s).toShort()
                val b = (a + 1).toShort()
                val c = ((r + 1) * stride + s).toShort()
                val d = (c + 1).toShort()
                indices.add(a)
                indices.add(c)
                indices.add(b)
                indices.add(b)
                indices.add(c)
                indices.add(d)
            }
        }
        return MeshData(verts.toFloatArray(), indices.toShortArray())
    }

    fun generateValentineHeart(detailScale: Float): List<ParticleSpec> {
        val rng = Random(14022026)
        val count = (1400 * detailScale).toInt().coerceIn(180, 6000)
        val out = ArrayList<ParticleSpec>(count)
        for (i in 0 until count) {
            val t = (i.toFloat() / count) * 2f * PI.toFloat()
            val hx = 16f * sin(t).pow(3)
            val hy = 13f * cos(t) - 5f * cos(2f * t) - 2f * cos(3f * t) - cos(4f * t)
            // Normalize to approx [-1.2, 1.2] with soft volumetric ribbon thickness
            val scale = 0.078f
            val jitter = 0.06f + rng.nextFloat() * 0.12f
            val jAngle = rng.nextFloat() * 2f * PI.toFloat()
            val x = hx * scale + cos(jAngle) * jitter * 0.65f
            val y = (hy + 1.5f) * scale + sin(jAngle) * jitter * 0.65f
            val z = (rng.nextFloat() - 0.5f) * 0.34f
            out.add(
                ParticleSpec(
                    x = x,
                    y = y,
                    z = z,
                    size = 0.055f + rng.nextFloat() * 0.085f,
                    phaseOffset = rng.nextFloat() * 6.283f,
                    colorMix = (0.5f + 0.5f * sin(t * 2f + rng.nextFloat() * 0.5f)).coerceIn(0f, 1f),
                ),
            )
        }
        return out
    }

    /**
     * Generates a sparkling particle silhouette of Santa's sleigh + 2 leaping reindeer
     * with two gallop poses interpolated in the vertex shader.
     */
    fun generateSantaReindeerParticles(): List<MorphParticleSpec> {
        val rng = Random(25122026)
        val out = ArrayList<MorphParticleSpec>(240)

        fun addStroke(
            pts1: List<Pair<Float, Float>>,
            pts2: List<Pair<Float, Float>>,
            samplesPerSeg: Int,
            size: Float,
            colorMix: Float,
        ) {
            for (i in 0 until pts1.size - 1) {
                val (x1a, y1a) = pts1[i]
                val (x1b, y1b) = pts1[i + 1]
                val (x2a, y2a) = pts2[i]
                val (x2b, y2b) = pts2[i + 1]
                for (s in 0..samplesPerSeg) {
                    val f = s.toFloat() / samplesPerSeg
                    val jx = (rng.nextFloat() - 0.5f) * 0.025f
                    val jy = (rng.nextFloat() - 0.5f) * 0.025f
                    out.add(
                        MorphParticleSpec(
                            x1 = x1a + (x1b - x1a) * f + jx,
                            y1 = y1a + (y1b - y1a) * f + jy,
                            x2 = x2a + (x2b - x2a) * f + jx,
                            y2 = y2a + (y2b - y2a) * f + jy,
                            size = size * (0.75f + rng.nextFloat() * 0.5f),
                            colorMix = colorMix,
                            phaseOffset = rng.nextFloat() * 6.283f,
                        ),
                    )
                }
            }
        }

        // Sleigh runner + body (left side, facing right)
        val sleighRunner = listOf(-0.85f to -0.18f, -0.40f to -0.18f, -0.25f to -0.10f)
        val sleighBody = listOf(-0.80f to -0.12f, -0.82f to 0.14f, -0.60f to 0.08f, -0.45f to 0.05f, -0.32f to 0.14f, -0.38f to -0.12f)
        val santa = listOf(-0.62f to 0.08f, -0.58f to 0.24f, -0.52f to 0.30f, -0.64f to 0.28f)
        addStroke(sleighRunner, sleighRunner, 8, 0.052f, 0.25f)
        addStroke(sleighBody, sleighBody, 6, 0.055f, 0.15f)
        addStroke(santa, santa, 5, 0.062f, 0.90f)

        // Reins connecting sleigh to reindeer
        val reins1 = listOf(-0.35f to 0.08f, 0.15f to 0.04f, 0.62f to 0.08f)
        val reins2 = listOf(-0.35f to 0.08f, 0.15f to 0.09f, 0.62f to 0.04f)
        addStroke(reins1, reins2, 7, 0.032f, 0.70f)

        // Two leaping reindeer
        for (idx in 0 until 2) {
            val ox = 0.08f + idx * 0.46f
            val oy = idx * 0.04f
            val body1 = listOf(ox - 0.14f to oy, ox + 0.08f to oy + 0.04f, ox + 0.16f to oy + 0.18f)
            val body2 = listOf(ox - 0.14f to oy + 0.04f, ox + 0.08f to oy + 0.01f, ox + 0.18f to oy + 0.15f)
            val frontLeg1 = listOf(ox + 0.06f to oy + 0.02f, ox + 0.18f to oy - 0.14f)
            val frontLeg2 = listOf(ox + 0.06f to oy + 0.01f, ox + 0.02f to oy - 0.18f)
            val backLeg1 = listOf(ox - 0.12f to oy, ox - 0.24f to oy - 0.14f)
            val backLeg2 = listOf(ox - 0.12f to oy + 0.02f, ox - 0.04f to oy - 0.16f)
            val antlers1 = listOf(ox + 0.15f to oy + 0.19f, ox + 0.11f to oy + 0.30f, ox + 0.21f to oy + 0.27f)
            val antlers2 = listOf(ox + 0.17f to oy + 0.16f, ox + 0.13f to oy + 0.27f, ox + 0.23f to oy + 0.24f)

            addStroke(body1, body2, 6, 0.056f, 0.60f)
            addStroke(frontLeg1, frontLeg2, 5, 0.044f, 0.50f)
            addStroke(backLeg1, backLeg2, 5, 0.044f, 0.50f)
            addStroke(antlers1, antlers2, 4, 0.038f, 0.95f)
        }
        return out
    }

    fun generateTrailParticles(count: Int = 180): List<ParticleSpec> {
        val rng = Random(888777)
        val safeCount = count.coerceIn(24, 600)
        return List(safeCount) { i ->
            ParticleSpec(
                x = (rng.nextFloat() - 0.5f) * 0.24f,
                y = (rng.nextFloat() - 0.5f) * 0.30f,
                z = rng.nextFloat() * 6.283f, // twinkle offset
                size = 0.035f + rng.nextFloat() * 0.055f,
                phaseOffset = i.toFloat() / safeCount, // normalized trail progress
                colorMix = rng.nextFloat(),
            )
        }
    }

    /**
     * Generates sparkling 3D particles forming crisp rounded digits/time strings like "60", "18:17:48", "2027", "5:45".
     */
    fun generateParticleString(
        text: String,
        scale: Float,
        centerX: Float = 0f,
        centerY: Float = 0f,
        centerZ: Float = 0f,
        density: Float = 1f,
    ): List<ParticleSpec> {
        if (text.isEmpty()) return emptyList()
        val rng = Random(text.hashCode().toLong() * 31L + 17L)
        val widths = text.map { ch ->
            when (ch) {
                '1' -> 0.52f
                ':', '.' -> 0.34f
                '/' -> 0.58f
                ' ' -> 0.42f
                else -> 0.78f
            }
        }
        val spacing = 0.18f
        val totalWidth = widths.sum() + spacing * (text.length - 1).coerceAtLeast(0)
        var cursorX = -totalWidth * 0.5f
        val clampedDensity = density.coerceIn(0.15f, 3.0f)
        val scaleWeight = sqrt(scale.coerceIn(0.25f, 1.4f))
        val particlesPerGlyphUnit = 96f * scaleWeight * clampedDensity
        val sizeFactor = 0.62f + 0.38f * scale.coerceIn(0.25f, 1.35f)
        val out = ArrayList<ParticleSpec>((text.length * 160 * clampedDensity).toInt().coerceAtLeast(32))

        for (idx in text.indices) {
            val ch = text[idx]
            val w = widths[idx]
            val cx = cursorX + w * 0.5f
            val strokes = glyphStrokes(ch)
            for (stroke in strokes) {
                if (stroke.size < 2) continue
                val segCount = stroke.size - 1
                val cumDist = FloatArray(stroke.size)
                var totalLen = 0f
                for (s in 0 until segCount) {
                    val (ax, ay) = stroke[s]
                    val (bx, by) = stroke[s + 1]
                    val dx = (bx - ax) * w
                    val dy = (by - ay) * 1.15f
                    totalLen += sqrt(dx * dx + dy * dy)
                    cumDist[s + 1] = totalLen
                }
                if (totalLen <= 1e-4f) continue

                val first = stroke.first()
                val last = stroke.last()
                val isClosed = (first.first - last.first) * (first.first - last.first) +
                    (first.second - last.second) * (first.second - last.second) < 1e-4f
                val count = (totalLen * particlesPerGlyphUnit).roundToInt().coerceIn(2, 900)
                val denom = (if (isClosed) count else (count - 1)).coerceAtLeast(1).toFloat()

                var segIdx = 0
                for (k in 0 until count) {
                    val targetDist = (k / denom) * totalLen
                    while (segIdx < segCount - 1 && cumDist[segIdx + 1] < targetDist) {
                        segIdx++
                    }
                    val segStart = cumDist[segIdx]
                    val segLen = (cumDist[segIdx + 1] - segStart).coerceAtLeast(1e-5f)
                    val t = ((targetDist - segStart) / segLen).coerceIn(0f, 1f)

                    val (ax, ay) = stroke[segIdx]
                    val (bx, by) = stroke[segIdx + 1]
                    val px = cx + (ax + (bx - ax) * t - 0.5f) * w
                    val py = (ay + (by - ay) * t - 0.5f) * 1.15f
                    val jx = (rng.nextFloat() - 0.5f) * 0.055f
                    val jy = (rng.nextFloat() - 0.5f) * 0.055f
                    val jz = (rng.nextFloat() - 0.5f) * 0.08f
                    out.add(
                        ParticleSpec(
                            x = centerX + (px + jx) * scale,
                            y = centerY + (py + jy) * scale,
                            z = centerZ + jz * scale,
                            size = (0.055f + rng.nextFloat() * 0.068f) * sizeFactor,
                            phaseOffset = rng.nextFloat() * 6.283f,
                            colorMix = (0.5f + py * 0.5f).coerceIn(0f, 1f),
                        ),
                    )
                }
            }
            cursorX += w + spacing
        }
        return out
    }

    private fun arcPoints(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        startDeg: Float,
        endDeg: Float,
        steps: Int = 10,
    ): List<Pair<Float, Float>> = List(steps + 1) { i ->
        val deg = startDeg + (endDeg - startDeg) * (i.toFloat() / steps)
        val rad = deg * (PI.toFloat() / 180f)
        (cx + cos(rad) * rx) to (cy + sin(rad) * ry)
    }

    private fun glyphStrokes(ch: Char): List<List<Pair<Float, Float>>> = when (ch) {
        '0' -> listOf(arcPoints(0.5f, 0.5f, 0.40f, 0.48f, 0f, 360f, 18))
        '1' -> listOf(
            listOf(0.24f to 0.78f, 0.52f to 0.96f, 0.52f to 0.04f),
            listOf(0.24f to 0.04f, 0.80f to 0.04f),
        )
        '2' -> listOf(
            arcPoints(0.50f, 0.72f, 0.36f, 0.25f, 155f, -35f, 12) +
                listOf(0.14f to 0.05f, 0.88f to 0.05f),
        )
        '3' -> listOf(
            arcPoints(0.48f, 0.74f, 0.36f, 0.23f, 145f, -90f, 10) +
                arcPoints(0.48f, 0.27f, 0.38f, 0.24f, 90f, -155f, 10),
        )
        '4' -> listOf(
            listOf(0.70f to 0.04f, 0.70f to 0.96f, 0.12f to 0.32f, 0.88f to 0.32f),
        )
        '5' -> listOf(
            listOf(0.82f to 0.95f, 0.22f to 0.95f, 0.18f to 0.54f) +
                arcPoints(0.48f, 0.30f, 0.38f, 0.27f, 120f, -155f, 12),
        )
        '6' -> listOf(
            arcPoints(0.52f, 0.52f, 0.40f, 0.45f, 72f, 200f, 10) +
                arcPoints(0.50f, 0.30f, 0.36f, 0.27f, 180f, -170f, 14),
        )
        '7' -> listOf(
            listOf(0.14f to 0.95f, 0.86f to 0.95f, 0.38f to 0.04f),
        )
        '8' -> listOf(
            arcPoints(0.50f, 0.74f, 0.32f, 0.23f, 0f, 360f, 14),
            arcPoints(0.50f, 0.27f, 0.37f, 0.25f, 0f, 360f, 14),
        )
        '9' -> listOf(
            arcPoints(0.50f, 0.70f, 0.36f, 0.27f, 0f, 360f, 14),
            arcPoints(0.48f, 0.48f, 0.40f, 0.45f, 20f, -110f, 10),
        )
        ':' -> listOf(
            arcPoints(0.50f, 0.68f, 0.08f, 0.06f, 0f, 360f, 6),
            arcPoints(0.50f, 0.30f, 0.08f, 0.06f, 0f, 360f, 6),
        )
        '/' -> listOf(
            listOf(0.18f to 0.06f, 0.82f to 0.94f),
        )
        '-' -> listOf(
            listOf(0.18f to 0.50f, 0.82f to 0.50f),
        )
        '.' -> listOf(
            arcPoints(0.50f, 0.10f, 0.08f, 0.06f, 0f, 360f, 6),
        )
        else -> emptyList()
    }
}
