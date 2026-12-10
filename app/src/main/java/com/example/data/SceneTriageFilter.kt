package com.example.data

enum class SceneTriageFilter(
    val label: String,
    val description: String
) {
    OPEN_24_7(
        label = "24/7 Crisis",
        description = "Always-open national & regional crisis lines"
    ),
    SILENT_SMS(
        label = "Silent SMS",
        description = "Text or silent support when unable to speak aloud"
    ),
    ANONYMOUS(
        label = "Anonymous",
        description = "Unrecorded or hidden from itemised phone bills"
    ),
    YOUTH_UNDER_25(
        label = "Under 25s",
        description = "Support for children, teens, and young adults"
    ),
    DOMESTIC_SAFE(
        label = "Abuse & Refuge",
        description = "Domestic abuse, stalking, sexual violence & injunctions"
    ),
    REHABILITATION(
        label = "Rehabilitation",
        description = "Perpetrator behaviour change, harm prevention, custody resettlement & diversion"
    ),
    HOUSING_FOOD(
        label = "Housing & Debt",
        description = "Eviction, rough sleeping, bailiffs & emergency food"
    );

    fun matches(helpline: HelplineEntity, openStatus: OpenStatusState): Boolean {
        return when (this) {
            OPEN_24_7 -> openStatus.is24x7
            SILENT_SMS -> !helpline.smsNumber.isNullOrBlank() ||
                helpline.availability.contains("sms", ignoreCase = true) ||
                helpline.whatToExpect.contains("webchat", ignoreCase = true)
            ANONYMOUS -> {
                val combined = "${helpline.subRegion} ${helpline.summary} ${helpline.whatToExpect} ${helpline.availability}".lowercase()
                combined.contains("anonymous") ||
                    combined.contains("itemised") ||
                    combined.contains("never appear") ||
                    combined.contains("hidden from") ||
                    combined.contains("never traced") ||
                    helpline.seedKey in setOf(
                        "uk_samaritans", "uk_shout", "uk_childline", "uk_crimestoppers",
                        "uk_frank", "uk_mankind_initiative", "uk_nyas",
                        "uk_stop_it_now", "uk_respect_phoneline"
                    )
            }
            YOUTH_UNDER_25 -> helpline.type == ServiceType.CHILD_YOUTH ||
                helpline.seedKey in setOf(
                    "uk_mermaids", "uk_papyrus", "uk_the_mix", "uk_youngminds_parents",
                    "cnty_lon_nightline", "uk_coram_leap", "uk_catch22", "uk_key4life"
                ) ||
                helpline.subRegion.contains("under", ignoreCase = true)
            DOMESTIC_SAFE -> helpline.type == ServiceType.DOMESTIC_ABUSE ||
                helpline.type == ServiceType.WOMENS_SUPPORT ||
                helpline.seedKey in setOf(
                    "uk_mens_advice", "uk_mankind_initiative", "uk_safeline_male",
                    "uk_survivors_uk", "uk_galop", "uk_ncdv",
                    "uk_respect_phoneline", "uk_hampton_trust", "uk_make_a_change"
                )
            REHABILITATION -> helpline.type == ServiceType.REHABILITATION ||
                helpline.seedKey in setOf("uk_respect_phoneline")
            HOUSING_FOOD -> helpline.type == ServiceType.HOUSING_DEBT
        }
    }
}
