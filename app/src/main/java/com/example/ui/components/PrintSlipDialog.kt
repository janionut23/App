package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HelplineEntity
import com.example.data.ThermalQrMode
import com.example.print.EscPosReceiptBuilder
import com.example.print.PairedPrinterDevice
import com.example.print.ReceiptPrinterHelper
import com.example.ui.theme.NumberFontFamily
import kotlinx.coroutines.launch

@Composable
fun PrintSlipDialog(
    helpline: HelplineEntity,
    thermalQrMode: ThermalQrMode = ThermalQrMode.NATIVE_QR,
    onSelectThermalQrMode: (ThermalQrMode) -> Unit = {},
    onDismiss: () -> Unit
) {
    var localThermalQrMode by remember(thermalQrMode) { mutableStateOf(thermalQrMode) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val websiteUrl = helpline.websiteUrl?.trim()?.takeIf { it.isNotBlank() }

    var selectedQrMode by remember(helpline.id, websiteUrl) {
        mutableStateOf(
            if (websiteUrl != null) QrContentMode.WEBSITE else QrContentMode.CONTACT_CARD
        )
    }

    var hasBtPermission by remember {
        mutableStateOf(ReceiptPrinterHelper.hasBluetoothConnectPermission(context))
    }
    var bluetoothEnabled by remember {
        mutableStateOf(ReceiptPrinterHelper.isBluetoothEnabled(context))
    }
    var pairedDevices by remember {
        mutableStateOf<List<PairedPrinterDevice>>(emptyList())
    }
    var selectedDeviceAddress by remember { mutableStateOf<String?>(null) }
    var isPrintingBt by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    fun refreshBluetoothDevices() {
        hasBtPermission = ReceiptPrinterHelper.hasBluetoothConnectPermission(context)
        bluetoothEnabled = ReceiptPrinterHelper.isBluetoothEnabled(context)
        val devices = if (hasBtPermission && bluetoothEnabled) {
            ReceiptPrinterHelper.getPairedBluetoothDevices(context)
        } else {
            emptyList()
        }
        pairedDevices = devices
        if (devices.isNotEmpty() && devices.none { it.address == selectedDeviceAddress }) {
            selectedDeviceAddress = devices.first().address
        } else if (devices.isEmpty()) {
            selectedDeviceAddress = null
        }
    }

    LaunchedEffect(Unit) {
        refreshBluetoothDevices()
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasBtPermission = granted
        refreshBluetoothDevices()
        if (!granted) {
            statusMessage = false to "Bluetooth permission denied. You can still use Android Print below."
        }
    }

    val qrPayload = remember(helpline, selectedQrMode, websiteUrl) {
        if (selectedQrMode == QrContentMode.WEBSITE && websiteUrl != null) {
            websiteUrl
        } else {
            buildVCardPayload(helpline)
        }
    }
    val qrMatrix = remember(qrPayload) { encodeQrBitMatrix(qrPayload) }
    val qrDescription = stringResource(R.string.cd_qr_code)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Print,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Print Support Slip",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // QR Mode Selector before printing
                if (websiteUrl != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "QR Code on Slip",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedQrMode == QrContentMode.WEBSITE,
                                onClick = { selectedQrMode = QrContentMode.WEBSITE },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("print_qr_mode_website"),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Website", maxLines = 1) }
                            )
                            FilterChip(
                                selected = selectedQrMode == QrContentMode.CONTACT_CARD,
                                onClick = { selectedQrMode = QrContentMode.CONTACT_CARD },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("print_qr_mode_contact"),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.ContactPhone,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Contact Card", maxLines = 1) }
                            )
                        }
                    }
                }

                // Live Paper Slip Preview (always high-contrast light paper look)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("print_slip_preview"),
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = helpline.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0E141B),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = helpline.organization,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center
                        )
                        HorizontalDivider(color = Color(0xFFE2E8F0))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Phone: ${helpline.phoneNumber}",
                                fontFamily = NumberFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF14253F)
                            )
                            if (!helpline.smsNumber.isNullOrBlank()) {
                                val smsText = if (!helpline.smsKeyword.isNullOrBlank()) {
                                    "SMS: Text ${helpline.smsKeyword} to ${helpline.smsNumber}"
                                } else {
                                    "SMS: ${helpline.smsNumber}"
                                }
                                Text(
                                    text = smsText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF1E293B)
                                )
                            }
                            if (websiteUrl != null) {
                                Text(
                                    text = "Web: $websiteUrl",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF1E293B),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "Hours: ${helpline.availability}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF475569)
                            )
                        }

                        if (qrMatrix != null) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .widthIn(max = 128.dp)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .semantics { contentDescription = qrDescription }
                                ) {
                                    val cols = qrMatrix.width
                                    val rows = qrMatrix.height
                                    val cellW = size.width / cols
                                    val cellH = size.height / rows
                                    val dark = Color(0xFF0E141B)
                                    for (y in 0 until rows) {
                                        for (x in 0 until cols) {
                                            if (qrMatrix.get(x, y)) {
                                                drawRect(
                                                    color = dark,
                                                    topLeft = Offset(x * cellW, y * cellH),
                                                    size = Size(cellW + 0.5f, cellH + 0.5f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = if (selectedQrMode == QrContentMode.WEBSITE && websiteUrl != null) {
                                "Scan QR for Website"
                            } else {
                                "Scan QR to Save Contact"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF475569)
                        )
                        HorizontalDivider(color = Color(0xFFE2E8F0))
                        Text(
                            text = "PocketBeacon • UK Support Reference",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                // Direct Bluetooth Thermal Printer Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (bluetoothEnabled) {
                                        Icons.Rounded.Bluetooth
                                    } else {
                                        Icons.Rounded.BluetoothDisabled
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Bluetooth Thermal Printer",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = { refreshBluetoothDevices() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("refresh_bt_printers_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh paired printers",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        when {
                            !hasBtPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                                Text(
                                    text = "Grant Bluetooth permission to list paired pocket thermal printers.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("grant_bt_permission_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Allow Bluetooth Access")
                                }
                            }

                            !ReceiptPrinterHelper.isBluetoothSupported(context) -> {
                                Text(
                                    text = "Bluetooth is unavailable on this device. Use Android Print below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            !bluetoothEnabled -> {
                                Text(
                                    text = "Turn on Bluetooth and pair your thermal printer to print directly.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = { ReceiptPrinterHelper.openBluetoothSettings(context) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open Bluetooth Settings")
                                }
                            }

                            pairedDevices.isEmpty() -> {
                                Text(
                                    text = "No paired Bluetooth devices found. Pair your printer in Bluetooth settings, then tap Refresh.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = { ReceiptPrinterHelper.openBluetoothSettings(context) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pair Printer in Settings")
                                }
                            }

                            else -> {
                                pairedDevices.forEach { device ->
                                    val isSelected = device.address == selectedDeviceAddress
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { selectedDeviceAddress = device.address },
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            }
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { selectedDeviceAddress = device.address }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = device.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (device.isLikelyPrinter) {
                                                        "Printer • ${device.address}"
                                                    } else {
                                                        "Paired device • ${device.address}"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Printer QR Mode",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        items(ThermalQrMode.entries, key = { it.code }) { mode ->
                                            FilterChip(
                                                selected = localThermalQrMode == mode,
                                                onClick = {
                                                    localThermalQrMode = mode
                                                    onSelectThermalQrMode(mode)
                                                },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("print_thermal_qr_mode_${mode.code}"),
                                                label = { Text(mode.label, maxLines = 1) }
                                            )
                                        }
                                    }
                                    Text(
                                        text = localThermalQrMode.hint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = {
                                        val targetAddr = selectedDeviceAddress ?: return@Button
                                        val targetName = pairedDevices
                                            .firstOrNull { it.address == targetAddr }
                                            ?.name ?: "printer"
                                        isPrintingBt = true
                                        statusMessage = null
                                        scope.launch {
                                            val bytes = EscPosReceiptBuilder.buildReceiptBytes(
                                                helpline = helpline,
                                                qrMode = selectedQrMode,
                                                qrMatrix = qrMatrix,
                                                thermalQrMode = localThermalQrMode
                                            )
                                            val result = ReceiptPrinterHelper.printEscPosOverBluetooth(
                                                context = context,
                                                deviceAddress = targetAddr,
                                                payload = bytes
                                            )
                                            isPrintingBt = false
                                            statusMessage = result.fold(
                                                onSuccess = { true to "Sent slip to $targetName" },
                                                onFailure = { err ->
                                                    false to (err.message ?: "Bluetooth print failed")
                                                }
                                            )
                                        }
                                    },
                                    enabled = !isPrintingBt && selectedDeviceAddress != null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("print_bluetooth_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    if (isPrintingBt) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Sending to Printer…")
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Bluetooth,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Send to Bluetooth Printer")
                                    }
                                }
                            }
                        }
                    }
                }

                // Status feedback banner
                statusMessage?.let { (ok, message) ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = if (ok) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = if (ok) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ok) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                        }
                    }
                }

                // Standard Android Print Fallback (PrintManager)
                OutlinedButton(
                    onClick = {
                        val started = ReceiptPrinterHelper.printViaAndroidPrintManager(
                            context = context,
                            helpline = helpline,
                            qrMode = selectedQrMode,
                            qrMatrix = qrMatrix
                        )
                        if (!started) {
                            statusMessage = false to "Android Print service is unavailable on this device."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("print_system_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Android Print / Save PDF")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("print_dialog_close_button")
            ) {
                Text("Close")
            }
        }
    )
}
