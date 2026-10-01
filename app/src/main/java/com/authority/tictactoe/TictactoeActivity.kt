package com.authority.tictactoe

import android.animation.ObjectAnimator
import android.graphics.drawable.Animatable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TictactoeActivity : AppCompatActivity() {
    private lateinit var soundPlayer: SoundPlayer
    private lateinit var tictactoeGame: TictactoeGame
    private lateinit var playerLLX: LinearLayout
    private lateinit var playerLLY: LinearLayout
    private lateinit var restartBtnMB: MaterialButton
    private lateinit var scoreTVX: TextView
    private lateinit var scoreTVY: TextView
    private lateinit var winnerTV: TextView
    private lateinit var roundsTV: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tictactoe)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tictactoe)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        TictactoeUtil.initializeColorTheme(
            findViewById(R.id.tictactoe), TictactoeUtil.getColorTheme()
        )
        soundPlayer = SoundPlayer(applicationContext, R.raw.touch)
        soundPlayer.load()

        val playerType = intent.getStringExtra("GAME_TYPE") as String
        tictactoeGame = TictactoeGame(
            arrayOf(arrayOfNulls(3), arrayOfNulls(3), arrayOfNulls(3)),
            intArrayOf(
                R.id.a1, R.id.a2, R.id.a3, R.id.b1, R.id.b2, R.id.b3, R.id.c1, R.id.c2, R.id.c3
            ),
            TictactoePlayer(TictactoeUtil.X, playerType),
            TictactoePlayer(TictactoeUtil.O, playerType)
        )
        initializeViews()
    }

    fun homeBtnClick(view: View) {
        if (view is MaterialButton) {
            soundPlayer.release()
            finish()
        }
    }

    fun boardTapped(view: View) {
        if (view is ImageButton && view.drawable == null && !tictactoeGame.roundOver()) {
            if (TictactoeUtil.getPlaySound() && !tictactoeGame.currentPlayer.isBot)
                CoroutineScope(Dispatchers.IO).launch { soundPlayer.play() }

            tictactoeGame.setCell(view.id, tictactoeGame.currentPlayer.symbol)
            if (tictactoeGame.currentPlayer.isX()) {
                performAnimation(view, R.drawable.x_avd)
                updateLLBackground(R.drawable.players_ll, R.drawable.active_players_ll)
            } else {
                performAnimation(view, R.drawable.o_avd)
                updateLLBackground(R.drawable.active_players_ll, R.drawable.players_ll)
            }

            checkForGameOver()
            if (tictactoeGame.currentPlayer.isBot) {
                val idx = tictactoeGame.currentPlayer.botWillPlay(
                    tictactoeGame.board.clone(), TictactoeUtil.getAlgorithm()
                )
                boardTapped(findViewById<ImageButton>(tictactoeGame.viewsId[idx]))
            }
        }
    }

    fun restartBtnClick(view: View) {
        if (view is MaterialButton) {
            for (viewId in tictactoeGame.viewsId) {
                tictactoeGame.setCell(viewId, null)
                findViewById<ImageButton>(viewId).setImageDrawable(null)
            }
            if (tictactoeGame.over()) {
                tictactoeGame.reset()
                scoreTVX.text = tictactoeGame.xPlayer.nameScore
                scoreTVY.text = tictactoeGame.oPlayer.nameScore
            }
            roundsTV.text = String.format(
                resources.getStringArray(R.array.round_tv_text)[0],
                tictactoeGame.round + 1, TictactoeUtil.getRounds()
            )
            updateLLBackground(R.drawable.active_players_ll, R.drawable.players_ll)
            restartBtnMB.text = resources.getStringArray(R.array.restart_btn_text)[0]
            tictactoeGame.currentPlayer = tictactoeGame.xPlayer
            winnerTV.text = ""
        }
    }

    private fun initializeViews() {
        winnerTV = findViewById<TextView>(R.id.winnerTV).apply { text = "" }
        scoreTVX = findViewById<TextView>(R.id.scoreTVX).apply {
            text = tictactoeGame.xPlayer.nameScore
        }
        scoreTVY = findViewById<TextView>(R.id.scoreTVY).apply {
            text = tictactoeGame.oPlayer.nameScore
        }
        playerLLX = findViewById<LinearLayout>(R.id.playerLLX).apply {
            background = getDrawable(R.drawable.active_players_ll)
        }
        playerLLY = findViewById<LinearLayout>(R.id.playerLLY).apply {
            background = getDrawable(R.drawable.players_ll)
        }
        restartBtnMB = findViewById<MaterialButton>(R.id.restartBtn).apply {
            text = resources.getStringArray(R.array.restart_btn_text)[0]
        }
        roundsTV = findViewById<TextView>(R.id.roundsTV).apply {
            text = String.format(
                resources.getStringArray(R.array.round_tv_text)[0],
                tictactoeGame.round + 1, TictactoeUtil.getRounds()
            )
        }
    }

    private fun checkForGameOver() {
        val roundOver = tictactoeGame.currentPlayerWins()
        if (roundOver || tictactoeGame.allCellFilled()) {
            tictactoeGame.round++
            if (roundOver) {
                tictactoeGame.currentPlayer.updateNameScore()
                if (tictactoeGame.currentPlayer.isX()) {
                    scoreTVX.text = tictactoeGame.currentPlayerInfo()
                    updateLLBackground(R.drawable.active_players_ll, R.drawable.players_ll)
                } else {
                    scoreTVY.text = tictactoeGame.currentPlayerInfo()
                    updateLLBackground(R.drawable.players_ll, R.drawable.active_players_ll)
                }
            }
            updateWinnerInfo(roundOver)
        } else tictactoeGame.nextPlayer()
    }

    private fun updateWinnerInfo(roundOver: Boolean) {
        var winner: TictactoePlayer? = null
        if (tictactoeGame.over()) {
            winner = tictactoeGame.winner()
            roundsTV.text = resources.getStringArray(R.array.round_tv_text)[1]
            restartBtnMB.text = resources.getStringArray(R.array.restart_btn_text)[1]
            updateWinnerTV(winner?.getWinStr(true) ?: getString(R.string.draw))
        } else {
            if (roundOver) winner = tictactoeGame.currentPlayer
            updateWinnerTV(winner?.getWinStr(false) ?: getString(R.string.draw))
            restartBtnMB.text = String.format(
                resources.getStringArray(R.array.restart_btn_text)[2], tictactoeGame.round + 1
            )
        }
        val winInfo = TictactoeUtil.winner(tictactoeGame.board)
        if (winner != null && winInfo != null) findWinningCombo(winner, winInfo.second)
    }

    private fun updateWinnerTV(winStr: String) {
        val delayMillis = 50L
        ObjectAnimator.ofFloat(winnerTV, "alpha", 0.4f, 1f, 0.4f)
            .apply {
                duration = 2000
                repeatCount = ObjectAnimator.INFINITE
                startDelay = delayMillis * winStr.length
                start()
            }

        var i = 0
        val handler = Handler(Looper.getMainLooper())
        handler.post(object : Runnable {
            override fun run() {
                winnerTV.text = winStr.substring(0, i++)
                if (i <= winStr.length) handler.postDelayed(this, delayMillis)
            }
        })
    }

    private fun updateLLBackground(drawXId: Int, drawYId: Int) {
        playerLLX.apply { background = getDrawable(drawXId) }
        playerLLY.apply { background = getDrawable(drawYId) }
    }

    private fun findWinningCombo(winner: TictactoePlayer, winIdx: IntArray) {
        tictactoeGame.viewsId.forEachIndexed { idx, viewId ->
            if (idx in winIdx) performAnimation(
                findViewById(viewId),
                if (winner.isX()) R.drawable.x_win_avd else R.drawable.o_win_avd
            )
        }
    }

    private fun performAnimation(view: ImageButton, resId: Int) {
        view.setImageResource(resId)
        val bgAnim = view.drawable
        if (bgAnim is Animatable) bgAnim.start()
    }
}