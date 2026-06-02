package com.example

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

abstract class TranscriptionState {
    object Idle : TranscriptionState()
    object Recording : TranscriptionState()
    object UploadingAndTranscribing : TranscriptionState()
    data class Success(val text: String) : TranscriptionState()
    data class Error(val message: String) : TranscriptionState()
}

class TranscriptionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<TranscriptionState>(TranscriptionState.Idle)
    val uiState: StateFlow<TranscriptionState> = _uiState.asStateFlow()

    private var audioRecorder: AudioRecorder? = null

    fun startRecording(context: Context) {
        if (audioRecorder == null) {
            audioRecorder = AudioRecorder(context)
        }
        audioRecorder?.startRecording()
        _uiState.value = TranscriptionState.Recording
    }

    fun stopRecordingAndTranscribe() {
        val file = audioRecorder?.outputFile
        audioRecorder?.stopRecording()
        
        if (file != null && file.exists()) {
            transcribeAudioFile(file)
        } else {
            _uiState.value = TranscriptionState.Error("Recording failed or file not found")
        }
    }

    fun transcribeAudioUri(context: Context, uri: Uri) {
        _uiState.value = TranscriptionState.UploadingAndTranscribing
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes != null) {
                   performTranscription(bytes, "audio/mp3") // Defaulting to mp3 for uri, though can be m4a/wav
                } else {
                    _uiState.value = TranscriptionState.Error("Could not read uploaded audio file")
                }
            } catch (e: Exception) {
                _uiState.value = TranscriptionState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun transcribeAudioFile(file: File) {
        _uiState.value = TranscriptionState.UploadingAndTranscribing
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val bytes = file.readBytes()
                performTranscription(bytes, "audio/mp4")
                file.delete() // Clean up
            } catch (e: Exception) {
                _uiState.value = TranscriptionState.Error(e.message ?: "Unknown error reading file")
            }
        }
    }

    private suspend fun performTranscription(audioBytes: ByteArray, mimeType: String) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            _uiState.value = TranscriptionState.Error("API Key is missing! Please configure GEMINI_API_KEY in the AI Studio Secrets panel.")
            return
        }

        try {
            val base64Audio = Base64.encodeToString(audioBytes, Base64.NO_WRAP)
            
            val systemPromptText = "You are an expert transcriber and translator. Translate or transcribe the exact meaning of the audio into clean English. Remove any spoken filler words, stutters, repetitions, and hesitation marks (like 'um', 'uh', 'you know'). Do NOT add any summaries, conversational responses, or formatting. Output ONLY the raw, clean translated text."

            val request = GenerateContentRequest(
                contents = listOf(
                    Content(
                        parts = listOf(
                            Part(inlineData = InlineData(mimeType = mimeType, data = base64Audio)),
                            Part(text = "Please transcribe and translate this Bangla audio to English according to the system instructions.")
                        )
                    )
                ),
                systemInstruction = Content(
                    parts = listOf(Part(text = systemPromptText))
                )
            )

            val response = RetrofitClient.service.generateContent(apiKey, request)
            
            val textResult = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (textResult != null) {
                _uiState.value = TranscriptionState.Success(textResult.trim())
            } else {
                _uiState.value = TranscriptionState.Error("No transcription returned. Audio may be empty or unclear.")
            }

        } catch (e: Exception) {
            _uiState.value = TranscriptionState.Error("API Network Error: ${e.localizedMessage}")
            e.printStackTrace()
        }
    }
}
