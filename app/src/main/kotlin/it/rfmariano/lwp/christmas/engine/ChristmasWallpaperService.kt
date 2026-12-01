package it.rfmariano.lwp.christmas.engine

import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.service.wallpaper.WallpaperService
import android.util.Log
import android.view.SurfaceHolder
import it.rfmariano.lwp.christmas.model.WallpaperSettingsRepository
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class ChristmasWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = GLWallpaperEngine()

    private inner class GLWallpaperEngine : Engine() {
        private val repository = WallpaperSettingsRepository.getInstance(applicationContext)
        private val renderer = ChristmasRenderer(applicationContext, repository)
        private var renderThread: RenderThread? = null

        @Volatile
        private var visible: Boolean = false

        @Volatile
        private var surfaceWidth: Int = 1

        @Volatile
        private var surfaceHeight: Int = 1

        @Volatile
        private var sizeDirty: Boolean = false

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            val frame = holder.surfaceFrame
            if (frame != null && frame.width() > 0 && frame.height() > 0) {
                surfaceWidth = frame.width()
                surfaceHeight = frame.height()
                sizeDirty = true
            }
            stopRenderThread()
            renderThread = RenderThread(holder).also { it.start() }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceWidth = width.coerceAtLeast(1)
            surfaceHeight = height.coerceAtLeast(1)
            sizeDirty = true
            renderThread?.wakeUp()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            this.visible = visible
            renderThread?.wakeUp()
        }

        override fun onOffsetsChanged(
            xOffset: Float,
            yOffset: Float,
            xOffsetStep: Float,
            yOffsetStep: Float,
            xPixelOffset: Int,
            yPixelOffset: Int,
        ) {
            super.onOffsetsChanged(xOffset, yOffset, xOffsetStep, yOffsetStep, xPixelOffset, yPixelOffset)
            renderer.setParallaxOffset(xOffset)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            stopRenderThread()
        }

        override fun onDestroy() {
            super.onDestroy()
            stopRenderThread()
        }

        private fun stopRenderThread() {
            renderThread?.requestStop()
            try {
                renderThread?.join(1500)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            }
            renderThread = null
        }

        private inner class RenderThread(
            private val holder: SurfaceHolder,
        ) : Thread("ChristmasLwpGL") {
            private val lock = ReentrantLock()
            private val wakeCondition = lock.newCondition()

            @Volatile
            private var running = true

            private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
            private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
            private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE

            fun wakeUp() {
                lock.withLock {
                    wakeCondition.signalAll()
                }
            }

            fun requestStop() {
                running = false
                wakeUp()
            }

            override fun run() {
                if (!initEgl()) {
                    Log.e(TAG, "Failed to initialize EGL14")
                    return
                }
                try {
                    renderer.onSurfaceCreated(null, null)
                    sizeDirty = true
                    while (running) {
                        if (!visible) {
                            lock.withLock {
                                while (running && !visible) {
                                    try {
                                        wakeCondition.await()
                                    } catch (_: InterruptedException) {
                                        break
                                    }
                                }
                            }
                            if (!running) break
                        }

                        if (sizeDirty) {
                            sizeDirty = false
                            renderer.onSurfaceChanged(null, surfaceWidth, surfaceHeight)
                        }

                        val frameStartNs = System.nanoTime()
                        renderer.onDrawFrame(null)
                        EGL14.eglSwapBuffers(eglDisplay, eglSurface)

                        val targetFps = repository.settings.value.fpsLimit.fps.coerceIn(15, 60)
                        val targetFrameNs = 1_000_000_000L / targetFps
                        val elapsedNs = System.nanoTime() - frameStartNs
                        val sleepNs = targetFrameNs - elapsedNs
                        if (sleepNs > 1_000_000L) {
                            lock.withLock {
                                try {
                                    wakeCondition.await(sleepNs, TimeUnit.NANOSECONDS)
                                } catch (_: InterruptedException) {
                                    // continue
                                }
                            }
                        }
                    }
                } catch (t: Throwable) {
                    Log.e(TAG, "Render loop error", t)
                } finally {
                    renderer.release()
                    releaseEgl()
                }
            }

            private fun initEgl(): Boolean {
                eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
                if (eglDisplay == EGL14.EGL_NO_DISPLAY) return false

                val version = IntArray(2)
                if (!EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) return false

                val configAttribs = intArrayOf(
                    EGL14.EGL_RED_SIZE, 8,
                    EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8,
                    EGL14.EGL_ALPHA_SIZE, 8,
                    EGL14.EGL_DEPTH_SIZE, 16,
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_NONE,
                )
                val configs = arrayOfNulls<EGLConfig>(1)
                val numConfigs = IntArray(1)
                if (!EGL14.eglChooseConfig(eglDisplay, configAttribs, 0, configs, 0, 1, numConfigs, 0) || numConfigs[0] <= 0) {
                    return false
                }
                val config = configs[0] ?: return false

                val contextAttribs = intArrayOf(
                    EGL14.EGL_CONTEXT_CLIENT_VERSION, 2,
                    EGL14.EGL_NONE,
                )
                eglContext = EGL14.eglCreateContext(eglDisplay, config, EGL14.EGL_NO_CONTEXT, contextAttribs, 0)
                if (eglContext == EGL14.EGL_NO_CONTEXT) return false

                val surfaceAttribs = intArrayOf(EGL14.EGL_NONE)
                eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, config, holder.surface, surfaceAttribs, 0)
                if (eglSurface == EGL14.EGL_NO_SURFACE) return false

                return EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)
            }

            private fun releaseEgl() {
                if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                    EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                    if (eglSurface != EGL14.EGL_NO_SURFACE) {
                        EGL14.eglDestroySurface(eglDisplay, eglSurface)
                    }
                    if (eglContext != EGL14.EGL_NO_CONTEXT) {
                        EGL14.eglDestroyContext(eglDisplay, eglContext)
                    }
                    EGL14.eglTerminate(eglDisplay)
                }
                eglDisplay = EGL14.EGL_NO_DISPLAY
                eglContext = EGL14.EGL_NO_CONTEXT
                eglSurface = EGL14.EGL_NO_SURFACE
            }
        }
    }

    companion object {
        private const val TAG = "ChristmasWallpaperSvc"
    }
}
