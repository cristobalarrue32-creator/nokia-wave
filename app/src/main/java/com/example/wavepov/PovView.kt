package com.example.wavepov

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

class PovView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val bgPaint = Paint().apply { color = Color.BLACK }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    private var message: String = "HOLA MUNDO"
    private var fps: Int = 15

    // Columnar bitmap generated from 8x8 chars, including 1 blank column between chars
    private var columns: Array<IntArray> = emptyArray() // each column = 8 rows (0/1)
    private var colIndex = 0

    // Scales
    private var stripeWidthPx = 2
    private var pixelHeight = 0f
    private var topPadding = 0f

    fun isRunning(): Boolean = running
    fun setMessage(msg: String) {
        message = msg.uppercase()
        rebuildColumns()
        colIndex = 0
        invalidate()
    }
    fun setFps(fpsVal: Int) {
        fps = fpsVal.coerceIn(1, 30)
    }

    fun toggleRunning() {
        if (running) stop() else start()
    }

    fun start() {
        if (running) return
        running = true
        scheduleNext()
    }

    fun stop() {
        running = false
        handler.removeCallbacks(tick)
    }

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            if (columns.isNotEmpty()) {
                colIndex = (colIndex + 1) % columns.size
                invalidate()
            }
            scheduleNext()
        }
    }

    private fun scheduleNext() {
        val delay = (1000L / fps.coerceAtLeast(1))
        handler.postDelayed(tick, delay)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        computeScales()
        if (columns.isEmpty()) rebuildColumns()
    }

    private fun computeScales() {
        if (height <= 0) return
        pixelHeight = (height * 0.8f) / 8f
        topPadding = (height - (pixelHeight * 8f)) / 2f
        stripeWidthPx = max(1, (width * 0.01f).toInt())
    }

    private fun rebuildColumns() {
        val cols = mutableListOf<IntArray>()
        for (ch in message) {
            val glyph = Font8x8.get(ch)
            for (col in 0 until 8) {
                val columnBits = IntArray(8)
                for (row in 0 until 8) {
                    val rowBits = glyph[row]
                    val bit = (rowBits shr (7 - col)) and 1
                    columnBits[row] = bit
                }
                cols.add(columnBits)
            }
            cols.add(IntArray(8) { 0 }) // spacer
        }
        repeat(3) { cols.add(IntArray(8) { 0 }) } // gap between loops
        columns = cols.toTypedArray()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        if (columns.isEmpty()) return

        val column = columns[colIndex]
        val centerX = width / 2f
        val left = centerX - stripeWidthPx / 2f
        val right = centerX + stripeWidthPx / 2f

        for (row in 0 until 8) {
            if (column[row] == 1) {
                val top = topPadding + row * pixelHeight
                val bottom = top + pixelHeight
                canvas.drawRect(left, top, right, bottom, dotPaint)
            }
        }
    }
}
