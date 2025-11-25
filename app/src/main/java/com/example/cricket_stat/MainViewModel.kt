package com.example.cricket_stat.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.cricket_stat.models.Player
import com.example.cricket_stat.repository.PlayerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainViewModel (application: Application) : AndroidViewModel(application){

    private val repo = PlayerRepository(application.applicationContext)

    private val _isDownloading = MutableLiveData(false)
    val isDownloading: LiveData<Boolean> = _isDownloading

    private val _statusMessage = MutableLiveData<String>("")
    val statusMessage: LiveData<String> = _statusMessage

    private var job = Job()
    private val uiScope = CoroutineScope(Dispatchers.Main + job)

    // Mock player requested by user: Virat Kohli, Matches: 253, Average: 57.8
    private val mockPlayer = Player(name = "Virat Kohli", matches = 253, average = 57.8)

    fun startDownloadSimulation(onSuccess: () -> Unit, onError: (String) -> Unit) {
        _isDownloading.value = true
        _statusMessage.value = "Starting download..."
        uiScope.launch {
            try {
                _statusMessage.value = "Downloading player stats..."
                // Simulate download delay (but not extremely long)
                kotlinx.coroutines.delay(1200)
                val res = repo.simulateDownloadAndSaveMockJson(mockPlayer)
                if (res.isSuccess) {
                    _statusMessage.value = "Download complete"
                    _isDownloading.value = false
                    onSuccess()
                } else {
                    val err = res.exceptionOrNull()?.localizedMessage ?: "Unknown error"
                    _statusMessage.value = "Download failed: $err"
                    _isDownloading.value = false
                    onError(err)
                }
            } catch (e: Exception) {
                _statusMessage.value = "Download failed: ${e.localizedMessage}"
                _isDownloading.value = false
                onError(e.localizedMessage ?: "Unknown")
            }
        }
    }

    override fun onCleared() {
        job.cancel()
        super.onCleared()
    }
}