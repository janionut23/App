package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HelplineEntity
import com.example.data.HelplineRegion
import com.example.data.ServiceType
import com.example.data.UkCounty
import com.example.ui.BeaconUiState
import com.example.ui.components.HelplineCard
import com.example.ui.components.serviceVisualStyle
import com.example.ui.theme.NumberFontFamily
import com.example.ui.theme.SignalCrimson

@Composable
fun DirectoryScreen(
    state: BeaconUiState,
    onSelectRegion: (HelplineRegion) -> Unit,
    onSelectAllRegions: () -> Unit,
    onOpenCountyPicker: () -> Unit,
    onClearCounty: () -> Unit,
    onToggleLocalCountyOnly: (Boolean) -> Unit,
    onSelectServiceType: (ServiceType?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenDetail: (HelplineEntity) -> Unit,
    onCall: (HelplineEntity) -> Unit,
    onSms: (HelplineEntity) -> Unit,
    onToggleFavorite: (HelplineEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Emergency SOS Card
            item(key = "hero_sos_card") {
                HeroEmergencyBanner(
                    activeRegion = state.activeRegion,
                    activeCounty = state.activeCounty,
                    showAllRegions = state.showAllRegions,
                    quickSosHelplines = state.quickSosHelplines,
                    onCall = onCall
                )
            }

            // Search Input
            item(key = "search_bar") {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("directory_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // UK Nation & County Filter Strip
            item(key = "region_county_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "UK Nation & County",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "all_regions") {
                            FilterChip(
                                selected = state.showAllRegions && state.activeCounty == null,
                                onClick = onSelectAllRegions,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("region_chip_ALL"),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(stringResource(R.string.all_regions)) }
                            )
                        }
                        items(HelplineRegion.entries, key = { it.code }) { region ->
                            val selected = !state.showAllRegions &&
                                state.activeCounty == null &&
                                state.activeRegion == region
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectRegion(region) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("region_chip_${region.code}"),
                                label = { Text(region.displayName) }
                            )
                        }
                    }

                    // County Picker Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenCountyPicker)
                                .minimumInteractiveComponentSize()
                                .testTag("open_county_picker_button"),
                            color = if (state.activeCounty != null) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (state.activeCounty != null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = if (state.activeCounty != null) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = state.activeCounty?.let {
                                            "County: ${it.displayName}"
                                        } ?: "Select County (All UK Counties)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (state.activeCounty != null) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (state.activeCounty != null) {
                                    IconButton(
                                        onClick = onClearCounty,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear county filter",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (state.activeCounty != null) {
                            FilterChip(
                                selected = state.localCountyOnly,
                                onClick = { onToggleLocalCountyOnly(!state.localCountyOnly) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("local_county_only_chip"),
                                label = { Text("Local Only") }
                            )
                        }
                    }
                }
            }

            // Service Type Filter Strip
            item(key = "service_chips") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Issue / Service Type",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "all_services") {
                            FilterChip(
                                selected = state.selectedServiceType == null,
                                onClick = { onSelectServiceType(null) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("service_chip_ALL"),
                                label = { Text(stringResource(R.string.all_services)) }
                            )
                        }
                        items(ServiceType.directoryFilterTypes, key = { it.name }) { type ->
                            val count = state.serviceCounts[type] ?: 0
                            if (count > 0 || state.selectedServiceType == type) {
                                val style = serviceVisualStyle(type)
                                val selected = state.selectedServiceType == type
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onSelectServiceType(if (selected) null else type)
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("service_chip_${type.name}"),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = style.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = if (selected) style.onContainerColor else style.accentColor
                                        )
                                    },
                                    label = { Text("${type.label} ($count)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = style.containerColor,
                                        selectedLabelColor = style.onContainerColor
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Results Summary Header
            item(key = "results_header") {
                val scopeLabel = when {
                    state.activeCounty != null && state.localCountyOnly ->
                        "${state.activeCounty.displayName} Local Charities"
                    state.activeCounty != null ->
                        "${state.activeCounty.displayName} + National UK"
                    state.showAllRegions ->
                        "All UK Charities & Emergency"
                    state.activeRegion == HelplineRegion.UK_WIDE ->
                        "UK-Wide National Helplines"
                    else ->
                        "${state.activeRegion.displayName} + UK-Wide"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = scopeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.filteredHelplines.size} listed",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.filteredHelplines.isEmpty()) {
                item(key = "empty_search") {
                    EmptyDirectoryCard(
                        hasLocalCountyOnly = state.localCountyOnly,
                        onIncludeNational = { onToggleLocalCountyOnly(false) },
                        onResetFilters = {
                            onSearchQueryChange("")
                            onSelectServiceType(null)
                            onSelectAllRegions()
                        }
                    )
                }
            } else {
                items(
                    items = state.filteredHelplines,
                    key = { it.id }
                ) { helpline ->
                    HelplineCard(
                        helpline = helpline,
                        onCardClick = { onOpenDetail(helpline) },
                        onCallClick = { onCall(helpline) },
                        onSmsClick = if (!helpline.smsNumber.isNullOrBlank()) {
                            { onSms(helpline) }
                        } else {
                            null
                        },
                        onToggleFavorite = { onToggleFavorite(helpline) },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HeroEmergencyBanner(
    activeRegion: HelplineRegion,
    activeCounty: UkCounty?,
    showAllRegions: Boolean,
    quickSosHelplines: List<HelplineEntity>,
    onCall: (HelplineEntity) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        shadowElevation = 2.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_beacon),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xD9101D33),
                                Color(0xEB101D33)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflineBolt,
                                contentDescription = null,
                                tint = Color(0xFF7CE8F0),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.offline_ready_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    Text(
                        text = activeCounty?.nation?.displayName
                            ?: if (showAllRegions) "United Kingdom" else activeRegion.areaLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFD6E2F5)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = when {
                            activeCounty != null -> "${activeCounty.displayName} Helplines"
                            showAllRegions -> "UK Support & Emergency Directory"
                            else -> "${activeRegion.displayName} Helplines"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activeCounty?.let {
                            "Serving ${it.subAreaHint}. Includes local county charities plus all ${it.nation.displayName} and UK-wide helplines."
                        } ?: activeRegion.travelNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDCE5F5),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (quickSosHelplines.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        quickSosHelplines.take(2).forEach { sos ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onCall(sos) }
                                    .minimumInteractiveComponentSize()
                                    .testTag("quick_sos_${sos.phoneNumber}"),
                                color = SignalCrimson,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sos.name.substringBefore(" Emergency").take(18),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.9f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = sos.phoneNumber,
                                            fontFamily = NumberFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = Color.White
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Call,
                                        contentDescription = stringResource(R.string.action_call),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyDirectoryCard(
    hasLocalCountyOnly: Boolean,
    onIncludeNational: () -> Unit,
    onResetFilters: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_contacts),
                contentDescription = stringResource(R.string.cd_empty_state),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 190.dp, height = 140.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Text(
                text = if (hasLocalCountyOnly) {
                    "No Local-Only Entry for This Filter"
                } else {
                    stringResource(R.string.empty_search_title)
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (hasLocalCountyOnly) {
                    "National UK-wide and regional charities cover this county for this issue. Tap below to include them."
                } else {
                    stringResource(R.string.empty_search_subtitle)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (hasLocalCountyOnly) {
                Button(
                    onClick = onIncludeNational,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Include National UK Helplines")
                }
            } else {
                Button(
                    onClick = onResetFilters,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reset_filters_button")
                ) {
                    Text("Show All UK Helplines")
                }
            }
        }
    }
}
