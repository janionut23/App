package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.PlaylistAddCheck
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalPhone
import androidx.compose.material.icons.outlined.LocalPolice
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalPhone
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ApkUpdateDiagnostics
import com.example.data.ApkUpdateInstallEvents
import com.example.data.AppReleaseInfo
import com.example.data.AppUpdateCheckStatus
import com.example.data.HelplineEntity
import com.example.data.InstallSessionEvent
import com.example.data.PatrolThemeMode
import com.example.ui.BeaconViewModel
import com.example.ui.components.ApkInstallUiState
import com.example.ui.components.AppReleaseNotesDialog
import com.example.ui.components.CountyPickerSheet
import com.example.ui.components.EditImportedCharityDialog
import com.example.ui.components.HandoffPackSheet
import com.example.ui.components.HelplineDetailSheet
import com.example.ui.components.ImportCharityLinkDialog
import com.example.ui.components.InAppUpdateInstallerSheet
import com.example.ui.components.PersonalContactDialog
import com.example.ui.components.SafeguardingChecklistSheet
import com.example.ui.components.UpdateRepoConfigDialog
import com.example.ui.components.copyPhoneToClipboard
import com.example.ui.components.dialPhoneNumber
import com.example.ui.components.openExternalWebsite
import com.example.ui.components.sendSmsMessage
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.InfoScreen
import com.example.ui.screens.PatrolHubScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.BeaconLineTheme
import kotlinx.coroutines.launch

private object Routes {
    const val DIRECTORY = "directory"
    const val PATROL_HUB = "patrol_hub"
    const val SAVED = "saved"
    const val INFO = "info"
}

