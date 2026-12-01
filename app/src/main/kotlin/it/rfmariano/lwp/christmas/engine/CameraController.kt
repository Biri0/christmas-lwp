package it.rfmariano.lwp.christmas.engine

import android.opengl.Matrix
import it.rfmariano.lwp.christmas.model.TreeCameraMode
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class ViewportProjectionMetrics(
    val aspectRatio: Float,
    val aspectInv: Float,
    val effectiveFovYDeg: Float,
    val tanHalfFovY: Float,
    val particleSizeCompensation: Float,
    val horizontalSpreadFactor: Float,
    val verticalSpreadFactor: Float,
)

class CameraController {
    val projectionMatrix = FloatArray(16)
    val viewMatrix = FloatArray(16)
    val mvpMatrix = FloatArray(16)

    var aspectRatio: Float = REFERENCE_PORTRAIT_ASPECT
        private set
    var aspectInv: Float = 1f / REFERENCE_PORTRAIT_ASPECT
        private set
    var effectiveFovYDeg: Float = BASE_FOV_Y_DEG
        private set
    var particleSizeCompensation: Float = 1f
        private set
    var horizontalSpreadFactor: Float = 1f
        private set
    var verticalSpreadFactor: Float = 1f
        private set

    private var tanHalfFovY: Float = tan(Math.toRadians(BASE_FOV_Y_DEG * 0.5)).toFloat()

    fun setViewport(width: Int, height: Int) {
        val metrics = computeProjectionMetrics(width, height)
        aspectRatio = metrics.aspectRatio
        aspectInv = metrics.aspectInv
        effectiveFovYDeg = metrics.effectiveFovYDeg
        tanHalfFovY = metrics.tanHalfFovY
        particleSizeCompensation = metrics.particleSizeCompensation
        horizontalSpreadFactor = metrics.horizontalSpreadFactor
        verticalSpreadFactor = metrics.verticalSpreadFactor
        Matrix.perspectiveM(projectionMatrix, 0, effectiveFovYDeg, aspectRatio, 0.1f, 40f)
    }

    fun visibleHalfHeightAt(distance: Float): Float = distance * tanHalfFovY

    fun visibleHalfWidthAt(distance: Float): Float = distance * tanHalfFovY * aspectRatio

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
                val dist = 4.85f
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

    companion object {
        const val REFERENCE_PORTRAIT_ASPECT = 9f / 16f
        const val BASE_FOV_Y_DEG = 50f
        const val MAX_FOV_Y_DEG = 85f

        /**
         * Computes aspect-adaptive perspective metrics:
         * - On tall/narrow phones (< 9:16, e.g., 19.5:9, 20:9, 21:9, 23:9 cover screens), widens
         *   vertical FOV to preserve the 9:16 horizontal framing so scenes never clip horizontally,
         *   and scales billboard particles proportionally to keep exact world-relative sizing.
         * - On wider screens (>= 9:16, e.g., 9:16, foldables, tablets, landscape), keeps the 50°
         *   vertical FOV fixed so vertical framing never clips and expands horizontal spread cleanly.
         */
        fun computeProjectionMetrics(width: Int, height: Int): ViewportProjectionMetrics {
            val safeW = width.coerceAtLeast(1)
            val safeH = height.coerceAtLeast(1)
            val aspectRatio = safeW.toFloat() / safeH.toFloat()
            val aspectInv = safeH.toFloat() / safeW.toFloat()

            val baseTanHalfFov = tan(Math.toRadians(BASE_FOV_Y_DEG * 0.5)).toFloat()
            val maxTanHalfFov = tan(Math.toRadians(MAX_FOV_Y_DEG * 0.5)).toFloat()

            val tanHalfFovY = if (aspectRatio < REFERENCE_PORTRAIT_ASPECT) {
                (baseTanHalfFov * (REFERENCE_PORTRAIT_ASPECT / aspectRatio)).coerceAtMost(maxTanHalfFov)
            } else {
                baseTanHalfFov
            }

            val effectiveFovYDeg = Math.toDegrees(2.0 * atan(tanHalfFovY.toDouble())).toFloat()
            val particleSizeCompensation = baseTanHalfFov / tanHalfFovY

            val rawHSpread = (aspectRatio / REFERENCE_PORTRAIT_ASPECT).coerceIn(1f, 2.5f)
            val rawVSpread = (tanHalfFovY / baseTanHalfFov).coerceIn(1f, 1.8f)

            // Quantize spread factors to 0.25 steps to prevent frequent buffer rebuilds on tiny layout shifts
            val horizontalSpreadFactor = (rawHSpread * 4f).roundToInt() / 4f
            val verticalSpreadFactor = (rawVSpread * 4f).roundToInt() / 4f

            return ViewportProjectionMetrics(
                aspectRatio = aspectRatio,
                aspectInv = aspectInv,
                effectiveFovYDeg = effectiveFovYDeg,
                tanHalfFovY = tanHalfFovY,
                particleSizeCompensation = particleSizeCompensation,
                horizontalSpreadFactor = horizontalSpreadFactor,
                verticalSpreadFactor = verticalSpreadFactor,
            )
        }
    }
}
