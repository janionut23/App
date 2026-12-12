package com.example.data

enum class SafeguardingScenarioType(
    val id: String,
    val title: String,
    val shortTitle: String,
    val summary: String,
    val targetSceneFilter: SceneTriageFilter? = null,
    val targetServiceType: ServiceType? = null
) {
    DOMESTIC_ABUSE(
        id = "domestic_abuse",
        title = "Domestic Abuse & Clare's Law",
        shortTitle = "Domestic Abuse",
        summary = "Safe separation, risk triage, DVDS disclosure rights, and discreet victim signposting.",
        targetSceneFilter = SceneTriageFilter.DOMESTIC_SAFE
    ),
    MENTAL_HEALTH(
        id = "mental_health",
        title = "Mental Health Crisis & S136",
        shortTitle = "Mental Health",
        summary = "De-escalation, consent and capacity checks, S136 thresholds, and 24/7 crisis lines.",
        targetServiceType = ServiceType.SUICIDE_MENTAL
    ),
    CHILD_YOUTH(
        id = "child_youth",
        title = "Child & Youth Safeguarding",
        shortTitle = "Child & Youth",
        summary = "Voice of the child, immediate protection threshold, MASH referrals, and youth support.",
        targetServiceType = ServiceType.CHILD_YOUTH
    ),
    VULNERABLE_ADULT(
        id = "vulnerable_adult",
        title = "Adults, Rough Sleeping & Exploitation",
        shortTitle = "Adults & Housing",
        summary = "Modern Slavery indicators, accessible communication, rough sleeper alerts, and care referrals.",
        targetSceneFilter = SceneTriageFilter.HOUSING_FOOD
    )
}

data class SafeguardingChecklistItem(
    val id: String,
    val scenario: SafeguardingScenarioType,
    val title: String,
    val guidance: String
)

