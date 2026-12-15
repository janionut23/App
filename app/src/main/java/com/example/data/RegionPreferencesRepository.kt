package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.beaconDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "beaconline_preferences"
)

enum class PatrolThemeMode(val code: String, val label: String) {
    SYSTEM("SYSTEM", "System"),
    LIGHT("LIGHT", "Daylight"),
    DARK("DARK", "Night Patrol");

    companion object {
        fun fromCode(code: String?): PatrolThemeMode {
            return entries.firstOrNull { it.code == code } ?: SYSTEM
        }
    }
}

enum class ThermalQrMode(val code: String, val label: String, val hint: String) {
    NATIVE_QR(
        code = "NATIVE_QR",
        label = "Native QR",
        hint = "Built-in printer QR (GS ( k) — fastest & sharpest for most 58mm/80mm printers"
    ),
    PACED_RASTER(
        code = "PACED_RASTER",
        label = "Paced Raster",
        hint = "Strip bitmap (GS v 0) — for printers without built-in QR firmware"
    ),
    LINE_IMAGE(
        code = "LINE_IMAGE",
        label = "Line Image",
        hint = "24-dot stripe mode (ESC *) — fallback for older clone thermal printers"
    );

    companion object {
        fun fromCode(code: String?): ThermalQrMode {
            return entries.firstOrNull { it.code == code } ?: NATIVE_QR
        }
    }
}

class RegionPreferencesRepository(private val context: Context) {
    private val activeRegionKey = stringPreferencesKey("active_region_code")
    private val activeCountyKey = stringPreferencesKey("active_county_code")
    private val seedVersionKey = intPreferencesKey("seed_version")
    private val updateRepoSlugKey = stringPreferencesKey("update_repo_slug")
    private val updateAccessTokenKey = stringPreferencesKey("update_access_token")
    private val lastUpdateCheckMsKey = longPreferencesKey("last_update_check_ms")
    private val dismissedReleaseTagKey = stringPreferencesKey("dismissed_release_tag")
    private val patrolThemeModeKey = stringPreferencesKey("patrol_theme_mode")
    private val thermalQrModeKey = stringPreferencesKey("thermal_qr_mode")

    val activeRegionCode: Flow<String> = context.beaconDataStore.data.map { prefs ->
        val raw = prefs[activeRegionKey]
        if (raw != null && HelplineRegion.entries.any { it.code == raw }) {
            raw
        } else {
            HelplineRegion.UK_WIDE.code
        }
    }

    val activeCountyCode: Flow<String?> = context.beaconDataStore.data.map { prefs ->
        val raw = prefs[activeCountyKey]
        if (raw != null && UkCounty.entries.any { it.code == raw }) raw else null
    }

    val updateRepoSlug: Flow<String> = context.beaconDataStore.data.map { prefs ->
        val stored = prefs[updateRepoSlugKey]
        if (!stored.isNullOrBlank()) stored else AppUpdateClient.DEFAULT_REPO_SLUG
    }

    val updateAccessToken: Flow<String?> = context.beaconDataStore.data.map { prefs ->
        AppUpdateClient.normalizeAccessToken(prefs[updateAccessTokenKey])
    }

    val lastUpdateCheckMs: Flow<Long> = context.beaconDataStore.data.map { prefs ->
        prefs[lastUpdateCheckMsKey] ?: 0L
    }

    val dismissedReleaseTag: Flow<String?> = context.beaconDataStore.data.map { prefs ->
        prefs[dismissedReleaseTagKey]?.takeIf { it.isNotBlank() }
    }

    val patrolThemeMode: Flow<PatrolThemeMode> = context.beaconDataStore.data.map { prefs ->
        PatrolThemeMode.fromCode(prefs[patrolThemeModeKey])
    }

    val thermalQrMode: Flow<ThermalQrMode> = context.beaconDataStore.data.map { prefs ->
        ThermalQrMode.fromCode(prefs[thermalQrModeKey])
    }

    suspend fun setActiveRegion(regionCode: String) {
        context.beaconDataStore.edit { prefs ->
            prefs[activeRegionKey] = regionCode
            val currentCounty = UkCounty.fromCode(prefs[activeCountyKey])
            if (currentCounty != null && regionCode != HelplineRegion.UK_WIDE.code && currentCounty.nation.code != regionCode) {
                prefs.remove(activeCountyKey)
            }
        }
    }

    suspend fun setActiveCounty(countyCode: String?) {
        context.beaconDataStore.edit { prefs ->
            if (countyCode == null) {
                prefs.remove(activeCountyKey)
            } else {
                val county = UkCounty.fromCode(countyCode)
                if (county != null) {
                    prefs[activeCountyKey] = county.code
                    prefs[activeRegionKey] = county.nation.code
                }
            }
        }
    }

    suspend fun getSeedVersion(): Int {
        return context.beaconDataStore.data.map { prefs ->
            prefs[seedVersionKey] ?: 0
        }.first()
    }

    suspend fun setSeedVersion(version: Int) {
        context.beaconDataStore.edit { prefs ->
            prefs[seedVersionKey] = version
        }
    }

    suspend fun setUpdateRepoSlug(slug: String) {
        val normalized = AppUpdateClient.normalizeRepoSlug(slug)
        context.beaconDataStore.edit { prefs ->
            prefs[updateRepoSlugKey] = normalized
            prefs.remove(dismissedReleaseTagKey)
        }
    }

    suspend fun setUpdateAccessToken(token: String?) {
        val normalized = AppUpdateClient.normalizeAccessToken(token)
        context.beaconDataStore.edit { prefs ->
            if (normalized == null) {
                prefs.remove(updateAccessTokenKey)
            } else {
                prefs[updateAccessTokenKey] = normalized
            }
            prefs.remove(dismissedReleaseTagKey)
        }
    }

    suspend fun resetUpdateRepoSlug() {
        context.beaconDataStore.edit { prefs ->
            prefs[updateRepoSlugKey] = AppUpdateClient.DEFAULT_REPO_SLUG
            prefs.remove(dismissedReleaseTagKey)
        }
    }

    suspend fun setLastUpdateCheckMs(timestampMs: Long) {
        context.beaconDataStore.edit { prefs ->
            prefs[lastUpdateCheckMsKey] = timestampMs
        }
    }

    suspend fun setDismissedReleaseTag(tag: String?) {
        context.beaconDataStore.edit { prefs ->
            if (tag.isNullOrBlank()) {
                prefs.remove(dismissedReleaseTagKey)
            } else {
                prefs[dismissedReleaseTagKey] = tag
            }
        }
    }

    suspend fun setPatrolThemeMode(mode: PatrolThemeMode) {
        context.beaconDataStore.edit { prefs ->
            prefs[patrolThemeModeKey] = mode.code
        }
    }

    suspend fun setThermalQrMode(mode: ThermalQrMode) {
        context.beaconDataStore.edit { prefs ->
            prefs[thermalQrModeKey] = mode.code
        }
    }
}
