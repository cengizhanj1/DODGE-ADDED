package com.cengizhan.colordodge

import android.os.Bundle
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        gameView = GameView(this) {
            runOnUiThread {
                AlertDialog.Builder(this)
                    .setTitle("Oyun Bitti")
                    .setMessage("Tekrar denemek ister misin?")
                    .setPositiveButton("Yeniden Oyna") { _, _ ->
                        gameView.restartGame()
                    }
                    .setNegativeButton("Çık") { _, _ ->
                        finish()
                    }
                    .setCancelable(false)
                    .show()//a
            }
        }

        val container = findViewById<FrameLayout>(R.id.gameContainer)
        container.addView(gameView)
    }

    override fun onPause() {
        super.onPause()
        gameView.pauseGame()
    }

    override fun onResume() {
        super.onResume()
        gameView.resumeGame()
    }
}
