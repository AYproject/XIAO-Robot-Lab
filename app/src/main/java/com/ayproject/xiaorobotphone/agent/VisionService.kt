package com.ayproject.xiaorobotphone.agent

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.media.FaceDetector
import android.util.Base64
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.delay
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.roundToInt

data class FaceGazeUpdate(
    val detected: Boolean,
    /** Normalized [-1, 1], positive = look right from user's mirrored perspective */
    val normX: Double,
    val normY: Double,
    val faceWidthRatio: Double? = null
)

private data class LiveFrame(
    val facing: CameraFacing,
    val timestampMs: Long,
    val dataUrl: String
)

/**
 * Dual-speed Android CameraX Vision Engine:
 * - Optional rounded PreviewView binding for FaceTime-style live video-call PiP
 * - Rolling 3-frame JPEG ring buffer (512 px, q=62, 1800 ms) for 0 ms visual attachment
 * - 8x8 luma diff BEFORE stamping translucent spatial ruler onto outgoing JPEG only
 * - Built-in offline android.media.FaceDetector (~450 ms throttle) for LOOI gaze & follow
 */
class VisionService(private val context: Context) {
    private val tag = "XiaoVision"
    private val executor = Executors.newSingleThreadExecutor()
    private val frameLock = Any()

    private var cameraProvider: ProcessCameraProvider? = null
    private var lifecycleOwner: LifecycleOwner? = null
    private var previewView: PreviewView? = null
    private var analysis: ImageAnalysis? = null

    @Volatile private var cameraOpen = false
    @Volatile private var activeFacing = CameraFacing.FRONT
    @Volatile private var previewWanted = false
    @Volatile private var trackingActive = false
    @Volatile private var liveBufferEnabled = false
    @Volatile private var lastBufferAtMs = 0L
    @Volatile private var lastFaceAtMs = 0L
    @Volatile private var latestUprightBitmap: Bitmap? = null
    @Volatile private var headingProvider: (() -> Int)? = null
    @Volatile private var sceneDiffListener: ((Double, CameraFacing) -> Unit)? = null
    @Volatile private var onGazeCallback: ((FaceGazeUpdate) -> Unit)? = null

    private val liveFrames = mutableListOf<LiveFrame>()
    private var prevLumaGrid: IntArray = IntArray(0)
    private var prevLumaFacing: CameraFacing? = null

    fun isCameraOpen(): Boolean = cameraOpen
    fun isTracking(): Boolean = trackingActive
    fun getActiveFacing(): CameraFacing = activeFacing

    fun setHeadingProvider(provider: (() -> Int)?) {
        headingProvider = provider
    }

    fun setSceneDiffListener(listener: ((Double, CameraFacing) -> Unit)?) {
        sceneDiffListener = listener
    }

    fun attachPreview(owner: LifecycleOwner, view: PreviewView?, facing: CameraFacing = activeFacing) {
        lifecycleOwner = owner
        previewView = view
        previewWanted = (view != null)
        activeFacing = facing
        if (view != null) {
            liveBufferEnabled = true
            bindCamera(owner, facing, view)
        } else {
            liveBufferEnabled = false
            synchronized(frameLock) {
                liveFrames.clear()
                prevLumaGrid = IntArray(0)
                prevLumaFacing = null
            }
            if (trackingActive) {
                bindCamera(owner, CameraFacing.FRONT, null)
            } else {
                unbindCamera()
            }
        }
    }

    fun switchFacing(owner: LifecycleOwner, facing: CameraFacing) {
        lifecycleOwner = owner
        activeFacing = facing
        synchronized(frameLock) {
            liveFrames.clear()
            prevLumaGrid = IntArray(0)
            prevLumaFacing = null
            latestUprightBitmap = null
        }
        lastBufferAtMs = 0L
        if (previewWanted || trackingActive) {
            bindCamera(owner, facing, previewView)
        }
    }

