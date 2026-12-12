package com.example.data

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.Charset
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class ImportSourceFormat(val label: String) {
    WEBPAGE("Webpage"),
    JSON("JSON Feed"),
    CSV("CSV Feed")
}

data class ImportCharityDraft(
    val draftId: String = UUID.randomUUID().toString(),
    val name: String,
    val organization: String,
    val phoneNumber: String,
    val smsNumber: String? = null,
    val smsKeyword: String? = null,
    val websiteUrl: String? = null,
    val regionCode: String = HelplineRegion.UK_WIDE.code,
    val countyCode: String? = null,
    val serviceType: ServiceType = ServiceType.SUICIDE_MENTAL,
    val summary: String = "",
    val availability: String = "Check charity website for hours",
    val whatToExpect: String = "",
    val languages: String = "English",
    val contactSteps: String = "",
    val detectedPhoneOptions: List<String> = emptyList(),
    val selected: Boolean = true,
    val isDuplicate: Boolean = false
)

data class ImportParseResult(
    val sourceUrl: String,
    val format: ImportSourceFormat,
    val drafts: List<ImportCharityDraft>
)

object CharityLinkImporter {

    private const val MAX_BYTES = 2 * 1024 * 1024 // 2 MB cap
    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val MAX_REDIRECTS = 5

    suspend fun fetchAndParse(
        rawUrl: String,
        existingHelplines: List<HelplineEntity>
    ): ImportParseResult = withContext(Dispatchers.IO) {
        val normalizedUrl = normalizeAndRewriteUrl(rawUrl)
        val fetched = fetchUrl(normalizedUrl)
        val parsed = parseContent(
            sourceUrl = fetched.finalUrl,
            rawContent = fetched.body,
            contentType = fetched.contentType,
            existingHelplines = existingHelplines
        )
        if (parsed.drafts.isEmpty()) {
            throw IllegalArgumentException(
                "No charity entries could be extracted from that link. Try a charity homepage, contact page, JSON feed, or CSV link."
            )
        }
        parsed
    }

    fun normalizeAndRewriteUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        require(trimmed.isNotEmpty()) { "Please enter a website, JSON, or CSV link." }

        val withScheme = when {
            trimmed.startsWith("https://", ignoreCase = true) ||
                trimmed.startsWith("http://", ignoreCase = true) -> trimmed
            trimmed.contains("://") ->
                throw IllegalArgumentException("Only http:// and https:// web links are supported.")
            else -> "https://$trimmed"
        }

        val url = runCatching { URL(withScheme) }.getOrElse {
            throw IllegalArgumentException("That does not look like a valid web link.")
        }
        if (url.host.isNullOrBlank()) {
            throw IllegalArgumentException("Please enter a valid web link with a domain name.")
        }

        // Convert GitHub blob links for JSON/CSV files to raw download URLs automatically.
        val githubBlobMatch = Regex(
            "^https?://github\\.com/([^/]+)/([^/]+)/blob/([^/]+)/(.+\\.(json|csv))(\\?.*)?$",
            RegexOption.IGNORE_CASE
        ).matchEntire(withScheme)
        if (githubBlobMatch != null) {
            val (owner, repo, branch, path) = githubBlobMatch.destructured
            return "https://raw.githubusercontent.com/$owner/$repo/$branch/$path"
        }

        // Convert Google Sheets share links to CSV export links automatically.
        val sheetsMatch = Regex(
            "^https?://docs\\.google\\.com/spreadsheets/d/([a-zA-Z0-9_-]+)(?:/.*)?$",
            RegexOption.IGNORE_CASE
        ).matchEntire(withScheme)
        if (sheetsMatch != null) {
            val sheetId = sheetsMatch.groupValues[1]
            return "https://docs.google.com/spreadsheets/d/$sheetId/export?format=csv"
        }

