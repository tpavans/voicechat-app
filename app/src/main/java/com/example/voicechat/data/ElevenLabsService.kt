package com.example.voicechat.data

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming

interface ElevenLabsService {
    @POST("v1/text-to-speech/{voiceId}")
    @Streaming
    fun textToSpeech(
        @Path("voiceId") voiceId: String,
        @Header("xi-api-key") apiKey: String,
        @Body request: ElevenLabsRequest
    ): Call<ResponseBody>
}

data class ElevenLabsRequest(
    val text: String,
    val model_id: String = "eleven_monolingual_v1",
    val voice_settings: VoiceSettings = VoiceSettings()
)

data class VoiceSettings(
    val stability: Double = 0.5,
    val similarity_boost: Double = 0.5
)
