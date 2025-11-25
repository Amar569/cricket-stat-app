package com.example.cricket_stat.repository

import android.content.Context
import com.example.cricket_stat.models.Player
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PlayerRepository (private val context: Context){

    private val fileName = "player_stats.json"
    private val gson = Gson()

    // Simulate a "dynamic feature download" by writing JSON into internal storage.
    suspend fun simulateDownloadAndSaveMockJson(player: Player): Result<File> {
        return try {
            val json = gson.toJson(player)
            val file = File(context.filesDir, fileName)
            withContext(Dispatchers.IO) {
                file.writeText(json)
            }
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Read JSON from internal storage and parse Player
    suspend fun readPlayerFromSavedJson(): Result<Player> {
        return try {
            val file = File(context.filesDir, fileName)
            if (!file.exists()) {
                return Result.failure(Exception("Saved player JSON not found"))
            }
            val json = withContext(Dispatchers.IO) { file.readText() }
            val player = gson.fromJson(json, Player::class.java)
            Result.success(player)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // For the PlayerStatsActivity, also return raw JSON
    suspend fun readJsonRaw(): Result<String> {
        return try {
            val file = File(context.filesDir, fileName)
            if (!file.exists()) {
                return Result.failure(Exception("Saved player JSON not found"))
            }
            val json = withContext(Dispatchers.IO) { file.readText() }
            Result.success(json)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}