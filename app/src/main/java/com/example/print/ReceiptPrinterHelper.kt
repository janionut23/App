package com.example.print

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.data.HelplineEntity
import com.example.data.ThermalQrMode
import com.example.ui.components.QrContentMode
import com.example.ui.components.buildVCardPayload
import com.example.ui.components.encodeQrBitMatrix
import com.google.zxing.common.BitMatrix
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.FileOutputStream
import java.util.UUID

data class PairedPrinterDevice(
    val name: String,
    val address: String,
    val isLikelyPrinter: Boolean
)

object EscPosReceiptBuilder {
    private val ESC_INIT = byteArrayOf(0x1B, 0x40)
    private val ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
    private val ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
    private val BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)
    private val BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)
    private val TEXT_NORMAL = byteArrayOf(0x1D, 0x21, 0x00)
    private val TEXT_DOUBLE_WH = byteArrayOf(0x1D, 0x21, 0x11)
    private val TEXT_DOUBLE_H = byteArrayOf(0x1D, 0x21, 0x01)
    private val FEED_LINES_4 = byteArrayOf(0x1B, 0x64, 0x04)
    private val PARTIAL_CUT = byteArrayOf(0x1D, 0x56, 0x42, 0x00)

    private const val LINE_WIDTH = 32
    private const val TARGET_QR_DOTS = 192
    private const val RASTER_STRIP_HEIGHT = 24

    fun buildReceiptBytes(
        helpline: HelplineEntity,
        qrMode: QrContentMode,
        qrMatrix: BitMatrix? = null,
        thermalQrMode: ThermalQrMode = ThermalQrMode.PACED_RASTER
    ): ByteArray {
        val websiteUrl = helpline.websiteUrl?.trim()?.takeIf { it.isNotBlank() }
        val effectiveMode = if (qrMode == QrContentMode.WEBSITE && websiteUrl != null) {
            QrContentMode.WEBSITE
        } else {
            QrContentMode.CONTACT_CARD
        }
        val qrPayload = if (effectiveMode == QrContentMode.WEBSITE && websiteUrl != null) {
            websiteUrl
        } else {
            buildVCardPayload(helpline)
        }
        val matrix = qrMatrix ?: encodeQrBitMatrix(qrPayload)

        val out = ByteArrayOutputStream()
        fun writeBytes(bytes: ByteArray) = out.write(bytes)
        fun writeLine(text: String = "") {
            val wrapped = wrapText(sanitizeAscii(text), LINE_WIDTH)
            wrapped.forEach { line ->
                out.write(line.toByteArray(Charsets.US_ASCII))
                out.write('\n'.code)
            }
        }

        writeBytes(ESC_INIT)
        writeBytes(ALIGN_CENTER)
        writeBytes(BOLD_ON)
        writeBytes(TEXT_DOUBLE_H)
        writeLine(helpline.name)
        writeBytes(TEXT_NORMAL)
        writeBytes(BOLD_OFF)
        writeLine(helpline.organization)
        writeLine("-".repeat(LINE_WIDTH))

        writeBytes(ALIGN_LEFT)
        writeBytes(BOLD_ON)
        writeBytes(TEXT_DOUBLE_H)
        writeLine("TEL: ${helpline.phoneNumber}")
        writeBytes(TEXT_NORMAL)
        writeBytes(BOLD_OFF)

        if (!helpline.smsNumber.isNullOrBlank()) {
            val smsLine = if (!helpline.smsKeyword.isNullOrBlank()) {
                "SMS: Text ${helpline.smsKeyword} to ${helpline.smsNumber}"
            } else {
                "SMS: ${helpline.smsNumber}"
            }
            writeLine(smsLine)
        }

        if (websiteUrl != null) {
            writeLine("WEB: $websiteUrl")
        }

        writeLine("HOURS: ${helpline.availability}")
        val areaLabel = helpline.county?.displayName ?: helpline.region.displayName
        writeLine("AREA: $areaLabel")
        writeLine("-".repeat(LINE_WIDTH))

        val hasQrContent = when (thermalQrMode) {
            ThermalQrMode.NATIVE_QR -> qrPayload.isNotBlank()
            ThermalQrMode.PACED_RASTER, ThermalQrMode.LINE_IMAGE -> matrix != null
        }

        if (hasQrContent) {
            writeBytes(ALIGN_CENTER)
            writeLine(
                if (effectiveMode == QrContentMode.WEBSITE) {
                    "Scan QR for Website"
                } else {
                    "Scan QR to Save Contact"
                }
            )
            out.write('\n'.code)
            when (thermalQrMode) {
                ThermalQrMode.NATIVE_QR -> writeBytes(encodePayloadToNativeEscPosQr(qrPayload))
                ThermalQrMode.PACED_RASTER -> matrix?.let { writeBytes(encodeBitMatrixToEscPosRaster(it)) }
                ThermalQrMode.LINE_IMAGE -> matrix?.let { writeBytes(encodeBitMatrixToEscPosBitImage(it)) }
            }
            out.write('\n'.code)
        }

        writeBytes(ALIGN_CENTER)
        writeLine("-".repeat(LINE_WIDTH))
        writeBytes(BOLD_ON)
        writeLine("PocketBeacon")
        writeBytes(BOLD_OFF)
        writeLine("UK Support Reference")
        writeBytes(FEED_LINES_4)
        writeBytes(PARTIAL_CUT)
        return out.toByteArray()
    }

    fun buildPackReceiptBytes(helplines: List<HelplineEntity>): ByteArray {
        val out = ByteArrayOutputStream()
        fun writeBytes(bytes: ByteArray) = out.write(bytes)
        fun writeLine(text: String = "") {
            val wrapped = wrapText(sanitizeAscii(text), LINE_WIDTH)
            wrapped.forEach { line ->
                out.write(line.toByteArray(Charsets.US_ASCII))
                out.write('\n'.code)
            }
        }

        writeBytes(ESC_INIT)
        writeBytes(ALIGN_CENTER)
        writeBytes(BOLD_ON)
        writeBytes(TEXT_DOUBLE_H)
        writeLine("PocketBeacon Pack")
        writeBytes(TEXT_NORMAL)
        writeBytes(BOLD_OFF)
        writeLine("${helplines.size} Support Contacts")
        writeLine("=".repeat(LINE_WIDTH))

        writeBytes(ALIGN_LEFT)
        helplines.forEachIndexed { idx, helpline ->
            writeBytes(BOLD_ON)
            writeLine("${idx + 1}. ${helpline.name}")
            writeLine("TEL: ${helpline.phoneNumber}")
            writeBytes(BOLD_OFF)
            if (!helpline.smsNumber.isNullOrBlank()) {
                val smsLine = if (!helpline.smsKeyword.isNullOrBlank()) {
                    "SMS: Text ${helpline.smsKeyword} to ${helpline.smsNumber}"
                } else {
                    "SMS: ${helpline.smsNumber}"
                }
                writeLine(smsLine)
            }
            writeLine("HOURS: ${helpline.availability}")
            helpline.websiteUrl?.trim()?.takeIf { it.isNotBlank() }?.let { url ->
                writeLine("WEB: $url")
            }
            writeLine("-".repeat(LINE_WIDTH))
        }

        writeBytes(ALIGN_CENTER)
        writeBytes(BOLD_ON)
        writeLine("PocketBeacon")
        writeBytes(BOLD_OFF)
        writeLine("UK Support Reference")
        writeBytes(FEED_LINES_4)
        writeBytes(PARTIAL_CUT)
        return out.toByteArray()
    }

    fun buildPackShareText(helplines: List<HelplineEntity>): String = buildString {
        appendLine("PocketBeacon • UK Support Contacts (${helplines.size})")
        appendLine()
        helplines.forEachIndexed { index, helpline ->
            appendLine("${index + 1}. ${helpline.name}")
            appendLine("   Call: ${helpline.phoneNumber}")
            if (!helpline.smsNumber.isNullOrBlank()) {
                if (!helpline.smsKeyword.isNullOrBlank()) {
                    appendLine("   Text: ${helpline.smsKeyword} to ${helpline.smsNumber}")
                } else {
                    appendLine("   SMS: ${helpline.smsNumber}")
                }
            }
            appendLine("   Hours: ${helpline.availability}")
            helpline.websiteUrl?.trim()?.takeIf { it.isNotBlank() }?.let { url ->
                appendLine("   Web: $url")
            }
            if (index != helplines.lastIndex) appendLine()
        }
    }.trim()

    fun encodePayloadToNativeEscPosQr(payload: String): ByteArray {
        val dataBytes = payload.trim().toByteArray(Charsets.UTF_8)
        if (dataBytes.isEmpty()) return ByteArray(0)
        val out = ByteArrayOutputStream(dataBytes.size + 40)

        // Select QR model: Model 2 (1D 28 6B 04 00 31 41 32 00)
        out.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x04, 0x00, 0x31, 0x41, 0x32, 0x00))

        // Set module size (4 or 5 dots so even dense vCards stay within 58mm 384-dot printheads)
        val moduleSize = if (dataBytes.size > 140) 4 else 5
        out.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x03, 0x00, 0x31, 0x43, moduleSize.toByte()))

        // Set error correction level M (0x31)
        out.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x03, 0x00, 0x31, 0x45, 0x31))

        // Store QR data in symbol storage (1D 28 6B pL pH 31 50 30 <data>)
        val storeLen = dataBytes.size + 3
        out.write(
            byteArrayOf(
                0x1D,
                0x28,
                0x6B,
                (storeLen and 0xFF).toByte(),
                ((storeLen shr 8) and 0xFF).toByte(),
                0x31,
                0x50,
                0x30
            )
        )
        out.write(dataBytes)

        // Print stored QR symbol (1D 28 6B 03 00 31 51 30)
        out.write(byteArrayOf(0x1D, 0x28, 0x6B, 0x03, 0x00, 0x31, 0x51, 0x30))
        return out.toByteArray()
    }

    fun encodeBitMatrixToEscPosRaster(matrix: BitMatrix): ByteArray {
        val rawW = matrix.width
        val rawH = matrix.height
        val scale = (TARGET_QR_DOTS / rawW.coerceAtLeast(1)).coerceIn(3, 6)
        val scaledW = rawW * scale
        val scaledH = rawH * scale
        val bytesPerRow = (scaledW + 7) / 8

        val out = ByteArrayOutputStream(64 + bytesPerRow * scaledH)
        var stripStartY = 0
        while (stripStartY < scaledH) {
            val stripH = (scaledH - stripStartY).coerceAtMost(RASTER_STRIP_HEIGHT)
            // GS v 0 m xL xH yL yH
            out.write(0x1D)
            out.write(0x76)
            out.write(0x30)
            out.write(0x00)
            out.write(bytesPerRow and 0xFF)
            out.write((bytesPerRow shr 8) and 0xFF)
            out.write(stripH and 0xFF)
            out.write((stripH shr 8) and 0xFF)

            for (localY in 0 until stripH) {
                val srcY = (stripStartY + localY) / scale
                for (byteCol in 0 until bytesPerRow) {
                    var byteVal = 0
                    for (bit in 0 until 8) {
                        val x = byteCol * 8 + bit
                        if (x < scaledW && matrix.get(x / scale, srcY)) {
                            byteVal = byteVal or (1 shl (7 - bit))
                        }
                    }
                    out.write(byteVal)
                }
            }
            stripStartY += stripH
        }
        return out.toByteArray()
    }

    fun encodeBitMatrixToEscPosBitImage(matrix: BitMatrix): ByteArray {
        val rawW = matrix.width
        val rawH = matrix.height
        val scale = (TARGET_QR_DOTS / rawW.coerceAtLeast(1)).coerceIn(3, 6)
        val scaledW = rawW * scale
        val scaledH = rawH * scale

        val out = ByteArrayOutputStream(64 + scaledW * ((scaledH + 7) / 8))
        // Set line spacing to 24 dots (ESC 3 24)
        out.write(byteArrayOf(0x1B, 0x33, 0x18))

        var bandStartY = 0
        while (bandStartY < scaledH) {
            // ESC * 33 nL nH (24-dot double-density bit-image)
            out.write(0x1B)
            out.write(0x2A)
            out.write(33)
            out.write(scaledW and 0xFF)
            out.write((scaledW shr 8) and 0xFF)

            for (x in 0 until scaledW) {
                val srcX = x / scale
                for (byteRow in 0 until 3) {
                    var colByte = 0
                    for (bit in 0 until 8) {
                        val y = bandStartY + byteRow * 8 + bit
                        if (y < scaledH && matrix.get(srcX, y / scale)) {
                            colByte = colByte or (1 shl (7 - bit))
                        }
                    }
                    out.write(colByte)
                }
            }
            out.write('\n'.code)
            bandStartY += 24
        }

        // Restore default line spacing (ESC 2)
        out.write(byteArrayOf(0x1B, 0x32))
        return out.toByteArray()
    }

    internal fun sanitizeAscii(input: String): String = input
        .replace('•', '-')
        .replace('–', '-')
        .replace('—', '-')
        .replace('’', '\'')
        .replace('‘', '\'')
        .replace('“', '"')
        .replace('”', '"')
        .map { ch -> if (ch.code in 32..126) ch else ' ' }
        .joinToString("")
        .trim()

    internal fun wrapText(text: String, maxChars: Int): List<String> {
        if (text.isEmpty()) return listOf("")
        if (text.length <= maxChars) return listOf(text)
        val result = mutableListOf<String>()
        var current = StringBuilder()
        for (word in text.split(" ")) {
            if (word.length > maxChars) {
                if (current.isNotEmpty()) {
                    result.add(current.toString())
                    current = StringBuilder()
                }
                var idx = 0
                while (idx < word.length) {
                    val end = (idx + maxChars).coerceAtMost(word.length)
                    result.add(word.substring(idx, end))
                    idx = end
                }
            } else if (current.isEmpty()) {
                current.append(word)
            } else if (current.length + 1 + word.length <= maxChars) {
                current.append(' ').append(word)
            } else {
                result.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) {
            result.add(current.toString())
        }
        return result
    }
}

