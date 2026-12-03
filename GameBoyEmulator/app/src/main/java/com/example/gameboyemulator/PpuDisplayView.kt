package com.example.gameboyemulator

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.example.gameboyemulator.core.Ppu
import kotlin.math.min

class PpuDisplayView(context: Context) : View(context) {
    private val paint = Paint().apply {
        isFilterBitmap = false
    }
    private var frameBitmap: Bitmap? = null

    fun displayFrame(pixels: IntArray) {
        require(pixels.size == Ppu.FRAME_WIDTH * Ppu.FRAME_HEIGHT) {
            "Frame must contain exactly ${Ppu.FRAME_WIDTH * Ppu.FRAME_HEIGHT} pixels"
        }
        frameBitmap = Bitmap.createBitmap(
            pixels,
            Ppu.FRAME_WIDTH,
            Ppu.FRAME_HEIGHT,
            Bitmap.Config.ARGB_8888
        )
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.rgb(220, 232, 220))
        val bitmap = frameBitmap ?: return
        if (width == 0 || height == 0) return

        val scale = min(
            width.toFloat() / Ppu.FRAME_WIDTH,
            height.toFloat() / Ppu.FRAME_HEIGHT
        )
        val frameWidth = Ppu.FRAME_WIDTH * scale
        val frameHeight = Ppu.FRAME_HEIGHT * scale
        val left = (width - frameWidth) / 2f
        val top = (height - frameHeight) / 2f
        canvas.drawBitmap(bitmap, null, android.graphics.RectF(left, top, left + frameWidth, top + frameHeight), paint)
    }
}
