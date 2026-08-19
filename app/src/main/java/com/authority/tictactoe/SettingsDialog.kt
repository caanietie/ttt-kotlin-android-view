package com.authority.tictactoe

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Spinner
import androidx.fragment.app.DialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch

class SettingsDialog(val settingsAction: (String, Any) -> Unit) : DialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        super.onCreateView(inflater, container, savedInstanceState)
        return inflater.inflate(R.layout.settings_dialog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        handleSwitch(view, R.id.soundSwitch, "PLAY_SOUND") { TictactoeUtil.getPlaySound() }
        handleSwitch(view, R.id.musicSwitch, "PLAY_MUSIC") { TictactoeUtil.getPlayMusic() }
        handleSwitch(view, R.id.vibrationSwitch, "VIBRATION") { TictactoeUtil.getVibration() }
        handleSpinner(view, R.id.themeSpinner, "COLOR_THEME") {
            resources.getStringArray(R.array.color_theme).indexOf(TictactoeUtil.getColorTheme())
        }
        handleSpinner(view, R.id.levelSpinner, "ALGORITHM") {
            resources.getStringArray(R.array.algorithm_types).indexOf(TictactoeUtil.getAlgorithm())
        }
        view.findViewById<MaterialButton>(R.id.dismissSettingBtn).setOnClickListener { dismiss() }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            setContentView(R.layout.settings_dialog)
            window?.setLayout(650, 850)
            window?.setDimAmount(0.4f)
        }
    }

    private fun handleSwitch(view: View, resId: Int, key: String, valueFunc: () -> Boolean) {
        view.findViewById<MaterialSwitch>(resId).run {
            setOnCheckedChangeListener { _, checked -> settingsAction(key, checked) }
            isChecked = valueFunc()
        }
    }

    private fun handleSpinner(view: View, resId: Int, key: String, valueFunc: () -> Int) {
        view.findViewById<Spinner>(resId).run {
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                ) {
                    settingsAction(key, parent.selectedItem as String)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
            setSelection(valueFunc())
        }
    }
}