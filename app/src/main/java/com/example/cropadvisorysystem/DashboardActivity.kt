package com.example.cropadvisorysystem

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class DashboardActivity : AppCompatActivity() {

    private lateinit var etLocation: EditText
    private lateinit var btnGetAlerts: Button
    private lateinit var tvWeatherOutput: TextView
    private lateinit var btnAnalyzeSoil: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        etLocation = findViewById(R.id.etLocation)
        btnGetAlerts = findViewById(R.id.btnGetAlerts)
        tvWeatherOutput = findViewById(R.id.tvWeatherOutput)
        btnAnalyzeSoil = findViewById(R.id.btnAnalyzeSoil)

        btnGetAlerts.setOnClickListener {
            val location = etLocation.text.toString().trim()
            if (location.isNotEmpty()) {
                tvWeatherOutput.text = getString(R.string.weather_alerts_title) +
                        " for $location..."
            } else {
                etLocation.error = getString(R.string.toast_enter_location)
            }
        }

        btnAnalyzeSoil.setOnClickListener {
            Toast.makeText(
                this,
                getString(R.string.toast_opening_soil_health),
                Toast.LENGTH_SHORT
            ).show()
            // TODO: Navigate to SoilHealthActivity
        }
    }
}