object SafeguardingChecklistCatalog {
    private val items: List<SafeguardingChecklistItem> = listOf(
        // Domestic Abuse & Clare's Law
        SafeguardingChecklistItem(
            id = "da_1",
            scenario = SafeguardingScenarioType.DOMESTIC_ABUSE,
            title = "Separate parties safely out of earshot",
            guidance = "Ensure the suspect cannot hear or oversee your conversation before discussing safety options or handing over charity numbers."
        ),
        SafeguardingChecklistItem(
            id = "da_2",
            scenario = SafeguardingScenarioType.DOMESTIC_ABUSE,
            title = "Check immediate risk, children & DASH/DARA indicators",
            guidance = "Verify non-fatal strangulation, coercive control, stalking, or children present in the household and capture on body-worn video."
        ),
        SafeguardingChecklistItem(
            id = "da_3",
            scenario = SafeguardingScenarioType.DOMESTIC_ABUSE,
            title = "Explain Clare's Law (DVDS) disclosure option",
            guidance = "Advise the person of their Right to Ask about a partner's history, or consider a Right to Know referral if risk is identified."
        ),
        SafeguardingChecklistItem(
            id = "da_4",
            scenario = SafeguardingScenarioType.DOMESTIC_ABUSE,
            title = "Provide discreet helpline slip & Silent Solution 55",
            guidance = "Remind callers they can press 55 after 999 if unable to speak, and share NCDV (injunctions) or Refuge/ManKind discreetly."
        ),
        SafeguardingChecklistItem(
            id = "da_5",
            scenario = SafeguardingScenarioType.DOMESTIC_ABUSE,
            title = "Record signposting & safeguarding action in PNB",
            guidance = "Log non-identifying helpline signposting and DASH/PPN submission reference before clearing the scene."
        ),

        // Mental Health Crisis & S136
        SafeguardingChecklistItem(
            id = "mh_1",
            scenario = SafeguardingScenarioType.MENTAL_HEALTH,
            title = "Secure immediate safety & reduce sensory overload",
            guidance = "Clear lethal hazards, lower radio volume/blue lights where safe, and use calm, short sentences."
        ),
        SafeguardingChecklistItem(
            id = "mh_2",
            scenario = SafeguardingScenarioType.MENTAL_HEALTH,
            title = "Assess mental capacity & voluntary care options",
            guidance = "Establish whether the person understands options and is willing to speak with NHS 111 option 2, ambulance crew, or crisis team."
        ),
        SafeguardingChecklistItem(
            id = "mh_3",
            scenario = SafeguardingScenarioType.MENTAL_HEALTH,
            title = "Check S136 legal threshold before detention",
            guidance = "Consult Force Mental Health Triage / Control Room; S136 applies in public places only when immediate care/control is necessary."
        ),
        SafeguardingChecklistItem(
            id = "mh_4",
            scenario = SafeguardingScenarioType.MENTAL_HEALTH,
            title = "Offer 24/7 crisis helplines & text options",
            guidance = "Share Samaritans (116 123), SHOUT (text 85258), or Breathing Space (Scotland) via scannable QR or thermal handout slip."
        ),
        SafeguardingChecklistItem(
            id = "mh_5",
            scenario = SafeguardingScenarioType.MENTAL_HEALTH,
            title = "Complete safe handover to NHS / Place of Safety",
            guidance = "Brief clinical staff on observed triggers, physical health, medication found, and trusted next-of-kin details."
        ),

        // Child & Youth Safeguarding
        SafeguardingChecklistItem(
            id = "cy_1",
            scenario = SafeguardingScenarioType.CHILD_YOUTH,
            title = "Speak to the child & observe home environment",
            guidance = "Record the child's own wishes, demeanour, sleeping conditions, and physical welfare independently of carers where safe."
        ),
        SafeguardingChecklistItem(
            id = "cy_2",
            scenario = SafeguardingScenarioType.CHILD_YOUTH,
            title = "Assess Police Protection (s.46 Children Act) threshold",
            guidance = "If a child is likely to suffer significant harm without immediate removal, contact Force Safeguarding / Inspector promptly."
        ),
        SafeguardingChecklistItem(
            id = "cy_3",
            scenario = SafeguardingScenarioType.CHILD_YOUTH,
            title = "Verify responsible adult & MASH duty contacts",
            guidance = "Confirm safe care arrangements and notify Children's Social Care / Emergency Duty Team if leaving the child with a third party."
        ),
        SafeguardingChecklistItem(
            id = "cy_4",
            scenario = SafeguardingScenarioType.CHILD_YOUTH,
            title = "Share age-appropriate confidential support",
            guidance = "Give older children or carers Childline (0800 1111), YoungMinds Parents Helpline, or Runaway Helpline (116 000)."
        ),
        SafeguardingChecklistItem(
            id = "cy_5",
            scenario = SafeguardingScenarioType.CHILD_YOUTH,
            title = "Submit child concern / MASH referral on shift",
            guidance = "Complete statutory PPN/child concern entry with clear rationale before booking off duty."
        ),

        // Adults, Rough Sleeping & Exploitation
        SafeguardingChecklistItem(
            id = "va_1",
            scenario = SafeguardingScenarioType.VULNERABLE_ADULT,
            title = "Screen for exploitation & Modern Slavery indicators",
            guidance = "Look for withheld ID documents, debt bondage, scripted answers, or fear of an accompanying person (NRM First Responder duty)."
        ),
        SafeguardingChecklistItem(
            id = "va_2",
            scenario = SafeguardingScenarioType.VULNERABLE_ADULT,
            title = "Check language, hearing & accessible relay needs",
            guidance = "Arrange a qualified interpreter if needed or note Relay UK (dial 18001 before helpline number) for deaf or speech-impaired callers."
        ),
        SafeguardingChecklistItem(
            id = "va_3",
            scenario = SafeguardingScenarioType.VULNERABLE_ADULT,
            title = "Action StreetLink / emergency housing signposting",
            guidance = "For rough sleepers, log a StreetLink location alert with consent and share Shelter or local council out-of-hours homelessness duty line."
        ),
        SafeguardingChecklistItem(
            id = "va_4",
            scenario = SafeguardingScenarioType.VULNERABLE_ADULT,
            title = "Identify elder or care-setting abuse risks",
            guidance = "Where an older or disabled adult faces neglect or financial abuse, signpost Hourglass (0808 808 8141) and submit an Adult Safeguarding PPN."
        ),
        SafeguardingChecklistItem(
            id = "va_5",
            scenario = SafeguardingScenarioType.VULNERABLE_ADULT,
            title = "Build a Multi-Charity Handoff Pack if multiple needs",
            guidance = "Combine housing, food/benefits, and specialist support lines into one printable or shareable Handoff Pack before departing."
        )
    )

    fun itemsForScenario(scenario: SafeguardingScenarioType): List<SafeguardingChecklistItem> {
        return items.filter { it.scenario == scenario }
    }

    fun allItems(): List<SafeguardingChecklistItem> = items
}
