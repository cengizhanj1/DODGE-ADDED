package com.cengizhan.colordodge

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

class Block(
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    val blockColor: Int // 🔄 Renk ismini değiştirdik!
) {
    private val fillPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true

        // Renk bileşenlerini doğru ayır
        val r = (blockColor ushr 16) and 0xFF
        val g = (blockColor ushr 8) and 0xFF
        val b = blockColor and 0xFF
        setARGB(255, r, g, b)
    }

    private val borderPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
        color = 0xFFFFFFFF.toInt()
    }

    fun draw(canvas: Canvas) {
        canvas.drawRect(x, y, x + width, y + height, fillPaint)
        canvas.drawRect(x, y, x + width, y + height, borderPaint)
    }

    fun update(speed: Float) {
        y += speed
    }

    fun isOffScreen(screenHeight: Int): Boolean {
        return y > screenHeight
    }

    fun getRect(): RectF {
        return RectF(x, y, x + width, y + height)
    }

    // Eğer başka yerde kullanıyorsan:
    val color get() = blockColor
}
