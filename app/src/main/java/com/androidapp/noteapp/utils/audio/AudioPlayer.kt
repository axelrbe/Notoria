package com.androidapp.noteapp.utils.audio

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import androidx.core.net.toUri
import java.io.File

interface AudioPlayer {
    fun playFile(file: File, onFinished: () -> Unit)
    fun stop()
}

class AndroidAudioPlayer(
    private val context: Context
): AudioPlayer {
    private var player: MediaPlayer? = null

    override fun playFile(file: File, onFinished: () -> Unit) {
        try {
            stop() // Arrête toute lecture en cours
            
            player = MediaPlayer.create(context, file.toUri()).apply {
                if (this == null) {
                    Log.e("AudioPlayer", "Failed to create MediaPlayer")
                    return
                }
                setOnCompletionListener {
                    onFinished()
                    stop()
                }
                start()
            }
        } catch (e: Exception) {
            Log.e("AudioPlayer", "Error playing file", e)
        }
    }

    override fun stop() {
        player?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        player = null
    }
}
