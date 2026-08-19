package com.authority.tictactoe

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

//import androidx.media3.common.AudioAttributes

class SoundPlayer(val context: Context, val resId: Int) {
    private val soundPool: SoundPool
    private val sounds = mutableMapOf<Int, Int>()
    private var loaded = false

    init {
        var audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(audioAttributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, _, status ->
            loaded = status == 0
        }
    }

    fun load() {
        val soundId = soundPool.load(context, resId, 1)
        sounds[resId] = soundId
    }

    fun play() {
        if (loaded) {
            sounds[resId]?.let { soundId ->
                soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
            }
        }
    }

    fun release() {
        soundPool.release()
        sounds.clear()
    }
}