package com.example.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class AvailabilityStatusKind {
    OPEN_24_7,
    OPEN_NOW,
    CLOSED_NOW,
    CHECK_HOURS
}

data class OpenStatusState(
    val kind: AvailabilityStatusKind,
    val badgeText: String,
    val isCurrentlyOpen: Boolean,
    val is24x7: Boolean
)

object CharityAvailabilityEvaluator {
    private val UK_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Europe/London")

    fun currentUkCalendar(): Calendar = Calendar.getInstance(UK_TIME_ZONE, Locale.UK)

    fun evaluate(
        availability: String,
        calendar: Calendar = currentUkCalendar()
    ): OpenStatusState {
        val calDay = calendar.get(Calendar.DAY_OF_WEEK)
        val isoDay = if (calDay == Calendar.SUNDAY) 7 else calDay - 1 // 1=Mon .. 7=Sun
        val minuteOfDay = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        return evaluate(availability, isoDay, minuteOfDay)
    }

    internal fun evaluate(
        availability: String,
        isoDay: Int, // 1 = Mon .. 7 = Sun
        minuteOfDay: Int
    ): OpenStatusState {
        val raw = availability.trim()
        val lower = raw.lowercase(Locale.UK)

        if (lower.startsWith("personal") || lower.contains("always available")) {
            return OpenStatusState(
                kind = AvailabilityStatusKind.OPEN_24_7,
                badgeText = "Always Available",
                isCurrentlyOpen = true,
                is24x7 = true
            )
        }

        // Primary segment before parentheses so notes like "(24/7 Refuge: ...)" don't override main line hours
        val primaryWithoutNotes = raw.substringBefore('(').trim()
        val primaryLower = primaryWithoutNotes.lowercase(Locale.UK)

        if (primaryLower.startsWith("24/7") || primaryLower == "24/7") {
            return OpenStatusState(
                kind = AvailabilityStatusKind.OPEN_24_7,
                badgeText = "Open 24/7",
                isCurrentlyOpen = true,
                is24x7 = true
            )
        }

        // YoungMinds split line: "Parents: Mon–Fri 9:30am–4pm • Youth SMS: 24/7"
        if (lower.contains("youth sms: 24/7")) {
            val parentsOpen = isoDay in 1..5 && minuteOfDay in (9 * 60 + 30) until (16 * 60)
            return OpenStatusState(
                kind = AvailabilityStatusKind.OPEN_NOW,
                badgeText = if (parentsOpen) "Open Now • Youth SMS 24/7" else "Youth SMS 24/7",
                isCurrentlyOpen = true,
                is24x7 = false
            )
        }

        // Breathing Space Scotland: "Mon–Thu 6pm–2am, Fri 6pm–Mon 6am"
        if (lower.contains("6pm–2am") && lower.contains("fri 6pm–mon 6am")) {
            val isOpen = when (isoDay) {
                1 -> minuteOfDay < 6 * 60 || minuteOfDay >= 18 * 60
                2, 3, 4 -> minuteOfDay < 2 * 60 || minuteOfDay >= 18 * 60
                5 -> minuteOfDay < 2 * 60 || minuteOfDay >= 18 * 60
                6, 7 -> true
                else -> false
            }
            return OpenStatusState(
                kind = if (isOpen) AvailabilityStatusKind.OPEN_NOW else AvailabilityStatusKind.CLOSED_NOW,
                badgeText = if (isOpen) "Open Now (UK)" else "Closed • Opens 6pm",
                isCurrentlyOpen = isOpen,
                is24x7 = false
            )
        }

        // London Nightline: "Term-Time 6pm–8am"
        if (lower.contains("term-time") && lower.contains("6pm–8am")) {
            val isOpen = minuteOfDay >= 18 * 60 || minuteOfDay < 8 * 60
            return OpenStatusState(
                kind = if (isOpen) AvailabilityStatusKind.OPEN_NOW else AvailabilityStatusKind.CLOSED_NOW,
                badgeText = if (isOpen) "Open Now (Term)" else "Closed • Opens 6pm",
                isCurrentlyOpen = isOpen,
                is24x7 = false
            )
        }

        if (lower.contains("check") || lower.contains("scheduled") || lower.contains("charity sanctuary")) {
            return OpenStatusState(
                kind = AvailabilityStatusKind.CHECK_HOURS,
                badgeText = "Check Hours",
                isCurrentlyOpen = false,
                is24x7 = false
            )
        }

        // Strip trailing bullet descriptors like " • Freephone"
        val cleanSchedule = raw.substringBefore('•').trim()
        val extraParenRule = Regex("\\(([^)]+)\\)").find(cleanSchedule)?.groupValues?.getOrNull(1)
        val mainSchedule = cleanSchedule.replace(Regex("\\([^)]*\\)"), "").trim()

        val rules = mutableListOf<ScheduleWindow>()
        mainSchedule.split(",").forEach { part ->
            rules += parseScheduleSegment(part.trim())
        }
        if (extraParenRule != null && !extraParenRule.lowercase(Locale.UK).contains("24/7") &&
            !extraParenRule.lowercase(Locale.UK).contains("365") &&
            !extraParenRule.lowercase(Locale.UK).contains("crisis")
        ) {
            rules += parseParenExtension(extraParenRule)
        }

        if (rules.isNotEmpty()) {
            val activeRule = rules.firstOrNull { it.matches(isoDay, minuteOfDay) }
            if (activeRule != null) {
                val closeLabel = activeRule.closeLabel?.let { " • Closes $it" }.orEmpty()
                return OpenStatusState(
                    kind = AvailabilityStatusKind.OPEN_NOW,
                    badgeText = "Open Now$closeLabel",
                    isCurrentlyOpen = true,
                    is24x7 = false
                )
            }
            val nextLabel = buildClosedHint(rules, isoDay)
            return OpenStatusState(
                kind = AvailabilityStatusKind.CLOSED_NOW,
                badgeText = nextLabel,
                isCurrentlyOpen = false,
                is24x7 = false
            )
        }

        // Fallback: "Daily • Phone & SMS"
        if (primaryLower == "daily") {
            return OpenStatusState(
                kind = AvailabilityStatusKind.OPEN_NOW,
                badgeText = "Open Daily",
                isCurrentlyOpen = true,
                is24x7 = false
            )
        }

        // Fallback: "Mon–Fri", "Mon–Fri Daytime"
        if (primaryLower.startsWith("mon–fri") || primaryLower.startsWith("mon-fri")) {
            val isOpen = isoDay in 1..5 && minuteOfDay in (9 * 60) until (17 * 60)
            return OpenStatusState(
                kind = if (isOpen) AvailabilityStatusKind.OPEN_NOW else AvailabilityStatusKind.CLOSED_NOW,
                badgeText = if (isOpen) "Open Now • Daytime" else "Closed • Mon–Fri",
                isCurrentlyOpen = isOpen,
                is24x7 = false
            )
        }

        return OpenStatusState(
            kind = AvailabilityStatusKind.CHECK_HOURS,
            badgeText = "Check Hours",
            isCurrentlyOpen = false,
            is24x7 = false
        )
    }

