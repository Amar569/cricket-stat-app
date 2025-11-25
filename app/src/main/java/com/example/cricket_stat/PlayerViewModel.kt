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

class PlayerViewModel (application: Application) : AndroidViewModel(application){

    private val repo = PlayerRepository(application.applicationContext)

    private val _player = MutableLiveData<Player?>()
    val player: LiveData<Player?> = _player

    private val _rawJson = MutableLiveData<String?>()
    val rawJson: LiveData<String?> = _rawJson

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var job = Job()
    private val uiScope = CoroutineScope(Dispatchers.Main + job)

    fun loadPlayerFromSavedJson() {
        uiScope.launch {
            val rawRes = repo.readJsonRaw()
            if (rawRes.isSuccess) {
                _rawJson.value = rawRes.getOrNull()
            } else {
                _error.value = rawRes.exceptionOrNull()?.localizedMessage ?: "Failed to read JSON"
                return@launch
            }

            val res = repo.readPlayerFromSavedJson()
            if (res.isSuccess) {
                _player.value = res.getOrNull()
            } else {
                _error.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to parse player"
            }
        }
    }

    override fun onCleared() {
        job.cancel()
        super.onCleared()
    }
}