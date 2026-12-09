package com.example.data

enum class ServiceType(
    val label: String,
    val description: String,
    val urgencyOrder: Int
) {
    PERSONAL(
        label = "Personal ICE",
        description = "Your saved family, GP & emergency contacts",
        urgencyOrder = 0
    ),
    SUICIDE_MENTAL(
        label = "Suicide & Mental Health",
        description = "Samaritans, Shout, PAPYRUS, CALM, Mind & regional crisis teams",
        urgencyOrder = 1
    ),
    DOMESTIC_ABUSE(
        label = "Domestic & Sexual Abuse",
        description = "Refuge, county Women's Aid, Men's Advice, Galop & Rape Crisis",
        urgencyOrder = 2
    ),
    CHILD_YOUTH(
        label = "Children & Youth",
        description = "Childline, NSPCC, The Mix, Runaway & youth support",
        urgencyOrder = 3
    ),
    MEDICAL_ADDICTION(
        label = "Medical, Addiction & Disability",
        description = "FRANK, AA, NA, Beat, GamCare, Macmillan, Scope & RNIB",
        urgencyOrder = 4
    ),
    HOUSING_DEBT(
        label = "Housing, Debt & Food Crisis",
        description = "Shelter, StepChange, National Debtline, Foodbanks & Floodline",
        urgencyOrder = 5
    ),
    LEGAL_RIGHTS(
        label = "Legal, Work, Crime & Hate",
        description = "Citizens Advice, ACAS, Stop Hate UK, EASS & Victim Support",
        urgencyOrder = 6
    ),
    OLDER_BEREAVEMENT(
        label = "Older People, Carers & Grief",
        description = "Silver Line, Carers UK, Alzheimer's, Cruse & Marie Curie",
        urgencyOrder = 7
    );

    companion object {
        fun fromName(name: String): ServiceType =
            entries.firstOrNull { it.name == name } ?: SUICIDE_MENTAL

        val directoryFilterTypes: List<ServiceType> = listOf(
            SUICIDE_MENTAL,
            DOMESTIC_ABUSE,
            CHILD_YOUTH,
            MEDICAL_ADDICTION,
            HOUSING_DEBT,
            LEGAL_RIGHTS,
            OLDER_BEREAVEMENT,
            PERSONAL
        )
    }
}
