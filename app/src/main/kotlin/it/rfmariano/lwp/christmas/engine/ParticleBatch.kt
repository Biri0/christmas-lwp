package it.rfmariano.lwp.christmas.engine

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer

data class ParticleSpec(
    val x: Float,
    val y: Float,
    val z: Float,
    val size: Float,
    val phaseOffset: Float,
    val colorMix: Float = 0f,
    val extra: Float = 1f,
)

data class MorphParticleSpec(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val size: Float,
    val colorMix: Float,
    val phaseOffset: Float,
)

/**
 * Packs billboard quads (4 vertices, 6 indices per particle) into native buffers,
 * splitting automatically into chunks <= 15,000 particles to stay within GL_UNSIGNED_SHORT limits.
 */
class ParticleBatch private constructor(
    private val chunks: List<Chunk>,
) {
    private class Chunk(
        val vertexBuffer: FloatBuffer,
        val indexBuffer: ShortBuffer,
        val indexCount: Int,
    )

    val isEmpty: Boolean get() = chunks.isEmpty()

    fun draw(
        program: ShaderProgram,
        posAttrName: String = "aPosPhase",
        offsetUvAttrName: String = "aOffsetUv",
        mixExtraAttrName: String? = "aMixExtra",
    ) {
        val posLoc = program.attrib(posAttrName)
        val offLoc = program.attrib(offsetUvAttrName)
        val mixLoc = mixExtraAttrName?.let { program.attrib(it) } ?: -1

        for (chunk in chunks) {
            val vb = chunk.vertexBuffer
            if (posLoc >= 0) {
                vb.position(0)
                GLES20.glEnableVertexAttribArray(posLoc)
                GLES20.glVertexAttribPointer(posLoc, 4, GLES20.GL_FLOAT, false, STRIDE_BYTES, vb)
            }
            if (offLoc >= 0) {
                vb.position(4)
                GLES20.glEnableVertexAttribArray(offLoc)
                GLES20.glVertexAttribPointer(offLoc, 4, GLES20.GL_FLOAT, false, STRIDE_BYTES, vb)
            }
            if (mixLoc >= 0) {
                vb.position(8)
                GLES20.glEnableVertexAttribArray(mixLoc)
                GLES20.glVertexAttribPointer(mixLoc, 2, GLES20.GL_FLOAT, false, STRIDE_BYTES, vb)
            }

            GLES20.glDrawElements(
                GLES20.GL_TRIANGLES,
                chunk.indexCount,
                GLES20.GL_UNSIGNED_SHORT,
                chunk.indexBuffer,
            )

            if (posLoc >= 0) GLES20.glDisableVertexAttribArray(posLoc)
            if (offLoc >= 0) GLES20.glDisableVertexAttribArray(offLoc)
            if (mixLoc >= 0) GLES20.glDisableVertexAttribArray(mixLoc)
        }
    }

    companion object {
        private const val FLOATS_PER_VERTEX = 10
        private const val STRIDE_BYTES = FLOATS_PER_VERTEX * 4
        private const val MAX_PARTICLES_PER_CHUNK = 15_000

        fun fromParticles(particles: List<ParticleSpec>): ParticleBatch {
            if (particles.isEmpty()) return ParticleBatch(emptyList())
            val chunks = ArrayList<Chunk>((particles.size / MAX_PARTICLES_PER_CHUNK) + 1)
            var start = 0
            while (start < particles.size) {
                val end = minOf(start + MAX_PARTICLES_PER_CHUNK, particles.size)
                val count = end - start
                val vb = ByteBuffer.allocateDirect(count * 4 * STRIDE_BYTES)
                    .order(ByteOrder.nativeOrder())
                    .asFloatBuffer()
                val ib = ByteBuffer.allocateDirect(count * 6 * 2)
                    .order(ByteOrder.nativeOrder())
                    .asShortBuffer()

                for (i in 0 until count) {
                    val p = particles[start + i]
                    val s = p.size
                    // 4 corners: (-s,-s), (s,-s), (s,s), (-s,s)
                    putVertex(vb, p.x, p.y, p.z, p.phaseOffset, -s, -s, 0f, 1f, p.colorMix, p.extra)
                    putVertex(vb, p.x, p.y, p.z, p.phaseOffset, s, -s, 1f, 1f, p.colorMix, p.extra)
                    putVertex(vb, p.x, p.y, p.z, p.phaseOffset, s, s, 1f, 0f, p.colorMix, p.extra)
                    putVertex(vb, p.x, p.y, p.z, p.phaseOffset, -s, s, 0f, 0f, p.colorMix, p.extra)

                    val base = i * 4
                    ib.put(base.toShort())
                    ib.put((base + 1).toShort())
                    ib.put((base + 2).toShort())
                    ib.put(base.toShort())
                    ib.put((base + 2).toShort())
                    ib.put((base + 3).toShort())
                }
                vb.position(0)
                ib.position(0)
                chunks.add(Chunk(vb, ib, count * 6))
                start = end
            }
            return ParticleBatch(chunks)
        }

        fun fromMorphParticles(particles: List<MorphParticleSpec>): ParticleBatch {
            if (particles.isEmpty()) return ParticleBatch(emptyList())
            val count = minOf(particles.size, MAX_PARTICLES_PER_CHUNK)
            val vb = ByteBuffer.allocateDirect(count * 4 * STRIDE_BYTES)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
            val ib = ByteBuffer.allocateDirect(count * 6 * 2)
                .order(ByteOrder.nativeOrder())
                .asShortBuffer()

            for (i in 0 until count) {
                val p = particles[i]
                val s = p.size
                putVertex(vb, p.x1, p.y1, p.x2, p.y2, -s, -s, 0f, 1f, p.colorMix, p.phaseOffset)
                putVertex(vb, p.x1, p.y1, p.x2, p.y2, s, -s, 1f, 1f, p.colorMix, p.phaseOffset)
                putVertex(vb, p.x1, p.y1, p.x2, p.y2, s, s, 1f, 0f, p.colorMix, p.phaseOffset)
                putVertex(vb, p.x1, p.y1, p.x2, p.y2, -s, s, 0f, 0f, p.colorMix, p.phaseOffset)

                val base = i * 4
                ib.put(base.toShort())
                ib.put((base + 1).toShort())
                ib.put((base + 2).toShort())
                ib.put(base.toShort())
                ib.put((base + 2).toShort())
                ib.put((base + 3).toShort())
            }
            vb.position(0)
            ib.position(0)
            return ParticleBatch(listOf(Chunk(vb, ib, count * 6)))
        }

        private fun putVertex(
            vb: FloatBuffer,
            a: Float,
            b: Float,
            c: Float,
            d: Float,
            dx: Float,
            dy: Float,
            u: Float,
            v: Float,
            m: Float,
            ex: Float,
        ) {
            vb.put(a)
            vb.put(b)
            vb.put(c)
            vb.put(d)
            vb.put(dx)
            vb.put(dy)
            vb.put(u)
            vb.put(v)
            vb.put(m)
            vb.put(ex)
        }
    }
}

