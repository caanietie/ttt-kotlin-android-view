package com.authority.tictactoe

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.content.res.Configuration
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.edit

object TictactoeUtil {
    const val X = 'X'
    const val O = 'O'
    const val DEFAULT_GAME_TYPE = "Bot"
    const val DEFAULT_PLAY_SOUND = true
    const val DEFAULT_VIBRATION = false
    const val DEFAULT_ALGORITHM = "Easy"
    const val DEFAULT_PLAY_MUSIC = false
    const val DEFAULT_COLOR_THEME = "Dark"
    const val DEFAULT_GAME_THEME = "Classic"

    const val DEFAULT_ROUNDS = 1
    lateinit var sharedPrefs: SharedPreferences

    fun initializeColorTheme(view: ConstraintLayout, bgColor: String) {
        view.run {
            setBackgroundColor(
                context.getColor(
                    when (bgColor) {
                        "System" -> systemThemeColor(context)
                        "Light" -> R.color.soft_white
                        else -> R.color.dark_navy_blue
                    }
                )
            )
        }
    }

    fun initializeSharedPrefs(context: Context) {
        sharedPrefs = context.getSharedPreferences("TICTACTOE", MODE_PRIVATE)
        sharedPrefs.edit(true) {
            if (!sharedPrefs.contains("COLOR_THEME"))
                putString("COLOR_THEME", DEFAULT_COLOR_THEME)
            if (!sharedPrefs.contains("GAME_THEME"))
                putString("GAME_THEME", DEFAULT_GAME_THEME)
            if (!sharedPrefs.contains("ALGORITHM"))
                putString("ALGORITHM", DEFAULT_ALGORITHM)
            if (!sharedPrefs.contains("PLAY_SOUND"))
                putBoolean("PLAY_SOUND", DEFAULT_PLAY_SOUND)
            if (!sharedPrefs.contains("VIBRATION"))
                putBoolean("VIBRATION", DEFAULT_VIBRATION)
            if (!sharedPrefs.contains("PLAY_MUSIC"))
                putBoolean("PLAY_MUSIC", DEFAULT_PLAY_MUSIC)
            if (!sharedPrefs.contains("ROUNDS"))
                putInt("ROUNDS", DEFAULT_ROUNDS)
            apply()
        }
    }

    fun getColorTheme(): String {
        return sharedPrefs.getString("COLOR_THEME", DEFAULT_COLOR_THEME) as String
    }

    fun getGameTheme(): String {
        return sharedPrefs.getString("GAME_THEME", DEFAULT_GAME_THEME) as String
    }

    fun getAlgorithm(): String {
        return sharedPrefs.getString("ALGORITHM", DEFAULT_ALGORITHM) as String
    }

    fun getPlaySound(): Boolean {
        return sharedPrefs.getBoolean("PLAY_SOUND", DEFAULT_PLAY_SOUND)
    }

    fun getVibration(): Boolean {
        return sharedPrefs.getBoolean("VIBRATION", DEFAULT_VIBRATION)
    }

    fun getPlayMusic(): Boolean {
        return sharedPrefs.getBoolean("PLAY_MUSIC", DEFAULT_PLAY_MUSIC)
    }

    fun getRounds(): Int {
        return sharedPrefs.getInt("ROUNDS", DEFAULT_ROUNDS)
    }

    fun botWillPlay(board: Array<Array<Char?>>): Int {
        val numCells = 0..<board.size * board[0].size
        while (true) {
            val idx = numCells.random()
            if (board[idx / 3][idx % 3] == null) return idx
        }
    }

    fun allCellFilled(board: Array<Array<Char?>>): Boolean {
        for (row in board)
            if (row.any { it == null }) return false
        return true
    }

    fun winner(board: Array<Array<Char?>>): Pair<Char, IntArray>? {
        for (row in board.indices)
            if (setOf(*board[row]).size == 1 && board[row][0] != null) return Pair(
                board[row][0]!!, intArrayOf(row * 3, row * 3 + 1, row * 3 + 2)
            )
        for (col in board[0].indices) {
            val s = setOf(board[0][col], board[1][col], board[2][col])
            if (s.size == 1 && s.first() != null) return Pair(
                board[0][col]!!, intArrayOf(col, 3 + col, 6 + col)
            )
        }
        for (dir in booleanArrayOf(true, false)) {
            val s = setOf(board[0][if (dir) 0 else 2], board[1][1], board[2][if (dir) 2 else 0])
            if (s.size == 1 && s.first() != null) return Pair(
                board[1][1]!!, intArrayOf(if (dir) 0 else 2, 4, 6 + if (dir) 2 else 0)
            )
        }
        return null
    }

    fun systemThemeColor(context: Context): Int {
//      context.getSystemService(UiModeManager::class.java).nightMode == UiModeManager.MODE_NIGHT_YES
        val tmp = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return when (tmp == Configuration.UI_MODE_NIGHT_YES) {
            true -> R.color.dark_navy_blue
            else -> R.color.soft_white
        }
    }
}
