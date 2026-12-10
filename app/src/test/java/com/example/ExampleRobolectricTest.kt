package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.HelplineRegion
import com.example.data.HelplineSeedData
import com.example.data.ServiceType
import com.example.data.UkCounty
import com.example.print.EscPosReceiptBuilder
import com.example.ui.components.QrContentMode
import com.example.ui.components.buildVCardPayload
import com.example.ui.components.encodeQrBitMatrix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("PocketBeacon", appName)
    }

    @Test
    fun `seed data covers UK nations counties and all issue categories`() {
        val seeded = HelplineSeedData.getAllSeededHelplines()
        HelplineRegion.entries.forEach { region ->
            val regionItems = seeded.filter { it.regionCode == region.code }
            assertTrue("Expected helplines for ${region.code}", regionItems.isNotEmpty())
        }

        // Verify all public issue categories are populated
        ServiceType.directoryFilterTypes
            .filter { it != ServiceType.PERSONAL }
            .forEach { category ->
                assertTrue(
                    "Expected seeded entries for category ${category.name}",
                    seeded.any { it.type == category }
                )
            }

        // Verify all 4 UK nations have counties registered and county-specific charities seeded
        listOf(
            HelplineRegion.ENGLAND,
            HelplineRegion.SCOTLAND,
            HelplineRegion.WALES,
            HelplineRegion.NORTHERN_IRELAND
        ).forEach { nation ->
            assertTrue(
                "Expected counties for ${nation.code}",
                UkCounty.byNation(nation).isNotEmpty()
            )
            assertTrue(
                "Expected county-specific charities for ${nation.code}",
                seeded.any { it.regionCode == nation.code && it.countyCode != null }
            )
        }

        // Verify UK & European statutory emergency numbers (999, 112, 101, 111) are excluded
        val forbiddenNumbers = setOf("999", "112", "101", "111")
        seeded.forEach { helpline ->
            assertTrue(
                "Unexpected statutory emergency number ${helpline.phoneNumber} on ${helpline.name}",
                helpline.phoneNumber.trim() !in forbiddenNumbers
            )
        }

        // Verify all countyCodes in seed data map cleanly to UkCounty enum
        seeded.mapNotNull { it.countyCode }.forEach { code ->
            assertTrue("Unknown countyCode $code", UkCounty.fromCode(code) != null)
        }
    }

    @Test
    fun `generates valid vCard and QR matrices for website and contact details`() {
        val helpline = HelplineSeedData.getAllSeededHelplines().first { !it.websiteUrl.isNullOrBlank() }

        val vCard = buildVCardPayload(helpline)
        assertTrue(vCard.contains("BEGIN:VCARD"))
        assertTrue(vCard.contains("FN:${helpline.name}"))
        assertTrue(vCard.contains("TEL;TYPE=VOICE:${helpline.phoneNumber}"))
        assertTrue(vCard.contains("URL:${helpline.websiteUrl}"))
        assertTrue(vCard.contains("END:VCARD"))

        val contactQr = encodeQrBitMatrix(vCard)
        assertNotNull(contactQr)
        assertTrue((contactQr?.width ?: 0) >= 21)

        val websiteQr = encodeQrBitMatrix(helpline.websiteUrl!!)
        assertNotNull(websiteQr)
        assertTrue((websiteQr?.width ?: 0) >= 21)
    }

    @Test
    fun `builds ESC POS thermal receipt with charity info SMS availability footer and raster QR`() {
        val helplineWithSms = HelplineSeedData.getAllSeededHelplines().first {
            !it.smsNumber.isNullOrBlank() && !it.websiteUrl.isNullOrBlank()
        }

        val websiteReceipt = EscPosReceiptBuilder.buildReceiptBytes(
            helpline = helplineWithSms,
            qrMode = QrContentMode.WEBSITE
        )
        val asciiWebsite = websiteReceipt.toString(Charsets.US_ASCII)
        assertTrue(asciiWebsite.contains(helplineWithSms.name))
        assertTrue(asciiWebsite.contains("TEL: ${helplineWithSms.phoneNumber}"))
        assertTrue(asciiWebsite.contains("SMS:"))
        assertTrue(asciiWebsite.contains("WEB: ${helplineWithSms.websiteUrl}"))
        assertTrue(asciiWebsite.contains("HOURS:"))
        assertTrue(asciiWebsite.contains("Scan QR for Website"))
        assertTrue(asciiWebsite.contains("PocketBeacon"))

        // Verify GS v 0 raster command (0x1D 0x76 0x30) is embedded
        val hasGsV0 = websiteReceipt.indices.any { idx ->
            idx + 2 < websiteReceipt.size &&
                websiteReceipt[idx] == 0x1D.toByte() &&
                websiteReceipt[idx + 1] == 0x76.toByte() &&
                websiteReceipt[idx + 2] == 0x30.toByte()
        }
        assertTrue("Expected GS v 0 raster QR command in ESC/POS bytes", hasGsV0)

        val contactReceipt = EscPosReceiptBuilder.buildReceiptBytes(
            helpline = helplineWithSms,
            qrMode = QrContentMode.CONTACT_CARD
        )
        assertTrue(contactReceipt.toString(Charsets.US_ASCII).contains("Scan QR to Save Contact"))
    }
}
