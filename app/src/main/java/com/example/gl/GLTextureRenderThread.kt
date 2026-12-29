package com.example.gl

import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.GLSurfaceView
import android.os.SystemClock
import android.util.Log
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGL11
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.egl.EGLSurface

/**
 * Dedicated OpenGL ES 2.0 render thread backed by a [SurfaceTexture] (for [android.view.TextureView]).
 *
 * Using TextureView avoids SurfaceView/BLASTBufferQueue buffer-size rejection races during
 * edge-to-edge WindowInsets settlement, animated Compose container resizes, and rounded-corner clipping.
 */
internal class GLTextureRenderThread(
    private val surfaceTexture: SurfaceTexture,
    private val renderer: GLSurfaceView.Renderer,
    initialWidth: Int,
    initialHeight: Int
) : Thread("AnatomyGLThread") {

    private val lock = Object()

    private var running = true
    private var paused = false
    private var width = initialWidth.coerceAtLeast(1)
    private var height = initialHeight.coerceAtLeast(1)
    private var sizeChanged = true

    private var egl: EGL10? = null
    private var eglDisplay: EGLDisplay = EGL10.EGL_NO_DISPLAY
    private var eglContext: EGLContext = EGL10.EGL_NO_CONTEXT
    private var eglSurface: EGLSurface = EGL10.EGL_NO_SURFACE
    private var eglConfig: EGLConfig? = null

    fun onSurfaceSizeChanged(newWidth: Int, newHeight: Int) {
        val w = newWidth.coerceAtLeast(1)
        val h = newHeight.coerceAtLeast(1)
        synchronized(lock) {
            if (width != w || height != h) {
                width = w
                height = h
                sizeChanged = true
                lock.notifyAll()
            }
        }
    }

    fun pauseRendering() {
        synchronized(lock) {
            paused = true
            lock.notifyAll()
        }
    }

    fun resumeRendering() {
        synchronized(lock) {
            paused = false
            lock.notifyAll()
        }
    }

    fun requestExitAndWait() {
        synchronized(lock) {
            running = false
            lock.notifyAll()
        }
        if (currentThread() !== this) {
            try {
                join(1500L)
            } catch (_: InterruptedException) {
                currentThread().interrupt()
            }
        }
    }

    override fun run() {
        var eglInitialized = false
        try {
            while (true) {
                val frameWidth: Int
                val frameHeight: Int
                val pendingResize: Boolean

                synchronized(lock) {
                    while (running && (paused || width <= 0 || height <= 0)) {
                        try {
                            lock.wait()
                        } catch (_: InterruptedException) {
                            currentThread().interrupt()
                            return
                        }
                    }
                    if (!running) return
                    frameWidth = width
                    frameHeight = height
                    pendingResize = sizeChanged
                    sizeChanged = false
                }

                if (!eglInitialized) {
                    if (!initEgl(frameWidth, frameHeight)) {
                        Log.e(TAG, "Failed to initialize EGL for TextureView")
                        return
                    }
                    eglInitialized = true
                    renderer.onSurfaceCreated(null, eglConfig)
                    renderer.onSurfaceChanged(null, frameWidth, frameHeight)
                } else if (pendingResize) {
                    applyDefaultBufferSize(frameWidth, frameHeight)
                    if (!ensureSurfaceMatchesSize(frameWidth, frameHeight)) {
                        eglInitialized = false
                        releaseEgl()
                        continue
                    }
                    renderer.onSurfaceChanged(null, frameWidth, frameHeight)
                }

                val frameStartMs = SystemClock.uptimeMillis()
                renderer.onDrawFrame(null)

                val currentEgl = egl ?: return
                val swapped = currentEgl.eglSwapBuffers(eglDisplay, eglSurface)
                if (!swapped) {
                    val error = currentEgl.eglGetError()
                    if (error == EGL11.EGL_CONTEXT_LOST) {
                        Log.w(TAG, "EGL context lost, reinitializing")
                        eglInitialized = false
                        releaseEgl()
                        continue
                    } else if (error == EGL10.EGL_BAD_SURFACE || error == EGL10.EGL_BAD_NATIVE_WINDOW) {
                        Log.w(TAG, "EGL surface error ($error), stopping render thread")
                        return
                    }
                }

                // Prevent busy-spinning if a software driver does not pace eglSwapBuffers.
                val frameElapsedMs = SystemClock.uptimeMillis() - frameStartMs
                if (frameElapsedMs < 8L) {
                    synchronized(lock) {
                        if (running && !paused && !sizeChanged) {
                            try {
                                lock.wait((16L - frameElapsedMs).coerceAtLeast(1L))
                            } catch (_: InterruptedException) {
                                currentThread().interrupt()
                                return
                            }
                        }
                    }
                }
            }
        } finally {
            releaseEgl()
        }
    }

    private fun initEgl(w: Int, h: Int): Boolean {
        val eglInstance = EGLContext.getEGL() as EGL10
        egl = eglInstance

        val display = eglInstance.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
        if (display === EGL10.EGL_NO_DISPLAY) return false
        eglDisplay = display

        val version = IntArray(2)
        if (!eglInstance.eglInitialize(display, version)) return false

        val config = chooseConfig(eglInstance, display) ?: return false
        eglConfig = config

        val contextAttribs = intArrayOf(
            EGL14.EGL_CONTEXT_CLIENT_VERSION, 2,
            EGL10.EGL_NONE
        )
        val context = eglInstance.eglCreateContext(display, config, EGL10.EGL_NO_CONTEXT, contextAttribs)
        if (context === EGL10.EGL_NO_CONTEXT) return false
        eglContext = context

        applyDefaultBufferSize(w, h)
        val surface = eglInstance.eglCreateWindowSurface(display, config, surfaceTexture, null)
        if (surface === EGL10.EGL_NO_SURFACE) return false
        eglSurface = surface

        return eglInstance.eglMakeCurrent(display, surface, surface, context)
    }

    private fun ensureSurfaceMatchesSize(w: Int, h: Int): Boolean {
        val currentEgl = egl ?: return false
        val config = eglConfig ?: return false
        if (eglDisplay === EGL10.EGL_NO_DISPLAY || eglContext === EGL10.EGL_NO_CONTEXT) return false

        val surfW = IntArray(1)
        val surfH = IntArray(1)
        currentEgl.eglQuerySurface(eglDisplay, eglSurface, EGL10.EGL_WIDTH, surfW)
        currentEgl.eglQuerySurface(eglDisplay, eglSurface, EGL10.EGL_HEIGHT, surfH)
        if (surfW[0] == w && surfH[0] == h) return true

        currentEgl.eglMakeCurrent(
            eglDisplay,
            EGL10.EGL_NO_SURFACE,
            EGL10.EGL_NO_SURFACE,
            EGL10.EGL_NO_CONTEXT
        )
        if (eglSurface !== EGL10.EGL_NO_SURFACE) {
            currentEgl.eglDestroySurface(eglDisplay, eglSurface)
            eglSurface = EGL10.EGL_NO_SURFACE
        }

        val newSurface = currentEgl.eglCreateWindowSurface(eglDisplay, config, surfaceTexture, null)
        if (newSurface === EGL10.EGL_NO_SURFACE) return false
        eglSurface = newSurface

        return currentEgl.eglMakeCurrent(eglDisplay, newSurface, newSurface, eglContext)
    }

    private fun applyDefaultBufferSize(w: Int, h: Int) {
        try {
            surfaceTexture.setDefaultBufferSize(w, h)
        } catch (t: Throwable) {
            Log.w(TAG, "Unable to set default buffer size: ${t.message}")
        }
    }

    private fun chooseConfig(eglInstance: EGL10, display: EGLDisplay): EGLConfig? {
        val candidates = listOf(
            intArrayOf(
                EGL10.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL10.EGL_RED_SIZE, 8,
                EGL10.EGL_GREEN_SIZE, 8,
                EGL10.EGL_BLUE_SIZE, 8,
                EGL10.EGL_ALPHA_SIZE, 8,
                EGL10.EGL_DEPTH_SIZE, 16,
                EGL10.EGL_STENCIL_SIZE, 0,
                EGL10.EGL_NONE
            ),
            intArrayOf(
                EGL10.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL10.EGL_RED_SIZE, 8,
                EGL10.EGL_GREEN_SIZE, 8,
                EGL10.EGL_BLUE_SIZE, 8,
                EGL10.EGL_ALPHA_SIZE, 0,
                EGL10.EGL_DEPTH_SIZE, 16,
                EGL10.EGL_STENCIL_SIZE, 0,
                EGL10.EGL_NONE
            ),
            intArrayOf(
                EGL10.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL10.EGL_RED_SIZE, 5,
                EGL10.EGL_GREEN_SIZE, 6,
                EGL10.EGL_BLUE_SIZE, 5,
                EGL10.EGL_DEPTH_SIZE, 16,
                EGL10.EGL_NONE
            )
        )
        val numConfig = IntArray(1)
        val configs = arrayOfNulls<EGLConfig>(1)
        for (spec in candidates) {
            if (eglInstance.eglChooseConfig(display, spec, configs, 1, numConfig) && numConfig[0] > 0) {
                return configs[0]
            }
        }
        return null
    }

    private fun releaseEgl() {
        val currentEgl = egl ?: return
        if (eglDisplay !== EGL10.EGL_NO_DISPLAY) {
            currentEgl.eglMakeCurrent(
                eglDisplay,
                EGL10.EGL_NO_SURFACE,
                EGL10.EGL_NO_SURFACE,
                EGL10.EGL_NO_CONTEXT
            )
            if (eglSurface !== EGL10.EGL_NO_SURFACE) {
                currentEgl.eglDestroySurface(eglDisplay, eglSurface)
                eglSurface = EGL10.EGL_NO_SURFACE
            }
            if (eglContext !== EGL10.EGL_NO_CONTEXT) {
                currentEgl.eglDestroyContext(eglDisplay, eglContext)
                eglContext = EGL10.EGL_NO_CONTEXT
            }
            currentEgl.eglTerminate(eglDisplay)
            eglDisplay = EGL10.EGL_NO_DISPLAY
        }
        eglConfig = null
        egl = null
    }

    private companion object {
        const val TAG = "GLTextureRenderThread"
    }
}
