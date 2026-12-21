package com.feder.compose

import android.content.Context
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File

/**
 * Запись видеосообщений (кружков) через CameraX VideoCapture.
 * Интерфейс идентичен AudioRecorder: start/stop/cancel/durationSec.
 */
class VideoRecorder(private val context: Context) {

    private var recording: Recording? = null
    private var currentFile: File? = null
    private var startTime: Long = 0L
    private var cameraProvider: ProcessCameraProvider? = null
    private var videoCapture: VideoCapture<Recorder>? = null
    private var preview: Preview? = null
    private var lensFacing = CameraSelector.LENS_FACING_FRONT

    val isRecording: Boolean get() = recording != null

    val durationSec: Int
        get() = if (startTime == 0L) 0 else ((System.currentTimeMillis() - startTime) / 1000).toInt()

    fun getAmplitude(): Int = 0

    /**
     * Начать запись. Привязывает камеру к lifecycle и PreviewView.
     * @return File куда пишем, или null
     */
    fun start(lifecycleOwner: LifecycleOwner, previewView: PreviewView): File? {
        if (isRecording) return null
        val dir = File(context.cacheDir, "video").apply { mkdirs() }
        val f = File(dir, "round_${System.currentTimeMillis()}.mp4")

        val providerFuture = ProcessCameraProvider.getInstance(context)
        val provider = providerFuture.get()
        cameraProvider = provider

        preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }

        val recorder = Recorder.Builder()
            .setQualitySelector(QualitySelector.from(Quality.HD))
            .build()
        videoCapture = VideoCapture.withOutput(recorder)

        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(lensFacing)
            .build()

        try {
            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, videoCapture)

            val output = FileOutputOptions.Builder(f).build()
            val pending = videoCapture!!.output.prepareRecording(context, output)
            recording = pending.withAudioEnabled().start(ContextCompat.getMainExecutor(context)) { event ->
                if (event is VideoRecordEvent.Finalize) {
                    if (event.hasError()) {
                        Log.e("VideoRecorder", "record error: ${event.error}")
                    }
                }
            }
            currentFile = f
            startTime = System.currentTimeMillis()
            return f
        } catch (e: Exception) {
            Log.e("VideoRecorder", "start failed: ${e.message}")
            provider.unbindAll()
            recording = null
            currentFile = null
            startTime = 0
            return null
        }
    }

    fun stop(): Pair<File, Int>? {
        val rec = recording ?: return null
        val f = currentFile
        val dur = durationSec
        return try {
            rec.stop()
            // Ждём финализации файла CameraX (до 2 сек)
            var waitCount = 0
            while (f != null && (!f.exists() || f.length() == 0L) && waitCount < 20) {
                Thread.sleep(100)
                waitCount++
            }
            recording = null
            cameraProvider?.unbindAll()
            cameraProvider = null
            videoCapture = null
            preview = null
            startTime = 0
            currentFile = null
            if (f != null && f.exists() && f.length() > 0) f to dur else null
        } catch (e: Exception) {
            Log.e("VideoRecorder", "stop failed: ${e.message}")
            recording = null
            cameraProvider?.unbindAll()
            cameraProvider = null
            currentFile?.delete()
            currentFile = null
            startTime = 0
            null
        }
    }

    fun cancel() {
        try { recording?.stop() } catch (_: Exception) {}
        recording = null
        cameraProvider?.unbindAll()
        cameraProvider = null
        videoCapture = null
        preview = null
        currentFile?.delete()
        currentFile = null
        startTime = 0
    }

    fun switchCamera(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_FRONT)
            CameraSelector.LENS_FACING_BACK else CameraSelector.LENS_FACING_FRONT
        if (isRecording) {
            // перезапускаем с новой камерой
            val wasRecording = true
            stop()
            start(lifecycleOwner, previewView)
        } else {
            val provider = cameraProvider ?: return
            val cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
            provider.unbindAll()
            preview?.let { p ->
                p.setSurfaceProvider(previewView.surfaceProvider)
                provider.bindToLifecycle(lifecycleOwner, cameraSelector, p, videoCapture)
            }
        }
    }
}
