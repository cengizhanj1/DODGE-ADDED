package com.cengizhan.colordodge

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LevelSelectActivity : AppCompatActivity() {

    private lateinit var levelGrid: GridLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_level_select)

        levelGrid = findViewById(R.id.levelGrid)
        renderLevels()
    }

    override fun onResume() {
        super.onResume()
        renderLevels()
    }

    private fun renderLevels() {
        levelGrid.removeAllViews()

        val maxUnlockedLevel = BabaModeProgress.getMaxUnlockedLevel(this)
        val cellSizePx = (72 * resources.displayMetrics.density).toInt()
        val marginPx = (8 * resources.displayMetrics.density).toInt()

        for (level in 1..BabaModeProgress.TOTAL_LEVELS) {
            val unlocked = level <= maxUnlockedLevel

            val cell = TextView(this).apply {
                text = level.toString()
                textSize = 18f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                alpha = if (unlocked) 1f else 0.35f
                isEnabled = unlocked
                background = GradientDrawable().apply {
                    cornerRadius = 12f
                    setColor(if (unlocked) Color.rgb(30, 120, 60) else Color.rgb(50, 50, 50))
                }
                if (unlocked) {
                    setOnClickListener {
                        val intent = Intent(this@LevelSelectActivity, MainActivity::class.java)
                        intent.putExtra(MainActivity.EXTRA_GAME_MODE, GameMode.BABA.name)
                        intent.putExtra(MainActivity.EXTRA_BABA_LEVEL, level)
                        startActivity(intent)
                    }
                }
            }

            val params = GridLayout.LayoutParams().apply {
                width = cellSizePx
                height = cellSizePx
                setMargins(marginPx, marginPx, marginPx, marginPx)
            }

            levelGrid.addView(cell, params)
        }
    }
}
