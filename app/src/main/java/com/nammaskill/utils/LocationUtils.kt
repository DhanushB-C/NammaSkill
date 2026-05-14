package com.nammaskill.utils

import android.content.Context
import android.location.Geocoder
import com.nammaskill.data.model.SkillCenter
import java.util.Locale

object LocationUtils {

    fun getDistrictFromLatLng(context: Context, lat: Double, lng: Double): String? {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            addresses?.firstOrNull()?.subAdminArea
        } catch (e: Exception) {
            null
        }
    }

    fun sortCentersByDistance(
        centers: List<SkillCenter>,
        userLat: Double,
        userLng: Double
    ): List<Pair<SkillCenter, Double>> {
        return centers.map { center ->
            val distance = haversineKm(userLat, userLng, center.latitude, center.longitude)
            center to distance
        }.sortedBy { it.second }
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2).let { it * it } +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2).let { it * it }
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    }

    fun formatDistance(distanceKm: Double): String = when {
        distanceKm < 1.0 -> "${(distanceKm * 1000).toInt()} m"
        else              -> String.format("%.1f km", distanceKm)
    }
}
