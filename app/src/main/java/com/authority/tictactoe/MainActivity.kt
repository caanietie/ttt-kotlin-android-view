package com.authority.tictactoe

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import kotlin.system.exitProcess

class MainActivity : AppCompatActivity() {
    private lateinit var settingsDialog: SettingsDialog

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
        TictactoeUtil.initializeColorTheme(findViewById(R.id.main), TictactoeUtil.getColorTheme())
        settingsDialog = SettingsDialog { action, value -> actionsSwitch(action, value) }
    }

    fun aboutBtnClick(view: View) {
        if (view is MaterialButton)
            Intent(this@MainActivity, AboutActivity::class.java).run { startActivity(this) }
    }

    fun settingsBtnClick(view: View) {
        if (view is MaterialButton)
            settingsDialog.apply { isCancelable = false }
                .show(supportFragmentManager, "settings_dialog")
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

    private fun actionsSwitch(action: String, value: Any) {
        TictactoeUtil.sharedPrefs.edit(true) {
            when (action) {
                "COLOR_THEME" -> updateColorTheme(this, value as String)
                "ALGORITHM" -> putString(action, value as String)
                "ROUNDS" -> putInt(action, value as Int)
                "PLAY_SOUND", "VIBRATION", "PLAY_MUSIC" -> putBoolean(action, value as Boolean)
            }
            apply()
        }
    }

    private fun updateColorTheme(
        editor: SharedPreferences.Editor, value: String
    ): SharedPreferences.Editor {
        TictactoeUtil.initializeColorTheme(findViewById(R.id.main), value)
        return editor.putString("COLOR_THEME", value)
    }
}