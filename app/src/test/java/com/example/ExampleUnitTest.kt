package com.example

import android.content.pm.PackageInstaller
import com.example.data.ApkUpdateDiagnostics
import com.example.data.AppUpdateClient
import com.example.data.AvailabilityStatusKind
import com.example.data.CharityAvailabilityEvaluator
import com.example.data.CharityLinkImporter
import com.example.data.HelplineContactProcessCatalog
import com.example.data.HelplineEntity
import com.example.data.HelplineRegion
import com.example.data.HelplineSeedData
import com.example.data.ImportSourceFormat
import com.example.data.PatrolThemeMode
import com.example.data.SafeguardingChecklistCatalog
import com.example.data.SafeguardingScenarioType
import com.example.data.SceneTriageFilter
import com.example.data.ServiceType
import com.example.data.UkCounty
import com.example.data.VictimLanguageCardCatalog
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
                val count = seeded.count { it.type == category }
                assertTrue("Expected at least 4 helplines for ${category.name}, found $count", count >= 4)
            }
        assertTrue("Expected expanded charity database (>= 85)", seeded.size >= 85)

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

        val nativeQrReceipt = EscPosReceiptBuilder.buildReceiptBytes(
            helpline = helpline,
            qrMode = QrContentMode.WEBSITE,
            thermalQrMode = com.example.data.ThermalQrMode.NATIVE_QR
        )
        val hasGsParenK = nativeQrReceipt.indices.any { idx ->
            idx + 2 < nativeQrReceipt.size &&
                nativeQrReceipt[idx] == 0x1D.toByte() &&
                nativeQrReceipt[idx + 1] == 0x28.toByte() &&
                nativeQrReceipt[idx + 2] == 0x6B.toByte()
        }
        assertTrue("Expected GS ( k native QR command", hasGsParenK)
        assertTrue(nativeQrReceipt.toString(Charsets.US_ASCII).contains(helpline.websiteUrl!!))

        val lineImageReceipt = EscPosReceiptBuilder.buildReceiptBytes(
            helpline = helpline,
            qrMode = QrContentMode.WEBSITE,
            thermalQrMode = com.example.data.ThermalQrMode.LINE_IMAGE
        )
        val hasEscAsterisk = lineImageReceipt.indices.any { idx ->
            idx + 2 < lineImageReceipt.size &&
                lineImageReceipt[idx] == 0x1B.toByte() &&
                lineImageReceipt[idx + 1] == 0x2A.toByte() &&
                lineImageReceipt[idx + 2] == 33.toByte()
        }
        assertTrue("Expected ESC * 24-dot bit-image command", hasEscAsterisk)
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

        assertEquals(
            ServiceType.WOMENS_SUPPORT,
            CharityLinkImporter.inferServiceType("", "Perinatal support for women")
        )
        assertEquals(
            ServiceType.MENS_SUPPORT,
            CharityLinkImporter.inferServiceType("", "Men's support and prostate helpline")
        )
        assertEquals(
            ServiceType.VETERANS_FORCES,
            CharityLinkImporter.inferServiceType("", "Armed forces veterans welfare")
        )
        assertEquals(
            ServiceType.LGBTQ_SUPPORT,
            CharityLinkImporter.inferServiceType("", "LGBTQ+ youth and family line")
        )
        assertEquals(
            ServiceType.REHABILITATION,
            CharityLinkImporter.inferServiceType("", "Probation offender resettlement and restorative justice")
        )
    }

    @Test
    fun contactProcess_resolvesFourStepsForEveryCharity() {
        val seeded = HelplineSeedData.getAllSeededHelplines()
        seeded.forEach { helpline ->
            val steps = HelplineContactProcessCatalog.resolveSteps(helpline)
            assertEquals("Expected 4 steps for ${helpline.name}", 4, steps.size)
            steps.forEachIndexed { idx, step ->
                assertEquals(idx + 1, step.number)
                assertTrue("Blank title on ${helpline.name}", step.title.isNotBlank())
                assertTrue("Blank description on ${helpline.name}", step.description.isNotBlank())
                assertEquals(idx == 3, step.isOfficerTip)
            }
        }

        val shout = seeded.first { it.seedKey == "uk_shout" }
        val shoutSteps = HelplineContactProcessCatalog.resolveSteps(shout)
        assertTrue(shoutSteps[0].title.contains("85258"))
        assertTrue(shoutSteps[1].description.contains("automated", ignoreCase = true))

        val ncdv = seeded.first { it.seedKey == "uk_ncdv" }
        val ncdvSteps = HelplineContactProcessCatalog.resolveSteps(ncdv)
        assertTrue(ncdvSteps[2].description.contains("FL401"))
        assertTrue(ncdvSteps[3].description.contains("Police", ignoreCase = true))

        val customHelpline = HelplineEntity(
            name = "Custom Local Trust",
            organization = "Custom Trust",
            phoneNumber = "01234 567890",
            regionCode = HelplineRegion.ENGLAND.code,
            serviceType = ServiceType.HOUSING_DEBT.name,
            summary = "Local housing charity",
            whatToExpect = "Call Monday to Friday",
            availability = "Mon-Fri",
            contactSteps = "1. Dial Direct: Ring duty desk\n2. Triage: Confirm postcode"
        )
        val customSteps = HelplineContactProcessCatalog.resolveSteps(customHelpline)
        assertEquals(4, customSteps.size)
        assertEquals("Dial Direct", customSteps[0].title)
        assertEquals("Ring duty desk", customSteps[0].description)
        assertEquals("Triage", customSteps[1].title)
        assertTrue(customSteps[3].isOfficerTip)
    }

    @Test
    fun ukAvailabilityEvaluator_and_sceneFilters_workAccurately() {
        val status247 = CharityAvailabilityEvaluator.evaluate("24/7 • Freephone", isoDay = 3, minuteOfDay = 3 * 60)
        assertEquals(AvailabilityStatusKind.OPEN_24_7, status247.kind)
        assertTrue(status247.isCurrentlyOpen)
        assertTrue(status247.is24x7)

        val calmOpen = CharityAvailabilityEvaluator.evaluate("Daily 5pm–Midnight • Free", isoDay = 2, minuteOfDay = 20 * 60)
        assertEquals(AvailabilityStatusKind.OPEN_NOW, calmOpen.kind)
        assertTrue(calmOpen.isCurrentlyOpen)

        val calmClosed = CharityAvailabilityEvaluator.evaluate("Daily 5pm–Midnight • Free", isoDay = 2, minuteOfDay = 14 * 60)
        assertEquals(AvailabilityStatusKind.CLOSED_NOW, calmClosed.kind)
        assertFalse(calmClosed.isCurrentlyOpen)

        val weekdayOpen = CharityAvailabilityEvaluator.evaluate("Mon–Fri 9am–5pm", isoDay = 3, minuteOfDay = 11 * 60)
        assertTrue(weekdayOpen.isCurrentlyOpen)
        val weekdayClosed = CharityAvailabilityEvaluator.evaluate("Mon–Fri 9am–5pm", isoDay = 6, minuteOfDay = 11 * 60)
        assertFalse(weekdayClosed.isCurrentlyOpen)

        val breathingTueNight = CharityAvailabilityEvaluator.evaluate("Mon–Thu 6pm–2am, Fri 6pm–Mon 6am", isoDay = 2, minuteOfDay = 1 * 60)
        assertTrue(breathingTueNight.isCurrentlyOpen)
        val breathingSun = CharityAvailabilityEvaluator.evaluate("Mon–Thu 6pm–2am, Fri 6pm–Mon 6am", isoDay = 7, minuteOfDay = 15 * 60)
        assertTrue(breathingSun.isCurrentlyOpen)
        val breathingWedNoon = CharityAvailabilityEvaluator.evaluate("Mon–Thu 6pm–2am, Fri 6pm–Mon 6am", isoDay = 3, minuteOfDay = 12 * 60)
        assertFalse(breathingWedNoon.isCurrentlyOpen)

        val youngMindsDay = CharityAvailabilityEvaluator.evaluate("Parents: Mon–Fri 9:30am–4pm • Youth SMS: 24/7", isoDay = 4, minuteOfDay = 10 * 60)
        assertTrue(youngMindsDay.isCurrentlyOpen)
        assertTrue(youngMindsDay.badgeText.contains("Open Now"))

        val seeded = HelplineSeedData.getAllSeededHelplines()
        val evaluated = seeded.associateWith { CharityAvailabilityEvaluator.evaluate(it.availability, isoDay = 3, minuteOfDay = 14 * 60) }
        evaluated.values.forEach { st ->
            assertTrue("Expected non-blank badgeText", st.badgeText.isNotBlank())
        }

        SceneTriageFilter.entries.forEach { scene ->
            val matchCount = seeded.count { helpline ->
                scene.matches(helpline, evaluated.getValue(helpline))
            }
            assertTrue("Expected matches for scene ${scene.name}", matchCount > 0)
        }
    }

    @Test
    fun handoffPack_shareTextAndEscPosBytes_encodeAllItems() {
        val pack = HelplineSeedData.getAllSeededHelplines().take(3)
        val shareText = EscPosReceiptBuilder.buildPackShareText(pack)
        assertTrue(shareText.contains("PocketBeacon"))
        pack.forEach { item ->
            assertTrue(shareText.contains(item.name))
            assertTrue(shareText.contains(item.phoneNumber))
        }

        val packBytes = EscPosReceiptBuilder.buildPackReceiptBytes(pack)
        val ascii = packBytes.toString(Charsets.US_ASCII)
        assertTrue(ascii.contains("PocketBeacon Pack"))
        assertTrue(ascii.contains("3 Support Contacts"))
        pack.forEach { item ->
            assertTrue(ascii.contains(item.phoneNumber))
        }
    }

    @Test
    fun rehabilitationCharities_coverAllUkNations_and_resolveBespokeGuides() {
        val seeded = HelplineSeedData.getAllSeededHelplines()
        val rehab = seeded.filter { it.type == ServiceType.REHABILITATION }
        assertTrue("Expected at least 18 rehabilitation charities, got ${rehab.size}", rehab.size >= 18)

        HelplineRegion.entries.forEach { region ->
            assertTrue(
                "Expected REHABILITATION charity for ${region.code}",
                rehab.any { it.regionCode == region.code }
            )
        }

        val expectedKeys = listOf(
            "uk_respect_phoneline", "uk_stop_it_now", "uk_safer_living_foundation",
            "uk_circles_uk", "uk_hampton_trust", "uk_make_a_change", "wales_make_a_change",
            "uk_nacro", "uk_unlock", "uk_prisoners_families", "uk_forward_trust",
            "uk_st_giles", "scot_sacro", "scot_apex_scotland", "ni_niacro",
            "uk_why_me", "uk_coram_leap", "uk_catch22", "uk_switchback", "uk_key4life"
        )
        expectedKeys.forEach { key ->
            val entity = seeded.firstOrNull { it.seedKey == key }
            assertNotNull("Missing seedKey $key", entity)
            val steps = HelplineContactProcessCatalog.resolveSteps(entity!!)
            assertEquals(4, steps.size)
            assertTrue("Expected officer tip on step 4 for $key", steps[3].isOfficerTip)
        }

        val respect = seeded.first { it.seedKey == "uk_respect_phoneline" }
        val respectStatus = CharityAvailabilityEvaluator.evaluate(respect.availability, isoDay = 3, minuteOfDay = 11 * 60)
        assertTrue(SceneTriageFilter.REHABILITATION.matches(respect, respectStatus))
        assertTrue(SceneTriageFilter.DOMESTIC_SAFE.matches(respect, respectStatus))
    }

    @Test
    fun appUpdateClient_normalizesRepoAndParsesGitHubRelease() {
        assertEquals("janionut23/App", AppUpdateClient.DEFAULT_REPO_SLUG)
        assertEquals("janionut23/App", AppUpdateClient.normalizeRepoSlug("janionut23/App"))
        assertEquals(
            "janionut23/App",
            AppUpdateClient.normalizeRepoSlug("https://github.com/janionut23/App/releases")
        )
        assertEquals(
            "janionut23/App",
            AppUpdateClient.normalizeRepoSlug("git@github.com:janionut23/App.git")
        )

        val releaseJson = """
            {
              "tag_name": "v1.2",
              "name": "PocketBeacon v1.2",
              "html_url": "https://github.com/janionut23/App/releases/tag/v1.2",
              "published_at": "2026-12-12T10:00:00Z",
              "body": "Added UK perpetrator rehabilitation charities.\n[build:4]",
              "assets": [
                {
                  "name": "PocketBeacon.apk",
                  "browser_download_url": "https://github.com/janionut23/App/releases/download/v1.2/PocketBeacon.apk"
                }
              ]
            }
        """.trimIndent()

        val release = AppUpdateClient.parseLatestReleaseJson(releaseJson, "janionut23/App")
        assertEquals("v1.2", release.tagName)
        assertEquals("1.2", release.versionName)
        assertEquals(4, release.versionCode)
        assertTrue(release.hasDirectApkAsset)
        assertEquals(
            "https://github.com/janionut23/App/releases/download/v1.2/PocketBeacon.apk",
            release.apkDownloadUrl
        )
        assertFalse(release.releaseNotes.contains("[build:4]"))
        assertTrue(release.releaseNotes.contains("rehabilitation charities"))

        assertTrue(AppUpdateClient.isRemoteReleaseNewer(release, currentVersionCode = 1, currentVersionName = "1.0"))
        assertFalse(AppUpdateClient.isRemoteReleaseNewer(release, currentVersionCode = 5, currentVersionName = "1.3"))

        val tagOnlyRelease = release.copy(versionCode = null, tagName = "v1.1", versionName = "1.1")
        assertTrue(AppUpdateClient.isRemoteReleaseNewer(tagOnlyRelease, currentVersionCode = 1, currentVersionName = "1.0"))
        assertFalse(AppUpdateClient.isRemoteReleaseNewer(tagOnlyRelease, currentVersionCode = 1, currentVersionName = "1.1"))
    }

    @Test
    fun expandedUkCharities_areUniqueAndHaveFourStepGuides() {
        val seeded = HelplineSeedData.getAllSeededHelplines()
        val seedKeys = seeded.mapNotNull { it.seedKey }
        assertEquals("Expected unique seedKeys across all seeded charities", seedKeys.size, seedKeys.toSet().size)
        assertTrue("Expected at least 120 seeded UK charities, got ${seeded.size}", seeded.size >= 120)

        val newKeys = listOf(
            "uk_tell_mama", "uk_cst", "uk_paladin", "uk_revenge_porn",
            "uk_napac", "uk_jewish_womens_aid", "scot_victim_support",
            "uk_brake", "uk_roadpeace", "uk_child_bereavement", "uk_winstons_wish",
            "uk_sobs", "uk_lullaby_trust", "uk_rethink", "uk_bipolar_uk",
            "uk_anxiety_uk", "uk_no_panic", "uk_bhf_heart", "uk_stroke_assoc",
            "uk_epilepsy_action"
        )
        newKeys.forEach { key ->
            val entity = seeded.firstOrNull { it.seedKey == key }
            assertNotNull("Missing expanded seedKey $key", entity)
            val steps = HelplineContactProcessCatalog.resolveSteps(entity!!)
            assertEquals("Expected 4 steps for $key", 4, steps.size)
            assertTrue("Expected officer tip on step 4 for $key", steps[3].isOfficerTip)
        }
    }

    @Test
    fun appUpdateClient_tokenNormalization_and_publicFallbackTagParsing() {
        assertEquals(null, AppUpdateClient.normalizeAccessToken(null))
        assertEquals(null, AppUpdateClient.normalizeAccessToken("   "))
        assertEquals("github_pat_abc123", AppUpdateClient.normalizeAccessToken("  github_pat_abc123 \n"))

        assertEquals(
            "v1.4.0",
            AppUpdateClient.extractTagFromReleasesRedirectUrl(
                "https://github.com/janionut23/App/releases/tag/v1.4.0?utm_source=test"
            )
        )
        assertEquals(
            null,
            AppUpdateClient.extractTagFromReleasesRedirectUrl("https://github.com/janionut23/App/releases")
        )

        val fallback = AppUpdateClient.buildFallbackRelease("janionut23/App", "v1.4.0")
        assertEquals("v1.4.0", fallback.tagName)
        assertEquals("1.4.0", fallback.versionName)
        assertTrue(fallback.hasDirectApkAsset)
        assertEquals(
            "https://github.com/janionut23/App/releases/download/v1.4.0/PocketBeacon.apk",
            fallback.apkDownloadUrl
        )
        assertEquals(
            "https://github.com/janionut23/App/releases/tag/v1.4.0",
            fallback.releasePageUrl
        )
    }

    @Test
    fun patrolThemeMode_and_safeguardingChecklists_areValid() {
        assertEquals(PatrolThemeMode.SYSTEM, PatrolThemeMode.fromCode(null))
        assertEquals(PatrolThemeMode.SYSTEM, PatrolThemeMode.fromCode("UNKNOWN"))
        assertEquals(PatrolThemeMode.DARK, PatrolThemeMode.fromCode("DARK"))
        assertEquals(PatrolThemeMode.LIGHT, PatrolThemeMode.fromCode("LIGHT"))

        val allItems = SafeguardingChecklistCatalog.allItems()
        assertEquals(allItems.size, allItems.map { it.id }.toSet().size)

        SafeguardingScenarioType.entries.forEach { scenario ->
            val items = SafeguardingChecklistCatalog.itemsForScenario(scenario)
            assertEquals("Expected 5 prompts for ${scenario.id}", 5, items.size)
            assertTrue(
                "Expected target filter or category for ${scenario.id}",
                scenario.targetSceneFilter != null || scenario.targetServiceType != null
            )
            items.forEach { item ->
                assertTrue(item.title.isNotBlank())
                assertTrue(item.guidance.isNotBlank())
            }
        }
    }

    @Test
    fun victimLanguageCardCatalog_covers14LanguagesRtlAndSharePack() {
        val languages = VictimLanguageCardCatalog.allLanguages
        assertEquals(14, languages.size)
        assertEquals(14, languages.map { it.code }.toSet().size)

        val expectedCodes = setOf(
            "pl", "ro", "uk", "ar", "ur", "pa", "bn",
            "tr", "cy", "pt", "es", "fr", "sq", "zh"
        )
        assertEquals(expectedCodes, languages.map { it.code }.toSet())

        languages.forEach { card ->
            assertTrue("Blank headline for ${card.code}", card.headline.isNotBlank())
            assertTrue("Blank message for ${card.code}", card.message.isNotBlank())
            assertTrue("Blank bulletFreeConfidential for ${card.code}", card.bulletFreeConfidential.isNotBlank())
            assertTrue("Blank bulletIndependent for ${card.code}", card.bulletIndependent.isNotBlank())
            assertTrue("Blank bulletInterpreter for ${card.code}", card.bulletInterpreter.isNotBlank())
            assertTrue("Blank helplineHeader for ${card.code}", card.helplineHeader.isNotBlank())
            assertEquals(card.code == "ar" || card.code == "ur", card.isRtl)
        }

        assertEquals("pl", VictimLanguageCardCatalog.findByCode("unknown").code)
        assertEquals("tr", VictimLanguageCardCatalog.findByCode("tr").code)
        assertEquals("uk", VictimLanguageCardCatalog.findByCode("uk").code)

        assertTrue(VictimLanguageCardCatalog.filterLanguages("ukrainian").any { it.code == "uk" })
        assertTrue(VictimLanguageCardCatalog.filterLanguages("welsh").any { it.code == "cy" })
        assertTrue(VictimLanguageCardCatalog.filterLanguages("العربية").any { it.code == "ar" })
        assertTrue(VictimLanguageCardCatalog.filterLanguages("").size == 14)

        val pack = HelplineSeedData.getAllSeededHelplines().filter { !it.smsNumber.isNullOrBlank() }.take(2)
        val ukCard = VictimLanguageCardCatalog.findByCode("uk")
        val msg = VictimLanguageCardCatalog.buildShareableMessage(ukCard, pack)
        assertTrue(msg.contains(ukCard.headline))
        assertTrue(msg.contains(ukCard.helplineHeader))
        assertTrue(msg.contains(VictimLanguageCardCatalog.ENGLISH_HEADLINE))
        pack.forEach { item ->
            assertTrue(msg.contains(item.name))
            assertTrue(msg.contains(item.phoneNumber))
            assertTrue(msg.contains(item.smsNumber!!))
        }
    }

    @Test
    fun apkUpdateDiagnostics_and_apiAssetParsing_workAccurately() {
        val releaseJson = """
            {
              "tag_name": "v1.5",
              "name": "PocketBeacon v1.5",
              "html_url": "https://github.com/janionut23/App/releases/tag/v1.5",
              "body": "[build:12]",
              "assets": [
                {
                  "name": "PocketBeacon.apk",
                  "url": "https://api.github.com/repos/janionut23/App/releases/assets/987654",
                  "browser_download_url": "https://github.com/janionut23/App/releases/download/v1.5/PocketBeacon.apk"
                }
              ]
            }
        """.trimIndent()
        val parsed = AppUpdateClient.parseLatestReleaseJson(releaseJson, "janionut23/App")
        assertEquals(
            "https://api.github.com/repos/janionut23/App/releases/assets/987654",
            parsed.apiAssetUrl
        )
        assertEquals(
            "https://github.com/janionut23/App/releases/download/v1.5/PocketBeacon.apk",
            parsed.apkDownloadUrl
        )

        assertTrue(ApkUpdateDiagnostics.isZipApkHeader(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x14)))
        assertFalse(ApkUpdateDiagnostics.isZipApkHeader("<!DOCTYPE html>".toByteArray()))
        assertFalse(ApkUpdateDiagnostics.isZipApkHeader(byteArrayOf(0x50, 0x4B)))

        val certA = ApkUpdateDiagnostics.formatShortSha256Fingerprint("key-a".toByteArray())
        val certB = ApkUpdateDiagnostics.formatShortSha256Fingerprint("key-b".toByteArray())
        assertTrue(certA.contains(":"))
        assertFalse(certA == certB)

        val validOutcome = ApkUpdateDiagnostics.evaluateCompatibility(
            installedPackageName = "com.aistudio.beaconline.rkpwzm",
            installedVersionCode = 5L,
            installedCertFingerprints = setOf(certA),
            isValidApkArchive = true,
            downloadedPackageName = "com.aistudio.beaconline.rkpwzm",
            downloadedVersionCode = 6L,
            downloadedCertFingerprints = setOf(certA)
        )
        assertTrue(validOutcome.packageNameMatches)
        assertTrue(validOutcome.signaturesMatch)
        assertFalse(validOutcome.isVersionDowngrade)
        assertEquals(null, validOutcome.blockerSummary)

        val mismatchOutcome = ApkUpdateDiagnostics.evaluateCompatibility(
            installedPackageName = "com.aistudio.beaconline.rkpwzm",
            installedVersionCode = 5L,
            installedCertFingerprints = setOf(certA),
            isValidApkArchive = true,
            downloadedPackageName = "com.aistudio.beaconline.rkpwzm",
            downloadedVersionCode = 6L,
            downloadedCertFingerprints = setOf(certB)
        )
        assertFalse(mismatchOutcome.signaturesMatch)
        assertTrue(mismatchOutcome.blockerSummary!!.contains("Signing certificate mismatch"))

        val downgradeOutcome = ApkUpdateDiagnostics.evaluateCompatibility(
            installedPackageName = "com.aistudio.beaconline.rkpwzm",
            installedVersionCode = 6L,
            installedCertFingerprints = setOf(certA),
            isValidApkArchive = true,
            downloadedPackageName = "com.aistudio.beaconline.rkpwzm",
            downloadedVersionCode = 4L,
            downloadedCertFingerprints = setOf(certA)
        )
        assertTrue(downgradeOutcome.isVersionDowngrade)
        assertTrue(downgradeOutcome.blockerSummary!!.contains("downgrade", ignoreCase = true))

        assertTrue(
            ApkUpdateDiagnostics.mapPackageInstallerStatus(
                PackageInstaller.STATUS_FAILURE_CONFLICT,
                "INSTALL_FAILED_UPDATE_INCOMPATIBLE"
            ).contains("Signing certificate mismatch")
        )
        assertTrue(
            ApkUpdateDiagnostics.mapPackageInstallerStatus(
                PackageInstaller.STATUS_FAILURE_INVALID,
                "INSTALL_FAILED_VERSION_DOWNGRADE"
            ).contains("downgrade", ignoreCase = true)
        )
    }

    @Test
    fun unifiedDebugKeystore_matchesExpectedCertificate() {
        val candidates = listOf(
            java.io.File("../debug.keystore"),
            java.io.File("debug.keystore"),
            java.io.File("app/debug.keystore")
        )
        val keystoreFile = candidates.firstOrNull { it.exists() }
        assertNotNull("debug.keystore file must exist in workspace", keystoreFile)
        val ks = java.security.KeyStore.getInstance(java.security.KeyStore.getDefaultType())
        keystoreFile!!.inputStream().use { ks.load(it, "android".toCharArray()) }
        val cert = ks.getCertificate("androiddebugkey")
        assertNotNull("Certificate with alias androiddebugkey must exist", cert)
        val shortFingerprint = ApkUpdateDiagnostics.formatShortSha256Fingerprint(cert.encoded)
        assertEquals("BD:69:5A:28:35:FA", shortFingerprint)
    }
}