        return withScheme
    }

    private data class FetchedPayload(
        val finalUrl: String,
        val contentType: String?,
        val body: String
    )

    private fun fetchUrl(initialUrl: String): FetchedPayload {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS + 1) {
            val connection = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("User-Agent", "PocketBeacon/1.0 (Android UK Support Directory)")
                setRequestProperty("Accept", "application/json, text/csv, text/plain, text/html;q=0.9, */*;q=0.8")
            }

            try {
                val code = connection.responseCode
                if (code in 300..399) {
                    val location = connection.getHeaderField("Location")
                        ?: throw IOException("Redirect response ($code) was missing a target location.")
                    val resolved = URL(URL(currentUrl), location).toString()
                    if (!resolved.startsWith("http://", ignoreCase = true) &&
                        !resolved.startsWith("https://", ignoreCase = true)
                    ) {
                        throw IOException("Unsupported redirect destination scheme.")
                    }
                    currentUrl = resolved
                    return@repeat
                }

                if (code !in 200..299) {
                    throw IOException("Link returned HTTP $code. Check that the link is public and reachable.")
                }

                val contentType = connection.contentType
                val charset = extractCharset(contentType)
                val bytes = connection.inputStream.use { input ->
                    val out = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        total += read
                        if (total > MAX_BYTES) {
                            out.write(buffer, 0, buffer.size.coerceAtMost(read))
                            break
                        }
                        out.write(buffer, 0, read)
                    }
                    out.toByteArray()
                }
                val body = String(bytes, charset).removePrefix("\uFEFF")
                return FetchedPayload(currentUrl, contentType, body)
            } finally {
                connection.disconnect()
            }
        }
        throw IOException("Too many redirects while loading the link.")
    }

    private fun extractCharset(contentType: String?): Charset {
        val match = contentType?.let {
            Regex("charset=([^;\\s]+)", RegexOption.IGNORE_CASE).find(it)
        }
        val name = match?.groupValues?.getOrNull(1)?.trim('"', '\'')
        return runCatching {
            if (name != null) Charset.forName(name) else Charsets.UTF_8
        }.getOrDefault(Charsets.UTF_8)
    }

    fun parseContent(
        sourceUrl: String,
        rawContent: String,
        contentType: String? = null,
        existingHelplines: List<HelplineEntity> = emptyList()
    ): ImportParseResult {
        val trimmed = rawContent.removePrefix("\uFEFF").trim()
        require(trimmed.isNotEmpty()) { "The link returned an empty response." }

        val lowerType = contentType?.lowercase().orEmpty()
        val lowerUrl = sourceUrl.substringBefore('?').lowercase()
        val looksHtml = trimmed.startsWith("<!doctype html", ignoreCase = true) ||
            trimmed.startsWith("<html", ignoreCase = true) ||
            lowerType.contains("text/html")

        val format: ImportSourceFormat
        val rawDrafts: List<ImportCharityDraft> = when {
            lowerType.contains("json") ||
                lowerUrl.endsWith(".json") ||
                (!looksHtml && (trimmed.startsWith("[") || trimmed.startsWith("{"))) -> {
                format = ImportSourceFormat.JSON
                parseJsonDrafts(trimmed, sourceUrl)
            }
            lowerType.contains("csv") ||
                lowerUrl.endsWith(".csv") ||
                (!looksHtml && looksLikeCsv(trimmed)) -> {
                format = ImportSourceFormat.CSV
                parseCsvDrafts(trimmed, sourceUrl)
            }
            else -> {
                format = ImportSourceFormat.WEBPAGE
                listOf(parseWebpageDraft(trimmed, sourceUrl))
            }
        }

        val withDuplicates = markDuplicates(rawDrafts, existingHelplines)
        return ImportParseResult(
            sourceUrl = sourceUrl,
            format = format,
            drafts = withDuplicates
        )
    }

    private fun looksLikeCsv(text: String): Boolean {
        val firstLine = text.lineSequence().firstOrNull { it.isNotBlank() }?.lowercase() ?: return false
        if (!firstLine.contains(',')) return false
        val knownHeaders = listOf("name", "charity", "phone", "number", "helpline", "website", "url", "organisation", "organization")
        return knownHeaders.any { firstLine.contains(it) }
    }

    private fun parseJsonDrafts(jsonText: String, sourceUrl: String): List<ImportCharityDraft> {
        val root = runCatching { MiniJsonParser(jsonText).parse() }.getOrElse { err ->
            throw IllegalArgumentException("Invalid JSON format: ${err.message ?: "unable to parse"}")
        }

        val objects: List<Map<String, Any?>> = when (root) {
            is List<*> -> root.filterIsInstance<Map<String, Any?>>()
            is Map<*, *> -> {
                val strMap = root.entries
                    .filter { it.key is String }
                    .associate { it.key as String to it.value }
                val wrappedListKey = listOf("charities", "helplines", "items", "data", "results", "records")
                    .firstOrNull { key ->
                        strMap.entries.any { it.key.equals(key, ignoreCase = true) && it.value is List<*> }
                    }
                if (wrappedListKey != null) {
                    val listVal = strMap.entries.first { it.key.equals(wrappedListKey, ignoreCase = true) }.value as List<*>
                    listVal.filterIsInstance<Map<String, Any?>>()
                } else {
                    listOf(strMap)
                }
            }
            else -> emptyList()
        }

        return objects.mapNotNull { obj ->
            val fields = obj.entries
                .associate { it.key.lowercase().trim() to (it.value?.toString()?.trim() ?: "") }
            mapFieldsToDraft(fields, defaultWebsite = sourceUrl)
        }
    }

    private fun parseCsvDrafts(csvText: String, sourceUrl: String): List<ImportCharityDraft> {
        val rows = parseCsvRows(csvText).filter { row -> row.any { it.isNotBlank() } }
        if (rows.size < 2) {
            throw IllegalArgumentException("CSV link needs a header row and at least one charity row.")
        }
        val headers = rows.first().map { it.lowercase().trim() }
        return rows.drop(1).mapNotNull { row ->
            val fields = mutableMapOf<String, String>()
            headers.forEachIndexed { index, header ->
                if (header.isNotEmpty() && index < row.size) {
                    fields[header] = row[index].trim()
                }
            }
            mapFieldsToDraft(fields, defaultWebsite = sourceUrl)
        }
    }

    private fun mapFieldsToDraft(
        fields: Map<String, String>,
        defaultWebsite: String
    ): ImportCharityDraft? {
        fun firstOf(vararg keys: String): String {
            for (k in keys) {
                val match = fields[k]
                if (!match.isNullOrBlank()) return match
            }
            return ""
        }

        val name = firstOf("name", "charity", "charity_name", "charity name", "title", "service", "helpline_name", "helpline name")
        val org = firstOf("organization", "organisation", "org", "provider").ifBlank { name }
        val phone = firstOf("phonenumber", "phone_number", "phone number", "phone", "number", "helpline", "tel", "telephone", "contact_number")

        if (name.isBlank() && phone.isBlank()) return null

        val smsNumber = firstOf("smsnumber", "sms_number", "sms number", "sms", "text_number", "text number", "text").ifBlank { null }
        val smsKeyword = firstOf("smskeyword", "sms_keyword", "sms keyword", "keyword").ifBlank { null }
        val website = firstOf("websiteurl", "website_url", "website url", "website", "url", "link", "web").ifBlank {
            if (defaultWebsite.endsWith(".json", true) || defaultWebsite.endsWith(".csv", true)) null else defaultWebsite
        }

        val rawCounty = firstOf("countycode", "county_code", "county", "local_area", "subregion", "sub_region")
        val matchedCounty = matchUkCounty(rawCounty)
        val rawRegion = firstOf("regioncode", "region_code", "region", "nation", "area", "country")
        val matchedRegion = matchedCounty?.nation ?: matchHelplineRegion(rawRegion)

        val rawType = firstOf("servicetype", "service_type", "service type", "category", "type", "issue")
        val summary = firstOf("summary", "description", "about", "notes", "details")
        val availability = firstOf("availability", "hours", "opening_hours", "opening hours", "open").ifBlank {
            "Check charity website for hours"
        }
        val whatToExpect = firstOf("whattoexpect", "what_to_expect", "what to expect", "expect", "guidance")
        val languages = firstOf("languages", "language").ifBlank { "English" }
        val contactSteps = firstOf("contactsteps", "contact_steps", "contact steps", "contact_process", "contact process", "process", "steps")

        val resolvedName = name.ifBlank { org.ifBlank { "Imported Charity" } }
        val resolvedType = inferServiceType(
            rawCategory = rawType,
            contextText = "$resolvedName $org $summary"
        )

        return ImportCharityDraft(
            name = resolvedName,
            organization = org.ifBlank { resolvedName },
            phoneNumber = phone,
            smsNumber = smsNumber,
            smsKeyword = smsKeyword,
            websiteUrl = website,
            regionCode = matchedRegion.code,
            countyCode = matchedCounty?.code,
            serviceType = resolvedType,
            summary = summary.ifBlank { "$resolvedName UK charity support helpline." },
            availability = availability,
            whatToExpect = whatToExpect.ifBlank {
                "Imported UK support charity. Confirm opening hours or referral criteria via ${website ?: "their helpline"}."
            },
            languages = languages,
            contactSteps = contactSteps,
            detectedPhoneOptions = listOfNotNull(phone.takeIf { it.isNotBlank() })
        )
    }

    private fun parseWebpageDraft(html: String, sourceUrl: String): ImportCharityDraft {
        val titleRaw = extractMetaContent(html, "og:site_name")
            ?.ifBlank { null }
            ?: extractMetaContent(html, "og:title")
            ?: extractTagContent(html, "title")
            ?: extractTagContent(html, "h1")
            ?: hostFallbackName(sourceUrl)

        val cleanedName = cleanTitle(titleRaw, sourceUrl)
        val rawDescription = extractMetaContent(html, "og:description")
            ?: extractMetaContent(html, "description")
            ?: extractMetaContent(html, "twitter:description")
            ?: ""

        val cleanSummary = decodeHtmlEntities(stripHtmlTags(rawDescription))
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(320)

        val telNumbers = extractTelHrefNumbers(html)
        val visibleText = decodeHtmlEntities(
            stripHtmlTags(
                html.replace(Regex("<(script|style|noscript|svg)[^>]*>[\\s\\S]*?</\\1>", RegexOption.IGNORE_CASE), " ")
            )
        )
        val regexNumbers = extractUkPhoneNumbers(visibleText)

        val combinedPhones = (telNumbers + regexNumbers)
            .map { formatUkPhone(it) }
            .filter { it.isNotBlank() }
            .distinctBy { normalizePhoneKey(it) }
            .take(8)

        val primaryPhone = combinedPhones.firstOrNull().orEmpty()
        val (smsNum, smsKeyword) = extractSmsHint(visibleText)
        val inferredType = inferServiceType("", "$cleanedName $cleanSummary")
        val inferredRegion = matchHelplineRegion("$cleanedName $cleanSummary")
        val inferredCounty = matchUkCountyFromText("$cleanedName $cleanSummary")

        return ImportCharityDraft(
            name = cleanedName,
            organization = cleanedName,
            phoneNumber = primaryPhone,
            smsNumber = smsNum,
            smsKeyword = smsKeyword,
            websiteUrl = sourceUrl,
            regionCode = (inferredCounty?.nation ?: inferredRegion).code,
            countyCode = inferredCounty?.code,
            serviceType = inferredType,
            summary = cleanSummary.ifBlank { "Support resource imported from $sourceUrl." },
            availability = detectAvailabilityHint(visibleText) ?: "Check charity website for hours",
            whatToExpect = "Imported from charity webpage ($sourceUrl). Review phone number and coverage before saving.",
            languages = if (visibleText.contains("Welsh", ignoreCase = true) || visibleText.contains("Cymraeg", ignoreCase = true)) {
                "English, Welsh"
            } else {
                "English"
            },
            detectedPhoneOptions = combinedPhones
        )
    }

    private fun extractMetaContent(html: String, key: String): String? {
        val pattern1 = Regex(
            "<meta[^>]+(?:name|property)=[\"']${Regex.escape(key)}[\"'][^>]+content=[\"']([^\"']*)[\"'][^>]*>",
            RegexOption.IGNORE_CASE
        )
        val pattern2 = Regex(
            "<meta[^>]+content=[\"']([^\"']*)[\"'][^>]+(?:name|property)=[\"']${Regex.escape(key)}[\"'][^>]*>",
            RegexOption.IGNORE_CASE
        )
        val match = pattern1.find(html) ?: pattern2.find(html)
        return match?.groupValues?.getOrNull(1)?.let(::decodeHtmlEntities)?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun extractTagContent(html: String, tag: String): String? {
        val match = Regex("<$tag[^>]*>([\\s\\S]*?)</$tag>", RegexOption.IGNORE_CASE).find(html)
        return match?.groupValues?.getOrNull(1)
            ?.let(::stripHtmlTags)
            ?.let(::decodeHtmlEntities)
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun extractTelHrefNumbers(html: String): List<String> {
        return Regex("href=[\"']tel:([^\"'?]+)[\"']", RegexOption.IGNORE_CASE)
            .findAll(html)
            .map { decodeHtmlEntities(it.groupValues[1]).trim() }
            .filter { it.count(Char::isDigit) >= 6 }
            .toList()
    }

    private fun extractUkPhoneNumbers(text: String): List<String> {
        val ukPattern = Regex(
            "(?:\\+44\\s?(?:\\(0\\)\\s?)?|0)(?:800|808|300|345|370|330|333|20|23|24|28|29|1\\d{2,3}|7\\d{3})[\\s-]?\\d{3,4}[\\s-]?\\d{3,4}|\\b116\\s?\\d{3}\\b"
        )
        return ukPattern.findAll(text)
            .map { it.value.trim() }
            .filter { candidate ->
                val digits = candidate.filter(Char::isDigit)
                digits.length in 6..13
            }
            .toList()
    }

    private fun extractSmsHint(text: String): Pair<String?, String?> {
        val match = Regex(
            "text\\s+([A-Z0-9]{2,14})\\s+to\\s+(8\\d{4}|6\\d{4}|07\\d{9})",
            RegexOption.IGNORE_CASE
        ).find(text)
        if (match != null) {
            return match.groupValues[2] to match.groupValues[1].uppercase()
        }
        return null to null
    }

    private fun detectAvailabilityHint(text: String): String? {
        return when {
            Regex("24\\s*/\\s*7|24\\s+hours\\s+a\\s+day", RegexOption.IGNORE_CASE).containsMatchIn(text) -> "24/7"
            Regex("mon(?:day)?\\s*[-–to]+\\s*fri(?:day)?", RegexOption.IGNORE_CASE).containsMatchIn(text) -> "Mon–Fri (check hours)"
            else -> null
        }
    }

    private fun formatUkPhone(raw: String): String {
        val collapsed = raw.replace(Regex("\\s+"), " ").trim()
        return collapsed.replace(Regex("^\\+44\\s?\\(0\\)\\s?"), "0")
    }

    private fun cleanTitle(raw: String, sourceUrl: String): String {
        val firstSegment = decodeHtmlEntities(raw)
            .split(" | ", " - ", " — ", " – ", " :: ")
            .firstOrNull { it.trim().length >= 3 }
            ?.trim()
            ?: hostFallbackName(sourceUrl)
        return firstSegment.take(80)
    }

    private fun hostFallbackName(sourceUrl: String): String {
        val host = runCatching { URL(sourceUrl).host }.getOrNull().orEmpty()
            .removePrefix("www.")
            .substringBefore('.')
        return host.replaceFirstChar { it.uppercase() }.ifBlank { "Imported Charity" }
    }

    private fun stripHtmlTags(input: String): String =
        input.replace(Regex("<[^>]+>"), " ")

    private fun decodeHtmlEntities(input: String): String {
        return input
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace("&ndash;", "–")
            .replace("&mdash;", "—")
    }

    fun matchHelplineRegion(raw: String): HelplineRegion {
        val lower = raw.lowercase()
        return when {
            lower.contains("scotland") || lower.contains("sco") -> HelplineRegion.SCOTLAND
            lower.contains("wales") || lower.contains("cymru") || lower.contains("wal") -> HelplineRegion.WALES
            lower.contains("northern ireland") || lower == "ni" -> HelplineRegion.NORTHERN_IRELAND
            lower.contains("england") || lower == "eng" -> HelplineRegion.ENGLAND
            else -> HelplineRegion.UK_WIDE
        }
    }

    fun matchUkCounty(raw: String): UkCounty? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return UkCounty.entries.firstOrNull {
            it.code.equals(trimmed, ignoreCase = true) ||
                it.displayName.equals(trimmed, ignoreCase = true)
        }
    }

    private fun matchUkCountyFromText(text: String): UkCounty? {
        return UkCounty.entries.firstOrNull { county ->
            Regex("\\b${Regex.escape(county.displayName)}\\b", RegexOption.IGNORE_CASE)
                .containsMatchIn(text)
        }
    }

    fun inferServiceType(rawCategory: String, contextText: String): ServiceType {
        val exact = ServiceType.entries.firstOrNull {
            it.name.equals(rawCategory.trim(), ignoreCase = true) ||
                it.label.equals(rawCategory.trim(), ignoreCase = true)
        }
        if (exact != null) return exact

        val text = "$rawCategory $contextText".lowercase()
        return when {
            text.contains("rehab") || text.contains("perpetrator") || text.contains("offend") || text.contains("probation") || text.contains("resettlement") || text.contains("restorative") || text.contains("behaviour change") || text.contains("behavior change") ->
                ServiceType.REHABILITATION
            text.contains("veteran") || text.contains("armed forces") || text.contains("military") || text.contains("ssafa") || text.contains("legion") ->
                ServiceType.VETERANS_FORCES
            text.contains("lgbt") || text.contains("transgender") || text.contains("queer") || text.contains("gay") || text.contains("lesbian") ->
                ServiceType.LGBTQ_SUPPORT
            text.contains("women") || text.contains("woman") || text.contains("maternal") || text.contains("perinatal") || text.contains("postnatal") || text.contains("female") ->
                ServiceType.WOMENS_SUPPORT
            text.contains("men's") || text.contains("mens ") || text.contains("male ") || text.contains("prostate") || text.contains("testicular") ->
                ServiceType.MENS_SUPPORT
            text.contains("domestic") || text.contains("abuse") || text.contains("refuge") || text.contains("rape") || text.contains("stalking") ->
                ServiceType.DOMESTIC_ABUSE
            text.contains("child") || text.contains("youth") || text.contains("young") || text.contains("teen") || text.contains("nspcc") ->
                ServiceType.CHILD_YOUTH
            text.contains("addict") || text.contains("alcohol") || text.contains("drug") || text.contains("cancer") || text.contains("medical") || text.contains("gambl") || text.contains("disab") ->
                ServiceType.MEDICAL_ADDICTION
            text.contains("hous") || text.contains("homeless") || text.contains("shelter") || text.contains("debt") || text.contains("foodbank") || text.contains("food bank") ->
                ServiceType.HOUSING_DEBT
            text.contains("legal") || text.contains("advice") || text.contains("crime") || text.contains("hate") || text.contains("victim") || text.contains("solicitor") ->
                ServiceType.LEGAL_RIGHTS
            text.contains("older") || text.contains("elder") || text.contains("carer") || text.contains("bereave") || text.contains("grief") || text.contains("dementia") ->
                ServiceType.OLDER_BEREAVEMENT
            else -> ServiceType.SUICIDE_MENTAL
        }
    }

    fun markDuplicates(
        drafts: List<ImportCharityDraft>,
        existingHelplines: List<HelplineEntity>
    ): List<ImportCharityDraft> {
        val existingPhoneKeys = existingHelplines
            .map { normalizePhoneKey(it.phoneNumber) }
            .filter { it.length >= 5 }
            .toSet()
        val existingNameKeys = existingHelplines
            .map { it.name.trim().lowercase() }
            .toSet()

        return drafts.map { draft ->
            val phoneKey = normalizePhoneKey(draft.phoneNumber)
            val nameKey = draft.name.trim().lowercase()
            val duplicate = (phoneKey.length >= 5 && phoneKey in existingPhoneKeys) ||
                (nameKey.isNotEmpty() && nameKey in existingNameKeys)
            draft.copy(isDuplicate = duplicate)
        }
    }

    fun normalizePhoneKey(phone: String): String {
        val digits = phone.filter(Char::isDigit)
        return if (digits.startsWith("44") && digits.length >= 11) {
            "0${digits.drop(2)}"
        } else {
            digits
        }
    }

    private fun parseCsvRows(input: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val cell = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                inQuotes -> {
                    if (ch == '"') {
                        if (i + 1 < input.length && input[i + 1] == '"') {
                            cell.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        cell.append(ch)
                    }
                }
                ch == '"' -> inQuotes = true
                ch == ',' -> {
                    currentRow.add(cell.toString())
                    cell.clear()
                }
                ch == '\r' || ch == '\n' -> {
                    if (ch == '\r' && i + 1 < input.length && input[i + 1] == '\n') i++
                    currentRow.add(cell.toString())
                    cell.clear()
                    rows.add(currentRow.toList())
                    currentRow.clear()
                }
                else -> cell.append(ch)
            }
            i++
        }
        if (cell.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(cell.toString())
            rows.add(currentRow.toList())
        }
        return rows
    }
}

