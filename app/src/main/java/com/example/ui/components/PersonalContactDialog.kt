package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HelplineEntity
import com.example.data.HelplineRegion
import com.example.data.ServiceType
import com.example.data.UkCounty

@Composable
fun PersonalContactDialog(
    initialContact: HelplineEntity?,
    defaultRegion: HelplineRegion,
    defaultCounty: UkCounty?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        relationshipOrOrg: String,
        phoneNumber: String,
        regionCode: String,
        countyCode: String?,
        serviceType: ServiceType,
        notes: String,
        contactSteps: String
    ) -> Unit
) {
    var name by remember(initialContact) { mutableStateOf(initialContact?.name ?: "") }
    var org by remember(initialContact) { mutableStateOf(initialContact?.organization ?: "") }
    var phone by remember(initialContact) { mutableStateOf(initialContact?.phoneNumber ?: "") }
    var notes by remember(initialContact) { mutableStateOf(initialContact?.notes ?: "") }
    var contactSteps by remember(initialContact) { mutableStateOf(initialContact?.contactSteps ?: "") }
    var selectedRegion by remember(initialContact, defaultRegion) {
        mutableStateOf(initialContact?.region ?: defaultRegion)
    }
    var selectedCounty by remember(initialContact, defaultCounty) {
        mutableStateOf(initialContact?.county ?: defaultCounty)
    }
    var selectedType by remember(initialContact) {
        mutableStateOf(initialContact?.type ?: ServiceType.PERSONAL)
    }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialContact == null) {
                    stringResource(R.string.add_personal_contact)
                } else {
                    stringResource(R.string.edit_personal_contact)
                },
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text("Contact Name *") },
                    placeholder = { Text("e.g., Dr. Patel, GP Surgery, Mom") },
                    singleLine = true,
                    isError = showError && name.isBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        showError = false
                    },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("e.g., 07700 900123 or 020 7946 0000") },
                    singleLine = true,
                    isError = showError && phone.isBlank(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_phone_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = org,
                    onValueChange = { org = it },
                    label = { Text("Relationship or Service") },
                    placeholder = { Text("e.g., Family ICE, Caseworker, Solicitor") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_org_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "UK Nation",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HelplineRegion.entries.forEach { region ->
                            FilterChip(
                                selected = selectedRegion == region,
                                onClick = {
                                    selectedRegion = region
                                    if (selectedCounty != null && selectedCounty?.nation != region) {
                                        selectedCounty = null
                                    }
                                },
                                label = { Text(region.displayName) }
                            )
                        }
                    }
                }

                if (selectedRegion != HelplineRegion.UK_WIDE) {
                    val counties = remember(selectedRegion) {
                        UkCounty.byNation(selectedRegion).sortedBy { it.displayName }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "County (Optional)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedCounty == null,
                                onClick = { selectedCounty = null },
                                label = { Text("All") }
                            )
                            counties.forEach { county ->
                                FilterChip(
                                    selected = selectedCounty == county,
                                    onClick = { selectedCounty = county },
                                    label = { Text(county.displayName) }
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ServiceType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type.label) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Policy / Allergies") },
                    placeholder = { Text("Optional quick instructions") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_notes_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = contactSteps,
                    onValueChange = { contactSteps = it },
                    label = { Text("Contact Process Steps (Optional)") },
                    placeholder = { Text("1 line per step (auto-filled if blank)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_contact_steps_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                if (showError) {
                    Text(
                        text = "Please enter both a contact name and phone number.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || phone.isBlank()) {
                        showError = true
                    } else {
                        onSave(
                            name,
                            org,
                            phone,
                            selectedRegion.code,
                            selectedCounty?.code,
                            selectedType,
                            notes,
                            contactSteps
                        )
                    }
                },
                modifier = Modifier.testTag("save_personal_contact_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_personal_contact_button")
            ) {
                Text("Cancel")
            }
        }
    )
}
