package it.rfmariano.lwp.christmas.engine

import android.opengl.Matrix
import it.rfmariano.lwp.christmas.model.TreeCameraMode
import kotlin.math.cos
import kotlin.math.sin

class CameraController {
    val projectionMatrix = FloatArray(16)
    val viewMatrix = FloatArray(16)
    val mvpMatrix = FloatArray(16)

    var aspectRatio: Float = 0.56f
        private set
    var aspectInv: Float = 1.78f
        private set

    fun setViewport(width: Int, height: Int) {
        val safeW = width.coerceAtLeast(1)
        val safeH = height.coerceAtLeast(1)
        aspectRatio = safeW.toFloat() / safeH.toFloat()
        aspectInv = safeH.toFloat() / safeW.toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 50f, aspectRatio, 0.1f, 40f)
    }

    fun applyTreeCamera(
        modes: List<TreeCameraMode>,
        timeSeconds: Float,
        parallaxX: Float,
    ) {
        val activeModes = modes.ifEmpty { listOf(TreeCameraMode.CIRCLING) }
        val modeDuration = 14f
        val idx = ((timeSeconds / modeDuration).toInt() % activeModes.size).coerceAtLeast(0)
        val mode = activeModes[idx]
        val localT = (timeSeconds % modeDuration) / modeDuration
        val parallaxAngle = (parallaxX - 0.5f) * 0.7f

        var eyeX = 0f
        var eyeY = 0.25f
        var eyeZ = 5.4f
        var lookY = 0.15f

        when (mode) {
            TreeCameraMode.FLYBY -> {
                val angle = timeSeconds * 0.38f + parallaxAngle
                val dist = 3.5f + sin(timeSeconds * 0.45f) * 1.3f
                eyeX = sin(angle) * dist
                eyeZ = cos(angle) * dist
                eyeY = -0.35f + sin(timeSeconds * 0.35f) * 1.45f
                lookY = 0.25f + cos(timeSeconds * 0.28f) * 0.4f
            }
            TreeCameraMode.CIRCLING -> {
                val angle = timeSeconds * 0.34f + parallaxAngle
                val dist = 5.1f
                eyeX = sin(angle) * dist
                eyeZ = cos(angle) * dist
                eyeY = 0.35f + sin(timeSeconds * 0.25f) * 0.35f
                lookY = 0.20f
            }
            TreeCameraMode.DISTANT_CIRCLING -> {
                val angle = timeSeconds * 0.24f + parallaxAngle
                val dist = 6.9f
                eyeX = sin(angle) * dist
                eyeZ = cos(angle) * dist
                eyeY = 0.65f + sin(timeSeconds * 0.20f) * 0.3f
                lookY = 0.15f
            }
            TreeCameraMode.CIRCLING_BELOW -> {
                val angle = timeSeconds * 0.30f + parallaxAngle
                val dist = 4.6f
                eyeX = sin(angle) * dist
                eyeZ = cos(angle) * dist
                eyeY = -1.15f + sin(localT * 3.14159f) * 0.25f
                lookY = 0.55f
            }
            TreeCameraMode.STATIC -> {
                eyeX = sin(parallaxAngle) * 5.2f
                eyeZ = cos(parallaxAngle) * 5.2f
                eyeY = 0.25f
                lookY = 0.20f
            }
            TreeCameraMode.CIRCLING_UNDER_TREE -> {
                val angle = timeSeconds * 0.42f + parallaxAngle
                val dist = 2.0f
                eyeX = sin(angle) * dist
                eyeZ = cos(angle) * dist
                eyeY = -1.28f
                lookY = 1.45f
            }
        }

        setLookAt(eyeX, eyeY, eyeZ, 0f, lookY, 0f)
    }

    fun applySwayCamera(
        timeSeconds: Float,
        motionEnabled: Boolean,
        parallaxX: Float,
        distance: Float = 5.2f,
        lookY: Float = 0f,
    ) {
        val sway = if (motionEnabled) sin(timeSeconds * 0.42f) * 0.22f else 0f
        val bobY = if (motionEnabled) cos(timeSeconds * 0.31f) * 0.14f else 0f
        val angle = sway + (parallaxX - 0.5f) * 0.45f
        val eyeX = sin(angle) * distance
        val eyeZ = cos(angle) * distance
        setLookAt(eyeX, lookY + bobY, eyeZ, 0f, lookY, 0f)
    }

    fun setLookAt(
        eyeX: Float,
        eyeY: Float,
        eyeZ: Float,
        centerX: Float,
        centerY: Float,
        centerZ: Float,
    ) {
        Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, centerX, centerY, centerZ, 0f, 1f, 0f)
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
    }

    fun computeModelMvp(modelMatrix: FloatArray, outMvp: FloatArray) {
        Matrix.multiplyMM(outMvp, 0, mvpMatrix, 0, modelMatrix, 0)
    }
}
