package com.soccercamai.app

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var previewView: PreviewView
    private lateinit var statusText: TextView
    private lateinit var recordButton: Button
    private lateinit var cameraExecutor: ExecutorService
    private var videoCapture: VideoCapture<Recorder>? = null
    private var activeRecording: Recording? = null
    private var isRecording = false

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val cameraGranted = result[Manifest.permission.CAMERA] == true
        val audioGranted = result[Manifest.permission.RECORD_AUDIO] == true
        if (cameraGranted) startCamera() else showMessage("카메라 권한이 필요합니다.")
        if (!audioGranted) Toast.makeText(this, "마이크 권한이 없어 영상에 소리가 녹음되지 않습니다.", Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cameraExecutor = Executors.newSingleThreadExecutor()
        buildScreen()
        if (hasCameraPermission()) startCamera() else permissionLauncher.launch(
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        )
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.rgb(16, 28, 42))
            setPadding(18, 18, 18, 18)
        }
        val title = TextView(this).apply {
            text = "SOCCER CAM AI"
            textSize = 23f
            setTextColor(android.graphics.Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 12)
        }
        statusText = TextView(this).apply {
            text = "카메라 준비 중"
            textSize = 14f
            setTextColor(android.graphics.Color.rgb(205, 220, 232))
            gravity = Gravity.CENTER
            setPadding(0, 6, 0, 12)
        }
        previewView = PreviewView(this).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
        recordButton = Button(this).apply {
            text = "●  경기 촬영 시작"
            textSize = 18f
            isEnabled = false
            setOnClickListener { if (isRecording) stopRecording() else startRecording() }
        }
        val note = TextView(this).apply {
            text = "초기 버전 0.1 · 1080p 우선 · 영상은 갤러리에 저장됩니다.\nAI 공 추적 기능은 다음 개발 단계에서 추가됩니다."
            textSize = 12f
            setTextColor(android.graphics.Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(4, 12, 4, 4)
        }
        root.addView(title)
        root.addView(statusText)
        root.addView(previewView, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(recordButton, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        root.addView(note)
        setContentView(root)
    }

    private fun hasCameraPermission() = ContextCompat.checkSelfPermission(
        this, Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val recorder = Recorder.Builder()
                    .setQualitySelector(QualitySelector.from(Quality.FHD, Quality.HD))
                    .build()
                videoCapture = VideoCapture.withOutput(recorder)
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, videoCapture)
                statusText.text = "촬영 준비 완료 · 후면 카메라"
                recordButton.isEnabled = true
            } catch (e: Exception) {
                showMessage("카메라 시작 실패: ${e.localizedMessage ?: "알 수 없는 오류"}")
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun startRecording() {
        val capture = videoCapture ?: return
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "SoccerCam_$stamp")
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/SoccerCamAI")
        }
        val output = MediaStoreOutputOptions.Builder(
            contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        ).setContentValues(values).build()

        var pending = capture.output.prepareRecording(this, output)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            pending = pending.withAudioEnabled()
        }
        activeRecording = pending.start(ContextCompat.getMainExecutor(this)) { event ->
            when (event) {
                is VideoRecordEvent.Start -> {
                    isRecording = true
                    recordButton.text = "■  촬영 종료"
                    statusText.text = "● 녹화 중"
                }
                is VideoRecordEvent.Finalize -> {
                    isRecording = false
                    activeRecording = null
                    recordButton.text = "●  경기 촬영 시작"
                    if (event.hasError()) {
                        statusText.text = "저장 오류가 발생했습니다. 저장 공간을 확인하세요."
                    } else {
                        statusText.text = "저장 완료 · 갤러리 > 앨범 > SoccerCamAI"
                        Toast.makeText(this, "경기 영상이 저장되었습니다.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun stopRecording() {
        activeRecording?.stop()
        statusText.text = "영상 저장 중…"
        recordButton.isEnabled = false
        recordButton.postDelayed({ recordButton.isEnabled = true }, 1200)
    }

    private fun showMessage(message: String) {
        statusText.text = message
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        activeRecording?.stop()
        cameraExecutor.shutdown()
        super.onDestroy()
    }
}
