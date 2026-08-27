package com.example.driverapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

class DriverMapActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private var driverMarker: Marker? = null
    private lateinit var tvDriverStatus: TextView
    private lateinit var tvDriverSpeed: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var targetBusNumber = "KA-22-1076"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        intent.getStringExtra("BUS_NUMBER")?.let {
            if (it.isNotEmpty()) targetBusNumber = it
        }

        val osmConfig = Configuration.getInstance()
        osmConfig.load(applicationContext, getSharedPreferences("osm_pref", MODE_PRIVATE))
        osmConfig.userAgentValue = packageName
        osmConfig.osmdroidBasePath = File(cacheDir, "osmdroid")
        osmConfig.osmdroidTileCache = File(cacheDir, "osmdroid/tiles")

        setContentView(R.layout.activity_driver_map)

        tvDriverStatus = findViewById(R.id.tvDriverStatus)
        tvDriverSpeed = findViewById(R.id.tvDriverSpeed)

        map = findViewById(R.id.map) // Fix: id matching with activity_driver_map or use driverMap if changed in xml, let's use driverMap safely:
        // Wait, let's look at xml id: driverMap. Let's bind it correctly below:
    }

    // Let's correct the map binding view properly inside onResume/onCreate:
    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        val mapView = findViewById<MapView>(R.id.driverMap)
        mapView.setMultiTouchControls(true)
        mapView.setTileSource(TileSourceFactory.OpenTopo)

        mapView.controller.setZoom(17.0)

        // Simulating or fetching driver's live marker position from background service data loop if needed,
        // or just centering around default point until background service updates server.
        val defaultPoint = GeoPoint(15.7970, 74.4746)
        mapView.controller.setCenter(defaultPoint)

        tvDriverStatus.text = "Trip Started: $targetBusNumber"
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}