/**
 * Pure-Kotlin recursive-descent JSON parser so JSON parsing works consistently
 * on both Android devices and pure-JVM unit tests without org.json stubs.
 */
internal class MiniJsonParser(private val text: String) {
    private var pos = 0

    fun parse(): Any? {
        skipWhitespace()
        val value = parseValue()
        skipWhitespace()
        return value
    }

    private fun parseValue(): Any? {
        skipWhitespace()
        if (pos >= text.length) error("Unexpected end of JSON")
        return when (val c = text[pos]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't', 'f' -> parseBoolean()
            'n' -> parseNull()
            '-', in '0'..'9' -> parseNumber()
            else -> error("Unexpected character '$c' at index $pos")
        }
    }

    private fun parseObject(): Map<String, Any?> {
        pos++ // '{'
        val map = linkedMapOf<String, Any?>()
        skipWhitespace()
        if (pos < text.length && text[pos] == '}') {
            pos++
            return map
        }
        while (pos < text.length) {
            skipWhitespace()
            if (pos >= text.length || text[pos] != '"') error("Expected string key at index $pos")
            val key = parseString()
            skipWhitespace()
            if (pos >= text.length || text[pos] != ':') error("Expected ':' at index $pos")
            pos++
            val value = parseValue()
            map[key] = value
            skipWhitespace()
            if (pos < text.length && text[pos] == ',') {
                pos++
            } else if (pos < text.length && text[pos] == '}') {
                pos++
                return map
            } else {
                error("Expected ',' or '}' in object at index $pos")
            }
        }
        error("Unterminated JSON object")
    }

