package com.example.taximeterapp.utils

import android.Manifest
import android.app.Activity
import pub.devrel.easypermissions.EasyPermissions

object PermissionHelper {

    const val LOCATION_PERMISSION_CODE = 1001

    private val LOCATION_PERMISSIONS = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    fun hasLocationPermission(activity: Activity): Boolean {
        return EasyPermissions.hasPermissions(
            activity,
            *LOCATION_PERMISSIONS
        )
    }

    fun requestLocationPermission(activity: Activity, rationale: String) {
        EasyPermissions.requestPermissions(
            activity,
            rationale,
            LOCATION_PERMISSION_CODE,
            *LOCATION_PERMISSIONS
        )
    }
}
