package it.rfmariano.lwp.christmas.engine

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import it.rfmariano.lwp.christmas.engine.scenes.ClockScene
import it.rfmariano.lwp.christmas.engine.scenes.CombinedTreeCountdownScene
import it.rfmariano.lwp.christmas.engine.scenes.CountdownScene
import it.rfmariano.lwp.christmas.engine.scenes.FireworksScene
import it.rfmariano.lwp.christmas.engine.scenes.HappyNewYearScene
import it.rfmariano.lwp.christmas.engine.scenes.SkyLanternsScene
import it.rfmariano.lwp.christmas.engine.scenes.SnowScene
import it.rfmariano.lwp.christmas.engine.scenes.TreeScene
import it.rfmariano.lwp.christmas.engine.scenes.ValentineScene
import it.rfmariano.lwp.christmas.model.ColorPalette
import it.rfmariano.lwp.christmas.model.SceneType
import it.rfmariano.lwp.christmas.model.WallpaperSettingsRepository
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class ChristmasRenderer(
    private val appContext: Context,
    private val repository: WallpaperSettingsRepository,
    private val onActiveSceneChanged: ((SceneType) -> Unit)? = null,
) : GLSurfaceView.Renderer {

    private val scheduler = SceneScheduler()
    private val camera = CameraController()

    private var renderContext: RenderContext? = null
    private var sceneMap: Map<SceneType, SceneRenderer> = emptyMap()

    private var startTimeNs: Long = System.nanoTime()
    private var lastReportedScene: SceneType? = null

    @Volatile
    private var parallaxX: Float = 0.5f

    @Volatile
    private var previewOverrideScene: SceneType? = null

    fun setParallaxOffset(offsetX: Float) {
        parallaxX = offsetX.coerceIn(0f, 1f)
    }

    fun setPreviewOverrideScene(scene: SceneType?) {
        previewOverrideScene = scene
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.02f, 0.01f, 0.03f, 1f)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        val shaders = ShaderLibrary()
        val textures = ProceduralTextures()
        val fullQuad = SimpleMesh.fullScreenQuad()
        val unitQuad = SimpleMesh.unitQuad3D()

        renderContext = RenderContext(
            appContext = appContext,
            shaders = shaders,
            textures = textures,
            camera = camera,
            fullScreenQuad = fullQuad,
            unitQuad3D = unitQuad,
        )

        val treeScene = TreeScene()
        val fireworksScene = FireworksScene()
        sceneMap = mapOf(
            SceneType.CHRISTMAS_TREE to treeScene,
            SceneType.COUNTDOWN to CountdownScene(),
            SceneType.COMBINED_TREE_COUNTDOWN to CombinedTreeCountdownScene(treeScene),
            SceneType.CLOCK to ClockScene(),
            SceneType.SNOW to SnowScene(),
            SceneType.HAPPY_NEW_YEAR to HappyNewYearScene(fireworksScene),
            SceneType.SKY_LANTERNS to SkyLanternsScene(fireworksScene),
            SceneType.FIREWORKS to fireworksScene,
            SceneType.VALENTINE to ValentineScene(),
        )
        startTimeNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width.coerceAtLeast(1), height.coerceAtLeast(1))
        camera.setViewport(width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        val ctx = renderContext ?: return
        val settings = repository.settings.value
        val elapsedSeconds = (System.nanoTime() - startTimeNs) / 1_000_000_000f

        val scheduled = scheduler.resolve(
            enabledScenes = settings.orderedEnabledScenes(),
            switchIntervalSeconds = settings.sceneSwitchSpeed.seconds.toFloat(),
            elapsedSeconds = elapsedSeconds,
            overrideScene = previewOverrideScene,
        )

        if (scheduled.scene != lastReportedScene) {
            lastReportedScene = scheduled.scene
            onActiveSceneChanged?.invoke(scheduled.scene)
        }

        val palette = ColorPalette.resolve(
            preset = settings.sceneColor,
            timeSeconds = elapsedSeconds,
            sweepSpeed = settings.colorSweepSpeed,
            saturation = settings.colorSaturation,
        )

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        sceneMap[scheduled.scene]?.render(
            ctx = ctx,
            settings = settings,
            palette = palette,
            timeSeconds = elapsedSeconds,
            parallaxX = parallaxX,
            fadeAlpha = scheduled.fadeAlpha,
        )
    }

    fun release() {
        renderContext?.let {
            it.textures.release()
            it.shaders.release()
        }
        renderContext = null
        sceneMap = emptyMap()
    }
}
