package com.example.cricket_stat

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.cricket_stat.databinding.ActivityPlayerStatsBinding
import com.example.cricket_stat.viewmodel.PlayerViewModel

class PlayerStatsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerStatsBinding
    private val vm: PlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //binding.tvJson.text = "Loading JSON..."
        vm.rawJson.observe(this) { json ->
            //binding.tvJson.text = json ?: "No JSON available"
        }

        vm.player.observe(this) { player ->
            if (player != null) {
                binding.tvName.text = "Name: ${player.name}"
                binding.tvMatches.text = "Matches: ${player.matches}"
                binding.tvAverage.text = "Average: ${player.average}"
            }
        }

        vm.error.observe(this) { err ->
            if (err != null) {
                //binding.tvJson.text = "Error: $err"
            }
        }

        // load saved JSON (this reads the file written by MainActivity simulation)
        vm.loadPlayerFromSavedJson()

        binding.btnBack.setOnClickListener {
            finish() // returns to Home (MainActivity)
        }
    }
}