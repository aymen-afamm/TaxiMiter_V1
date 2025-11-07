package com.example.taximeterapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.example.test.databinding.ActivityMainBinding
import com.example.taximeterapp.utils.NotificationHelper
import com.example.taximeterapp.utils.PermissionHelper
import com.example.taximeterapp.viewmodel.TaxiMeterViewModel
import com.example.test.R
//import com.example.test.databinding.ActivityMainBinding
import pub.devrel.easypermissions.EasyPermissions
import java.util.*

class MainActivity : AppCompatActivity(), OnMapReadyCallback, EasyPermissions.PermissionCallbacks {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: TaxiMeterViewModel by viewModels()
    private var googleMap: GoogleMap? = null
    private var isRideActive = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMap()
        setupObservers()
        setupClickListeners()
        NotificationHelper.createNotificationChannel(this)
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap?.uiSettings?.apply {
            isZoomControlsEnabled = true
            isMyLocationButtonEnabled = true
        }

        if (PermissionHelper.hasLocationPermission(this)) {
            enableMyLocation()
        }
    }

    private fun enableMyLocation() {
        try {
            googleMap?.isMyLocationEnabled = true
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun setupObservers() {
        viewModel.tripData.observe(this) { trip ->
            binding.tvDistance.text = String.format(Locale.getDefault(), "%.2f %s",
                trip.distanceInKm, getString(R.string.km_unit))
            binding.tvTime.text = String.format(Locale.getDefault(), "%.1f %s",
                trip.timeInMinutes, getString(R.string.min_unit))
            binding.tvFare.text = String.format(Locale.getDefault(), "%.2f %s",
                trip.totalFare, getString(R.string.dh_unit))

            if (!trip.isActive && isRideActive) {
                // Ride just ended
                isRideActive = false
                showRideCompletedNotification(trip)
            }
        }

        viewModel.currentLocation.observe(this) { location ->
            val latLng = LatLng(location.latitude, location.longitude)
            googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
        }
    }

    private fun setupClickListeners() {
        binding.btnStartStop.setOnClickListener {
            if (!isRideActive) {
                startRide()
            } else {
                stopRide()
            }
        }

        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun startRide() {
        if (!PermissionHelper.hasLocationPermission(this)) {
            PermissionHelper.requestLocationPermission(
                this,
                getString(R.string.location_permission_rationale)
            )
            return
        }

        isRideActive = true
        viewModel.startRide()
        binding.btnStartStop.text = getString(R.string.stop_ride)
        binding.btnStartStop.setBackgroundColor(ContextCompat.getColor(this, R.color.red))
        Toast.makeText(this, "Ride started", Toast.LENGTH_SHORT).show()
    }

    private fun stopRide() {
        isRideActive = false
        viewModel.stopRide()
        binding.btnStartStop.text = getString(R.string.start_ride)
        binding.btnStartStop.setBackgroundColor(ContextCompat.getColor(this, R.color.green))
        Toast.makeText(this, "Ride stopped", Toast.LENGTH_SHORT).show()
    }

    private fun showRideCompletedNotification(trip: com.example.taximeterapp.model.TripData) {
        NotificationHelper.showRideCompletedNotification(
            this,
            String.format(Locale.getDefault(), "%.2f", trip.distanceInKm),
            String.format(Locale.getDefault(), "%.1f", trip.timeInMinutes),
            String.format(Locale.getDefault(), "%.2f", trip.totalFare)
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        enableMyLocation()
        Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show()
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        Toast.makeText(this, getString(R.string.permission_denied), Toast.LENGTH_LONG).show()
    }
}
