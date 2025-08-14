package com.example.wavepov

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var povView: PovView
    private lateinit var messageInput: EditText
    private lateinit var fpsSeek: SeekBar
    private lateinit var fpsLabel: TextView
    private lateinit var startButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        )

        povView = findViewById(R.id.povView)
        messageInput = findViewById(R.id.messageInput)
        fpsSeek = findViewById(R.id.fpsSeek)
        fpsLabel = findViewById(R.id.fpsLabel)
        startButton = findViewById(R.id.startButton)

        // FPS range: 1..30 (seek 0..29 -> fps = progress + 1)
        fpsSeek.progress = 14 // default 15 fps
        updateFpsLabel()

        fpsSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateFpsLabel()
                povView.setFps(getFps())
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        messageInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                povView.setMessage((s?.toString() ?: "").uppercase())
            }
        })

        startButton.setOnClickListener {
            povView.setMessage((messageInput.text?.toString() ?: "").uppercase())
            povView.setFps(getFps())
            povView.toggleRunning()
            startButton.text = if (povView.isRunning()) "STOP" else "START"
        }

        // defaults
        povView.setMessage("HOLA MUNDO")
        povView.setFps(getFps())
    }

    private fun getFps(): Int = (fpsSeek.progress + 1).coerceIn(1, 30)
    private fun updateFpsLabel() {
        fpsLabel.text = "FPS: ${getFps()}"
    }

    override fun onPause() {
        super.onPause()
        if (povView.isRunning()) {
            povView.stop()
            startButton.text = "START"
        }
    }
}
