package it.rfmariano.lwp.christmas.ui

import android.opengl.GLSurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import it.rfmariano.lwp.christmas.engine.ChristmasRenderer
import it.rfmariano.lwp.christmas.model.SceneType
import it.rfmariano.lwp.christmas.model.WallpaperSettingsRepository

@Composable
fun LivePreviewSurfaceView(
    modifier: Modifier = Modifier,
    overrideScene: SceneType? = null,
    parallaxX: Float = 0.5f,
    onActiveSceneChanged: ((SceneType) -> Unit)? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val repository = remember(context) { WallpaperSettingsRepository.getInstance(context) }

    val renderer = remember(context, repository) {
        ChristmasRenderer(
            appContext = context.applicationContext,
            repository = repository,
            onActiveSceneChanged = onActiveSceneChanged,
        )
    }

    val glView = remember(context, renderer) {
        GLSurfaceView(context).apply {
            setEGLContextClientVersion(2)
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
            preserveEGLContextOnPause = true
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    LaunchedEffect(overrideScene) {
        renderer.setPreviewOverrideScene(overrideScene)
    }

    LaunchedEffect(parallaxX) {
        renderer.setParallaxOffset(parallaxX)
    }

    DisposableEffect(lifecycleOwner, glView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.onResume()
                Lifecycle.Event.ON_PAUSE -> glView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glView.onPause()
            glView.queueEvent { renderer.release() }
        }
    }

    AndroidView(
        factory = { glView },
        modifier = modifier,
    )
}
