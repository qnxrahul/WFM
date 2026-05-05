package com.wfm.app.auth

import android.location.Location
import com.wfm.app.util.LocationHelper
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject
import javax.inject.Singleton

@kotlinx.serialization.Serializable
data class GeoFenceZone(
    val id: String,
    val zoneName: String,
    val centerLatitude: Double,
    val centerLongitude: Double,
    val radiusMeters: Float // radius in meters
)

@Singleton
class GeoFenceManager @Inject constructor(
    private val locationHelper: LocationHelper,
    private val supabaseClient: SupabaseClient
) {
    suspend fun isWithinAssignedZone(userId: String): Result<Boolean> {
        return try {
            val currentLocation = locationHelper.getCurrentLocation()

            // Fetch user's assigned geo-fence from server
            val userZone = supabaseClient.postgrest["user_geofences"]
                .select { filter { eq("user_id", userId) } }
                .decodeSingleOrNull<GeoFenceZone>()
                ?: return Result.success(true) // No geo-fence assigned = allow anywhere

            val distance = FloatArray(1)
            Location.distanceBetween(
                currentLocation.latitude, currentLocation.longitude,
                userZone.centerLatitude, userZone.centerLongitude,
                distance
            )

            val isWithin = distance[0] <= userZone.radiusMeters
            Result.success(isWithin)
        } catch (e: Exception) {
            // If GPS fails, allow login but flag it
            Result.success(true)
        }
    }

    suspend fun getDistanceFromZone(userId: String): Float? {
        return try {
            val currentLocation = locationHelper.getCurrentLocation()
            val userZone = supabaseClient.postgrest["user_geofences"]
                .select { filter { eq("user_id", userId) } }
                .decodeSingleOrNull<GeoFenceZone>() ?: return null

            val distance = FloatArray(1)
            Location.distanceBetween(
                currentLocation.latitude, currentLocation.longitude,
                userZone.centerLatitude, userZone.centerLongitude,
                distance
            )
            distance[0]
        } catch (e: Exception) {
            null
        }
    }
}
