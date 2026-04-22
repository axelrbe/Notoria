package com.androidapp.noteapp.utils.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import java.io.FileOutputStream

interface AudioRecorder {
    fun start(outputFile: File)
    fun stop()
}

class AndroidAudioRecorder(
    private val context: Context
): AudioRecorder {

    private var recorder: MediaRecorder? = null

    private fun createRecorder(): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else MediaRecorder()
    }

    override fun start(outputFile: File) {
        createRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44100)
            setAudioEncodingBitRate(128000)
            setOutputFile(FileOutputStream(outputFile).fd)

            try {
                prepare()
                start()
                recorder = this
            } catch (e: Exception) {
                Log.e("AudioRecorder", "prepare() or start() failed", e)
            }
        }
    }

    override fun stop() {
        try {
            recorder?.stop()
        } catch (e: Exception) {
            Log.e("AudioRecorder", "stop() failed (recording might be too short)", e)
        } finally {
            recorder?.reset()
            recorder?.release()
            recorder = null
        }
    }
}
