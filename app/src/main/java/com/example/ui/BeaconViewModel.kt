package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.ApkUpdateDiagnostics
import com.example.data.ApkUpdateInstallEvents
import com.example.data.AppReleaseInfo
import com.example.data.AppUpdateCheckStatus
import com.example.data.AppUpdateClient
import com.example.data.CharityAvailabilityEvaluator
import com.example.data.CharityLinkImporter
import com.example.data.HelplineDatabase
import com.example.data.HelplineEntity
import com.example.data.HelplineRegion
import com.example.data.HelplineRepository
import com.example.data.ImportCharityDraft
import com.example.data.ImportSourceFormat
import com.example.data.InstallSessionEvent
import com.example.data.OpenStatusState
import com.example.data.PatrolThemeMode
import com.example.data.RegionPreferencesRepository
import com.example.data.ReleaseCheckException
import com.example.data.SafeguardingChecklistCatalog
import com.example.data.SafeguardingScenarioType
import com.example.data.SceneTriageFilter
import com.example.data.ServiceType
import com.example.data.ThermalQrMode
import com.example.data.UkCounty
import com.example.ui.components.ApkInstallUiState
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ImportLinkStep {
    data object Idle : ImportLinkStep
    data class Loading(val url: String) : ImportLinkStep
    data class Preview(
        val sourceUrl: String,
        val format: ImportSourceFormat,
        val drafts: List<ImportCharityDraft>
    ) : ImportLinkStep
    data class Error(val url: String, val message: String) : ImportLinkStep
}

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
    val savedHelplines: List<HelplineEntity> = emptyList(),
    val serviceCounts: Map<ServiceType, Int> = emptyMap(),
    val regionCounts: Map<HelplineRegion, Int> = emptyMap(),
    val countyCounts: Map<UkCounty, Int> = emptyMap(),
    val selectedHelplineDetail: HelplineEntity? = null,
    val showPersonalContactDialog: Boolean = false,
    val editingPersonalContact: HelplineEntity? = null,
    val showCountyPickerSheet: Boolean = false,
    val showImportLinkDialog: Boolean = false,
    val importLinkStep: ImportLinkStep = ImportLinkStep.Idle,
    val editingImportedCharity: HelplineEntity? = null,
    val openNowOnly: Boolean = false,
    val selectedSceneFilter: SceneTriageFilter? = null,
    val openStatuses: Map<Long, OpenStatusState> = emptyMap(),
    val openNowCount: Int = 0,
    val sceneTriageCounts: Map<SceneTriageFilter, Int> = emptyMap(),
    val handoffPackIds: List<Long> = emptyList(),
    val handoffPackItems: List<HelplineEntity> = emptyList(),
    val showHandoffPackSheet: Boolean = false,
    val updateRepoSlug: String = AppUpdateClient.DEFAULT_REPO_SLUG,
    val hasUpdateToken: Boolean = false,
    val lastUpdateCheckMs: Long = 0L,
    val dismissedReleaseTag: String? = null,
    val appUpdateStatus: AppUpdateCheckStatus = AppUpdateCheckStatus.Idle,
    val availableUpdateBanner: AppReleaseInfo? = null,
    val selectedReleaseForDialog: AppReleaseInfo? = null,
    val showUpdateRepoDialog: Boolean = false,
    val patrolThemeMode: PatrolThemeMode = PatrolThemeMode.SYSTEM,
    val thermalQrMode: ThermalQrMode = ThermalQrMode.NATIVE_QR,
    val showSafeguardingSheet: Boolean = false,
    val checkedChecklistIds: Set<String> = emptySet(),
    val apkInstallState: ApkInstallUiState = ApkInstallUiState.Idle
)

private data class FilterParams(
    val activeRegionCode: String,
    val activeCountyCode: String?,
    val showAllRegions: Boolean,
    val localCountyOnly: Boolean,
    val selectedServiceType: ServiceType?,
    val searchQuery: String,
    val openNowOnly: Boolean,
    val selectedSceneFilter: SceneTriageFilter?,
    val clockTick: Long
)

private data class CoreDialogState(
    val selectedDetailId: Long?,
    val showPersonalDialog: Boolean,
    val editingContact: HelplineEntity?,
    val showCountyPicker: Boolean
)

