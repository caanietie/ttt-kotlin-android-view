package com.authority.tictactoe

import android.animation.ObjectAnimator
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
            TictactoePlayer('X', playerType),
            TictactoePlayer('O', playerType)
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
        if ((view is ImageButton) && view.drawable == null && !tictactoeGame.over()) {
            if (TictactoeUtil.getPlaySound() && !tictactoeGame.currentPlayer.isBotPlayer)
                CoroutineScope(Dispatchers.IO).launch { soundPlayer.play() }

            tictactoeGame.setCell(view.id, tictactoeGame.currentPlayer.symbol)
            if (tictactoeGame.currentPlayer.isXPlayer()) {
                view.setImageResource(R.drawable.tictactoe_x)
                applyLLBackground(R.drawable.players_ll, R.drawable.active_players_ll)
            } else {
                view.setImageResource(R.drawable.tictactoe_o)
                applyLLBackground(R.drawable.active_players_ll, R.drawable.players_ll)
            }

            checkForGameOver()
            if (tictactoeGame.currentPlayer.isBotPlayer) {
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
            tictactoeGame.currentPlayer = tictactoeGame.xPlayer
            applyLLBackground(R.drawable.active_players_ll, R.drawable.players_ll)
            restartBtnMB.text = "Restart"
            winnerTV.text = ""
        }
    }

    private fun initializeViews() {
        winnerTV = findViewById(R.id.winnerTV)
        scoreTVX = findViewById<TextView>(R.id.scoreTVX).apply {
            text = tictactoeGame.xPlayer.playerInfo
        }
        scoreTVY = findViewById<TextView>(R.id.scoreTVY).apply {
            text = tictactoeGame.oPlayer.playerInfo
        }
        playerLLX = findViewById(R.id.playerLLX)
        playerLLY = findViewById(R.id.playerLLY)
        restartBtnMB = findViewById(R.id.restartBtn)
    }

    private fun checkForGameOver() {
        if (tictactoeGame.currentPlayerWins()) {
            if (tictactoeGame.currentPlayer.isXPlayer()) updateWinnerInfo(
                R.drawable.active_players_ll, R.drawable.players_ll, scoreTVX
            ) else updateWinnerInfo(
                R.drawable.players_ll, R.drawable.active_players_ll, scoreTVY
            )
        } else if (tictactoeGame.allCellFilled()) updateWinnerInfo(
            R.drawable.players_ll, R.drawable.players_ll, null
        ) else tictactoeGame.nextPlayer()
    }

    private fun updateWinnerInfo(drawXId: Int, drawYId: Int, scoreTV: TextView?) {
        applyLLBackground(drawXId, drawYId)
        restartBtnMB.text = "Play Again"
        if (scoreTV != null) {
            tictactoeGame.currentPlayer.incrementScore()
            scoreTV.text = tictactoeGame.currentPlayer.playerInfo
            applyWinnerTV(tictactoeGame.currentPlayer.getWinStr())
        } else applyWinnerTV("Draw!")
    }

    private fun applyWinnerTV(winStr: String) {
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
        val runnable = object : Runnable {
            override fun run() {
                winnerTV.text = winStr.substring(0, i++)
                if (i <= winStr.length) handler.postDelayed(this, delayMillis)
            }
        }
        handler.post(runnable)
    }

    private fun applyLLBackground(drawXId: Int, drawYId: Int) {
        playerLLX.apply { background = getDrawable(drawXId) }
        playerLLY.apply { background = getDrawable(drawYId) }
    }
}