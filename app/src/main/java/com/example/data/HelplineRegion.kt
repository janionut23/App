package com.example.data

enum class HelplineRegion(
    val code: String,
    val displayName: String,
    val shortLabel: String,
    val areaLabel: String,
    val travelNote: String
) {
    UK_WIDE(
        code = "UK_WIDE",
        displayName = "UK-Wide",
        shortLabel = "UK",
        areaLabel = "All 4 UK Nations",
        travelNote = "Covers free and confidential UK-wide non-profit charities across every county in England, Scotland, Wales, and Northern Ireland."
    ),
    ENGLAND(
        code = "ENGLAND",
        displayName = "England",
        shortLabel = "ENG",
        areaLabel = "England & London",
        travelNote = "Includes England-wide Mind, Rape Crisis, Refuge, and Shelter services alongside all UK-wide national charities."
    ),
    SCOTLAND(
        code = "SCOTLAND",
        displayName = "Scotland",
        shortLabel = "SCO",
        areaLabel = "Scotland",
        travelNote = "Includes Breathing Space (0800 83 85 87), Scottish Women's Aid, Rape Crisis Scotland, and Shelter Scotland alongside UK-wide charities."
    ),
    WALES(
        code = "WALES",
        displayName = "Wales",
        shortLabel = "WAL",
        areaLabel = "Cymru / Wales",
        travelNote = "Includes bilingual Welsh/English lines: Live Fear Free (0808 80 10 800), C.A.L.L. Mental Health, Samaritans Cymraeg, Meic, and Shelter Cymru."
    ),
    NORTHERN_IRELAND(
        code = "NORTHERN_IRELAND",
        displayName = "Northern Ireland",
        shortLabel = "NI",
        areaLabel = "Northern Ireland",
        travelNote = "Includes Lifeline NI (0808 808 8000), Nexus Domestic & Sexual Abuse Helpline (0808 802 1414), and Housing Rights NI alongside UK-wide charities."
    );

    companion object {
        fun fromCode(code: String): HelplineRegion =
            entries.firstOrNull { it.code == code } ?: UK_WIDE
    }
}
