package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HelplineEntity
import com.example.ui.theme.NumberFontFamily
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

enum class QrContentMode {
    WEBSITE,
    CONTACT_CARD
}

fun buildVCardPayload(helpline: HelplineEntity): String {
    fun escapeVCard(value: String): String = value
        .replace("\\", "\\\\")
        .replace(";", "\\;")
        .replace(",", "\\,")
        .replace("\r\n", "\\n")
        .replace("\n", "\\n")

    val lines = buildList {
        add("BEGIN:VCARD")
        add("VERSION:3.0")
        add("FN:${escapeVCard(helpline.name)}")
        if (helpline.organization.isNotBlank()) {
            add("ORG:${escapeVCard(helpline.organization)}")
        }
        add("TEL;TYPE=VOICE:${helpline.phoneNumber.trim()}")
        helpline.websiteUrl?.takeIf { it.isNotBlank() }?.let { url ->
            add("URL:${url.trim()}")
        }
        val noteDetail = helpline.notes.takeIf { it.isNotBlank() }
            ?: "${helpline.availability} (${helpline.subRegion})"
        add("NOTE:${escapeVCard(noteDetail)}")
        add("END:VCARD")
    }
    return lines.joinToString("\n")
}

fun encodeQrBitMatrix(content: String): BitMatrix? {
    if (content.isBlank()) return null
    return try {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1
        )
        QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, hints)
    } catch (_: Exception) {
        null
    }
}

@Composable
fun QrCodeDialog(
    helpline: HelplineEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val websiteUrl = helpline.websiteUrl?.trim()?.takeIf { it.isNotBlank() }
    var selectedMode by remember(helpline.id, websiteUrl) {
        mutableStateOf(
            if (websiteUrl != null) QrContentMode.WEBSITE else QrContentMode.CONTACT_CARD
        )
    }
    var copiedFeedback by remember(selectedMode, helpline.id) { mutableStateOf(false) }

    val payload = remember(helpline, selectedMode, websiteUrl) {
        when (selectedMode) {
            QrContentMode.WEBSITE -> websiteUrl ?: buildVCardPayload(helpline)
            QrContentMode.CONTACT_CARD -> buildVCardPayload(helpline)
        }
    }
    val qrMatrix = remember(payload) { encodeQrBitMatrix(payload) }
    val qrDescription = stringResource(R.string.cd_qr_code)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.QrCode2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = helpline.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (websiteUrl != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        FilterChip(
                            selected = selectedMode == QrContentMode.WEBSITE,
                            onClick = { selectedMode = QrContentMode.WEBSITE },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("qr_mode_website"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Website") }
                        )
                        FilterChip(
                            selected = selectedMode == QrContentMode.CONTACT_CARD,
                            onClick = { selectedMode = QrContentMode.CONTACT_CARD },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("qr_mode_contact"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ContactPhone,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Contact Card") }
                        )
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContactPhone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Contact Details (vCard)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                // Always keep QR foreground dark on a clean white quiet-zone for reliable camera scanning
                Surface(
                    modifier = Modifier
                        .widthIn(max = 232.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qrMatrix != null) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .semantics { contentDescription = qrDescription }
                                    .testTag("qr_code_canvas")
                            ) {
                                val cols = qrMatrix.width
                                val rows = qrMatrix.height
                                val cellW = size.width / cols
                                val cellH = size.height / rows
                                val moduleColor = Color(0xFF0E141B)
                                for (y in 0 until rows) {
                                    for (x in 0 until cols) {
                                        if (qrMatrix.get(x, y)) {
                                            drawRect(
                                                color = moduleColor,
                                                topLeft = Offset(x * cellW, y * cellH),
                                                size = Size(cellW + 0.5f, cellH + 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Unable to generate QR code",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF0E141B)
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (selectedMode == QrContentMode.WEBSITE && websiteUrl != null) {
                            "Scan with a camera to open website"
                        } else {
                            "Scan with a camera to save contact"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (selectedMode == QrContentMode.WEBSITE && websiteUrl != null) {
                            websiteUrl
                        } else {
                            "${helpline.name} • ${helpline.phoneNumber}"
                        },
                        fontFamily = if (selectedMode == QrContentMode.CONTACT_CARD) NumberFontFamily else null,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        copyPhoneToClipboard(context, helpline.name, payload)
                        copiedFeedback = true
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("qr_copy_payload_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (copiedFeedback) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copiedFeedback) {
                            "Copied"
                        } else if (selectedMode == QrContentMode.WEBSITE && websiteUrl != null) {
                            "Copy Link"
                        } else {
                            "Copy Contact Card"
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("qr_dialog_close_button")
            ) {
                Text("Done")
            }
        }
    )
}
