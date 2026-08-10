package com.cengizhan.colordodge

import android.os.Bundle
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var gameView: GameView
    private lateinit var gameMode: GameMode
    private var babaLevel: Int = 1

    companion object {
        const val EXTRA_GAME_MODE = "extra_game_mode"
        const val EXTRA_BABA_LEVEL = "extra_baba_level"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        gameMode = if (intent.getStringExtra(EXTRA_GAME_MODE) == GameMode.BABA.name) {
            GameMode.BABA
        } else {
            GameMode.NORMAL
        }
        babaLevel = intent.getIntExtra(EXTRA_BABA_LEVEL, 1)

        gameView = GameView(
            context = this,
            gameMode = gameMode,
            babaLevel = babaLevel,
            onGameOver = {
                runOnUiThread { showGameOverDialog() }
            },
            onLevelComplete = {
                runOnUiThread { showLevelCompleteDialog() }
            }
        )

        val container = findViewById<FrameLayout>(R.id.gameContainer)
        container.addView(gameView)
    }

    private fun showGameOverDialog() {
        if (gameMode == GameMode.NORMAL) {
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
                .show()
        } else {
            AlertDialog.Builder(this)
                .setTitle("Level Başarısız")
                .setMessage("Level $babaLevel tamamlanamadı. Tekrar denemek ister misin?")
                .setPositiveButton("Tekrar Dene") { _, _ ->
                    gameView.restartGame()
                }
                .setNegativeButton("Level Seçime Dön") { _, _ ->
                    finish()
                }
                .setCancelable(false)
                .show()
        }
    }

    private fun showLevelCompleteDialog() {
        AlertDialog.Builder(this)
            .setTitle("Level Tamamlandı!")
            .setMessage("Level $babaLevel başarıyla tamamlandı.")
            .setPositiveButton("Level Seçime Dön") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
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