    fun startFaceTracking(owner: LifecycleOwner, onGaze: (FaceGazeUpdate) -> Unit) {
        lifecycleOwner = owner
        onGazeCallback = onGaze
        trackingActive = true
        if (!cameraOpen || (!previewWanted && activeFacing != CameraFacing.FRONT)) {
            bindCamera(owner, if (previewWanted) activeFacing else CameraFacing.FRONT, previewView)
        }
    }

    fun stopFaceTracking() {
        trackingActive = false
        onGazeCallback?.invoke(FaceGazeUpdate(false, 0.0, 0.0))
        if (!previewWanted) unbindCamera()
    }

    private fun bindCamera(owner: LifecycleOwner, facing: CameraFacing, targetView: PreviewView?) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider
                provider.unbindAll()

                val selector = if (facing == CameraFacing.FRONT) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                val useCases = mutableListOf<androidx.camera.core.UseCase>()
                if (targetView != null) {
                    val prev = Preview.Builder().build().also {
                        it.surfaceProvider = targetView.surfaceProvider
                    }
                    useCases.add(prev)
                }
                val imgAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                imgAnalysis.setAnalyzer(executor) { proxy ->
                    handleFrame(proxy, facing)
                }
                analysis = imgAnalysis
                useCases.add(imgAnalysis)