    private data class ScheduleWindow(
        val days: Set<Int>,
        val startMinute: Int,
        val endMinute: Int, // may be 1440 for Midnight
        val closeLabel: String?,
        val openLabel: String?
    ) {
        fun matches(isoDay: Int, minuteOfDay: Int): Boolean {
            if (isoDay !in days) return false
            return minuteOfDay in startMinute until endMinute
        }
    }

    private fun parseScheduleSegment(segment: String): List<ScheduleWindow> {
        if (segment.isBlank()) return emptyList()
        val normalized = segment.replace('–', '-').replace('—', '-').trim()
        val timeRegex = Regex(
            "(\\d{1,2}(?::\\d{2})?\\s*(?:am|pm))\\s*-\\s*(\\d{1,2}(?::\\d{2})?\\s*(?:am|pm)|midnight|noon)",
            RegexOption.IGNORE_CASE
        )
        val timeMatch = timeRegex.find(normalized)
        val daysPart = if (timeMatch != null) {
            normalized.substring(0, timeMatch.range.first).trim()
        } else {
            normalized
        }
        val days = parseDaySet(daysPart)
        if (days.isEmpty()) return emptyList()

        if (timeMatch == null) {
            // Day span without times -> assume standard 9am–5pm daytime unless "daily" (8am–8pm)
            val isDaily = daysPart.lowercase(Locale.UK).contains("daily")
            val start = if (isDaily) 8 * 60 else 9 * 60
            val end = if (isDaily) 20 * 60 else 17 * 60
            return listOf(
                ScheduleWindow(
                    days = days,
                    startMinute = start,
                    endMinute = end,
                    closeLabel = if (isDaily) "8pm" else "5pm",
                    openLabel = if (isDaily) "8am" else "9am"
                )
            )
        }

        val startRaw = timeMatch.groupValues[1].trim()
        val endRaw = timeMatch.groupValues[2].trim()
        val startMin = parseTimeMinutes(startRaw) ?: return emptyList()
        val endMin = parseTimeMinutes(endRaw, isEnd = true) ?: return emptyList()

        return listOf(
            ScheduleWindow(
                days = days,
                startMinute = startMin,
                endMinute = endMin,
                closeLabel = formatShortTime(endRaw),
                openLabel = formatShortTime(startRaw)
            )
        )
    }

