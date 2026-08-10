package com.cengizhan.colordodge

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class ModeSelectActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mode_select)

        findViewById<Button>(R.id.normalModeButton).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra(MainActivity.EXTRA_GAME_MODE, GameMode.NORMAL.name)
            startActivity(intent)
        }

        findViewById<Button>(R.id.babaModeButton).setOnClickListener {
            startActivity(Intent(this, LevelSelectActivity::class.java))
        }
    }
}