                provider.bindToLifecycle(owner, selector, *useCases.toTypedArray())
                cameraOpen = true
                activeFacing = facing
                Log.i(tag, "CameraX bound facing=$facing preview=${targetView != null}")
            } catch (e: Exception) {
                cameraOpen = false
                Log.e(tag, "bindCamera($facing) failed: ${e.javaClass.simpleName}")
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private fun unbindCamera() {
        ContextCompat.getMainExecutor(context).execute {
            try {
                cameraProvider?.unbindAll()
            } catch (_: Exception) {}
            cameraOpen = false
            synchronized(frameLock) {
                latestUprightBitmap = null
                liveFrames.clear()
            }
        }
    }

    private fun handleFrame(proxy: ImageProxy, facing: CameraFacing) {
        try {
            val raw = proxy.toBitmap()
            val rot = proxy.imageInfo.rotationDegrees
            val upright = if (rot != 0) {
                val m = Matrix().apply { postRotate(rot.toFloat()) }
                Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
            } else {
                raw
            }
            if (upright !== raw) raw.recycle()

            val old = synchronized(frameLock) {
                val prev = latestUprightBitmap
                latestUprightBitmap = upright
                prev
            }
            if (old != null && old !== upright && !old.isRecycled) {
                // Keep small GC pressure; let snapshot copy before reading safely
            }

            val now = System.currentTimeMillis()
            if (trackingActive && facing == CameraFacing.FRONT && now - lastFaceAtMs >= 450L) {
                lastFaceAtMs = now
                detectFace(upright)
            }
            if (liveBufferEnabled && now - lastBufferAtMs >= 1800L) {
                lastBufferAtMs = now
                pushLiveBufferFrame(upright, facing, now)
            }
        } catch (e: Exception) {
            Log.w(tag, "handleFrame err: ${e.javaClass.simpleName}")
        } finally {
            proxy.close()
        }
    }

    private fun detectFace(src: Bitmap) {
        try {
            val scale = 280f / maxOf(src.width, src.height).coerceAtLeast(1)
            var tw = (src.width * scale).roundToInt().coerceAtLeast(64)
            if (tw % 2 != 0) tw -= 1 // android.media.FaceDetector requires even width
            val th = (src.height * scale).roundToInt().coerceAtLeast(64)
            val scaled = Bitmap.createScaledBitmap(src, tw, th, true)
            val rgb565 = scaled.copy(Bitmap.Config.RGB_565, false)
            if (scaled !== src && !scaled.isRecycled) scaled.recycle()

            val detector = FaceDetector(rgb565.width, rgb565.height, 1)
            val faces = arrayOfNulls<FaceDetector.Face>(1)
            val found = detector.findFaces(rgb565, faces)
            val f = if (found > 0) faces[0] else null
            if (f != null && f.confidence() >= 0.42f) {
                val mid = PointF()
                f.getMidPoint(mid)
                // Raw front buffer is un-mirrored; invert X so screen eyes track naturally like a mirror.
                val rawX = -((mid.x / rgb565.width - 0.5) * 2.0)
                val rawY = (mid.y / rgb565.height - 0.5) * 2.0
                val widthRatio = ((f.eyesDistance() * 2.4) / rgb565.width).coerceIn(0.0, 1.0)
                onGazeCallback?.invoke(
                    FaceGazeUpdate(
                        detected = true,
                        normX = rawX.coerceIn(-1.0, 1.0),
                        normY = rawY.coerceIn(-1.0, 1.0),
                        faceWidthRatio = widthRatio
                    )
                )
            } else {
                onGazeCallback?.invoke(FaceGazeUpdate(false, 0.0, 0.0))
            }
            rgb565.recycle()
        } catch (_: Exception) {}
    }

    private fun sampleLumaGrid(bmp: Bitmap): IntArray {
        val w = bmp.width
        val h = bmp.height
        if (w < 8 || h < 8) return IntArray(0)
        val grid = IntArray(64)
        for (gy in 0 until 8) {
            val y = ((gy + 0.5) * h / 8.0).toInt().coerceAtMost(h - 1)
            for (gx in 0 until 8) {
                val x = ((gx + 0.5) * w / 8.0).toInt().coerceAtMost(w - 1)
                val px = bmp.getPixel(x, y)
                val r = Color.red(px)
                val g = Color.green(px)
                val b = Color.blue(px)
                grid[gy * 8 + gx] = (r * 0.299 + g * 0.587 + b * 0.114).roundToInt()
            }
        }
        return grid
    }

    private fun stampSpatialRuler(bmp: Bitmap, facing: CameraFacing) {
        if (bmp.width < 120 || bmp.height < 120) return
        val canvas = Canvas(bmp)
        val barH = 28f
        val bgPaint = Paint().apply { color = Color.argb(165, 8, 12, 20) }
        canvas.drawRect(0f, 0f, bmp.width.toFloat(), barH, bgPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(190, 56, 229, 158)
            strokeWidth = 2f
        }
        val midX = bmp.width * 0.5f
        canvas.drawLine(midX, barH, midX, barH + 10f, linePaint)
        canvas.drawLine(bmp.width * 0.2f, barH, bmp.width * 0.2f, barH + 7f, linePaint)
        canvas.drawLine(bmp.width * 0.8f, barH, bmp.width * 0.8f, barH + 7f, linePaint)

        val hdg = headingProvider?.invoke() ?: 0
        val hdgText = when {
            hdg == 0 -> "0"
            hdg > 0 -> "+$hdg"
            else -> "$hdg"
        }
        val label = if (facing == CameraFacing.BACK) {
            "BACK(-Y)  <-R20 | 0 | L20->  HDG:$hdgText"
        } else {
            "FRONT(+Y) <-L20 | 0 | R20->  HDG:$hdgText"
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(245, 240, 248, 255)
            textSize = 15f
        }
        canvas.drawText(label, 10f, 20f, textPaint)
    }

    private fun encodeAnnotatedJpeg(src: Bitmap, facing: CameraFacing, maxDim: Int, quality: Int): ByteArray? {
        return try {
            val scale = minOf(1f, maxDim.toFloat() / maxOf(src.width, src.height).coerceAtLeast(1))
            val w = (src.width * scale).roundToInt().coerceAtLeast(1)
            val h = (src.height * scale).roundToInt().coerceAtLeast(1)
            val resized = Bitmap.createScaledBitmap(src, w, h, true)
            val mutable = resized.copy(Bitmap.Config.ARGB_8888, true)
            if (resized !== src && !resized.isRecycled) resized.recycle()

            // Compute cheap luma diff BEFORE stamping ruler text
            val grid = sampleLumaGrid(mutable)
            var diffScore = 0.0
            synchronized(frameLock) {
                if (grid.size == 64 && prevLumaFacing == facing && prevLumaGrid.size == 64) {
                    diffScore = compareLumaGrids(prevLumaGrid, grid)
                }
                if (grid.size == 64) {
                    prevLumaGrid = grid
                    prevLumaFacing = facing
                }
            }
            if (diffScore >= 0.08) {
                sceneDiffListener?.invoke(diffScore, facing)
            }

            stampSpatialRuler(mutable, facing)
            val out = ByteArrayOutputStream()
            mutable.compress(Bitmap.CompressFormat.JPEG, quality, out)
            mutable.recycle()
            out.toByteArray()
        } catch (e: Exception) {
            Log.w(tag, "encodeJpeg err: ${e.javaClass.simpleName}")
            null
        }
    }

    private fun pushLiveBufferFrame(upright: Bitmap, facing: CameraFacing, nowMs: Long) {
        val bytes = encodeAnnotatedJpeg(upright, facing, maxDim = 512, quality = 62) ?: return
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val frame = LiveFrame(facing, nowMs, "data:image/jpeg;base64,$b64")
        synchronized(frameLock) {
            val next = liveFrames.filter { it.facing == facing }.toMutableList()
            next.add(frame)
            liveFrames.clear()
            liveFrames.addAll(next.takeLast(3))
        }
    }

    fun getRecentFrames(facing: CameraFacing, count: Int, maxAgeMs: Long = 6500L): List<String> {
        val now = System.currentTimeMillis()
        return synchronized(frameLock) {
            liveFrames.filter { it.facing == facing && now - it.timestampMs <= maxAgeMs }
                .takeLast(count)
                .map { it.dataUrl }
        }
    }

    suspend fun getOrCaptureFrames(owner: LifecycleOwner, facing: CameraFacing, count: Int = 1): List<String> {
        val wanted = count.coerceIn(1, 2)
        val maxAge = if (wanted > 1) 7500L else 3500L
        val cached = getRecentFrames(facing, wanted, maxAge)
        if (cached.size >= wanted) {
            Log.i(tag, "LiveBuffer hit facing=$facing frames=${cached.size}")
            return cached
        }
        val fresh = captureSnapshotDataUrl(owner, facing) ?: return cached
        return if (wanted > 1 && cached.isNotEmpty()) listOf(cached.last(), fresh) else listOf(fresh)
    }

    suspend fun captureSnapshotDataUrl(owner: LifecycleOwner, facing: CameraFacing): String? {
        val prevFacing = activeFacing
        val needSwitch = !cameraOpen || prevFacing != facing
        val needTempOpen = !previewWanted && !trackingActive
        if (needSwitch) {
            bindCamera(owner, facing, if (previewWanted) previewView else null)
            delay(850)
        } else {
            delay(80)
        }
        val snap = synchronized(frameLock) {
            latestUprightBitmap?.takeIf { !it.isRecycled }?.let {
                try { it.copy(Bitmap.Config.ARGB_8888, false) } catch (_: Exception) { null }
            }
        }
        if (snap == null) {
            if (needTempOpen) unbindCamera()
            else if (needSwitch) bindCamera(owner, prevFacing, if (previewWanted) previewView else null)
            return null
        }
        val bytes = encodeAnnotatedJpeg(snap, facing, maxDim = 640, quality = 68)
        snap.recycle()
        if (needTempOpen) unbindCamera()
        else if (needSwitch) bindCamera(owner, prevFacing, if (previewWanted) previewView else null)

        return bytes?.let {
            Log.i(tag, "Snapshot ok facing=$facing bytes=${it.size}")
            "data:image/jpeg;base64,${Base64.encodeToString(it, Base64.NO_WRAP)}"
        }
    }

    fun shutdown() {
        previewWanted = false
        trackingActive = false
        liveBufferEnabled = false
        unbindCamera()
        executor.shutdownNow()
    }
}
