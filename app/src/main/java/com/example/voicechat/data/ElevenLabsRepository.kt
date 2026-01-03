package com.example.voicechat.data

import android.content.Context
import android.util.Log
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

class ElevenLabsRepository {

    private val BASE_URL = "https://api.elevenlabs.io/"
    // Placeholder API Key - User must replace this!
    private val API_KEY = "YOUR_ELEVEN_LABS_API_KEY" 

    private val service: ElevenLabsService

    init {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        service = retrofit.create(ElevenLabsService::class.java)
    }

    fun generateAudio(text: String, voiceId: String, context: Context, callback: (File?) -> Unit) {
        val request = ElevenLabsRequest(text = text)
        val call = service.textToSpeech(voiceId, API_KEY, request)

        call.enqueue(object : retrofit2.Callback<ResponseBody> {
            override fun onResponse(call: retrofit2.Call<ResponseBody>, response: retrofit2.Response<ResponseBody>) {
                if (response.isSuccessful && response.body() != null) {
                    val file = saveAudioToFile(response.body()!!, context)
                    callback(file)
                } else {
                    Log.e("ElevenLabs", "Error: ${response.code()} ${response.errorBody()?.string()}")
                    callback(null)
                }
            }

            override fun onFailure(call: retrofit2.Call<ResponseBody>, t: Throwable) {
                Log.e("ElevenLabs", "Failure: ${t.message}")
                callback(null)
            }
        })
    }

    private fun saveAudioToFile(body: ResponseBody, context: Context): File? {
        return try {
            val file = File(context.cacheDir, "temp_voice_${System.currentTimeMillis()}.mp3")
            val inputStream: InputStream = body.byteStream()
            val outputStream: OutputStream = FileOutputStream(file)
            val buffer = ByteArray(4096)
            var fileSizeDownloaded: Long = 0
            while (true) {
                val read = inputStream.read(buffer)
                if (read == -1) break
                outputStream.write(buffer, 0, read)
                fileSizeDownloaded += read
            }
            outputStream.flush()
            outputStream.close()
            inputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