private data class DialogParams(
    val selectedDetailId: Long?,
    val showPersonalDialog: Boolean,
    val editingContact: HelplineEntity?,
    val showCountyPicker: Boolean,
    val showImportDialog: Boolean,
    val importStep: ImportLinkStep,
    val editingImported: HelplineEntity?,
    val handoffPackIds: List<Long>,
    val showHandoffPackSheet: Boolean
)

private data class UpdateUiSnapshot(
    val repoSlug: String,
    val hasUpdateToken: Boolean,
    val lastCheckMs: Long,
    val dismissedTag: String?,
    val status: AppUpdateCheckStatus,
    val selectedRelease: AppReleaseInfo?,
    val showRepoDialog: Boolean
)

class BeaconViewModel(application: Application) : AndroidViewModel(application) {
    private val database = HelplineDatabase.getInstance(application)
    private val prefs = RegionPreferencesRepository(application)
    private val repository = HelplineRepository(database.helplineDao(), prefs)

    private val showAllRegions = MutableStateFlow(true)
    private val localCountyOnly = MutableStateFlow(false)
    private val selectedServiceType = MutableStateFlow<ServiceType?>(null)
    private val searchQuery = MutableStateFlow("")
    private val openNowOnly = MutableStateFlow(false)
    private val selectedSceneFilter = MutableStateFlow<SceneTriageFilter?>(null)
    private val selectedDetailId = MutableStateFlow<Long?>(null)
    private val showPersonalDialog = MutableStateFlow(false)
    private val editingContact = MutableStateFlow<HelplineEntity?>(null)
    private val showCountyPicker = MutableStateFlow(false)
    private val showImportDialog = MutableStateFlow(false)
    private val importStep = MutableStateFlow<ImportLinkStep>(ImportLinkStep.Idle)
    private val editingImported = MutableStateFlow<HelplineEntity?>(null)
    private val handoffPackIds = MutableStateFlow<List<Long>>(emptyList())
    private val showHandoffPackSheet = MutableStateFlow(false)
    private val isSeeded = MutableStateFlow(false)
    private val appUpdateStatus = MutableStateFlow<AppUpdateCheckStatus>(AppUpdateCheckStatus.Idle)
    private val selectedReleaseForDialog = MutableStateFlow<AppReleaseInfo?>(null)
    private val showUpdateRepoDialog = MutableStateFlow(false)
    private data class PatrolToolsSnapshot(
        val themeMode: PatrolThemeMode,
        val thermalQrMode: ThermalQrMode,
        val showSafeguarding: Boolean,
        val checkedIds: Set<String>,
        val apkInstallState: ApkInstallUiState
    )