    private fun parseArray(): List<Any?> {
        pos++ // '['
        val list = mutableListOf<Any?>()
        skipWhitespace()
        if (pos < text.length && text[pos] == ']') {
            pos++
            return list
        }
        while (pos < text.length) {
            list.add(parseValue())
            skipWhitespace()
            if (pos < text.length && text[pos] == ',') {
                pos++
            } else if (pos < text.length && text[pos] == ']') {
                pos++
                return list
            } else {
                error("Expected ',' or ']' in array at index $pos")
            }
        }
        error("Unterminated JSON array")
    }

    private fun parseString(): String {
        pos++ // '"'
        val sb = StringBuilder()
        while (pos < text.length) {
            val c = text[pos++]
            when (c) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (pos >= text.length) error("Unterminated escape sequence")
                    when (val esc = text[pos++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (pos + 4 > text.length) error("Invalid unicode escape")
                            val hex = text.substring(pos, pos + 4)
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> sb.append(esc)
                    }
                }
                else -> sb.append(c)
            }
        }
        error("Unterminated JSON string")
    }

    private fun parseBoolean(): Boolean {
        return if (text.startsWith("true", pos)) {
            pos += 4
            true
        } else if (text.startsWith("false", pos)) {
            pos += 5
            false
        } else {
            error("Invalid boolean at index $pos")
        }
    }

    private fun parseNull(): Any? {
        if (text.startsWith("null", pos)) {
            pos += 4
            return null
        }
        error("Invalid token at index $pos")
    }

    private fun parseNumber(): String {
        val start = pos
        while (pos < text.length && text[pos] in "-+0123456789.eE") {
            pos++
        }
        return text.substring(start, pos)
    }

    private fun skipWhitespace() {
        while (pos < text.length && text[pos].isWhitespace()) {
            pos++
        }
    }
}
