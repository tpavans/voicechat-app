package com.example.voicechat.utils

import android.media.MediaRecorder
import android.util.Log
import java.io.IOException

class AudioRecorder {

    private var recorder: MediaRecorder? = null
    var isRecording = false
        private set

    fun startRecording(outputFile: String) {
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setOutputFile(outputFile)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)

            try {
                prepare()
                start()
                isRecording = true
            } catch (e: IOException) {
                Log.e("AudioRecorder", "prepare() failed")
            }
        }
    }

    fun stopRecording() {
        recorder?.apply {
            try {
                stop()
                release()
            } catch (e: RuntimeException) {
                 Log.e("AudioRecorder", "stop() failed: ${e.message}")
            }
        }
        recorder = null
        isRecording = false
    }
}
