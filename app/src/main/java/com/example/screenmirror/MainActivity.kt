package com.example.screenmirror

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val signalingUrl =
        "wss://droid-mirror.sidiab36gmail-com.workers.dev"

    private val askCapture = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            val intent = Intent(this, ScreenMirroringService::class.java).apply {
                action = ScreenMirroringService.ACTION_START
                putExtra(ScreenMirroringService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenMirroringService.EXTRA_RESULT_DATA, data)
                putExtra(ScreenMirroringService.EXTRA_SIGNALING_URL, signalingUrl)
            }
            ContextCompat.startForegroundService(this, intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            runOnUiThread {
                android.app.AlertDialog.Builder(this)
                    .setTitle("خطأ")
                    .setMessage(throwable.stackTraceToString())
                    .setPositiveButton("حسناً", null)
                    .show()
            }
        }

        val start = Button(this).apply {
            text = "بدء المشاركة"
            setOnClickListener {
                val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE)
                    as MediaProjectionManager
                askCapture.launch(manager.createScreenCaptureIntent())
            }
        }

        val stop = Button(this).apply {
            text = "إيقاف المشاركة"
            setOnClickListener {
                stopService(Intent(this@MainActivity, ScreenMirroringService::class.java))
            }
        }

        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(start)
            addView(stop)
        })
    }
}