object ReceiptPrinterHelper {
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val PRINTER_NAME_KEYWORDS = listOf(
        "print", "pos", "zebra", "brother", "epson", "star",
        "munbyn", "phomemo", "rongta", "bixolon", "thermal", "mpt", "zj", "rp", "spp"
    )

    fun hasBluetoothConnectPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isBluetoothSupported(context: Context): Boolean {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter != null
    }

    fun isBluetoothEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter?.isEnabled == true
    }

    @SuppressLint("MissingPermission")
    fun getPairedBluetoothDevices(context: Context): List<PairedPrinterDevice> {
        if (!hasBluetoothConnectPermission(context)) return emptyList()
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            ?: return emptyList()
        val adapter = manager.adapter ?: return emptyList()
        if (!adapter.isEnabled) return emptyList()

        return try {
            adapter.bondedDevices.orEmpty()
                .map { device ->
                    val deviceName = device.name?.takeIf { it.isNotBlank() } ?: device.address
                    val isImaging = device.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.IMAGING
                    val matchesKeyword = PRINTER_NAME_KEYWORDS.any { kw ->
                        deviceName.lowercase().contains(kw)
                    }
                    PairedPrinterDevice(
                        name = deviceName,
                        address = device.address,
                        isLikelyPrinter = isImaging || matchesKeyword
                    )
                }
                .sortedWith(
                    compareByDescending<PairedPrinterDevice> { it.isLikelyPrinter }
                        .thenBy { it.name.lowercase() }
                )
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    fun openBluetoothSettings(context: Context): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun printEscPosOverBluetooth(
        context: Context,
        deviceAddress: String,
        payload: ByteArray
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!hasBluetoothConnectPermission(context)) {
            return@withContext Result.failure(IllegalStateException("Bluetooth permission required"))
        }
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            ?: return@withContext Result.failure(IllegalStateException("Bluetooth is unavailable on this device"))
        val adapter = manager.adapter
            ?: return@withContext Result.failure(IllegalStateException("No Bluetooth adapter found"))
        if (!adapter.isEnabled) {
            return@withContext Result.failure(IllegalStateException("Please turn on Bluetooth and try again"))
        }

        val device = try {
            adapter.getRemoteDevice(deviceAddress)
        } catch (_: Exception) {
            return@withContext Result.failure(IllegalArgumentException("Invalid Bluetooth printer address"))
        }

        var socket: android.bluetooth.BluetoothSocket? = null
        try {
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.connect()
            val stream = socket.outputStream
            val chunkSize = 192
            var offset = 0
            while (offset < payload.size) {
                val len = (payload.size - offset).coerceAtMost(chunkSize)
                stream.write(payload, offset, len)
                stream.flush()
                offset += len
                if (offset < payload.size) {
                    delay(20)
                }
            }
            delay(400)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    "Could not connect to printer. Ensure it is powered on, paired, and within range.",
                    e
                )
            )
        } finally {
            try {
                socket?.close()
            } catch (_: Exception) {
            }
        }
    }

    fun printViaAndroidPrintManager(
        context: Context,
        helpline: HelplineEntity,
        qrMode: QrContentMode,
        qrMatrix: BitMatrix?
    ): Boolean {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: return false
        val jobName = "PocketBeacon - ${helpline.name}"
        val adapter = SupportSlipPrintAdapter(
            context = context,
            helpline = helpline,
            qrMode = qrMode,
            qrMatrix = qrMatrix
        )
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
        return true
    }

    fun printPackViaAndroidPrintManager(
        context: Context,
        helplines: List<HelplineEntity>
    ): Boolean {
        if (helplines.isEmpty()) return false
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: return false
        val jobName = "PocketBeacon - Handoff Pack (${helplines.size})"
        val adapter = HandoffPackPrintAdapter(
            context = context,
            helplines = helplines
        )
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
        return true
    }
}

