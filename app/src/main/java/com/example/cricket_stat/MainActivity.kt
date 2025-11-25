package com.example.cricket_stat

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import androidx.activity.viewModels
import com.example.cricket_stat.databinding.ActivityMainBinding
import com.example.cricket_stat.viewmodel.MainViewModel
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_main)
        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        vm.isDownloading.observe(this) { downloading ->
            binding.progress.visibility = if (downloading) android.view.View.VISIBLE else android.view.View.GONE
            binding.btnDownload.isEnabled = !downloading
        }

        vm.statusMessage.observe(this) {
            binding.tvStatus.text = it
        }

        binding.btnDownload.setOnClickListener {
            vm.startDownloadSimulation(
                onSuccess = {
                    // After "download" success, navigate to PlayerStatsActivity
                    val intent = Intent(this, PlayerStatsActivity::class.java)
                    startActivity(intent)
                },
                onError = { err ->
                    Snackbar.make(binding.root, "Error: $err", Snackbar.LENGTH_LONG).show()
                }
            )

        }
    }
}