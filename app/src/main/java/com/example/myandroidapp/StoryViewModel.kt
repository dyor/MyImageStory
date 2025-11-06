package com.example.myandroidapp

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.ImagePart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StoryViewModel : ViewModel() {
    var storyImage by mutableStateOf<Bitmap?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var hasError by mutableStateOf(false)
        private set

    private val generativeModel: GenerativeModel

    init {
        generativeModel = GenerativeModel(
            modelName = "gemini-2.5-flash-image-preview",
            apiKey = BuildConfig.apiKey
        )
    }

    fun generateImageForPage(storyText: String, keywords: String) {
        storyImage = null
        hasError = false
        isLoading = true

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val prompt = """
                    Generate a vibrant, oil painting style digital illustration for a fantasy story.
                    The scene is based on the following text: "$storyText".
                    Incorporate these elements: "$keywords".
                    The style should be rich, detailed, and evocative, similar to classic fantasy art.
                    Do not include any words, text, or letters in the image.
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)

                val imagePart = response.candidates.firstOrNull()?.content?.parts?.firstOrNull { it is ImagePart } as? ImagePart
                val generatedBitmap = imagePart?.image

                withContext(Dispatchers.Main) {
                    if (generatedBitmap != null) {
                        storyImage = generatedBitmap
                    } else {
                        Log.e("GeminiError", "Image generation failed: No image in response.")
                        hasError = true
                    }
                }
            } catch (e: Exception) {
                Log.e("GeminiError", "Error generating image: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    hasError = true
                }
            } finally {
                withContext(Dispatchers.Main) {
                    isLoading = false
                }
            }
        }
    }
}
