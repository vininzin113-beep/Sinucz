package com.sinucatreino

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.media.projection.MediaProjectionManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private val requestCode = 100
    private lateinit var projectionManager: MediaProjectionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        projectionManager = getSystemService(
            MEDIA_PROJECTION_SERVICE
        ) as MediaProjectionManager

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
        }

        val title = TextView(this).apply {
            text = "SINUCX - SINUCA TREINO"
            textSize = 24f
        }

        val button = Button(this).apply {
            text = "INICIAR TREINO"
            setOnClickListener {
                startCapture()
            }
        }

        layout.addView(title)
        layout.addView(button)

        setContentView(layout)
    }

    private fun startCapture() {

        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }

        val intent =
            projectionManager.createScreenCaptureIntent()

        startActivityForResult(intent, requestCode)
    }

    @Deprecated("Legacy API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == this.requestCode &&
            resultCode == RESULT_OK &&
            data != null
        ) {
            val service = Intent(
                this,
                OverlayService::class.java
            ).apply {
                putExtra("resultCode", resultCode)
                putExtra("projectionData", data)
            }

            startForegroundService(service)
        }
    }
}
