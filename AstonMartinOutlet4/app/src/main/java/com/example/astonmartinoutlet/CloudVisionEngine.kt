package com.example.astonmartinoutlet

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object CloudVisionEngine {
    // 🚀 Pointing straight to your laptop's Python API!
    private const val URL = "http://10.238.105.249:8080/predict"

    // Giving the network 30 seconds just in case the GPU takes a moment to process
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun identifyCarModel(base64Image: String): String = withContext(Dispatchers.IO) {
        try {
            val imageBytes = Base64.decode(base64Image, Base64.DEFAULT)

            // Package it as a Multipart File Upload (what FastAPI expects)
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "image",
                    "target.jpg",
                    imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull(), 0, imageBytes.size)
                )
                .build()

            val request = Request.Builder()
                .url(URL)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (responseBody != null && response.isSuccessful) {
                // Parse the {"status": "success", "car_model": "..."} JSON from your Python server
                val jsonObject = JSONObject(responseBody)
                if (jsonObject.optString("status") == "success") {
                    return@withContext jsonObject.optString("car_model").uppercase()
                }
            }

            Log.e("LOCAL_AI", "Server Error: $responseBody")
            return@withContext "SERVER ERROR"

        } catch (e: Exception) {
            Log.e("LOCAL_AI", "Network failure", e)
            return@withContext "CONNECTION FAILED"
        }
    }
}