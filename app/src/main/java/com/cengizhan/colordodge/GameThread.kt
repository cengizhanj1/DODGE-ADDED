package com.cengizhan.colordodge

import android.graphics.Canvas
import android.view.SurfaceHolder

class GameThread(
    private val holder: SurfaceHolder,
    private val gameView: GameView
) : Thread() {

    var running = false
    private var paused = false

    fun setPaused(value: Boolean) {
        paused = value
    }

    override fun run() {
        while (running) {
            if (!paused) {
                gameView.update()
            }

            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    synchronized(holder) {
                        gameView.drawGame(canvas)
                    }
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas)
                }
            }

            sleep(16) // ~60 FPS
        }
    }
}
