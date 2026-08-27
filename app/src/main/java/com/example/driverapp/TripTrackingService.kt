package com.example.driverapp

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class TripTrackingService : Service() {

    private val CHANNEL_ID = "TripTrackingChannel"
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private var busNumber: String = "Unknown"
    private val client = OkHttpClient()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        busNumber = intent?.getStringExtra("BUS_NUMBER") ?: "Unknown Bus"

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Live Bus Tracking Active")
            .setContentText("Sharing location for Bus: $busNumber")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .build()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            startForeground(1, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else {
            startForeground(1, notification)
        }

        startLocationUpdates()

        return START_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(2000)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                for (location in locationResult.locations) {
                    val lat = location.latitude
                    val lng = location.longitude
                    val speedMps = location.speed
                    val speedKmh = if (speedMps > 0) speedMps * 3.6 else 0.0

                    android.util.Log.d("GPS_TRACKING", "Lat: $lat, Lng: $lng, Speed: $speedKmh km/h")
                    sendLocationToBackend(lat, lng, speedKmh)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private fun sendLocationToBackend(lat: Double, lng: Double, speedKmh: Double) {
        val scheme = "https://"
        val host = "tbddhuxaqmnnrkrqbyzt.supabase.co"
        val path = "/rest/v1/bus_locations"
        val url = scheme + host + path

        val jsonBody = """
            {
                "bus_number": "$busNumber",
                "latitude": $lat,
                "longitude": $lng,
                "speed": $speedKmh
            }
        """.trimIndent()

        val body = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
        val supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRiZGRodXhhcW1ubnJrcnFieXp0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODcyOTU3ODIsImV4cCI6MjEwMjg3MTc4Mn0.R9yHuVfLK0eIMIvsZUnrHFhFtM_OwNF1cmJHvuTvRnw"

        val request = Request.Builder()
            .url(url)
            .addHeader("apikey", supabaseKey)
            .addHeader("Authorization", "Bearer $supabaseKey")
            .addHeader("Content-Type", "application/json")
            .addHeader("Content-Profile", "public")
            .addHeader("Prefer", "return=minimal")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                android.util.Log.e("GPS_TRACKING", "Network Error: ${e.message}")
                e.printStackTrace()
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                val responseBody = response.body?.string()
                android.util.Log.d("GPS_TRACKING", "Response Code: ${response.code}, Body: $responseBody")
                response.close()
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::locationCallback.isInitialized) {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Bus Tracking Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(serviceChannel)
        }
    }
}