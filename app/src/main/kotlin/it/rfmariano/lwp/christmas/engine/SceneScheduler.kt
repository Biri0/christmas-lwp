package it.rfmariano.lwp.christmas.engine

import it.rfmariano.lwp.christmas.model.SceneType

data class ScheduledScene(
    val scene: SceneType,
    val fadeAlpha: Float,
)

/**
 * Pure Kotlin scene scheduler supporting automatic rotation with smooth crossfade
 * and manual preview pinning.
 */
class SceneScheduler(
    private val fadeDurationSeconds: Float = 1.2f,
) {
    fun resolve(
        enabledScenes: List<SceneType>,
        switchIntervalSeconds: Float,
        elapsedSeconds: Float,
        overrideScene: SceneType? = null,
    ): ScheduledScene {
        if (overrideScene != null) {
            return ScheduledScene(overrideScene, 1f)
        }
        val list = enabledScenes.ifEmpty { listOf(SceneType.CHRISTMAS_TREE) }
        if (list.size == 1) {
            return ScheduledScene(list.first(), 1f)
        }

        val interval = switchIntervalSeconds.coerceAtLeast(3f)
        val positiveTime = if (elapsedSeconds < 0f) 0f else elapsedSeconds
        val slot = (positiveTime / interval).toInt()
        val scene = list[slot % list.size]
        val timeInSlot = positiveTime - slot * interval

        val fade = fadeDurationSeconds.coerceAtMost(interval * 0.25f)
        val alpha = when {
            timeInSlot < fade -> (timeInSlot / fade).coerceIn(0f, 1f)
            timeInSlot > interval - fade -> ((interval - timeInSlot) / fade).coerceIn(0f, 1f)
            else -> 1f
        }
        return ScheduledScene(scene, alpha)
    }
}