private class SupportSlipPrintAdapter(
    private val context: Context,
    private val helpline: HelplineEntity,
    private val qrMode: QrContentMode,
    private val qrMatrix: BitMatrix?
) : PrintDocumentAdapter() {
    private var printAttributes: PrintAttributes? = null

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }
        printAttributes = newAttributes
        val info = PrintDocumentInfo.Builder("pocketbeacon_slip.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(1)
            .build()
        callback.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        val attrs = printAttributes ?: PrintAttributes.Builder().build()
        val pdfDocument = PrintedPdfDocument(context, attrs)
        try {
            if (cancellationSignal?.isCanceled == true) {
                callback.onWriteCancelled()
                return
            }
            val page = pdfDocument.startPage(0)
            drawSlipPage(page.canvas, page.info.pageWidth.toFloat(), page.info.pageHeight.toFloat())
            pdfDocument.finishPage(page)

            FileOutputStream(destination.fileDescriptor).use { out ->
                pdfDocument.writeTo(out)
            }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
            callback.onWriteFailed(e.message)
        } finally {
            pdfDocument.close()
        }
    }

    private fun drawSlipPage(canvas: android.graphics.Canvas, pageW: Float, pageH: Float) {
        val margin = 36f
        val contentW = (pageW - margin * 2).coerceAtLeast(180f)
        var y = margin

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#14253F")
            style = Paint.Style.FILL
        }
        val headerRect = RectF(margin, y, margin + contentW, y + 48f)
        canvas.drawRoundRect(headerRect, 8f, 8f, headerPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("PocketBeacon • Support Information Slip", margin + 16f, y + 30f, brandPaint)
        y += 70f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        y = drawWrappedText(canvas, helpline.name, margin, y, contentW, titlePaint, 26f)
        y += 4f

        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        y = drawWrappedText(canvas, helpline.organization, margin, y, contentW, mutedPaint, 18f)
        y += 14f

        val dividerPaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1.5f
        }
        canvas.drawLine(margin, y, margin + contentW, y, dividerPaint)
        y += 22f

        val phonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0E141B")
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("Phone: ${helpline.phoneNumber}", margin, y, phonePaint)
        y += 26f

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        if (!helpline.smsNumber.isNullOrBlank()) {
            val smsText = if (!helpline.smsKeyword.isNullOrBlank()) {
                "SMS: Text ${helpline.smsKeyword} to ${helpline.smsNumber}"
            } else {
                "SMS: ${helpline.smsNumber}"
            }
            y = drawWrappedText(canvas, smsText, margin, y, contentW, bodyPaint, 18f)
            y += 4f
        }

        val websiteUrl = helpline.websiteUrl?.trim()?.takeIf { it.isNotBlank() }
        if (websiteUrl != null) {
            y = drawWrappedText(canvas, "Website: $websiteUrl", margin, y, contentW, bodyPaint, 18f)
            y += 4f
        }

        y = drawWrappedText(canvas, "Availability: ${helpline.availability}", margin, y, contentW, bodyPaint, 18f)
        y += 4f
        val area = helpline.county?.displayName ?: helpline.region.displayName
        y = drawWrappedText(canvas, "Coverage: $area", margin, y, contentW, bodyPaint, 18f)
        y += 16f

        val effectiveMode = if (qrMode == QrContentMode.WEBSITE && websiteUrl != null) {
            QrContentMode.WEBSITE
        } else {
            QrContentMode.CONTACT_CARD
        }
        val payload = if (effectiveMode == QrContentMode.WEBSITE && websiteUrl != null) {
            websiteUrl
        } else {
            buildVCardPayload(helpline)
        }
        val matrix = qrMatrix ?: encodeQrBitMatrix(payload)

        if (matrix != null) {
            val qrSize = minOf(168f, contentW * 0.55f, (pageH - y - 64f).coerceAtLeast(80f))
            val qrLeft = margin + (contentW - qrSize) / 2f
            val qrPaint = Paint().apply {
                color = Color.BLACK
                style = Paint.Style.FILL
            }
            val cellW = qrSize / matrix.width
            val cellH = qrSize / matrix.height
            for (row in 0 until matrix.height) {
                for (col in 0 until matrix.width) {
                    if (matrix.get(col, row)) {
                        canvas.drawRect(
                            qrLeft + col * cellW,
                            y + row * cellH,
                            qrLeft + (col + 1) * cellW,
                            y + (row + 1) * cellH,
                            qrPaint
                        )
                    }
                }
            }
            y += qrSize + 18f

            val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.DKGRAY
                textSize = 12f
                textAlign = Paint.Align.CENTER
            }
            val caption = if (effectiveMode == QrContentMode.WEBSITE) {
                "Scan with camera to open website"
            } else {
                "Scan with camera to save contact"
            }
            canvas.drawText(caption, margin + contentW / 2f, y, captionPaint)
            y += 20f
        }

        canvas.drawLine(margin, y, margin + contentW, y, dividerPaint)
        y += 18f
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("PocketBeacon • UK Support Reference", margin + contentW / 2f, y, footerPaint)
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        var remaining = text.trim()
        while (remaining.isNotEmpty()) {
            val count = paint.breakText(remaining, true, maxWidth, null).coerceAtLeast(1)
            val line = remaining.substring(0, count).trimEnd()
            canvas.drawText(line, x, y, paint)
            remaining = remaining.substring(count).trimStart()
            if (remaining.isNotEmpty()) {
                y += lineHeight
            }
        }
        return y + lineHeight * 0.45f
    }
}

