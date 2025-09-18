package com.cengizhan.colordodge

import android.content.Context
import android.graphics.*
import android.media.MediaPlayer
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.max
import kotlin.random.Random

class GameView(context: Context, val onGameOver: () -> Unit) : SurfaceView(context), SurfaceHolder.Callback {

    private var gameThread: GameThread? = null
    private val blocks = mutableListOf<Block>()
    private var highScore = 0

    private var screenWidth = 0
    private var screenHeight = 0

    private val playerPaint = Paint()
    private var playerX = 0f
    private var playerY = 0f
    private val playerRadius = 60f
    private var playerColor = Color.RED

    private var lastBlockTime = 0L
    private var blockInterval = 1000L
    private var blockSpeed = 8f

    private var startTime = System.currentTimeMillis()
    private var score = 0
    private var isGameOver = false

    private val colors = listOf(Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.CYAN, Color.MAGENTA)
    private var lastColorChange = startTime
    private val colorChangeInterval = 15000L

    private val scorePaint = Paint().apply {
        color = Color.WHITE
        textSize = 60f
        isAntiAlias = true
    }

    private val gameOverPaint = Paint().apply {
        color = Color.RED
        textSize = 100f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val restartPaint = Paint().apply {
        color = Color.WHITE
        textSize = 50f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    // 🎵 Müzik
    private var mediaPlayer: MediaPlayer? = null
    private val musicTracks = listOf(R.raw.music1, R.raw.music2, R.raw.music3)
    private var currentTrackIndex = 0
    private var lastMusicChangeTime = System.currentTimeMillis()
    private val musicChangeInterval = 30000L

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    private fun startMusic() {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer.create(context, musicTracks[currentTrackIndex])
        mediaPlayer?.isLooping = false
        mediaPlayer?.start()
    }

    private fun resetGame() {
        if (width == 0 || height == 0) return
        screenWidth = width
        screenHeight = height

        playerX = screenWidth / 2f
        playerY = screenHeight - 200f

        playerColor = colors.random()
        playerPaint.color = playerColor or 0xFF000000.toInt()

        blocks.clear()

        startTime = System.currentTimeMillis()
        lastBlockTime = startTime
        lastColorChange = startTime

        blockSpeed = 8f
        blockInterval = 1000L
        score = 0
        isGameOver = false

        currentTrackIndex = 0
        startMusic()
        lastMusicChangeTime = System.currentTimeMillis()

        val prefs = context.getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
        highScore = prefs.getInt("high_score", 0)
    }

    fun restartGame() {
        resetGame()
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        resetGame()
        if (gameThread == null || !(gameThread?.isAlive == true)) {
            gameThread = GameThread(holder, this)
            gameThread?.running = true
            gameThread?.start()
        }
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        gameThread?.running = false
        gameThread?.join()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> if (isGameOver) {
                // Reklamdan sonra sıfırlanacak, burada bir şey yapma
            }
            MotionEvent.ACTION_MOVE -> if (!isGameOver) {
                playerX = event.x.coerceIn(playerRadius, screenWidth - playerRadius)
            }
        }
        return true
    }

    fun update() {
        if (isGameOver) {
            mediaPlayer?.pause()
            return
        }

        val currentTime = System.currentTimeMillis()
        score = ((currentTime - startTime) / 1000).toInt()

        if (currentTime - lastBlockTime > blockInterval) {
            spawnBlock()
            lastBlockTime = currentTime
        }

        if (currentTime - lastColorChange > colorChangeInterval) {
            changePlayerColor()
            lastColorChange = currentTime
        }

        val iterator = blocks.iterator()
        while (iterator.hasNext()) {
            val block = iterator.next()
            block.update(blockSpeed)

            if (block.isOffScreen(screenHeight)) {
                iterator.remove()
            } else if (checkCollision(block)) {
                isGameOver = true

                val prefs = context.getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
                if (score > highScore) {
                    highScore = score
                    prefs.edit().putInt("high_score", highScore).apply()
                }

                mediaPlayer?.pause()
                // GameView.kt içinde
                isGameOver = true
                mediaPlayer?.pause()

// Artık reklamı direkt çağırma, sadece MainActivity'e bildir
                onGameOver.invoke()

                return
            }
        }

        // 🎵 Müzik değiştir
        if (currentTime - lastMusicChangeTime > musicChangeInterval) {
            currentTrackIndex = (currentTrackIndex + 1) % musicTracks.size
            startMusic()
            lastMusicChangeTime = currentTime
        }

        blockSpeed = 8f + score * 0.3f
        blockInterval = max(250L, 1000L - score * 40)
    }

    private fun spawnBlock() {
        val size = 120f
        val x = Random.nextFloat() * (screenWidth - size)
        val color = colors.random()
        blocks.add(Block(x, -size, size, size, color))
    }

    private fun changePlayerColor() {
        playerColor = colors.filter { it != playerColor }.random()
        playerPaint.color = playerColor or 0xFF000000.toInt()
    }

    private fun checkCollision(block: Block): Boolean {
        if (block.color == playerColor) return false

        val playerRect = RectF(
            playerX - playerRadius,
            playerY - playerRadius,
            playerX + playerRadius,
            playerY + playerRadius
        )

        return RectF.intersects(playerRect, block.getRect())
    }

    fun drawGame(canvas: Canvas) {
        canvas.drawColor(Color.BLACK)

        blocks.forEach { it.draw(canvas) }
        canvas.drawCircle(playerX, playerY, playerRadius, playerPaint)
        canvas.drawText("Score: $score", 50f, 100f, scorePaint)
        canvas.drawText("Color: ${colorToText(playerColor)}", 50f, 180f, scorePaint)
        canvas.drawText("High Score: $highScore", 50f, 260f, scorePaint)

        if (isGameOver) {
            canvas.drawText("GAME OVER", screenWidth / 2f, screenHeight / 2f, gameOverPaint)
            canvas.drawText("Tap to restart", screenWidth / 2f, screenHeight / 2f + 150f, restartPaint)
        }
    }

    private fun colorToText(color: Int): String {
        return when (color) {
            Color.RED -> "RED"
            Color.BLUE -> "BLUE"
            Color.GREEN -> "GREEN"
            Color.YELLOW -> "YELLOW"
            Color.CYAN -> "CYAN"
            Color.MAGENTA -> "MAGENTA"
            else -> "UNKNOWN"
        }
    }

    fun pauseGame() {
        gameThread?.setPaused(true)
        mediaPlayer?.pause()
    }

    fun resumeGame() {
        gameThread?.setPaused(false)
        mediaPlayer?.start()
    }
}
