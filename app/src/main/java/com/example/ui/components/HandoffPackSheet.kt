package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HelplineEntity
import com.example.data.OpenStatusState
import com.example.data.VictimLanguageCardCatalog
import com.example.print.EscPosReceiptBuilder
import com.example.print.PairedPrinterDevice
import com.example.print.ReceiptPrinterHelper
import com.example.ui.BeaconViewModel
import com.example.ui.theme.NumberFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandoffPackSheet(
    items: List<HelplineEntity>,
    openStatuses: Map<Long, OpenStatusState>,
    onRemoveItem: (Long) -> Unit,
    onClearPack: () -> Unit,
    onDismiss: () -> Unit,
    onCopySuccess: (Int) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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
            statusMessage = false to "Bluetooth permission denied. You can still copy, share, or use Android Print."
        }
    }

    var selectedLanguageCode by remember { mutableStateOf<String?>(null) }
    val selectedLanguage = remember(selectedLanguageCode) {
        selectedLanguageCode?.let { VictimLanguageCardCatalog.findByCode(it) }
    }
    val shareText = remember(items, selectedLanguage) {
        if (selectedLanguage != null) {
            VictimLanguageCardCatalog.buildShareableMessage(
                card = selectedLanguage,
                helplines = items
            )
        } else {
            EscPosReceiptBuilder.buildPackShareText(items)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sheet Header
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
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAddCheck,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Multi-Charity Handoff Pack",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${items.size} of ${BeaconViewModel.MAX_HANDOFF_PACK_SIZE} charities ready to hand over",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TextButton(
                    onClick = onClearPack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("pack_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear")
                }
            }

            // Optional 14-Language Victim Reassurance Header
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Victim Language Header (Optional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "lang_en_only") {
                        FilterChip(
                            selected = selectedLanguage == null,
                            onClick = { selectedLanguageCode = null },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pack_language_chip_en"),
                            label = { Text("English Only") }
                        )
                    }
                    items(VictimLanguageCardCatalog.allLanguages, key = { it.code }) { card ->
                        FilterChip(
                            selected = selectedLanguage?.code == card.code,
                            onClick = {
                                selectedLanguageCode = if (selectedLanguage?.code == card.code) {
                                    null
                                } else {
                                    card.code
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pack_language_chip_${card.code}"),
                            label = { Text(card.nativeName) }
                        )
                    }
                }

                if (selectedLanguage != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pack_language_preview_card"),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (selectedLanguage.isRtl) {
                                LayoutDirection.Rtl
                            } else {
                                LayoutDirection.Ltr
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${selectedLanguage.nativeName} (${selectedLanguage.englishName})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = selectedLanguage.headline,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = selectedLanguage.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "• ${selectedLanguage.bulletFreeConfidential}\n• ${selectedLanguage.bulletInterpreter}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Selected Charities List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEachIndexed { idx, helpline ->
                    val style = serviceVisualStyle(helpline.type)
                    val openStatus = openStatuses[helpline.id]
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pack_item_card_${helpline.id}"),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = style.accentColor,
                                shape = CircleShape,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.surface
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = helpline.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f, fill = false),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = helpline.phoneNumber,
                                        fontFamily = NumberFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (openStatus != null) {
                                        OpenStatusPill(status = openStatus)
                                    }
                                }

                                if (!helpline.smsNumber.isNullOrBlank()) {
                                    val smsLine = if (!helpline.smsKeyword.isNullOrBlank()) {
                                        "SMS: Text ${helpline.smsKeyword} to ${helpline.smsNumber}"
                                    } else {
                                        "SMS: ${helpline.smsNumber}"
                                    }
                                    Text(
                                        text = smsLine,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onRemoveItem(helpline.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("pack_remove_${helpline.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove ${helpline.name} from pack",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Quick Handoff Actions (Copy All + Share/SMS + System Print)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Handover Actions",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            copyPhoneToClipboard(
                                context = context,
                                label = "PocketBeacon Support Pack",
                                number = shareText
                            )
                            statusMessage = true to "Copied ${items.size} support contacts to clipboard"
                            onCopySuccess(items.size)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("pack_copy_all_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy All", maxLines = 1)
                    }

                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "UK Support Contacts (${items.size})")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            val chooser = Intent.createChooser(sendIntent, "Share Support Pack")
                            runCatching {
                                context.startActivity(chooser)
                            }.onFailure {
                                statusMessage = false to "No messaging or share app available on this device."
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("pack_share_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share / SMS", maxLines = 1)
                    }
                }

                OutlinedButton(
                    onClick = {
                        val started = ReceiptPrinterHelper.printPackViaAndroidPrintManager(
                            context = context,
                            helplines = items
                        )
                        if (!started) {
                            statusMessage = false to "Android Print service is unavailable on this device."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("pack_print_system_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Print Combined Slip (PDF / System)")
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
                                text = "Bluetooth Thermal Print Pack",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = { refreshBluetoothDevices() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pack_refresh_bt_button")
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
                                text = "Grant Bluetooth permission to print this combined pack on a pocket thermal printer.",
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
                                    .testTag("pack_grant_bt_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Allow Bluetooth Access")
                            }
                        }

                        !ReceiptPrinterHelper.isBluetoothSupported(context) -> {
                            Text(
                                text = "Bluetooth is unavailable on this device. Use Copy, Share, or System Print above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        !bluetoothEnabled -> {
                            Text(
                                text = "Turn on Bluetooth and pair your thermal printer to print this combined slip.",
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

                            Button(
                                onClick = {
                                    val targetAddr = selectedDeviceAddress ?: return@Button
                                    val targetName = pairedDevices
                                        .firstOrNull { it.address == targetAddr }
                                        ?.name ?: "printer"
                                    isPrintingBt = true
                                    statusMessage = null
                                    scope.launch {
                                        val bytes = EscPosReceiptBuilder.buildPackReceiptBytes(items)
                                        val result = ReceiptPrinterHelper.printEscPosOverBluetooth(
                                            context = context,
                                            deviceAddress = targetAddr,
                                            payload = bytes
                                        )
                                        isPrintingBt = false
                                        statusMessage = result.fold(
                                            onSuccess = { true to "Sent pack slip to $targetName" },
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
                                    .testTag("pack_print_bluetooth_button"),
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
                                    Text("Sending Pack to Printer…")
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Bluetooth,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Print Pack on Thermal Printer")
                                }
                            }
                        }
                    }
                }
            }

            // Status Feedback Banner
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

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
