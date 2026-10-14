package com.authority.tictactoe

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import kotlin.system.exitProcess

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        TictactoeUtil.initializeSharedPrefs(applicationContext)
    }

    override fun onStart() {
        super.onStart()
        TictactoeUtil.initializeColorTheme(findViewById(R.id.main), TictactoeUtil.getColorTheme())
    }

    fun aboutBtnClick(view: View) {
        if (view is MaterialButton)
            Intent(this@MainActivity, AboutActivity::class.java).run { startActivity(this) }
    }

    fun settingsBtnClick(view: View) {
        if (view is MaterialButton)
            Intent(this@MainActivity, SettingsActivity::class.java).run { startActivity(this) }

    }

    fun exitBtnClick(view: View) {
        if (view is MaterialButton) exitProcess(0)
    }

    fun singlePlayerBtn(view: View) {
        if (view is MaterialButton)
            Intent(this@MainActivity, TictactoeActivity::class.java).run {
                putExtra("GAME_TYPE", TictactoeUtil.DEFAULT_GAME_TYPE)
                startActivity(this)
            }
    }

    fun localPlayersBtn(view: View) {
        if (view is MaterialButton)
            Intent(this@MainActivity, TictactoeActivity::class.java).run {
                putExtra("GAME_TYPE", "Local")
                startActivity(this)
            }
    }
}