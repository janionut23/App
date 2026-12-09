package com.example.data

enum class HelplineRegion(
    val code: String,
    val displayName: String,
    val shortLabel: String,
    val areaLabel: String,
    val universalEmergency: String,
    val policeNumber: String,
    val ambulanceNumber: String,
    val fireNumber: String,
    val travelNote: String
) {
    UK_WIDE(
        code = "UK_WIDE",
        displayName = "UK-Wide",
        shortLabel = "UK",
        areaLabel = "All 4 UK Nations",
        universalEmergency = "999 / 112",
        policeNumber = "999 / 101",
        ambulanceNumber = "999 / 111",
        fireNumber = "999",
        travelNote = "999 and 112 connect to Police, Ambulance, Fire, and HM Coastguard across the UK. Most national charities are free from UK mobiles and landlines."
    ),
    ENGLAND(
        code = "ENGLAND",
        displayName = "England",
        shortLabel = "ENG",
        areaLabel = "England & London",
        universalEmergency = "999 / 112",
        policeNumber = "999 / 101",
        ambulanceNumber = "999 / 111",
        fireNumber = "999",
        travelNote = "Includes England-wide NHS 111, Mind, Rape Crisis, and Shelter services alongside all UK-wide national charities."
    ),
    SCOTLAND(
        code = "SCOTLAND",
        displayName = "Scotland",
        shortLabel = "SCO",
        areaLabel = "Scotland",
        universalEmergency = "999 / 112",
        policeNumber = "999 / 101",
        ambulanceNumber = "999 / 111",
        fireNumber = "999",
        travelNote = "Includes Breathing Space (0800 83 85 87), NHS 24 (111), Scottish Women's Aid, Rape Crisis Scotland, and Shelter Scotland alongside UK-wide charities."
    ),
    WALES(
        code = "WALES",
        displayName = "Wales",
        shortLabel = "WAL",
        areaLabel = "Cymru / Wales",
        universalEmergency = "999 / 112",
        policeNumber = "999 / 101",
        ambulanceNumber = "999 / 111",
        fireNumber = "999",
        travelNote = "Includes bilingual Welsh/English lines: Live Fear Free (0808 80 10 800), C.A.L.L. Mental Health, Samaritans Cymraeg, Meic, and Shelter Cymru."
    ),
    NORTHERN_IRELAND(
        code = "NORTHERN_IRELAND",
        displayName = "Northern Ireland",
        shortLabel = "NI",
        areaLabel = "Northern Ireland",
        universalEmergency = "999 / 112",
        policeNumber = "999 / 101",
        ambulanceNumber = "999",
        fireNumber = "999",
        travelNote = "Includes Lifeline NI (0808 808 8000), Nexus Domestic & Sexual Abuse Helpline (0808 802 1414), and Housing Rights NI alongside UK-wide charities."
    );

    companion object {
        fun fromCode(code: String): HelplineRegion =
            entries.firstOrNull { it.code == code } ?: UK_WIDE
    }
}
