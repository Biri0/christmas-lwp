package it.rfmariano.lwp.christmas.engine

import it.rfmariano.lwp.christmas.model.SceneType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneSchedulerTest {

    private val scheduler = SceneScheduler(fadeDurationSeconds = 1.0f)

    @Test
    fun singleSceneAlwaysStaysOpaque() {
        val result = scheduler.resolve(
            enabledScenes = listOf(SceneType.CHRISTMAS_TREE),
            switchIntervalSeconds = 30f,
            elapsedSeconds = 0.1f,
        )
        assertEquals(SceneType.CHRISTMAS_TREE, result.scene)
        assertEquals(1f, result.fadeAlpha, 0.001f)
    }

    @Test
    fun rotatesAcrossEnabledScenesAndAppliesFadeEdges() {
        val scenes = listOf(SceneType.CHRISTMAS_TREE, SceneType.COUNTDOWN, SceneType.FIREWORKS)

        val fadeIn = scheduler.resolve(scenes, 10f, 0.5f)
        assertEquals(SceneType.CHRISTMAS_TREE, fadeIn.scene)
        assertEquals(0.5f, fadeIn.fadeAlpha, 0.01f)

        val steady = scheduler.resolve(scenes, 10f, 5.0f)
        assertEquals(SceneType.CHRISTMAS_TREE, steady.scene)
        assertEquals(1.0f, steady.fadeAlpha, 0.001f)

        val nextScene = scheduler.resolve(scenes, 10f, 15.0f)
        assertEquals(SceneType.COUNTDOWN, nextScene.scene)
        assertEquals(1.0f, nextScene.fadeAlpha, 0.001f)

        val thirdScene = scheduler.resolve(scenes, 10f, 25.0f)
        assertEquals(SceneType.FIREWORKS, thirdScene.scene)
    }

    @Test
    fun overrideSceneBypassesSchedule() {
        val result = scheduler.resolve(
            enabledScenes = listOf(SceneType.CHRISTMAS_TREE),
            switchIntervalSeconds = 10f,
            elapsedSeconds = 5f,
            overrideScene = SceneType.SKY_LANTERNS,
        )
        assertEquals(SceneType.SKY_LANTERNS, result.scene)
        assertEquals(1f, result.fadeAlpha, 0.001f)
    }

    @Test
    fun emptyEnabledScenesFallsBackToChristmasTree() {
        val result = scheduler.resolve(emptyList(), 10f, 5f)
        assertEquals(SceneType.CHRISTMAS_TREE, result.scene)
        assertTrue(result.fadeAlpha in 0f..1f)
    }
}
