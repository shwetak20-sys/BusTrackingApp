package com.example.driverapp

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File
import java.io.IOException

class ViewerMapActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private var busMarker: Marker? = null
    private val client = OkHttpClient()
    private val handler = Handler(Looper.getMainLooper())

    private lateinit var tvBusStatus: TextView
    private lateinit var tvSpeed: TextView
    private lateinit var tvDistanceEta: TextView

    private val supabaseUrl = "https://tbddhuxaqmnnrkrqbyzt.supabase.co"
    private val supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRiZGRodXhhcW1ubnJrcnFieXp0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODcyOTU3ODIsImV4cCI6MjEwMjg3MTc4Mn0.R9yHuVfLK0eIMIvsZUnrHFhFtM_OwNF1cmJHvuTvRnw"

    private var targetBusNumber = "KA-22-1076" // Default fallback
    private val LOCATION_PERMISSION_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Intent se dynamic bus number receive karna
        intent.getStringExtra("BUS_NUMBER")?.let {
            if (it.isNotEmpty()) {
                targetBusNumber = it
            }
        }

        val osmConfig = Configuration.getInstance()
        osmConfig.load(applicationContext, getSharedPreferences("osm_pref", MODE_PRIVATE))
        osmConfig.userAgentValue = packageName
        osmConfig.osmdroidBasePath = File(cacheDir, "osmdroid")
        osmConfig.osmdroidTileCache = File(cacheDir, "osmdroid/tiles")

        setContentView(R.layout.activity_viewer_map)

        tvBusStatus = findViewById(R.id.tvBusStatus)
        tvSpeed = findViewById(R.id.tvSpeed)
        tvDistanceEta = findViewById(R.id.tvDistanceEta)

        map = findViewById(R.id.map)
        map.setMultiTouchControls(true)
        map.setTileSource(TileSourceFactory.OpenTopo)

        val mapController = map.controller
        mapController.setZoom(16.0)
        val startPoint = GeoPoint(15.7970, 74.4746)
        mapController.setCenter(startPoint)

        checkLocationPermissions()
    }

    private fun checkLocationPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            startFetchingBusLocation()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            startFetchingBusLocation()
        }
    }

    private fun startFetchingBusLocation() {
        handler.post(object : Runnable {
            override fun run() {
                fetchBusDataFromSupabase()
                handler.postDelayed(this, 5000)
            }
        })
    }

    private fun fetchBusDataFromSupabase() {
        val url = "$supabaseUrl/rest/v1/bus_locations?bus_number=eq.$targetBusNumber&order=created_at.desc&limit=1"

        val request = Request.Builder()
            .url(url)
            .addHeader("apikey", supabaseKey)
            .addHeader("Authorization", "Bearer $supabaseKey")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val responseData = response.body?.string()
                    if (!responseData.isNullOrEmpty()) {
                        try {
                            val jsonArray = JSONArray(responseData)
                            if (jsonArray.length() > 0) {
                                val jsonObject = jsonArray.getJSONObject(0)
                                val lat = jsonObject.getDouble("latitude")
                                val lng = jsonObject.getDouble("longitude")
                                val speed = jsonObject.getDouble("speed")

                                runOnUiThread {
                                    updateMapAndUI(lat, lng, speed)
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        })
    }

    private fun updateMapAndUI(lat: Double, lng: Double, speed: Double) {
        val busLocation = GeoPoint(lat, lng)

        if (busMarker == null) {
            busMarker = Marker(map).apply {
                position = busLocation
                title = "Bus: $targetBusNumber"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            map.overlays.add(busMarker)
            map.controller.animateTo(busLocation)
        } else {
            busMarker?.position = busLocation
        }
        map.invalidate()

        tvBusStatus.text = "Bus: $targetBusNumber (Live)"
        tvSpeed.text = String.format("Speed: %.2f km/h", speed)

        val passengerLat = 15.7970
        val passengerLng = 74.4746

        val results = FloatArray(1)
        Location.distanceBetween(passengerLat, passengerLng, lat, lng, results)
        val distanceInKm = results[0] / 1000.0

        val effectiveSpeed = if (speed > 5) speed else 40.0
        val timeInHours = distanceInKm / effectiveSpeed
        val timeInMinutes = (timeInHours * 60).toInt()

        tvDistanceEta.text = String.format("Distance: %.2f km | ETA: ~%d mins", distanceInKm, timeInMinutes)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}