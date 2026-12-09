package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.beaconDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "beaconline_preferences"
)

class RegionPreferencesRepository(private val context: Context) {
    private val activeRegionKey = stringPreferencesKey("active_region_code")
    private val activeCountyKey = stringPreferencesKey("active_county_code")
    private val seedVersionKey = intPreferencesKey("seed_version")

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
}
