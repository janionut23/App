package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.HelplineEntity
import com.example.data.HelplineRegion
import com.example.data.ImportCharityDraft
import com.example.data.ServiceType
import com.example.data.UkCounty
import com.example.ui.ImportLinkStep

@Composable
fun ImportCharityLinkDialog(
    step: ImportLinkStep,
    defaultRegion: HelplineRegion,
    defaultCounty: UkCounty?,
    onFetchLink: (String) -> Unit,
    onManualEntry: (String) -> Unit,
    onBackToUrl: () -> Unit,
    onUpdateDraft: (String, (ImportCharityDraft) -> ImportCharityDraft) -> Unit,
    onToggleAll: (Boolean) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var urlInput by remember(step) {
        mutableStateOf(
            when (step) {
                is ImportLinkStep.Loading -> step.url
                is ImportLinkStep.Error -> step.url
                is ImportLinkStep.Preview -> step.sourceUrl
                ImportLinkStep.Idle -> ""
            }
        )
    }
    var editingDraftId by remember(step) { mutableStateOf<String?>(null) }
    var showValidationError by remember(step) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .testTag("import_charity_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddLink,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.import_dialog_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_import_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close import dialog"
                        )
                    }
                }

                when (step) {
                    ImportLinkStep.Idle,
                    is ImportLinkStep.Loading,
                    is ImportLinkStep.Error -> {
                        val isLoading = step is ImportLinkStep.Loading
                        Text(
                            text = "Paste a charity website URL (e.g., https://www.mind.org.uk) or a public JSON / CSV link. You can review and edit every detail before saving offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            enabled = !isLoading,
                            label = { Text("Website, JSON, or CSV Link") },
                            placeholder = { Text("https://example.org.uk/charities.json") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            trailingIcon = {
                                if (urlInput.isNotEmpty() && !isLoading) {
                                    IconButton(onClick = { urlInput = "" }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear link"
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_url_input"),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                enabled = !isLoading,
                                onClick = {
                                    val clipText = clipboard.getText()?.text?.trim()
                                    if (!clipText.isNullOrEmpty()) {
                                        urlInput = clipText
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("paste_import_url_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPaste,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Paste")
                            }

                            Button(
                                enabled = !isLoading && urlInput.isNotBlank(),
                                onClick = { onFetchLink(urlInput) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("fetch_import_link_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Loading Link…")
                                } else {
                                    Text("Fetch & Preview")
                                }
                            }
                        }

                        if (step is ImportLinkStep.Error) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = step.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = { onFetchLink(urlInput) }) {
                                            Text("Retry")
                                        }
                                        TextButton(onClick = { onManualEntry(urlInput) }) {
                                            Text("Enter Details Manually")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is ImportLinkStep.Preview -> {
                        val selectedDrafts = step.drafts.filter { it.selected }
                        val singleEditDraft = when {
                            editingDraftId != null -> step.drafts.firstOrNull { it.draftId == editingDraftId }
                            step.drafts.size == 1 -> step.drafts.first()
                            else -> null
                        }

                        // Format / back bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = step.format.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "${step.drafts.size} found",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = {
                                    if (editingDraftId != null && step.drafts.size > 1) {
                                        editingDraftId = null
                                    } else {
                                        onBackToUrl()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (editingDraftId != null && step.drafts.size > 1) {
                                        "Back to List"
                                    } else {
                                        "Change Link"
                                    }
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        if (singleEditDraft != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 420.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                CharityDraftEditorForm(
                                    draft = singleEditDraft,
                                    defaultRegion = defaultRegion,
                                    defaultCounty = defaultCounty,
                                    showValidationError = showValidationError,
                                    onChange = { updated ->
                                        showValidationError = false
                                        onUpdateDraft(singleEditDraft.draftId) { updated }
                                    }
                                )
                            }

                            if (editingDraftId != null && step.drafts.size > 1) {
                                Button(
                                    onClick = { editingDraftId = null },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Done Editing Charity")
                                }
                            }
                        } else {
                            // Bulk checklist
                            val allSelected = step.drafts.isNotEmpty() && step.drafts.all { it.selected }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedDrafts.size} of ${step.drafts.size} selected",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                TextButton(onClick = { onToggleAll(!allSelected) }) {
                                    Text(if (allSelected) "Deselect All" else "Select All")
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 360.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                step.drafts.forEach { draft ->
                                    ImportBulkDraftCard(
                                        draft = draft,
                                        showValidationError = showValidationError && draft.selected &&
                                            (draft.name.isBlank() || draft.phoneNumber.isBlank()),
                                        onToggleSelected = { checked ->
                                            showValidationError = false
                                            onUpdateDraft(draft.draftId) { it.copy(selected = checked) }
                                        },
                                        onEdit = { editingDraftId = draft.draftId }
                                    )
                                }
                            }
                        }

                        if (showValidationError) {
                            Text(
                                text = "Every selected charity needs a name and phone number before saving.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (editingDraftId == null || step.drafts.size == 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Cancel")
                                }
                                Button(
                                    enabled = selectedDrafts.isNotEmpty(),
                                    onClick = {
                                        val invalid = selectedDrafts.firstOrNull {
                                            it.name.isBlank() || it.phoneNumber.isBlank()
                                        }
                                        if (invalid != null) {
                                            showValidationError = true
                                            if (step.drafts.size > 1) {
                                                editingDraftId = invalid.draftId
                                            }
                                        } else {
                                            onSave()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("save_imported_charities_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    val label = if (selectedDrafts.size <= 1) {
                                        "Save Charity"
                                    } else {
                                        "Save ${selectedDrafts.size} Charities"
                                    }
                                    Text(label)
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
private fun ImportBulkDraftCard(
    draft: ImportCharityDraft,
    showValidationError: Boolean,
    onToggleSelected: (Boolean) -> Unit,
    onEdit: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(
            width = 1.dp,
            color = if (showValidationError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = draft.selected,
                onCheckedChange = onToggleSelected,
                modifier = Modifier.minimumInteractiveComponentSize()
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = draft.name.ifBlank { "Unnamed Charity" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = draft.phoneNumber.ifBlank { "Missing phone number — tap Edit" },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (draft.phoneNumber.isBlank()) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val countyName = UkCounty.fromCode(draft.countyCode)?.displayName
                        ?: HelplineRegion.fromCode(draft.regionCode).shortLabel
                    Text(
                        text = "$countyName • ${draft.serviceType.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (draft.isDuplicate) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Possible duplicate",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit imported charity"
                )
            }
        }
    }
}

@Composable
fun EditImportedCharityDialog(
    helpline: HelplineEntity,
    onDismiss: () -> Unit,
    onSave: (ImportCharityDraft) -> Unit
) {
    var draft by remember(helpline.id) {
        mutableStateOf(
            ImportCharityDraft(
                draftId = helpline.id.toString(),
                name = helpline.name,
                organization = helpline.organization,
                phoneNumber = helpline.phoneNumber,
                smsNumber = helpline.smsNumber,
                smsKeyword = helpline.smsKeyword,
                websiteUrl = helpline.websiteUrl,
                regionCode = helpline.regionCode,
                countyCode = helpline.countyCode,
                serviceType = helpline.type,
                summary = helpline.summary,
                availability = helpline.availability,
                whatToExpect = helpline.whatToExpect,
                languages = helpline.languages,
                contactSteps = helpline.contactSteps
            )
        )
    }
    var showError by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Edit Imported Charity",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    CharityDraftEditorForm(
                        draft = draft,
                        defaultRegion = helpline.region,
                        defaultCounty = helpline.county,
                        showValidationError = showError,
                        onChange = {
                            showError = false
                            draft = it
                        }
                    )
                }
                if (showError) {
                    Text(
                        text = "Please provide both a charity name and phone number.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (draft.name.isBlank() || draft.phoneNumber.isBlank()) {
                                showError = true
                            } else {
                                onSave(draft)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}

@Composable
private fun CharityDraftEditorForm(
    draft: ImportCharityDraft,
    defaultRegion: HelplineRegion,
    defaultCounty: UkCounty?,
    showValidationError: Boolean,
    onChange: (ImportCharityDraft) -> Unit
) {
    val selectedRegion = remember(draft.regionCode) {
        HelplineRegion.fromCode(draft.regionCode.ifBlank { defaultRegion.code })
    }
    val selectedCounty = remember(draft.countyCode) {
        UkCounty.fromCode(draft.countyCode) ?: if (draft.countyCode == null) null else defaultCounty
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (draft.isDuplicate) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "A charity with a similar name or phone number already exists in your directory.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        if (draft.detectedPhoneOptions.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Phone Numbers Found on Page",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    draft.detectedPhoneOptions.forEach { candidate ->
                        FilterChip(
                            selected = draft.phoneNumber == candidate,
                            onClick = { onChange(draft.copy(phoneNumber = candidate)) },
                            label = { Text(candidate) }
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = draft.name,
            onValueChange = { onChange(draft.copy(name = it)) },
            label = { Text("Charity Name *") },
            singleLine = true,
            isError = showValidationError && draft.name.isBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("import_draft_name_input"),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = draft.phoneNumber,
            onValueChange = { onChange(draft.copy(phoneNumber = it)) },
            label = { Text("Helpline Phone Number *") },
            placeholder = { Text("e.g., 0808 800 5000") },
            singleLine = true,
            isError = showValidationError && draft.phoneNumber.isBlank(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("import_draft_phone_input"),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = draft.organization,
            onValueChange = { onChange(draft.copy(organization = it)) },
            label = { Text("Organisation") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = draft.websiteUrl.orEmpty(),
            onValueChange = { onChange(draft.copy(websiteUrl = it.ifBlank { null })) },
            label = { Text("Website URL") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft.smsNumber.orEmpty(),
                onValueChange = { onChange(draft.copy(smsNumber = it.ifBlank { null })) },
                label = { Text("SMS Number") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = draft.smsKeyword.orEmpty(),
                onValueChange = { onChange(draft.copy(smsKeyword = it.ifBlank { null })) },
                label = { Text("SMS Keyword") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        OutlinedTextField(
            value = draft.availability,
            onValueChange = { onChange(draft.copy(availability = it)) },
            label = { Text("Availability / Hours") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                            val nextCounty = if (selectedCounty?.nation == region) selectedCounty.code else null
                            onChange(draft.copy(regionCode = region.code, countyCode = nextCounty))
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                        onClick = { onChange(draft.copy(countyCode = null)) },
                        label = { Text("All ${selectedRegion.displayName}") }
                    )
                    counties.forEach { county ->
                        FilterChip(
                            selected = selectedCounty == county,
                            onClick = { onChange(draft.copy(countyCode = county.code)) },
                            label = { Text(county.displayName) }
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                ServiceType.directoryFilterTypes.filter { it != ServiceType.PERSONAL }.forEach { type ->
                    FilterChip(
                        selected = draft.serviceType == type,
                        onClick = { onChange(draft.copy(serviceType = type)) },
                        label = { Text(type.label) }
                    )
                }
            }
        }

        OutlinedTextField(
            value = draft.summary,
            onValueChange = { onChange(draft.copy(summary = it)) },
            label = { Text("Summary") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = draft.contactSteps,
            onValueChange = { onChange(draft.copy(contactSteps = it)) },
            label = { Text("Contact Process (Optional, 1 step per line)") },
            placeholder = { Text("Leave blank to auto-generate 4 caller & officer steps") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("import_draft_contact_steps_input"),
            shape = RoundedCornerShape(12.dp)
        )
    }
}
