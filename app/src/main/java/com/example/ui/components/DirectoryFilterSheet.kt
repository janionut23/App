package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HelplineRegion
import com.example.data.SceneTriageFilter
import com.example.data.ServiceType
import com.example.ui.BeaconUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DirectoryFilterSheet(
    state: BeaconUiState,
    onSelectRegion: (HelplineRegion) -> Unit,
    onSelectAllRegions: () -> Unit,
    onOpenCountyPicker: () -> Unit,
    onClearCounty: () -> Unit,
    onToggleLocalCountyOnly: (Boolean) -> Unit,
    onSelectServiceType: (ServiceType?) -> Unit,
    onToggleOpenNow: () -> Unit,
    onSelectSceneFilter: (SceneTriageFilter?) -> Unit,
    onResetAllFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    val activeFiltersCount = (if (state.openNowOnly) 1 else 0) +
        (if (state.activeCounty != null) 1 else 0) +
        (if (state.selectedServiceType != null) 1 else 0) +
        (if (state.selectedSceneFilter != null) 1 else 0) +
        (if (!state.showAllRegions && state.activeRegion != HelplineRegion.UK_WIDE) 1 else 0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .testTag("directory_filter_sheet"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Filter Directory",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (activeFiltersCount > 0) {
                                "$activeFiltersCount filter${if (activeFiltersCount > 1) "s" else ""} applied"
                            } else {
                                "Showing all verified UK services"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (activeFiltersCount > 0) {
                    TextButton(
                        onClick = onResetAllFilters,
                        modifier = Modifier.testTag("reset_filters_chip")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Reset All")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Section 1: Availability
                item(key = "section_hours") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Operating Hours",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FilterChip(
                            selected = state.openNowOnly,
                            onClick = onToggleOpenNow,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_now_filter_chip"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Open Now (${state.openNowCount})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                // Section 2: UK Nation & County
                item(key = "section_location") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Jurisdiction & Nation",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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

                            HelplineRegion.entries.forEach { region ->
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

                        // County Selector Bar
                        Text(
                            text = "County / Local Authority",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = {
                                        onDismiss()
                                        onOpenCountyPicker()
                                    })
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_county_picker_button"),
                                color = if (state.activeCounty != null) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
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

                // Section 3: Incident & Scene Triage
                item(key = "section_scene") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Incident Scene Triage",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SceneTriageFilter.entries.forEach { scene ->
                                val selected = state.selectedSceneFilter == scene
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onSelectSceneFilter(if (selected) null else scene)
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("scene_chip_${scene.name}"),
                                    label = { Text(scene.label) }
                                )
                            }
                        }
                    }
                }

                // Section 4: Support Categories
                item(key = "section_categories") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Support Service Category",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = state.selectedServiceType == null,
                                onClick = { onSelectServiceType(null) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("service_chip_ALL"),
                                label = { Text(stringResource(R.string.all_services)) }
                            )

                            ServiceType.directoryFilterTypes.forEach { type ->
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
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("apply_directory_filters_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Apply (${state.filteredHelplines.size} Services)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
