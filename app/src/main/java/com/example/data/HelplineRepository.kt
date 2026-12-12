package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class HelplineRepository(
    private val helplineDao: HelplineDao,
    private val preferencesRepository: RegionPreferencesRepository
) {
    private val seedMutex = Mutex()

    val allHelplines: Flow<List<HelplineEntity>> = helplineDao.observeAllHelplines()
    val savedHelplines: Flow<List<HelplineEntity>> = helplineDao.observeSavedHelplines()
    val activeRegionCode: Flow<String> = preferencesRepository.activeRegionCode
    val activeCountyCode: Flow<String?> = preferencesRepository.activeCountyCode

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            seedMutex.withLock {
                val savedVersion = preferencesRepository.getSeedVersion()
                if (savedVersion < CURRENT_SEED_VERSION || helplineDao.getSeededCount() == 0) {
                    val existingFavorites = helplineDao.getFavoriteSeedKeys().toSet()
                    helplineDao.deleteAllSeeded()
                    val freshSeeds = HelplineSeedData.getAllSeededHelplines().map { item ->
                        if (item.seedKey != null && item.seedKey in existingFavorites) {
                            item.copy(isFavorite = true)
                        } else {
                            item
                        }
                    }
                    helplineDao.insertAll(freshSeeds)
                    preferencesRepository.setSeedVersion(CURRENT_SEED_VERSION)
                }
            }
        }
    }

    suspend fun setActiveRegion(regionCode: String) {
        preferencesRepository.setActiveRegion(regionCode)
    }

    suspend fun setActiveCounty(countyCode: String?) {
        preferencesRepository.setActiveCounty(countyCode)
    }

    suspend fun toggleFavorite(id: Long, currentlyFavorite: Boolean) {
        helplineDao.updateFavorite(id, !currentlyFavorite)
    }

    suspend fun savePersonalContact(
        existingId: Long? = null,
        name: String,
        relationshipOrOrg: String,
        phoneNumber: String,
        regionCode: String,
        countyCode: String?,
        serviceType: ServiceType,
        notes: String,
        contactSteps: String = ""
    ) {
        val county = UkCounty.fromCode(countyCode)
        val entity = HelplineEntity(
            id = existingId ?: 0L,
            seedKey = null,
            name = name.trim(),
            organization = relationshipOrOrg.trim().ifEmpty { "Personal Emergency Contact" },
            phoneNumber = phoneNumber.trim(),
            regionCode = county?.nation?.code ?: regionCode,
            countyCode = county?.code,
            subRegion = county?.displayName ?: "Personal Contact",
            serviceType = serviceType.name,
            summary = notes.trim().ifEmpty { "Saved personal emergency contact for quick offline access." },
            whatToExpect = notes.trim().ifEmpty { "Personal emergency contact stored locally on this device." },
            availability = "Personal • Always Available",
            languages = "Personal",
            isPrimaryEmergency = false,
            isFavorite = true,
            isUserCreated = true,
            notes = notes.trim(),
            contactSteps = contactSteps.trim()
        )
        if (existingId != null && existingId > 0L) {
            helplineDao.updateHelpline(entity)
        } else {
            helplineDao.insertHelpline(entity)
        }
    }

    suspend fun deletePersonalContact(id: Long) {
        helplineDao.deleteUserContact(id)
    }

    suspend fun importCharities(drafts: List<ImportCharityDraft>): Int {
        val selected = drafts.filter { it.selected && it.name.isNotBlank() && it.phoneNumber.isNotBlank() }
        if (selected.isEmpty()) return 0
        val entities = selected.map { draft ->
            val county = UkCounty.fromCode(draft.countyCode)
            HelplineEntity(
                id = 0L,
                seedKey = "${HelplineEntity.IMPORT_SEED_PREFIX}${java.util.UUID.randomUUID()}",
                name = draft.name.trim(),
                organization = draft.organization.trim().ifEmpty { draft.name.trim() },
                phoneNumber = draft.phoneNumber.trim(),
                smsNumber = draft.smsNumber?.trim()?.takeIf { it.isNotEmpty() },
                smsKeyword = draft.smsKeyword?.trim()?.takeIf { it.isNotEmpty() },
                regionCode = county?.nation?.code ?: draft.regionCode,
                countyCode = county?.code,
                subRegion = county?.displayName ?: HelplineRegion.fromCode(draft.regionCode).displayName,
                serviceType = draft.serviceType.name,
                summary = draft.summary.trim().ifEmpty { "${draft.name.trim()} UK support charity." },
                whatToExpect = draft.whatToExpect.trim().ifEmpty {
                    "Imported UK support charity. Confirm opening hours or referral details via phone or website."
                },
                availability = draft.availability.trim().ifEmpty { "Check charity website for hours" },
                languages = draft.languages.trim().ifEmpty { "English" },
                websiteUrl = draft.websiteUrl?.trim()?.takeIf { it.isNotEmpty() },
                isPrimaryEmergency = false,
                isFavorite = false,
                isUserCreated = false,
                notes = "Imported via link",
                contactSteps = draft.contactSteps.trim()
            )
        }
        helplineDao.insertAll(entities)
        return entities.size
    }

    suspend fun updateImportedCharity(existing: HelplineEntity, draft: ImportCharityDraft) {
        val county = UkCounty.fromCode(draft.countyCode)
        val updated = existing.copy(
            name = draft.name.trim(),
            organization = draft.organization.trim().ifEmpty { draft.name.trim() },
            phoneNumber = draft.phoneNumber.trim(),
            smsNumber = draft.smsNumber?.trim()?.takeIf { it.isNotEmpty() },
            smsKeyword = draft.smsKeyword?.trim()?.takeIf { it.isNotEmpty() },
            regionCode = county?.nation?.code ?: draft.regionCode,
            countyCode = county?.code,
            subRegion = county?.displayName ?: HelplineRegion.fromCode(draft.regionCode).displayName,
            serviceType = draft.serviceType.name,
            summary = draft.summary.trim().ifEmpty { existing.summary },
            whatToExpect = draft.whatToExpect.trim().ifEmpty { existing.whatToExpect },
            availability = draft.availability.trim().ifEmpty { existing.availability },
            languages = draft.languages.trim().ifEmpty { existing.languages },
            websiteUrl = draft.websiteUrl?.trim()?.takeIf { it.isNotEmpty() },
            contactSteps = draft.contactSteps.trim()
        )
        helplineDao.updateHelpline(updated)
    }

    suspend fun deleteImportedCharity(id: Long) {
        helplineDao.deleteImportedCharity(id)
    }

    companion object {
        const val CURRENT_SEED_VERSION = 8
    }
}