private data class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    TopDestination(
        route = Routes.DIRECTORY,
        labelRes = R.string.nav_directory,
        selectedIcon = Icons.Rounded.LocalPhone,
        unselectedIcon = Icons.Outlined.LocalPhone,
        testTag = "nav_directory"
    ),
    TopDestination(
        route = Routes.PATROL_HUB,
        labelRes = R.string.nav_patrol_hub,
        selectedIcon = Icons.Rounded.LocalPolice,
        unselectedIcon = Icons.Outlined.LocalPolice,
        testTag = "nav_patrol_hub"
    ),
    TopDestination(
        route = Routes.SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_saved"
    ),
    TopDestination(
        route = Routes.INFO,
        labelRes = R.string.nav_info,
        selectedIcon = Icons.Rounded.Info,
        unselectedIcon = Icons.Outlined.Info,
        testTag = "nav_info"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: BeaconViewModel = viewModel()
            val appState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isNightPatrolActive = when (appState.patrolThemeMode) {
                PatrolThemeMode.DARK -> true
                PatrolThemeMode.LIGHT -> false
                PatrolThemeMode.SYSTEM -> systemDark
            }

            DisposableEffect(isNightPatrolActive) {
                enableEdgeToEdge(
                    statusBarStyle = if (isNightPatrolActive) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isNightPatrolActive) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
                onDispose {}
            }

            BeaconLineTheme(darkTheme = isNightPatrolActive) {
                BeaconLineApp(
                    viewModel = mainViewModel,
                    isNightPatrolActive = isNightPatrolActive
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeaconLineApp(
    viewModel: BeaconViewModel = viewModel(),
    isNightPatrolActive: Boolean = isSystemInDarkTheme()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshInstallerPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        ApkUpdateInstallEvents.events.collect { event ->
            if (event is InstallSessionEvent.PendingUserAction) {
                runCatching {
                    val launchIntent = Intent(event.confirmIntent).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(launchIntent)
                }.onFailure {
                    scope.launch {
                        snackbarHostState.showSnackbar("Could not open Android install prompt.")
                    }
                }
            }
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun triggerDial(label: String, phoneNumber: String) {
        val ok = dialPhoneNumber(context, phoneNumber)
        if (!ok) {
            scope.launch {
                snackbarHostState.showSnackbar("No dialer app available for $label ($phoneNumber)")
            }
        }
    }

    fun triggerSms(label: String, smsNumber: String, keyword: String?) {
        val ok = sendSmsMessage(context, smsNumber, keyword)
        if (!ok) {
            scope.launch {
                snackbarHostState.showSnackbar("No messaging app available for $label")
            }
        }
    }

    fun handleToggleHandoffPack(helpline: HelplineEntity) {
        val result = viewModel.toggleHandoffPackItem(helpline)
        scope.launch {
            val message = when (result) {
                true -> "Added ${helpline.name} to Handoff Pack"
                false -> "Removed ${helpline.name} from Handoff Pack"
                null -> "Handoff Pack full (max ${BeaconViewModel.MAX_HANDOFF_PACK_SIZE} charities)"
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    fun launchUpdateUrl(url: String) {
        if (!openExternalWebsite(context, url)) {
            scope.launch {
                snackbarHostState.showSnackbar("No browser available to open $url")
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        if (currentDestination?.route != Routes.DIRECTORY) {
                            IconButton(
                                onClick = {
                                    val nextMode = if (isNightPatrolActive) {
                                        PatrolThemeMode.LIGHT
                                    } else {
                                        PatrolThemeMode.DARK
                                    }
                                    viewModel.setPatrolThemeMode(nextMode)
                                },
                                modifier = Modifier.testTag("header_night_patrol_button")
                            ) {
                                Icon(
                                    imageVector = if (isNightPatrolActive) {
                                        Icons.Rounded.LightMode
                                    } else {
                                        Icons.Rounded.DarkMode
                                    },
                                    contentDescription = stringResource(R.string.cd_toggle_night_patrol),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(
                            onClick = { viewModel.openSafeguardingSheet() },
                            modifier = Modifier.testTag("header_checklists_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (state.checkedChecklistIds.isNotEmpty()) {
                                        Badge()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.FactCheck,
                                    contentDescription = stringResource(R.string.cd_open_checklists),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (state.handoffPackItems.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.openHandoffPackSheet() },
                                modifier = Modifier.testTag("header_handoff_pack_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        Badge {
                                            Text("${state.handoffPackItems.size}")
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.PlaylistAddCheck,
                                        contentDescription = "Open Multi-Charity Handoff Pack",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        val isOnDirectory = currentDestination?.hierarchy?.any { it.route == Routes.DIRECTORY } == true
                        if (isOnDirectory) {
                            IconButton(
                                onClick = { viewModel.openImportLinkDialog() },
                                modifier = Modifier.testTag("directory_header_import_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddLink,
                                    contentDescription = stringResource(R.string.cd_import_link),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            val badgeLabel = state.activeCounty?.displayName
                                ?: if (state.showAllRegions) "UK" else state.activeRegion.shortLabel
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val hasReadyUpdate = dest.route == Routes.INFO &&
                                state.appUpdateStatus is AppUpdateCheckStatus.UpdateAvailable
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (hasReadyUpdate) {
                                                Badge()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        topDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val hasReadyUpdate = dest.route == Routes.INFO &&
                                state.appUpdateStatus is AppUpdateCheckStatus.UpdateAvailable
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (hasReadyUpdate) {
                                                Badge()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(text = stringResource(dest.labelRes))
                                }
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.DIRECTORY,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.DIRECTORY) {
                        DirectoryScreen(
                            state = state,
                            onSelectRegion = { region -> viewModel.selectRegion(region) },
                            onSelectAllRegions = { viewModel.setShowAllRegions(true) },
                            onOpenCountyPicker = { viewModel.openCountyPicker() },
                            onClearCounty = { viewModel.selectCounty(null) },
                            onToggleLocalCountyOnly = { viewModel.setLocalCountyOnly(it) },
                            onSelectServiceType = { type -> viewModel.selectServiceType(type) },
                            onToggleOpenNow = { viewModel.toggleOpenNowOnly() },
                            onSelectSceneFilter = { scene -> viewModel.selectSceneFilter(scene) },
                            onSearchQueryChange = { query -> viewModel.updateSearchQuery(query) },
                            onOpenDetail = { helpline -> viewModel.openDetail(helpline) },
                            onCall = { helpline -> triggerDial(helpline.name, helpline.phoneNumber) },
                            onSms = { helpline ->
                                helpline.smsNumber?.let { sms ->
                                    triggerSms(helpline.name, sms, helpline.smsKeyword)
                                }
                            },
                            onToggleFavorite = { helpline -> viewModel.toggleFavorite(helpline) },
                            onToggleHandoffPack = { helpline -> handleToggleHandoffPack(helpline) },
                            onOpenHandoffPack = { viewModel.openHandoffPackSheet() },
                            onResetAllFilters = { viewModel.resetAllDirectoryFilters() },
                            onOpenUpdateDetails = { release -> viewModel.openUpdateReleaseDialog(release) },
                            onDownloadUpdate = { release -> viewModel.startInAppUpdate(release) },
                            onDismissUpdateBanner = { viewModel.dismissUpdateBanner() }
                        )
                    }

                    composable(Routes.PATROL_HUB) {
                        PatrolHubScreen(
                            state = state,
                            onOpenCountyPicker = { viewModel.openCountyPicker() },
                            onResetToAllUk = {
                                viewModel.setShowAllRegions(true)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Active area set to All UK")
                                }
                            },
                            onToggleChecklistItem = { itemId -> viewModel.toggleChecklistItem(itemId) },
                            onResetChecklistScenario = { scenario -> viewModel.resetChecklistScenario(scenario) },
                            onOpenMatchingCharities = { scenario ->
                                viewModel.applySafeguardingDirectoryFilter(scenario)
                                navigateTopLevel(Routes.DIRECTORY)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Filtered Directory for ${scenario.shortTitle}")
                                }
                            },
                            onSelectSceneTriage = { filter ->
                                viewModel.applySceneTriageFilter(filter)
                                navigateTopLevel(Routes.DIRECTORY)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Filtered Directory: ${filter.label}")
                                }
                            }
                        )
                    }

                    composable(Routes.SAVED) {
                        SavedScreen(
                            state = state,
                            onAddPersonalContact = { viewModel.openAddPersonalContact() },
                            onImportFromLink = { viewModel.openImportLinkDialog() },
                            onOpenDetail = { helpline -> viewModel.openDetail(helpline) },
                            onCall = { helpline -> triggerDial(helpline.name, helpline.phoneNumber) },
                            onSms = { helpline ->
                                helpline.smsNumber?.let { sms ->
                                    triggerSms(helpline.name, sms, helpline.smsKeyword)
                                }
                            },
                            onToggleFavorite = { helpline -> viewModel.toggleFavorite(helpline) },
                            onToggleHandoffPack = { helpline -> handleToggleHandoffPack(helpline) }
                        )
                    }

                    composable(Routes.INFO) {
                        InfoScreen(
                            state = state,
                            onCheckForUpdates = { viewModel.checkForAppUpdatesManual() },
                            onOpenUpdateDetails = { release -> viewModel.openUpdateReleaseDialog(release) },
                            onDownloadUpdate = { release -> viewModel.startInAppUpdate(release) },
                            onOpenUpdateRepoConfig = { viewModel.openUpdateRepoDialog() },
                            onSetPatrolThemeMode = { mode -> viewModel.setPatrolThemeMode(mode) },
                            onOpenChecklists = { viewModel.openSafeguardingSheet() }
                        )
                    }
                }
            }
        }
    }

    // Searchable County Picker Sheet
    if (state.showCountyPickerSheet) {
        CountyPickerSheet(
            activeCounty = state.activeCounty,
            initialNationFilter = state.activeRegion,
            countyCounts = state.countyCounts,
            onSelectCounty = { county -> viewModel.selectCounty(county) },
            onDismiss = { viewModel.closeCountyPicker() }
        )
    }

    // Helpline Detail Bottom Sheet
    state.selectedHelplineDetail?.let { detail ->
        HelplineDetailSheet(
            helpline = detail,
            onDismiss = { viewModel.closeDetail() },
            onCall = { triggerDial(detail.name, detail.phoneNumber) },
            onSms = detail.smsNumber?.let { sms ->
                { triggerSms(detail.name, sms, detail.smsKeyword) }
            },
            onCopyNumber = {
                copyPhoneToClipboard(context, detail.name, detail.phoneNumber)
                scope.launch {
                    snackbarHostState.showSnackbar("Copied ${detail.phoneNumber} to clipboard")
                }
            },
            onOpenWebsite = detail.websiteUrl?.let { url ->
                {
                    if (!openExternalWebsite(context, url)) {
                        scope.launch {
                            snackbarHostState.showSnackbar("No browser available to open $url")
                        }
                    }
                }
            },
            onToggleFavorite = { viewModel.toggleFavorite(detail) },
            onEditPersonal = when {
                detail.isUserCreated -> {
                    {
                        viewModel.closeDetail()
                        viewModel.openEditPersonalContact(detail)
                    }
                }
                detail.isImported -> {
                    {
                        viewModel.closeDetail()
                        viewModel.openEditImportedCharity(detail)
                    }
                }
                else -> null
            },
            onDeletePersonal = when {
                detail.isUserCreated -> {
                    {
                        viewModel.deletePersonalContact(detail)
                        scope.launch {
                            snackbarHostState.showSnackbar("Removed ${detail.name}")
                        }
                    }
                }
                detail.isImported -> {
                    {
                        viewModel.deleteImportedCharity(detail)
                        scope.launch {
                            snackbarHostState.showSnackbar("Removed ${detail.name}")
                        }
                    }
                }
                else -> null
            },
            openStatus = state.openStatuses[detail.id],
            isInPack = detail.id in state.handoffPackIds,
            onTogglePack = { handleToggleHandoffPack(detail) },
            thermalQrMode = state.thermalQrMode,
            onSelectThermalQrMode = { mode -> viewModel.setThermalQrMode(mode) }
        )
    }

    // Multi-Charity Handoff Pack Sheet
    if (state.showHandoffPackSheet && state.handoffPackItems.isNotEmpty()) {
        HandoffPackSheet(
            items = state.handoffPackItems,
            openStatuses = state.openStatuses,
            onRemoveItem = { id -> viewModel.removeFromHandoffPack(id) },
            onClearPack = {
                viewModel.clearHandoffPack()
                scope.launch {
                    snackbarHostState.showSnackbar("Cleared Handoff Pack")
                }
            },
            onDismiss = { viewModel.closeHandoffPackSheet() }
        )
    }

    // Add / Edit Personal Contact Dialog
    if (state.showPersonalContactDialog) {
        PersonalContactDialog(
            initialContact = state.editingPersonalContact,
            defaultRegion = state.activeRegion,
            defaultCounty = state.activeCounty,
            onDismiss = { viewModel.closePersonalContactDialog() },
            onSave = { name, org, phone, regionCode, countyCode, serviceType, notes, contactSteps ->
                val isEdit = state.editingPersonalContact != null
                viewModel.savePersonalContact(
                    name = name,
                    relationshipOrOrg = org,
                    phoneNumber = phone,
                    regionCode = regionCode,
                    countyCode = countyCode,
                    serviceType = serviceType,
                    notes = notes,
                    contactSteps = contactSteps
                )
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (isEdit) "Updated $name" else "Saved $name to Personal ICE"
                    )
                }
            }
        )
    }

    // Import Charities via Link Dialog
    if (state.showImportLinkDialog) {
        ImportCharityLinkDialog(
            step = state.importLinkStep,
            defaultRegion = state.activeRegion,
            defaultCounty = state.activeCounty,
            onFetchLink = { url -> viewModel.fetchImportLink(url) },
            onManualEntry = { url -> viewModel.startManualImportEntry(url) },
            onBackToUrl = { viewModel.resetImportPreviewToUrl() },
            onUpdateDraft = { draftId, updater -> viewModel.updateImportDraft(draftId, updater) },
            onToggleAll = { selected -> viewModel.toggleAllImportDrafts(selected) },
            onSave = {
                viewModel.saveImportedDrafts { count ->
                    scope.launch {
                        val msg = if (count == 1) {
                            "Imported 1 charity into directory"
                        } else {
                            "Imported $count charities into directory"
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                }
            },
            onDismiss = { viewModel.closeImportLinkDialog() }
        )
    }

    // Edit Imported Charity Dialog
    state.editingImportedCharity?.let { imported ->
        EditImportedCharityDialog(
            helpline = imported,
            onDismiss = { viewModel.closeEditImportedCharity() },
            onSave = { draft ->
                viewModel.saveEditedImportedCharity(draft) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Updated ${draft.name}")
                    }
                }
            }
        )
    }

    // App Release Notes Dialog
    state.selectedReleaseForDialog?.let { release ->
        AppReleaseNotesDialog(
            release = release,
            currentVersionName = BuildConfig.VERSION_NAME,
            currentVersionCode = BuildConfig.VERSION_CODE,
            onDownloadApk = {
                viewModel.startInAppUpdate(release)
            },
            onOpenReleasePage = {
                viewModel.closeUpdateReleaseDialog()
                launchUpdateUrl(release.releasePageUrl)
            },
            onDismiss = { viewModel.closeUpdateReleaseDialog() }
        )
    }

    // Configure Update Repository Dialog
    if (state.showUpdateRepoDialog) {
        UpdateRepoConfigDialog(
            currentSlug = state.updateRepoSlug,
            hasSavedToken = state.hasUpdateToken,
            onSave = { slug, newTokenInput, clearExistingToken ->
                viewModel.saveUpdateSource(slug, newTokenInput, clearExistingToken)
                scope.launch {
                    snackbarHostState.showSnackbar("Update source set to $slug")
                }
            },
            onResetDefault = {
                viewModel.resetUpdateRepoSlug()
                scope.launch {
                    snackbarHostState.showSnackbar("Reset update source to default")
                }
            },
            onDismiss = { viewModel.closeUpdateRepoDialog() }
        )
    }

    // On-Scene Safeguarding Quick Checklists Sheet
    if (state.showSafeguardingSheet) {
        SafeguardingChecklistSheet(
            checkedIds = state.checkedChecklistIds,
            onToggleItem = { itemId -> viewModel.toggleChecklistItem(itemId) },
            onResetScenario = { scenario -> viewModel.resetChecklistScenario(scenario) },
            onOpenMatchingCharities = { scenario ->
                viewModel.applySafeguardingDirectoryFilter(scenario)
                navigateTopLevel(Routes.DIRECTORY)
                scope.launch {
                    snackbarHostState.showSnackbar("Filtered Directory for ${scenario.shortTitle}")
                }
            },
            onDismiss = { viewModel.closeSafeguardingSheet() }
        )
    }

    // In-App Verified APK Update Installer & Diagnostics Sheet
    if (state.apkInstallState !is ApkInstallUiState.Idle) {
        InAppUpdateInstallerSheet(
            installerState = state.apkInstallState,
            onRetryDownload = { release -> viewModel.startInAppUpdate(release) },
            onInstallApk = { viewModel.installDownloadedApk() },
            onOpenUnknownSourcesSettings = {
                runCatching {
                    context.startActivity(ApkUpdateDiagnostics.buildUnknownSourcesSettingsIntent(context))
                }.onFailure {
                    scope.launch {
                        snackbarHostState.showSnackbar("Open Android Settings → Apps → PocketBeacon → Install unknown apps.")
                    }
                }
            },
            onSaveApkToDownloads = { viewModel.saveCachedApkToDownloads() },
            onShareContactsBackup = {
                val backupText = viewModel.buildPersonalAndSavedBackupText()
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "PocketBeacon Saved & Personal Contacts Backup")
                    putExtra(Intent.EXTRA_TEXT, backupText)
                }
                val chooser = Intent.createChooser(sendIntent, "Save Contacts Backup")
                runCatching {
                    context.startActivity(chooser)
                }.onFailure {
                    copyPhoneToClipboard(context, "PocketBeacon Backup", backupText)
                    scope.launch {
                        snackbarHostState.showSnackbar("Copied contacts backup to clipboard")
                    }
                }
            },
            onUninstallOldBuild = {
                runCatching {
                    context.startActivity(ApkUpdateDiagnostics.buildUninstallCurrentAppIntent(context))
                }.onFailure {
                    scope.launch {
                        snackbarHostState.showSnackbar("Uninstall PocketBeacon from Android Settings, then open the saved APK in Downloads.")
                    }
                }
            },
            onOpenInBrowser = { release -> launchUpdateUrl(release.apkDownloadUrl) },
            onDismiss = { viewModel.dismissInAppUpdater() }
        )
    }
}
