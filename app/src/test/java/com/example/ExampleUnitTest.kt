package com.example

import com.example.data.CharityLinkImporter
import com.example.data.HelplineRegion
import com.example.data.HelplineSeedData
import com.example.data.ImportSourceFormat
import com.example.data.ServiceType
import com.example.data.UkCounty
import com.example.print.EscPosReceiptBuilder
import com.example.ui.components.QrContentMode
import com.example.ui.components.buildVCardPayload
import com.example.ui.components.encodeQrBitMatrix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun ukData_and_noStatutoryEmergencyNumbers() {
        val seeded = HelplineSeedData.getAllSeededHelplines()
        HelplineRegion.entries.forEach { region ->
            assertTrue("Expected helplines for ${region.code}", seeded.any { it.regionCode == region.code })
        }

        ServiceType.directoryFilterTypes
            .filter { it != ServiceType.PERSONAL }
            .forEach { category ->
                assertTrue("Expected category ${category.name}", seeded.any { it.type == category })
            }

        val forbidden = setOf("999", "112", "101", "111")
        seeded.forEach { helpline ->
            assertTrue(
                "Unexpected statutory number ${helpline.phoneNumber}",
                helpline.phoneNumber.trim() !in forbidden
            )
            helpline.countyCode?.let { code ->
                assertNotNull("Unknown countyCode $code", UkCounty.fromCode(code))
            }
        }
    }

    @Test
    fun qrCode_and_escPosReceipt_encodeCleanly() {
        val helpline = HelplineSeedData.getAllSeededHelplines().first {
            !it.smsNumber.isNullOrBlank() && !it.websiteUrl.isNullOrBlank()
        }

        val vCard = buildVCardPayload(helpline)
        assertTrue(vCard.contains("BEGIN:VCARD"))
        assertTrue(vCard.contains("FN:${helpline.name}"))
        assertTrue(vCard.contains("TEL;TYPE=VOICE:${helpline.phoneNumber}"))
        assertTrue(vCard.contains("END:VCARD"))

        val qrWebsite = encodeQrBitMatrix(helpline.websiteUrl!!)
        assertNotNull(qrWebsite)
        assertTrue((qrWebsite?.width ?: 0) >= 21)

        val receipt = EscPosReceiptBuilder.buildReceiptBytes(
            helpline = helpline,
            qrMode = QrContentMode.WEBSITE
        )
        val ascii = receipt.toString(Charsets.US_ASCII)
        assertTrue(ascii.contains(helpline.name))
        assertTrue(ascii.contains("TEL: ${helpline.phoneNumber}"))
        assertTrue(ascii.contains("SMS:"))
        assertTrue(ascii.contains("WEB: ${helpline.websiteUrl}"))
        assertTrue(ascii.contains("HOURS:"))
        assertTrue(ascii.contains("PocketBeacon"))

        val hasGsV0 = receipt.indices.any { idx ->
            idx + 2 < receipt.size &&
                receipt[idx] == 0x1D.toByte() &&
                receipt[idx + 1] == 0x76.toByte() &&
                receipt[idx + 2] == 0x30.toByte()
        }
        assertTrue("Expected GS v 0 raster command", hasGsV0)
    }

    @Test
    fun charityLinkImporter_parsesJsonCsvAndWebpage() {
        val githubRaw = CharityLinkImporter.normalizeAndRewriteUrl(
            "https://github.com/user/repo/blob/main/uk-charities.json"
        )
        assertEquals("https://raw.githubusercontent.com/user/repo/main/uk-charities.json", githubRaw)

        val existing = HelplineSeedData.getAllSeededHelplines()
        val jsonPayload = """
            {
              "charities": [
                {
                  "name": "Essex Support Trust",
                  "phone": "01245 555 123",
                  "county": "Essex",
                  "category": "Domestic Abuse",
                  "website": "https://essexsupport.org.uk",
                  "availability": "Mon-Fri 9am-5pm"
                },
                {
                  "name": "Samaritans",
                  "phone": "116 123"
                }
              ]
            }
        """.trimIndent()
        val jsonResult = CharityLinkImporter.parseContent(
            sourceUrl = "https://example.org.uk/charities.json",
            rawContent = jsonPayload,
            contentType = "application/json",
            existingHelplines = existing
        )
        assertEquals(ImportSourceFormat.JSON, jsonResult.format)
        assertEquals(2, jsonResult.drafts.size)
        assertEquals("ESSEX", jsonResult.drafts[0].countyCode)
        assertEquals(HelplineRegion.ENGLAND.code, jsonResult.drafts[0].regionCode)
        assertEquals(ServiceType.DOMESTIC_ABUSE, jsonResult.drafts[0].serviceType)
        assertFalse(jsonResult.drafts[0].isDuplicate)
        assertTrue(jsonResult.drafts[1].isDuplicate)

        val csvPayload = """
            charity_name,phone,region,category,summary
            "Highland Care, Support",01463 555 900,Scotland,Housing,"Free local housing advice, Inverness"
        """.trimIndent()
        val csvResult = CharityLinkImporter.parseContent(
            sourceUrl = "https://example.org.uk/list.csv",
            rawContent = csvPayload,
            contentType = "text/csv",
            existingHelplines = existing
        )
        assertEquals(ImportSourceFormat.CSV, csvResult.format)
        assertEquals(1, csvResult.drafts.size)
        assertEquals("Highland Care, Support", csvResult.drafts[0].name)
        assertEquals(HelplineRegion.SCOTLAND.code, csvResult.drafts[0].regionCode)
        assertEquals(ServiceType.HOUSING_DEBT, csvResult.drafts[0].serviceType)

        val htmlPayload = """
            <!doctype html>
            <html>
              <head>
                <title>Beacon Youth Aid | Home</title>
                <meta name="description" content="Confidential youth housing and support charity across Kent." />
              </head>
              <body>
                <p>Call us 24/7 on <a href="tel:08088009988">0808 800 9988</a> or text YOUTH to 85258.</p>
              </body>
            </html>
        """.trimIndent()
        val webResult = CharityLinkImporter.parseContent(
            sourceUrl = "https://beaconyouthaid.org.uk",
            rawContent = htmlPayload,
            contentType = "text/html",
            existingHelplines = existing
        )
        assertEquals(ImportSourceFormat.WEBPAGE, webResult.format)
        assertEquals(1, webResult.drafts.size)
        val draft = webResult.drafts[0]
        assertEquals("Beacon Youth Aid", draft.name)
        assertEquals("08088009988", draft.phoneNumber)
        assertEquals("85258", draft.smsNumber)
        assertEquals("YOUTH", draft.smsKeyword)
        assertEquals("KENT", draft.countyCode)
        assertEquals("24/7", draft.availability)
    }
}
