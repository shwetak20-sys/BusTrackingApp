package com.example.driverapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class TravelerInputActivity : AppCompatActivity() {

    private lateinit var etBusNumberTraveler: EditText
    private lateinit var btnWhereIsMyBus: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_traveler_input)

        etBusNumberTraveler = findViewById(R.id.etBusNumberTraveler)
        btnWhereIsMyBus = findViewById(R.id.btnWhereIsMyBus)

        btnWhereIsMyBus.setOnClickListener {
            val busNum = etBusNumberTraveler.text.toString().trim()
            if (busNum.isEmpty()) {
                Toast.makeText(this, "Please enter bus number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, ViewerMapActivity::class.java).apply {
                putExtra("BUS_NUMBER", busNum)
            }
            startActivity(intent)
        }
    }
}