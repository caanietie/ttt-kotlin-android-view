package com.authority.tictactoe

import android.content.SharedPreferences
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.AdapterView
import android.widget.EditText
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        TictactoeUtil.initializeColorTheme(
            findViewById(R.id.settings), TictactoeUtil.getColorTheme()
        )
        initializeView()
    }

    fun toolbarBackBtnClick(view: View) {
        if (view is MaterialButton) finish()
    }

    private fun initializeView() {
        handleSwitch(R.id.soundSwitch, "PLAY_SOUND") { TictactoeUtil.getPlaySound() }
        handleSwitch(R.id.musicSwitch, "PLAY_MUSIC") { TictactoeUtil.getPlayMusic() }
        handleSwitch(R.id.vibrationSwitch, "VIBRATION") { TictactoeUtil.getVibration() }
        handleSpinner(R.id.colorThemeSpinner, R.array.color_theme, "COLOR_THEME") {
            TictactoeUtil.getColorTheme()
        }
        handleSpinner(R.id.gameThemeSpinner, R.array.game_theme, "GAME_THEME") {
            TictactoeUtil.getGameTheme()
        }
        handleSpinner(R.id.levelSpinner, R.array.algorithm_types, "ALGORITHM") {
            TictactoeUtil.getAlgorithm()
        }
        handleEditText(R.id.numRounds) { TictactoeUtil.getRounds() }
    }

    private fun handleSwitch(resId: Int, key: String, valueFunc: () -> Boolean) {
        findViewById<MaterialSwitch>(resId).run {
            setOnCheckedChangeListener { _, checked -> settingsAction(key, checked) }
            isChecked = valueFunc()
        }
    }

    private fun handleSpinner(resId: Int, resArray: Int, key: String, valueFunc: () -> String) {
        findViewById<Spinner>(resId).run {
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                ) {
                    settingsAction(key, parent.selectedItem)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
            setSelection(resources.getStringArray(resArray).indexOf(valueFunc()))
        }
    }

    private fun handleEditText(resId: Int, valueFunc: () -> Int) {
        findViewById<EditText>(resId).run {
            setOnKeyListener { editTV, keyCode, keyEvent ->
                if (keyCode in KeyEvent.KEYCODE_1..KeyEvent.KEYCODE_9 &&
                    keyEvent.action == KeyEvent.ACTION_UP
                ) {
                    (editTV as EditText).setText(keyEvent.number.toString())
                    settingsAction("ROUNDS", keyEvent.number.digitToInt())
                }
                true
            }
            setText(valueFunc().toString())
        }
    }

    private fun settingsAction(action: String, value: Any) {
        TictactoeUtil.sharedPrefs.edit(true) {
            when (action) {
                "COLOR_THEME" -> updateColorTheme(this, value as String)
                "GAME_THEME", "ALGORITHM" -> putString(action, value as String)
                "PLAY_SOUND", "VIBRATION", "PLAY_MUSIC" -> putBoolean(action, value as Boolean)
                "ROUNDS" -> putInt(action, value as Int)
            }
            apply()
        }
    }

    private fun updateColorTheme(
        editor: SharedPreferences.Editor, value: String
    ): SharedPreferences.Editor {
        TictactoeUtil.initializeColorTheme(findViewById(R.id.settings), value)
        return editor.putString("COLOR_THEME", value)
    }

}