/**
 * Simple indexed mesh (position 2D or 3D + UV) for fullscreen quads, banners, and 3D lanterns.
 */
class SimpleMesh(
    vertices: FloatArray,
    indices: ShortArray,
    private val posComponents: Int,
) {
    private val strideFloats = posComponents + 2
    private val strideBytes = strideFloats * 4
    private val vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(vertices)
            position(0)
        }
    private val indexBuffer: ShortBuffer = ByteBuffer.allocateDirect(indices.size * 2)
        .order(ByteOrder.nativeOrder())
        .asShortBuffer()
        .apply {
            put(indices)
            position(0)
        }
    private val indexCount = indices.size

    fun draw(program: ShaderProgram, posAttr: String = "aPos", uvAttr: String = "aUv") {
        val posLoc = program.attrib(posAttr)
        val uvLoc = program.attrib(uvAttr)
        if (posLoc >= 0) {
            vertexBuffer.position(0)
            GLES20.glEnableVertexAttribArray(posLoc)
            GLES20.glVertexAttribPointer(posLoc, posComponents, GLES20.GL_FLOAT, false, strideBytes, vertexBuffer)
        }
        if (uvLoc >= 0) {
            vertexBuffer.position(posComponents)
            GLES20.glEnableVertexAttribArray(uvLoc)
            GLES20.glVertexAttribPointer(uvLoc, 2, GLES20.GL_FLOAT, false, strideBytes, vertexBuffer)
        }
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, indexBuffer)
        if (posLoc >= 0) GLES20.glDisableVertexAttribArray(posLoc)
        if (uvLoc >= 0) GLES20.glDisableVertexAttribArray(uvLoc)
    }

    companion object {
        fun fullScreenQuad(): SimpleMesh = SimpleMesh(
            vertices = floatArrayOf(
                -1f, -1f, 0f, 0f,
                1f, -1f, 1f, 0f,
                1f, 1f, 1f, 1f,
                -1f, 1f, 0f, 1f,
            ),
            indices = shortArrayOf(0, 1, 2, 0, 2, 3),
            posComponents = 2,
        )

        fun unitQuad3D(): SimpleMesh = SimpleMesh(
            vertices = floatArrayOf(
                -0.5f, -0.5f, 0f, 0f, 1f,
                0.5f, -0.5f, 0f, 1f, 1f,
                0.5f, 0.5f, 0f, 1f, 0f,
                -0.5f, 0.5f, 0f, 0f, 0f,
            ),
            indices = shortArrayOf(0, 1, 2, 0, 2, 3),
            posComponents = 3,
        )
    }
}