private class HandoffPackPrintAdapter(
    private val context: Context,
    private val helplines: List<HelplineEntity>
) : PrintDocumentAdapter() {
    private var printAttributes: PrintAttributes? = null

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }
        printAttributes = newAttributes
        val info = PrintDocumentInfo.Builder("pocketbeacon_handoff_pack.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(1)
            .build()
        callback.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        val attrs = printAttributes ?: PrintAttributes.Builder().build()
        val pdfDocument = PrintedPdfDocument(context, attrs)
        try {
            if (cancellationSignal?.isCanceled == true) {
                callback.onWriteCancelled()
                return
            }
            val page = pdfDocument.startPage(0)
            drawPackPage(page.canvas, page.info.pageWidth.toFloat(), page.info.pageHeight.toFloat())
            pdfDocument.finishPage(page)

            FileOutputStream(destination.fileDescriptor).use { out ->
                pdfDocument.writeTo(out)
            }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
            callback.onWriteFailed(e.message)
        } finally {
            pdfDocument.close()
        }
    }

    private fun drawPackPage(canvas: android.graphics.Canvas, pageW: Float, pageH: Float) {
        val margin = 36f
        val contentW = (pageW - margin * 2).coerceAtLeast(180f)
        var y = margin

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#14253F")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(margin, y, margin + contentW, y + 48f), 8f, 8f, headerPaint)
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(
            "PocketBeacon • UK Support Pack (${helplines.size})",
            margin + 16f,
            y + 30f,
            brandPaint
        )
        y += 66f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val phonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F766E")
            textSize = 15f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 11.5f
        }
        val dividerPaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        helplines.forEachIndexed { idx, helpline ->
            if (y > pageH - 80f) return@forEachIndexed
            y = drawPackText(canvas, "${idx + 1}. ${helpline.name} (${helpline.type.label})", margin, y, contentW, titlePaint, 18f)
            canvas.drawText("Call: ${helpline.phoneNumber}", margin + 10f, y, phonePaint)
            y += 17f
            if (!helpline.smsNumber.isNullOrBlank()) {
                val sms = if (!helpline.smsKeyword.isNullOrBlank()) {
                    "SMS: Text ${helpline.smsKeyword} to ${helpline.smsNumber}"
                } else {
                    "SMS: ${helpline.smsNumber}"
                }
                y = drawPackText(canvas, sms, margin + 10f, y, contentW - 10f, bodyPaint, 15f)
            }
            y = drawPackText(canvas, "Hours: ${helpline.availability}", margin + 10f, y, contentW - 10f, bodyPaint, 15f)
            helpline.websiteUrl?.trim()?.takeIf { it.isNotBlank() }?.let { url ->
                y = drawPackText(canvas, "Web: $url", margin + 10f, y, contentW - 10f, bodyPaint, 15f)
            }
            y += 4f
            canvas.drawLine(margin, y, margin + contentW, y, dividerPaint)
            y += 14f
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            textSize = 10.5f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "PocketBeacon • UK Support Reference (Free & Confidential Options)",
            margin + contentW / 2f,
            (pageH - 24f).coerceAtLeast(y + 12f),
            footerPaint
        )
    }

    private fun drawPackText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        var remaining = text.trim()
        while (remaining.isNotEmpty()) {
            val count = paint.breakText(remaining, true, maxWidth, null).coerceAtLeast(1)
            val line = remaining.substring(0, count).trimEnd()
            canvas.drawText(line, x, y, paint)
            remaining = remaining.substring(count).trimStart()
            if (remaining.isNotEmpty()) {
                y += lineHeight
            }
        }
        return y + lineHeight * 0.45f
    }
}
