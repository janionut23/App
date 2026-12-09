package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HelplineDatabase
import com.example.data.HelplineEntity
import com.example.data.HelplineRegion
import com.example.data.HelplineRepository
import com.example.data.RegionPreferencesRepository
import com.example.data.ServiceType
import com.example.data.UkCounty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BeaconUiState(
    val isLoading: Boolean = true,
    val activeRegion: HelplineRegion = HelplineRegion.UK_WIDE,
    val activeCounty: UkCounty? = null,
    val showAllRegions: Boolean = true,
    val localCountyOnly: Boolean = false,
    val selectedServiceType: ServiceType? = null,
    val searchQuery: String = "",
    val allHelplines: List<HelplineEntity> = emptyList(),
    val filteredHelplines: List<HelplineEntity> = emptyList(),
    val quickSosHelplines: List<HelplineEntity> = emptyList(),
    val savedHelplines: List<HelplineEntity> = emptyList(),
    val serviceCounts: Map<ServiceType, Int> = emptyMap(),
    val regionCounts: Map<HelplineRegion, Int> = emptyMap(),
    val countyCounts: Map<UkCounty, Int> = emptyMap(),
    val selectedHelplineDetail: HelplineEntity? = null,
    val showPersonalContactDialog: Boolean = false,
    val editingPersonalContact: HelplineEntity? = null,
    val showCountyPickerSheet: Boolean = false
)

private data class FilterParams(
    val activeRegionCode: String,
    val activeCountyCode: String?,
    val showAllRegions: Boolean,
    val localCountyOnly: Boolean,
    val selectedServiceType: ServiceType?,
    val searchQuery: String
)

private data class DialogParams(
    val selectedDetailId: Long?,
    val showPersonalDialog: Boolean,
    val editingContact: HelplineEntity?,
    val showCountyPicker: Boolean
)

class BeaconViewModel(application: Application) : AndroidViewModel(application) {
    private val database = HelplineDatabase.getInstance(application)
    private val prefs = RegionPreferencesRepository(application)
    private val repository = HelplineRepository(database.helplineDao(), prefs)

