package com.example.driverapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnDriverMain = findViewById<Button>(R.id.btnDriverMain)
        val btnTravelerMain = findViewById<Button>(R.id.btnTravelerMain)

        btnDriverMain.setOnClickListener {
            startActivity(Intent(this, DriverInputActivity::class.java))
        }

        btnTravelerMain.setOnClickListener {
            startActivity(Intent(this, TravelerInputActivity::class.java))
        }
    }
}