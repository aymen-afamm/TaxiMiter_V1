
package com.example.taximeterapp.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.taximeterapp.model.DriverProfile
import com.example.taximeterapp.model.TripData
import com.example.taximeterapp.repository.LocationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class TaxiMeterViewModel(application: Application) : AndroidViewModel(application) {

    private val locationRepository = LocationRepository(application)

    private val _tripData = MutableLiveData(TripData())
    val tripData: LiveData<TripData> = _tripData

    private val _currentLocation = MutableLiveData<Location>()
    val currentLocation: LiveData<Location> = _currentLocation

    private val _driverProfile = MutableLiveData(DriverProfile())
    val driverProfile: LiveData<DriverProfile> = _driverProfile

    private var lastLocation: Location? = null
    private var locationJob: Job? = null
    private var timeJob: Job? = null

    fun startRide() {
        val trip = _tripData.value ?: TripData()
        trip.reset()
        trip.isActive = true
        trip.startTime = System.currentTimeMillis()
        _tripData.value = trip

        startLocationTracking()
        startTimeTracking()
    }

    fun stopRide() {
        val trip = _tripData.value ?: return
        trip.isActive = false
        _tripData.value = trip

        locationJob?.cancel()
        timeJob?.cancel()
        lastLocation = null
    }

    private fun startLocationTracking() {
        locationJob = viewModelScope.launch {
            locationRepository.getLocationUpdates()
                .catch { e ->
                    e.printStackTrace()
                }
                .collect { location ->
                    _currentLocation.value = location
                    updateDistance(location)
                }
        }
    }

    private fun startTimeTracking() {
        timeJob = viewModelScope.launch {
            while (_tripData.value?.isActive == true) {
                delay(1000L) // Update every second
                updateTime()
            }
        }
    }

    private fun updateDistance(newLocation: Location) {
        val trip = _tripData.value ?: return
        if (!trip.isActive) return

        lastLocation?.let { last ->
            val distance = last.distanceTo(newLocation) / 1000.0 // Convert to km
            trip.distanceInKm += distance
            trip.totalFare = trip.calculateFare()
            _tripData.value = trip
        }

        lastLocation = newLocation
    }

    private fun updateTime() {
        val trip = _tripData.value ?: return
        if (!trip.isActive || trip.startTime == 0L) return

        val elapsedMillis = System.currentTimeMillis() - trip.startTime
        trip.timeInMinutes = elapsedMillis / 60000.0 // Convert to minutes
        trip.totalFare = trip.calculateFare()
        _tripData.value = trip
    }

    override fun onCleared() {
        super.onCleared()
        stopRide()
    }
}

