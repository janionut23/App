package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "helplines")
data class HelplineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val seedKey: String? = null,
    val name: String,
    val organization: String,
    val phoneNumber: String,
    val smsNumber: String? = null,
    val smsKeyword: String? = null,
    val regionCode: String,
    val countyCode: String? = null,
    val subRegion: String = "UK-Wide",
    val serviceType: String,
    val summary: String,
    val whatToExpect: String,
    val availability: String,
    val languages: String = "English",
    val websiteUrl: String? = null,
    val isPrimaryEmergency: Boolean = false,
    val isFavorite: Boolean = false,
    val isUserCreated: Boolean = false,
    val notes: String = "",
    val contactSteps: String = ""
) {
    val region: HelplineRegion
        get() = HelplineRegion.fromCode(regionCode)

    val county: UkCounty?
        get() = UkCounty.fromCode(countyCode)

    val type: ServiceType
        get() = ServiceType.fromName(serviceType)

    val isImported: Boolean
        get() = seedKey?.startsWith(IMPORT_SEED_PREFIX) == true

    companion object {
        const val IMPORT_SEED_PREFIX = "import_"
    }
}
