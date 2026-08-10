package com.cengizhan.colordodge

import android.content.Context

/**
 * Baba Mod ilerlemesini SharedPreferences ile kalıcı olarak saklar.
 * En yüksek tamamlanan level baz alınır; bir üstü her zaman açık kabul edilir.
 */
object BabaModeProgress {
    private const val PREFS_NAME = "baba_mode_prefs"
    private const val KEY_MAX_COMPLETED_LEVEL = "max_completed_level"

    const val TOTAL_LEVELS = 100

    fun getMaxCompletedLevel(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_MAX_COMPLETED_LEVEL, 0)
    }

    fun getMaxUnlockedLevel(context: Context): Int {
        return (getMaxCompletedLevel(context) + 1).coerceAtMost(TOTAL_LEVELS)
    }

    fun isLevelUnlocked(context: Context, level: Int): Boolean {
        return level <= getMaxUnlockedLevel(context)
    }

    fun markLevelCompleted(context: Context, level: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = getMaxCompletedLevel(context)
        if (level > current) {
            prefs.edit().putInt(KEY_MAX_COMPLETED_LEVEL, level).apply()
        }
    }
}
