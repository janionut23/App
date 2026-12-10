package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HelplineEntity
import com.example.ui.BeaconUiState
import com.example.ui.components.HelplineCard

@Composable
fun SavedScreen(
    state: BeaconUiState,
    onAddPersonalContact: () -> Unit,
    onImportFromLink: () -> Unit,
    onOpenDetail: (HelplineEntity) -> Unit,
    onCall: (HelplineEntity) -> Unit,
    onSms: (HelplineEntity) -> Unit,
    onToggleFavorite: (HelplineEntity) -> Unit,
    onToggleHandoffPack: (HelplineEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val personalContacts = state.savedHelplines.filter { it.isUserCreated }
    val pinnedOfficial = state.savedHelplines.filter { !it.isUserCreated && it.isFavorite }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "saved_header_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(24.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Quick-Dial & Personal ICE",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Keep your trusted family contacts, doctor, embassy, and starred helplines ready offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "saved_quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onAddPersonalContact,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("saved_add_contact_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Contact", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onImportFromLink,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("saved_import_link_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddLink,
                            contentDescription = stringResource(R.string.cd_import_link),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_import_link), maxLines = 1)
                    }
                }
            }

            if (personalContacts.isEmpty() && pinnedOfficial.isEmpty()) {
                item(key = "empty_saved") {
                    EmptySavedCard(
                        onAddPersonalContact = onAddPersonalContact,
                        onImportFromLink = onImportFromLink
                    )
                }
            } else {
                if (personalContacts.isNotEmpty()) {
                    item(key = "personal_section_header") {
                        Text(
                            text = "Personal Emergency Contacts (${personalContacts.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(personalContacts, key = { "personal_${it.id}" }) { contact ->
                        HelplineCard(
                            helpline = contact,
                            onCardClick = { onOpenDetail(contact) },
                            onCallClick = { onCall(contact) },
                            onSmsClick = null,
                            onToggleFavorite = { onToggleFavorite(contact) },
                            openStatus = state.openStatuses[contact.id],
                            isInPack = contact.id in state.handoffPackIds,
                            onTogglePack = { onToggleHandoffPack(contact) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }

                if (pinnedOfficial.isNotEmpty()) {
                    item(key = "pinned_section_header") {
                        Text(
                            text = "Pinned Regional Helplines (${pinnedOfficial.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(pinnedOfficial, key = { "pinned_${it.id}" }) { helpline ->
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
                            openStatus = state.openStatuses[helpline.id],
                            isInPack = helpline.id in state.handoffPackIds,
                            onTogglePack = { onToggleHandoffPack(helpline) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddPersonalContact,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_personal_contact_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.add_personal_contact)
            )
        }
    }
}

@Composable
private fun EmptySavedCard(
    onAddPersonalContact: () -> Unit,
    onImportFromLink: () -> Unit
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
                    .size(width = 200.dp, height = 148.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Text(
                text = stringResource(R.string.empty_saved_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.empty_saved_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddPersonalContact,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("empty_add_personal_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Contact", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onImportFromLink,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("empty_import_link_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddLink,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_import_link), maxLines = 1)
                }
            }
        }
    }
}
