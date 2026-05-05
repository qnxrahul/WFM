package com.wfm.app.auth

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import android.telephony.TelephonyManager
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.wfm.app.util.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceBindingManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseClient: SupabaseClient
) {
    companion object {
        private val REGISTERED_DEVICE_KEY = stringPreferencesKey("registered_device_id")
    }

    @SuppressLint("HardwareIds")
    fun getDeviceId(): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }

    suspend fun isDeviceBound(userId: String): Boolean {
        return try {
            val result = supabaseClient.postgrest["device_bindings"]
                .select { filter { eq("user_id", userId) } }
                .decodeSingleOrNull<DeviceBinding>()
            result?.deviceId == getDeviceId()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun bindDevice(userId: String): Result<Unit> {
        return try {
            val deviceId = getDeviceId()
            val existing = supabaseClient.postgrest["device_bindings"]
                .select { filter { eq("user_id", userId) } }
                .decodeSingleOrNull<DeviceBinding>()

            if (existing != null && existing.deviceId != deviceId) {
                return Result.failure(Exception("Account already bound to another device. Contact admin."))
            }

            if (existing == null) {
                supabaseClient.postgrest["device_bindings"].insert(
                    DeviceBinding(userId = userId, deviceId = deviceId, deviceName = android.os.Build.MODEL)
                )
            }

            context.dataStore.edit { prefs ->
                prefs[REGISTERED_DEVICE_KEY] = deviceId
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun isCurrentDeviceRegistered(): Boolean {
        val stored = context.dataStore.data.map { it[REGISTERED_DEVICE_KEY] }.first()
        return stored == getDeviceId()
    }
}

@kotlinx.serialization.Serializable
data class DeviceBinding(
    val userId: String,
    val deviceId: String,
    val deviceName: String
)