    private fun parseParenExtension(paren: String): List<ScheduleWindow> {
        // Handles "Tue also 6pm-8pm", "Wed until 8pm", "Wed-Thu until 8pm", "Wed 10am-5pm"
        val normalized = paren.replace('–', '-').replace('—', '-').trim()
        val untilMatch = Regex(
            "(.+?)\\s+until\\s+(\\d{1,2}(?::\\d{2})?\\s*(?:am|pm))",
            RegexOption.IGNORE_CASE
        ).find(normalized)
        if (untilMatch != null) {
            val days = parseDaySet(untilMatch.groupValues[1])
            val endRaw = untilMatch.groupValues[2].trim()
            val endMin = parseTimeMinutes(endRaw, isEnd = true)
            if (days.isNotEmpty() && endMin != null) {
                return listOf(
                    ScheduleWindow(
                        days = days,
                        startMinute = 9 * 60,
                        endMinute = endMin,
                        closeLabel = formatShortTime(endRaw),
                        openLabel = "9am"
                    )
                )
            }
        }
        return parseScheduleSegment(normalized.replace("also", "", ignoreCase = true).trim())
    }

    private fun parseDaySet(rawDays: String): Set<Int> {
        val lower = rawDays.lowercase(Locale.UK).trim()
        if (lower.contains("daily") || lower.contains("365")) return (1..7).toSet()
        if (lower.contains("weekend")) return setOf(6, 7)

        val result = mutableSetOf<Int>()
        val dayOrder = mapOf(
            "mon" to 1,
            "tue" to 2,
            "wed" to 3,
            "thu" to 4,
            "fri" to 5,
            "sat" to 6,
            "sun" to 7
        )

        // Match ranges like mon-fri, sat-sun, wed-thu
        val rangeRegex = Regex("(mon|tue|wed|thu|fri|sat|sun)\\s*-\\s*(mon|tue|wed|thu|fri|sat|sun)")
        rangeRegex.findAll(lower).forEach { m ->
            val start = dayOrder[m.groupValues[1]] ?: return@forEach
            val end = dayOrder[m.groupValues[2]] ?: return@forEach
            if (start <= end) {
                result.addAll(start..end)
            } else {
                result.addAll(start..7)
                result.addAll(1..end)
            }
        }

        // Match standalone day tokens (e.g., "Mon & Tue", "Sat", "Sun")
        if (result.isEmpty()) {
            dayOrder.forEach { (token, iso) ->
                if (Regex("\\b$token\\b").containsMatchIn(lower)) {
                    result.add(iso)
                }
            }
        }
        return result
    }

    private fun parseTimeMinutes(token: String, isEnd: Boolean = false): Int? {
        val lower = token.lowercase(Locale.UK).replace(" ", "")
        if (lower == "midnight") return if (isEnd) 24 * 60 else 0
        if (lower == "noon") return 12 * 60
        val match = Regex("^(\\d{1,2})(?::(\\d{2}))?(am|pm)$").matchEntire(lower) ?: return null
        val hour12 = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: 0
        val amPm = match.groupValues[3]
        val hour24 = when {
            amPm == "am" && hour12 == 12 -> 0
            amPm == "am" -> hour12
            amPm == "pm" && hour12 == 12 -> 12
            else -> hour12 + 12
        }
        return hour24 * 60 + minute
    }

    private fun formatShortTime(token: String): String {
        val lower = token.lowercase(Locale.UK).trim()
        return when {
            lower == "midnight" -> "Midnight"
            lower == "noon" -> "Noon"
            else -> lower.replace(" ", "")
        }
    }

    private fun buildClosedHint(rules: List<ScheduleWindow>, isoDay: Int): String {
        val sameDayOpen = rules.firstOrNull { isoDay in it.days }?.openLabel
        if (sameDayOpen != null) {
            return "Closed • Opens $sameDayOpen"
        }
        for (offset in 1..6) {
            val nextIso = ((isoDay - 1 + offset) % 7) + 1
            val nextRule = rules.firstOrNull { nextIso in it.days }
            if (nextRule != null) {
                val dayName = when (nextIso) {
                    1 -> "Mon"
                    2 -> "Tue"
                    3 -> "Wed"
                    4 -> "Thu"
                    5 -> "Fri"
                    6 -> "Sat"
                    else -> "Sun"
                }
                val atTime = nextRule.openLabel?.let { " $it" }.orEmpty()
                return "Closed • Opens $dayName$atTime"
            }
        }
        return "Closed Now"
    }
}