    private val showSafeguardingSheet = MutableStateFlow(false)
    private val checkedChecklistIds = MutableStateFlow<Set<String>>(emptySet())
    private val apkInstallState = MutableStateFlow<ApkInstallUiState>(ApkInstallUiState.Idle)
    private var apkDownloadJob: Job? = null
    private val minuteTicker = flow {
        while (true) {
            emit(System.currentTimeMillis() / 60_000L)
            delay(60_000L)
        }
    }

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeeded.value = true
            autoCheckForUpdatesIfEligible()
        }
        viewModelScope.launch {
            ApkUpdateInstallEvents.events.collect { event ->
                when (event) {
                    is InstallSessionEvent.PendingUserAction -> Unit
                    InstallSessionEvent.Success -> {
                        val release = when (val cur = apkInstallState.value) {
                            is ApkInstallUiState.Installing -> cur.release
                            is ApkInstallUiState.ReadyToInstall -> cur.release
                            else -> null
                        }
                        if (release != null) {
                            apkInstallState.value = ApkInstallUiState.Success(release)
                        }
                    }
                    is InstallSessionEvent.Failure -> {
                        when (val cur = apkInstallState.value) {
                            is ApkInstallUiState.Installing -> {
                                apkInstallState.value = ApkInstallUiState.Error(
                                    release = cur.release,
                                    message = event.friendlyMessage,
                                    report = cur.report
                                )
                            }
                            is ApkInstallUiState.ReadyToInstall -> {
                                apkInstallState.value = ApkInstallUiState.Error(
                                    release = cur.release,
                                    message = event.friendlyMessage,
                                    report = cur.report
                                )
                            }
                            else -> Unit
                        }
                    }
                }
            }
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

    private val triageFilterFlow = combine(
        openNowOnly,
        selectedSceneFilter,
        minuteTicker
    ) { openNow, scene, tick ->
        Triple(openNow, scene, tick)
    }

    private val filterFlow = combine(
        areaFilterFlow,
        selectedServiceType,
        searchQuery,
        triageFilterFlow
    ) { area, serviceType, query, triage ->
        FilterParams(
            activeRegionCode = area.first,
            activeCountyCode = area.second,
            showAllRegions = area.third.first,
            localCountyOnly = area.third.second,
            selectedServiceType = serviceType,
            searchQuery = query,
            openNowOnly = triage.first,
            selectedSceneFilter = triage.second,
            clockTick = triage.third
        )
    }

    private val coreDialogFlow = combine(
        selectedDetailId,
        showPersonalDialog,
        editingContact,
        showCountyPicker
    ) { detailId, showDialog, editing, countySheet ->
        CoreDialogState(detailId, showDialog, editing, countySheet)
    }

    private val importDialogFlow = combine(
        showImportDialog,
        importStep,
        editingImported,
        handoffPackIds,
        showHandoffPackSheet
    ) { showImport, step, editImported, packIds, showPack ->
        DialogParams(
            selectedDetailId = null,
            showPersonalDialog = false,
            editingContact = null,
            showCountyPicker = false,
            showImportDialog = showImport,
            importStep = step,
            editingImported = editImported,
            handoffPackIds = packIds,
            showHandoffPackSheet = showPack
        )
    }

    private val dialogFlow = combine(
        coreDialogFlow,
        importDialogFlow
    ) { core, packImport ->
        packImport.copy(
            selectedDetailId = core.selectedDetailId,
            showPersonalDialog = core.showPersonalDialog,
            editingContact = core.editingContact,
            showCountyPicker = core.showCountyPicker
        )
    }

    private val repoAndTokenFlow = combine(
        prefs.updateRepoSlug,
        prefs.updateAccessToken
    ) { slug, token ->
        slug to !token.isNullOrBlank()
    }

    private val updateSnapshotFlow = combine(
        repoAndTokenFlow,
        prefs.lastUpdateCheckMs,
        prefs.dismissedReleaseTag,
        appUpdateStatus,
        combine(selectedReleaseForDialog, showUpdateRepoDialog) { sel, showRepo -> sel to showRepo }
    ) { repoPair, lastCheckMs, dismissedTag, status, dialogPair ->
        UpdateUiSnapshot(
            repoSlug = repoPair.first,
            hasUpdateToken = repoPair.second,
            lastCheckMs = lastCheckMs,
            dismissedTag = dismissedTag,
            status = status,
            selectedRelease = dialogPair.first,
            showRepoDialog = dialogPair.second
        )
    }

    private val coreInputsFlow = combine(
        repository.allHelplines,
        repository.savedHelplines,
        filterFlow,
        dialogFlow
    ) { allItems, savedItems, filter, dialog ->
        Triple(allItems to savedItems, filter, dialog)
    }

    private val patrolToolsFlow = combine(
        prefs.patrolThemeMode,
        prefs.thermalQrMode,
        showSafeguardingSheet,
        checkedChecklistIds,
        apkInstallState
    ) { themeMode, qrMode, showChecklists, checkedIds, installState ->
        PatrolToolsSnapshot(
            themeMode = themeMode,
            thermalQrMode = qrMode,
            showSafeguarding = showChecklists,
            checkedIds = checkedIds,
            apkInstallState = installState
        )
    }

    val uiState: StateFlow<BeaconUiState> = combine(
        coreInputsFlow,
        isSeeded,
        updateSnapshotFlow,
        patrolToolsFlow
    ) { core, seeded, updateInfo, patrolTools ->
        val allItems = core.first.first
        val savedItems = core.first.second
        val filter = core.second
        val dialog = core.third
        val activeRegion = HelplineRegion.fromCode(filter.activeRegionCode)
        val activeCounty = UkCounty.fromCode(filter.activeCountyCode)
        val query = filter.searchQuery.trim().lowercase()

        val ukCalendar = CharityAvailabilityEvaluator.currentUkCalendar()
        val openStatuses = allItems.associate { item ->
            item.id to CharityAvailabilityEvaluator.evaluate(item.availability, ukCalendar)
        }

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

        val openNowCount = regionScoped.count { openStatuses[it.id]?.isCurrentlyOpen == true }

        val sceneTriageCounts = SceneTriageFilter.entries.associateWith { sceneFilter ->
            regionScoped.count { item ->
                val status = openStatuses[item.id]
                    ?: CharityAvailabilityEvaluator.evaluate(item.availability, ukCalendar)
                sceneFilter.matches(item, status)
            }
        }

        val triageScoped = regionScoped.filter { item ->
            val status = openStatuses[item.id] ?: CharityAvailabilityEvaluator.evaluate(item.availability, ukCalendar)
            val passesOpenNow = !filter.openNowOnly || status.isCurrentlyOpen
            val passesScene = filter.selectedSceneFilter == null || filter.selectedSceneFilter.matches(item, status)
            passesOpenNow && passesScene
        }

        val serviceCounts = ServiceType.directoryFilterTypes.associateWith { type ->
            triageScoped.count { it.type == type }
        }

        val filtered = triageScoped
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

        val regionCounts = HelplineRegion.entries.associateWith { region ->
            allItems.count { it.regionCode == region.code && !it.isUserCreated }
        }

        val countyCounts = UkCounty.entries.associateWith { county ->
            allItems.count { it.countyCode == county.code && !it.isUserCreated }
        }

        val detailItem = dialog.selectedDetailId?.let { id ->
            allItems.firstOrNull { it.id == id }
        }

        val itemsById = allItems.associateBy { it.id }
        val packItems = dialog.handoffPackIds.mapNotNull { itemsById[it] }

        val updateStatus = updateInfo.status
        val bannerRelease = (updateStatus as? AppUpdateCheckStatus.UpdateAvailable)
            ?.release
            ?.takeIf { it.tagName != updateInfo.dismissedTag }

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
            savedHelplines = savedItems,
            serviceCounts = serviceCounts,
            regionCounts = regionCounts,
            countyCounts = countyCounts,
            selectedHelplineDetail = detailItem,
            showPersonalContactDialog = dialog.showPersonalDialog,
            editingPersonalContact = dialog.editingContact,
            showCountyPickerSheet = dialog.showCountyPicker,
            showImportLinkDialog = dialog.showImportDialog,
            importLinkStep = dialog.importStep,
            editingImportedCharity = dialog.editingImported,
            openNowOnly = filter.openNowOnly,
            selectedSceneFilter = filter.selectedSceneFilter,
            openStatuses = openStatuses,
            openNowCount = openNowCount,
            sceneTriageCounts = sceneTriageCounts,
            handoffPackIds = packItems.map { it.id },
            handoffPackItems = packItems,
            showHandoffPackSheet = dialog.showHandoffPackSheet,
            updateRepoSlug = updateInfo.repoSlug,
            hasUpdateToken = updateInfo.hasUpdateToken,
            lastUpdateCheckMs = updateInfo.lastCheckMs,
            dismissedReleaseTag = updateInfo.dismissedTag,
            appUpdateStatus = updateStatus,
            availableUpdateBanner = bannerRelease,
            selectedReleaseForDialog = updateInfo.selectedRelease,
            showUpdateRepoDialog = updateInfo.showRepoDialog,
            patrolThemeMode = patrolTools.themeMode,
            thermalQrMode = patrolTools.thermalQrMode,
            showSafeguardingSheet = patrolTools.showSafeguarding,
            checkedChecklistIds = patrolTools.checkedIds,
            apkInstallState = patrolTools.apkInstallState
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

    fun toggleOpenNowOnly() {
        openNowOnly.value = !openNowOnly.value
    }

    fun selectSceneFilter(filter: SceneTriageFilter?) {
        selectedSceneFilter.value = if (selectedSceneFilter.value == filter) null else filter
    }

    fun applySceneTriageFilter(filter: SceneTriageFilter) {
        searchQuery.value = ""
        openNowOnly.value = false
        selectedServiceType.value = null
        selectedSceneFilter.value = filter
    }

    fun resetAllDirectoryFilters() {
        searchQuery.value = ""
        selectedServiceType.value = null
        openNowOnly.value = false
        selectedSceneFilter.value = null
        setShowAllRegions(true)
    }

    /** Returns true if added, false if removed or cap reached (returns null if cap reached). */
    fun toggleHandoffPackItem(helpline: HelplineEntity): Boolean? {
        val current = handoffPackIds.value
        return if (helpline.id in current) {
            handoffPackIds.value = current - helpline.id
            false
        } else if (current.size >= MAX_HANDOFF_PACK_SIZE) {
            null
        } else {
            handoffPackIds.value = current + helpline.id
            true
        }
    }

    fun removeFromHandoffPack(id: Long) {
        handoffPackIds.value = handoffPackIds.value - id
    }

    fun clearHandoffPack() {
        handoffPackIds.value = emptyList()
        showHandoffPackSheet.value = false
    }

    fun openHandoffPackSheet() {
        showHandoffPackSheet.value = true
    }

    fun closeHandoffPackSheet() {
        showHandoffPackSheet.value = false
    }

    companion object {
        const val MAX_HANDOFF_PACK_SIZE = 6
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
        notes: String,
        contactSteps: String = ""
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
                notes = notes,
                contactSteps = contactSteps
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

    fun openImportLinkDialog() {
        importStep.value = ImportLinkStep.Idle
        showImportDialog.value = true
    }

    fun closeImportLinkDialog() {
        showImportDialog.value = false
        importStep.value = ImportLinkStep.Idle
    }

    fun resetImportPreviewToUrl() {
        val currentUrl = when (val step = importStep.value) {
            is ImportLinkStep.Preview -> step.sourceUrl
            is ImportLinkStep.Error -> step.url
            else -> ""
        }
        importStep.value = if (currentUrl.isNotBlank()) {
            ImportLinkStep.Error(currentUrl, "Edit or paste a different link to try again.")
        } else {
            ImportLinkStep.Idle
        }
    }

    fun fetchImportLink(rawUrl: String) {
        val trimmed = rawUrl.trim()
        importStep.value = ImportLinkStep.Loading(trimmed)
        viewModelScope.launch {
            val existing = uiState.value.allHelplines
            runCatching {
                CharityLinkImporter.fetchAndParse(trimmed, existing)
            }.onSuccess { result ->
                importStep.value = ImportLinkStep.Preview(
                    sourceUrl = result.sourceUrl,
                    format = result.format,
                    drafts = result.drafts
                )
            }.onFailure { error ->
                val message = error.message?.takeIf { it.isNotBlank() }
                    ?: "Could not reach that link. Check your internet connection or try a JSON/CSV/website link."
                importStep.value = ImportLinkStep.Error(trimmed, message)
            }
        }
    }

    fun startManualImportEntry(rawUrl: String) {
        val cleanUrl = runCatching { CharityLinkImporter.normalizeAndRewriteUrl(rawUrl) }
            .getOrDefault(rawUrl.trim())
        val activeState = uiState.value
        val draft = ImportCharityDraft(
            name = "",
            organization = "",
            phoneNumber = "",
            websiteUrl = cleanUrl.ifBlank { null },
            regionCode = activeState.activeRegion.code,
            countyCode = activeState.activeCounty?.code
        )
        importStep.value = ImportLinkStep.Preview(
            sourceUrl = cleanUrl,
            format = ImportSourceFormat.WEBPAGE,
            drafts = listOf(draft)
        )
    }

    fun updateImportDraft(draftId: String, updater: (ImportCharityDraft) -> ImportCharityDraft) {
        val current = importStep.value as? ImportLinkStep.Preview ?: return
        val existing = uiState.value.allHelplines
        val updatedList = current.drafts.map { draft ->
            if (draft.draftId == draftId) updater(draft) else draft
        }
        importStep.value = current.copy(
            drafts = CharityLinkImporter.markDuplicates(updatedList, existing)
        )
    }

    fun toggleAllImportDrafts(selected: Boolean) {
        val current = importStep.value as? ImportLinkStep.Preview ?: return
        importStep.value = current.copy(
            drafts = current.drafts.map { it.copy(selected = selected) }
        )
    }

    fun saveImportedDrafts(onComplete: (Int) -> Unit) {
        val current = importStep.value as? ImportLinkStep.Preview ?: return
        viewModelScope.launch {
            val count = repository.importCharities(current.drafts)
            showImportDialog.value = false
            importStep.value = ImportLinkStep.Idle
            onComplete(count)
        }
    }

    fun openEditImportedCharity(helpline: HelplineEntity) {
        editingImported.value = helpline
    }

    fun closeEditImportedCharity() {
        editingImported.value = null
    }

    fun saveEditedImportedCharity(draft: ImportCharityDraft, onComplete: () -> Unit) {
        val existing = editingImported.value ?: return
        viewModelScope.launch {
            repository.updateImportedCharity(existing, draft)
            editingImported.value = null
            onComplete()
        }
    }

    fun deleteImportedCharity(helpline: HelplineEntity) {
        viewModelScope.launch {
            repository.deleteImportedCharity(helpline.id)
            if (selectedDetailId.value == helpline.id) {
                selectedDetailId.value = null
            }
        }
    }

    private suspend fun autoCheckForUpdatesIfEligible() {
        if (!AppUpdateClient.isNetworkAvailable(getApplication())) return
        val lastCheck = prefs.lastUpdateCheckMs.first()
        val now = System.currentTimeMillis()
        if (now - lastCheck < AppUpdateClient.AUTO_CHECK_COOLDOWN_MS) return
        val repoSlug = prefs.updateRepoSlug.first()
        val token = prefs.updateAccessToken.first()
        performUpdateCheck(repoSlug = repoSlug, accessToken = token, isManual = false)
    }

    fun checkForAppUpdatesManual() {
        viewModelScope.launch {
            val repoSlug = prefs.updateRepoSlug.first()
            val token = prefs.updateAccessToken.first()
            performUpdateCheck(repoSlug = repoSlug, accessToken = token, isManual = true)
        }
    }

    private suspend fun performUpdateCheck(
        repoSlug: String,
        accessToken: String?,
        isManual: Boolean
    ) {
        if (isManual) {
            appUpdateStatus.value = AppUpdateCheckStatus.Checking
        }
        runCatching {
            AppUpdateClient.fetchLatestRelease(repoSlug, accessToken)
        }.onSuccess { release ->
            val now = System.currentTimeMillis()
            prefs.setLastUpdateCheckMs(now)
            val isNewer = AppUpdateClient.isRemoteReleaseNewer(
                remote = release,
                currentVersionCode = BuildConfig.VERSION_CODE,
                currentVersionName = BuildConfig.VERSION_NAME
            )
            if (isNewer) {
                val dismissedTag = prefs.dismissedReleaseTag.first()
                if (dismissedTag != null && dismissedTag != release.tagName) {
                    prefs.setDismissedReleaseTag(null)
                }
                appUpdateStatus.value = AppUpdateCheckStatus.UpdateAvailable(
                    release = release,
                    checkedAtMs = now
                )
            } else {
                appUpdateStatus.value = AppUpdateCheckStatus.UpToDate(
                    checkedAtMs = now,
                    latestTag = release.tagName
                )
            }
        }.onFailure { error ->
            if (!isManual) return@onFailure
            val releaseEx = error as? ReleaseCheckException
            appUpdateStatus.value = AppUpdateCheckStatus.Error(
                message = error.message ?: "Could not check GitHub Releases right now.",
                isOffline = releaseEx?.isOffline == true,
                isPrivateOrAuthError = releaseEx?.isPrivateOrAuthError == true
            )
        }
    }

    fun dismissUpdateBanner() {
        val current = (appUpdateStatus.value as? AppUpdateCheckStatus.UpdateAvailable)?.release ?: return
        viewModelScope.launch {
            prefs.setDismissedReleaseTag(current.tagName)
        }
    }

    fun openUpdateReleaseDialog(release: AppReleaseInfo) {
        selectedReleaseForDialog.value = release
    }

    fun closeUpdateReleaseDialog() {
        selectedReleaseForDialog.value = null
    }

    fun openUpdateRepoDialog() {
        showUpdateRepoDialog.value = true
    }

    fun closeUpdateRepoDialog() {
        showUpdateRepoDialog.value = false
    }

    fun saveUpdateSource(slug: String, newTokenInput: String?, clearExistingToken: Boolean) {
        viewModelScope.launch {
            prefs.setUpdateRepoSlug(slug)
            when {
                clearExistingToken -> prefs.setUpdateAccessToken(null)
                !newTokenInput.isNullOrBlank() -> prefs.setUpdateAccessToken(newTokenInput)
            }
            showUpdateRepoDialog.value = false
            checkForAppUpdatesManual()
        }
    }

    fun clearUpdateAccessToken() {
        viewModelScope.launch {
            prefs.setUpdateAccessToken(null)
            checkForAppUpdatesManual()
        }
    }

    fun resetUpdateRepoSlug() {
        viewModelScope.launch {
            prefs.resetUpdateRepoSlug()
            showUpdateRepoDialog.value = false
            checkForAppUpdatesManual()
        }
    }

    fun setPatrolThemeMode(mode: PatrolThemeMode) {
        viewModelScope.launch {
            prefs.setPatrolThemeMode(mode)
        }
    }

    fun setThermalQrMode(mode: ThermalQrMode) {
        viewModelScope.launch {
            prefs.setThermalQrMode(mode)
        }
    }

    fun openSafeguardingSheet() {
        showSafeguardingSheet.value = true
    }

    fun closeSafeguardingSheet() {
        showSafeguardingSheet.value = false
    }

    fun toggleChecklistItem(itemId: String) {
        val current = checkedChecklistIds.value
        checkedChecklistIds.value = if (itemId in current) {
            current - itemId
        } else {
            current + itemId
        }
    }

    fun resetChecklistScenario(scenario: SafeguardingScenarioType) {
        val idsToClear = SafeguardingChecklistCatalog.itemsForScenario(scenario).map { it.id }.toSet()
        checkedChecklistIds.value = checkedChecklistIds.value - idsToClear
    }

    fun applySafeguardingDirectoryFilter(scenario: SafeguardingScenarioType) {
        searchQuery.value = ""
        openNowOnly.value = false
        selectedSceneFilter.value = scenario.targetSceneFilter
        selectedServiceType.value = scenario.targetServiceType
        showSafeguardingSheet.value = false
    }

    fun startInAppUpdate(release: AppReleaseInfo) {
        selectedReleaseForDialog.value = null
        apkDownloadJob?.cancel()
        apkInstallState.value = ApkInstallUiState.Downloading(
            release = release,
            bytesDownloaded = 0L,
            totalBytes = -1L
        )
        apkDownloadJob = viewModelScope.launch {
            val app = getApplication<Application>()
            val token = prefs.updateAccessToken.first()
            var lastProgressEmitMs = 0L
            runCatching {
                val apkFile = AppUpdateClient.downloadApkToFile(
                    release = release,
                    destinationDir = File(app.cacheDir, "updates"),
                    accessToken = token,
                    onProgress = { downloaded, total ->
                        val now = System.currentTimeMillis()
                        if (downloaded == total || now - lastProgressEmitMs >= 100L) {
                            lastProgressEmitMs = now
                            apkInstallState.value = ApkInstallUiState.Downloading(
                                release = release,
                                bytesDownloaded = downloaded,
                                totalBytes = total
                            )
                        }
                    }
                )
                ApkUpdateDiagnostics.inspectDownloadedApk(app, apkFile)
            }.onSuccess { report ->
                apkInstallState.value = ApkInstallUiState.ReadyToInstall(
                    release = release,
                    report = report
                )
            }.onFailure { err ->
                if (err is CancellationException) throw err
                apkInstallState.value = ApkInstallUiState.Error(
                    release = release,
                    message = err.message ?: "Could not download the APK update."
                )
            }
        }
    }

    fun refreshInstallerPermissions() {
        val app = getApplication<Application>()
        val allowed = ApkUpdateDiagnostics.canRequestPackageInstalls(app)
        when (val cur = apkInstallState.value) {
            is ApkInstallUiState.ReadyToInstall -> {
                if (cur.report.canRequestPackageInstalls != allowed) {
                    apkInstallState.value = cur.copy(
                        report = cur.report.copy(canRequestPackageInstalls = allowed)
                    )
                }
            }
            is ApkInstallUiState.Error -> {
                val report = cur.report ?: return
                if (report.canRequestPackageInstalls != allowed) {
                    apkInstallState.value = cur.copy(
                        report = report.copy(canRequestPackageInstalls = allowed)
                    )
                }
            }
            else -> Unit
        }
    }

    fun installDownloadedApk() {
        val (release, report) = when (val cur = apkInstallState.value) {
            is ApkInstallUiState.ReadyToInstall -> cur.release to cur.report
            is ApkInstallUiState.Error -> {
                val r = cur.report ?: return
                cur.release to r
            }
            else -> return
        }
        val app = getApplication<Application>()
        apkInstallState.value = ApkInstallUiState.Installing(release = release, report = report)
        viewModelScope.launch {
            val result = ApkUpdateDiagnostics.startPackageInstallerSession(
                context = app,
                apkFile = File(report.apkFilePath)
            )
            result.onFailure { err ->
                apkInstallState.value = ApkInstallUiState.Error(
                    release = release,
                    message = err.message ?: "Failed to launch Android PackageInstaller.",
                    report = report
                )
            }
        }
    }

    fun saveCachedApkToDownloads() {
        val current = apkInstallState.value
        val (release, report) = when (current) {
            is ApkInstallUiState.ReadyToInstall -> current.release to current.report
            is ApkInstallUiState.Error -> {
                val r = current.report ?: return
                current.release to r
            }
            else -> return
        }
        val app = getApplication<Application>()
        val safeTag = release.tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val fileName = "PocketBeacon-$safeTag.apk"
        viewModelScope.launch {
            val result = ApkUpdateDiagnostics.saveApkToPublicDownloads(
                context = app,
                cachedApkFile = File(report.apkFilePath),
                displayFileName = fileName
            )
            val notice = result.fold(
                onSuccess = { msg -> msg },
                onFailure = { err -> "Could not save to Downloads: ${err.message ?: "storage error"}" }
            )
            when (val cur = apkInstallState.value) {
                is ApkInstallUiState.ReadyToInstall -> apkInstallState.value = cur.copy(infoNotice = notice)
                is ApkInstallUiState.Error -> apkInstallState.value = cur.copy(infoNotice = notice)
                else -> Unit
            }
        }
    }

    fun buildPersonalAndSavedBackupText(): String {
        val snapshot = uiState.value
        val customAndImported = snapshot.allHelplines.filter { it.isUserCreated || it.isImported }
        val pinnedSeeded = snapshot.savedHelplines.filter { !it.isUserCreated && !it.isImported }
        return buildString {
            appendLine("PocketBeacon Saved & Personal Backup")
            appendLine("====================================")
            if (customAndImported.isNotEmpty()) {
                appendLine()
                appendLine("Personal & Imported Charities (${customAndImported.size}):")
                customAndImported.forEach { item ->
                    appendLine("• ${item.name} — ${item.phoneNumber}")
                    if (!item.smsNumber.isNullOrBlank()) {
                        appendLine("  SMS: ${item.smsKeyword?.let { "$it to " } ?: ""}${item.smsNumber}")
                    }
                    if (!item.websiteUrl.isNullOrBlank()) {
                        appendLine("  Web: ${item.websiteUrl}")
                    }
                    if (item.summary.isNotBlank()) {
                        appendLine("  Notes: ${item.summary}")
                    }
                }
            }
            if (pinnedSeeded.isNotEmpty()) {
                appendLine()
                appendLine("Pinned UK Helplines (${pinnedSeeded.size}):")
                pinnedSeeded.forEach { item ->
                    appendLine("• ${item.name} (${item.phoneNumber})")
                }
            }
            if (customAndImported.isEmpty() && pinnedSeeded.isEmpty()) {
                appendLine()
                appendLine("No pinned or personal contacts saved yet.")
            }
        }.trim()
    }

    fun dismissInAppUpdater() {
        apkDownloadJob?.cancel()
        apkDownloadJob = null
        apkInstallState.value = ApkInstallUiState.Idle
    }
}