    private val showAllRegions = MutableStateFlow(true)
    private val localCountyOnly = MutableStateFlow(false)
    private val selectedServiceType = MutableStateFlow<ServiceType?>(null)
    private val searchQuery = MutableStateFlow("")
    private val selectedDetailId = MutableStateFlow<Long?>(null)
    private val showPersonalDialog = MutableStateFlow(false)
    private val editingContact = MutableStateFlow<HelplineEntity?>(null)
    private val showCountyPicker = MutableStateFlow(false)
    private val isSeeded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeeded.value = true
        }
    }

    private val areaFilterFlow = combine(
        repository.activeRegionCode,
        repository.activeCountyCode,
        showAllRegions,
        localCountyOnly
    ) { regionCode, countyCode, allRegions, localOnly ->
        Triple(regionCode, countyCode, allRegions to localOnly)
    }

    private val filterFlow = combine(
        areaFilterFlow,
        selectedServiceType,
        searchQuery
    ) { area, serviceType, query ->
        FilterParams(
            activeRegionCode = area.first,
            activeCountyCode = area.second,
            showAllRegions = area.third.first,
            localCountyOnly = area.third.second,
            selectedServiceType = serviceType,
            searchQuery = query
        )
    }

    private val dialogFlow = combine(
        selectedDetailId,
        showPersonalDialog,
        editingContact,
        showCountyPicker
    ) { detailId, showDialog, editing, countySheet ->
        DialogParams(detailId, showDialog, editing, countySheet)
    }

    val uiState: StateFlow<BeaconUiState> = combine(
        repository.allHelplines,
        repository.savedHelplines,
        filterFlow,
        dialogFlow,
        isSeeded
    ) { allItems, savedItems, filter, dialog, seeded ->
        val activeRegion = HelplineRegion.fromCode(filter.activeRegionCode)
        val activeCounty = UkCounty.fromCode(filter.activeCountyCode)
        val query = filter.searchQuery.trim().lowercase()

        val regionScoped = when {
            activeCounty != null && !filter.showAllRegions -> {
                if (filter.localCountyOnly) {
                    allItems.filter { it.countyCode == activeCounty.code || it.isUserCreated }
                } else {
                    allItems.filter { item ->
                        item.countyCode == activeCounty.code ||
                            (item.countyCode == null && item.regionCode == activeCounty.nation.code) ||
                            (item.countyCode == null && item.regionCode == HelplineRegion.UK_WIDE.code) ||
                            item.isUserCreated
                    }
                }
            }
            filter.showAllRegions -> allItems
            activeRegion == HelplineRegion.UK_WIDE -> allItems.filter {
                (it.regionCode == HelplineRegion.UK_WIDE.code && it.countyCode == null) || it.isUserCreated
            }
            else -> allItems.filter {
                it.regionCode == activeRegion.code ||
                    (it.regionCode == HelplineRegion.UK_WIDE.code && it.countyCode == null) ||
                    it.isUserCreated
            }
        }

        val serviceCounts = ServiceType.directoryFilterTypes.associateWith { type ->
            regionScoped.count { it.type == type }
        }

        val filtered = regionScoped
            .filter { item ->
                filter.selectedServiceType == null || item.type == filter.selectedServiceType
            }
            .filter { item ->
                if (query.isEmpty()) true
                else {
                    item.name.lowercase().contains(query) ||
                        item.organization.lowercase().contains(query) ||
                        item.phoneNumber.lowercase().contains(query) ||
                        item.summary.lowercase().contains(query) ||
                        item.region.displayName.lowercase().contains(query) ||
                        (item.county?.displayName?.lowercase()?.contains(query) == true) ||
                        item.type.label.lowercase().contains(query) ||
                        item.subRegion.lowercase().contains(query)
                }
            }
            .sortedWith(
                compareBy<HelplineEntity> { !it.isPrimaryEmergency }
                    .thenBy { activeCounty == null || it.countyCode != activeCounty.code }
                    .thenBy { !filter.showAllRegions && activeRegion != HelplineRegion.UK_WIDE && it.regionCode != activeRegion.code }
                    .thenBy { it.type.urgencyOrder }
                    .thenBy { it.name }
            )

        val quickSos = allItems
            .filter { it.isPrimaryEmergency }
            .sortedBy { it.phoneNumber != "999" }

        val regionCounts = HelplineRegion.entries.associateWith { region ->
            allItems.count { it.regionCode == region.code && !it.isUserCreated }
        }

        val countyCounts = UkCounty.entries.associateWith { county ->
            allItems.count { it.countyCode == county.code && !it.isUserCreated }
        }

        val detailItem = dialog.selectedDetailId?.let { id ->
            allItems.firstOrNull { it.id == id }
        }

        BeaconUiState(
            isLoading = !seeded && allItems.isEmpty(),
            activeRegion = activeRegion,
            activeCounty = activeCounty,
            showAllRegions = filter.showAllRegions,
            localCountyOnly = filter.localCountyOnly,
            selectedServiceType = filter.selectedServiceType,
            searchQuery = filter.searchQuery,
            allHelplines = allItems,
            filteredHelplines = filtered,
            quickSosHelplines = quickSos,
            savedHelplines = savedItems,
            serviceCounts = serviceCounts,
            regionCounts = regionCounts,
            countyCounts = countyCounts,
            selectedHelplineDetail = detailItem,
            showPersonalContactDialog = dialog.showPersonalDialog,
            editingPersonalContact = dialog.editingContact,
            showCountyPickerSheet = dialog.showCountyPicker
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BeaconUiState()
    )

    fun selectRegion(region: HelplineRegion, switchToRegionOnly: Boolean = true) {
        viewModelScope.launch {
            repository.setActiveRegion(region.code)
            if (region == HelplineRegion.UK_WIDE || (stateCountyNationMismatch(region))) {
                repository.setActiveCounty(null)
                localCountyOnly.value = false
            }
            if (switchToRegionOnly) {
                showAllRegions.value = false
            }
        }
    }

    private fun stateCountyNationMismatch(region: HelplineRegion): Boolean {
        val currentCounty = uiState.value.activeCounty ?: return false
        return currentCounty.nation != region
    }

    fun selectCounty(county: UkCounty?) {
        viewModelScope.launch {
            repository.setActiveCounty(county?.code)
            if (county != null) {
                showAllRegions.value = false
            } else {
                localCountyOnly.value = false
            }
            showCountyPicker.value = false
        }
    }

    fun setLocalCountyOnly(localOnly: Boolean) {
        localCountyOnly.value = localOnly
    }

    fun setShowAllRegions(all: Boolean) {
        showAllRegions.value = all
        if (all) {
            localCountyOnly.value = false
            viewModelScope.launch {
                repository.setActiveCounty(null)
            }
        }
    }

    fun openCountyPicker() {
        showCountyPicker.value = true
    }

    fun closeCountyPicker() {
        showCountyPicker.value = false
    }

    fun selectServiceType(serviceType: ServiceType?) {
        selectedServiceType.value = serviceType
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleFavorite(helpline: HelplineEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(helpline.id, helpline.isFavorite)
        }
    }

    fun openDetail(helpline: HelplineEntity) {
        selectedDetailId.value = helpline.id
    }

    fun closeDetail() {
        selectedDetailId.value = null
    }

    fun openAddPersonalContact() {
        editingContact.value = null
        showPersonalDialog.value = true
    }

    fun openEditPersonalContact(helpline: HelplineEntity) {
        editingContact.value = helpline
        showPersonalDialog.value = true
    }

    fun closePersonalContactDialog() {
        showPersonalDialog.value = false
        editingContact.value = null
    }

    fun savePersonalContact(
        name: String,
        relationshipOrOrg: String,
        phoneNumber: String,
        regionCode: String,
        countyCode: String?,
        serviceType: ServiceType,
        notes: String
    ) {
        viewModelScope.launch {
            repository.savePersonalContact(
                existingId = editingContact.value?.id,
                name = name,
                relationshipOrOrg = relationshipOrOrg,
                phoneNumber = phoneNumber,
                regionCode = regionCode,
                countyCode = countyCode,
                serviceType = serviceType,
                notes = notes
            )
            showPersonalDialog.value = false
            editingContact.value = null
        }
    }

    fun deletePersonalContact(helpline: HelplineEntity) {
        viewModelScope.launch {
            repository.deletePersonalContact(helpline.id)
            if (selectedDetailId.value == helpline.id) {
                selectedDetailId.value = null
            }
        }
    }
}
