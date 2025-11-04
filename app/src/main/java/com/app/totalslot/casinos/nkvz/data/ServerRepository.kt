package com.app.totalslot.casinos.nkvz.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class ServerRepository {
    
    suspend fun fetchData(address: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val connection = URL(address).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                Result.success(response)
            } else {
                Result.failure(Exception("Server error: $responseCode"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun parseResponse(response: String): Pair<String?, String?> {
        return if (response.contains("#")) {
            val parts = response.split("#", limit = 2)
            Pair(parts[0].trim(), parts[1].trim())
        } else {
            Pair(null, null)
        }
    }
}

