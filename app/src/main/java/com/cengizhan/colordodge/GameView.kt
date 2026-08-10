package com.cengizhan.colordodge

import android.content.Context
import android.graphics.*
import android.media.MediaPlayer
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.max
import kotlin.math.pow
import kotlin.random.Random

class GameView(
    context: Context,
    private val gameMode: GameMode = GameMode.NORMAL,
    private val babaLevel: Int = 1,
    private val onGameOver: () -> Unit,
    private val onLevelComplete: () -> Unit = {}
) : SurfaceView(context), SurfaceHolder.Callback {

    companion object {
        const val BABA_LEVEL_DURATION_MS = 180_000L
        const val BABA_BLOCK_INTERVAL = 700L
    }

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
    private var spawnCounter = 0
    private val guaranteedLaneInterval = 3

    private var startTime = System.currentTimeMillis()
    private var score = 0
    private var isGameOver = false
    private var isLevelComplete = false
    private var remainingTimeMs = BABA_LEVEL_DURATION_MS

    private val colors = listOf(
        Color.RED,
        Color.BLUE,
        Color.GREEN,
        Color.YELLOW,
        Color.CYAN,
        Color.MAGENTA
    )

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

    private val levelCompletePaint = Paint().apply {
        color = Color.GREEN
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

        score = 0
        isGameOver = false
        isLevelComplete = false
        spawnCounter = 0

        if (gameMode == GameMode.NORMAL) {
            blockSpeed = 8f
            blockInterval = 1000L
        } else {
            blockSpeed = calculateBabaBlockSpeed(babaLevel)
            blockInterval = BABA_BLOCK_INTERVAL
            remainingTimeMs = BABA_LEVEL_DURATION_MS
        }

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
            MotionEvent.ACTION_DOWN -> {
                if (isGameOver) {
                    // Game over'da dokunmayı MainActivity'deki dialog yönetiyor
                }
            }

            MotionEvent.ACTION_MOVE -> if (!isGameOver) {
                playerX = event.x.coerceIn(playerRadius, screenWidth - playerRadius)
            }
        }
        return true
    }

    fun update() {
        if (isGameOver || isLevelComplete) {
            mediaPlayer?.pause()
            return
        }

        val currentTime = System.currentTimeMillis()

        if (gameMode == GameMode.NORMAL) {
            score = ((currentTime - startTime) / 1000).toInt()
        } else {
            remainingTimeMs = (BABA_LEVEL_DURATION_MS - (currentTime - startTime)).coerceAtLeast(0L)
        }

        // Blok üretme
        if (currentTime - lastBlockTime > blockInterval) {
            spawnBlock()
            lastBlockTime = currentTime
        }

        // Oyuncu rengini belli aralıklarla değiştir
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

                if (gameMode == GameMode.NORMAL) {
                    val prefs = context.getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
                    if (score > highScore) {
                        highScore = score
                        prefs.edit().putInt("high_score", highScore).apply()
                    }
                }

                mediaPlayer?.pause()
                onGameOver.invoke()
                return
            }
        }

        // 🎵 Müzik değiştir
        if (currentTime - lastMusicChangeTime > musicChangeInterval) {
            currentTrackIndex = (currentTrackIndex + 1) % musicTracks.size
            startMusic()
            lastMusicChangeTime = System.currentTimeMillis()
        }

        if (gameMode == GameMode.NORMAL) {
            // 🔥 Hız artışı (gitgide zorlaştır)
            blockSpeed = 10f + score * 0.4f
            blockInterval = max(300L, 900L - score * 30)
        } else if (remainingTimeMs <= 0L) {
            // Baba Mod: level süresi doldu, level başarıyla tamamlandı
            isLevelComplete = true
            BabaModeProgress.markLevelCompleted(context, babaLevel)
            mediaPlayer?.pause()
            onLevelComplete.invoke()
        }
    }

    private fun calculateBabaBlockSpeed(level: Int): Float {
        val clampedLevel = level.coerceIn(1, BabaModeProgress.TOTAL_LEVELS)
        val t = (clampedLevel - 1) / (BabaModeProgress.TOTAL_LEVELS - 1).toFloat()
        // Giderek sertleşen (convex) bir eğri: başta yavaş, sona doğru daha sert artış
        val eased = t.pow(1.6f)
        val minSpeed = 9f
        val maxSpeed = 34f
        return minSpeed + eased * (maxSpeed - minSpeed)
    }

    private fun spawnBlock() {
        val size = 100f // Biraz daha küçük blok

        spawnCounter++

        val x: Float = if (spawnCounter % guaranteedLaneInterval == 0) {
            // Oyuncu hareket etmeden pasif kalamasın diye belirli aralıklarla
            // oyuncunun mevcut x konumuna yakın bir blok düşür (hafif rastgele sapma ile).
            val jitter = (Random.nextFloat() - 0.5f) * playerRadius
            (playerX - size / 2f + jitter).coerceIn(0f, screenWidth - size)
        } else {
            Random.nextFloat() * (screenWidth - size)
        }

        val color = colors.random()

        blocks.add(Block(x, -size, size, size, color))
    }

    private fun changePlayerColor() {
        playerColor = colors.filter { it != playerColor }.random()
        playerPaint.color = playerColor or 0xFF000000.toInt()
    }

    // 🎯 DAİRE – DİKDÖRTGEN çarpışması (daha adil)
    private fun checkCollision(block: Block): Boolean {
        // Aynı renge çarparsa free-pass
        if (block.color == playerColor) return false

        val rect = block.getRect()

        // Dairenin merkezi (playerX, playerY)
        val closestX = playerX.coerceIn(rect.left, rect.right)
        val closestY = playerY.coerceIn(rect.top, rect.bottom)

        val dx = playerX - closestX
        val dy = playerY - closestY
        val distanceSquared = dx * dx + dy * dy

        return distanceSquared < (playerRadius * playerRadius)
    }

    fun drawGame(canvas: Canvas) {
        canvas.drawColor(Color.BLACK)

        blocks.forEach { it.draw(canvas) }
        canvas.drawCircle(playerX, playerY, playerRadius, playerPaint)

        if (gameMode == GameMode.NORMAL) {
            canvas.drawText("Score: $score", 50f, 100f, scorePaint)
            canvas.drawText("Color: ${colorToText(playerColor)}", 50f, 180f, scorePaint)
            canvas.drawText("High Score: $highScore", 50f, 260f, scorePaint)
        } else {
            val remainingSeconds = (remainingTimeMs / 1000L).toInt()
            canvas.drawText("Level: $babaLevel", 50f, 100f, scorePaint)
            canvas.drawText("Color: ${colorToText(playerColor)}", 50f, 180f, scorePaint)
            canvas.drawText("Time: ${remainingSeconds}s", 50f, 260f, scorePaint)
        }

        if (isGameOver) {
            canvas.drawText(
                "GAME OVER",
                screenWidth / 2f,
                screenHeight / 2f,
                gameOverPaint
            )
            canvas.drawText(
                "Tap to restart",
                screenWidth / 2f,
                screenHeight / 2f + 150f,
                restartPaint
            )
        } else if (isLevelComplete) {
            canvas.drawText(
                "LEVEL COMPLETE",
                screenWidth / 2f,
                screenHeight / 2f,
                levelCompletePaint
            )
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
        if (!isGameOver && !isLevelComplete) {
            mediaPlayer?.start()
        }
    }
}
