package com.example.taximeterapp.model



data class TripData(
    var distanceInKm: Double = 0.0,
    var timeInMinutes: Double = 0.0,
    var totalFare: Double = 0.0,
    var isActive: Boolean = false,
    var startTime: Long = 0L
) {
    companion object {
        const val BASE_FARE = 2.5
        const val RATE_PER_KM = 1.5
        const val RATE_PER_MINUTE = 0.5
    }

    fun calculateFare(): Double {
        return BASE_FARE + (distanceInKm * RATE_PER_KM) + (timeInMinutes * RATE_PER_MINUTE)
    }

    fun reset() {
        distanceInKm = 0.0
        timeInMinutes = 0.0
        totalFare = 0.0
        isActive = false
        startTime = 0L
    }
}
