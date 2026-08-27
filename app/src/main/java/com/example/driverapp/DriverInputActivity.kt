package com.example.driverapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DriverInputActivity : AppCompatActivity() {

    private lateinit var etBusNumberDriver: EditText
    private lateinit var btnStartTrip: Button
    private lateinit var btnEndTrip: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_driver_input)

        etBusNumberDriver = findViewById(R.id.etBusNumberDriver)
        btnStartTrip = findViewById(R.id.btnStartTrip)
        btnEndTrip = findViewById(R.id.btnEndTrip)

        btnStartTrip.setOnClickListener {
            val busNum = etBusNumberDriver.text.toString().trim()
            if (busNum.isEmpty()) {
                Toast.makeText(this, "Please enter bus number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 1. Start background tracking service to upload GPS to Supabase
            val serviceIntent = Intent(this, TripTrackingService::class.java).apply {
                putExtra("BUS_NUMBER", busNum)
            }
            startForegroundService(serviceIntent)
            Toast.makeText(this, "Trip Started for $busNum", Toast.LENGTH_SHORT).show()

            // 2. Open Map so Driver can see his live location tracking
            val mapIntent = Intent(this, ViewerMapActivity::class.java).apply {
                putExtra("BUS_NUMBER", busNum)
            }
            startActivity(mapIntent)
        }

        btnEndTrip.setOnClickListener {
            val serviceIntent = Intent(this, TripTrackingService::class.java)
            stopService(serviceIntent)
            Toast.makeText(this, "Trip Ended", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}