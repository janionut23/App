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
        description = "Samaritans, Shout, SANEline, Mind & regional crisis teams",
        urgencyOrder = 1
    ),
    DOMESTIC_ABUSE(
        label = "Domestic & Sexual Abuse",
        description = "Rape Crisis, Respect, Karma Nirvana, stalking & exploitation",
        urgencyOrder = 2
    ),
    WOMENS_SUPPORT(
        label = "Women's Support",
        description = "Refuge, Women's Aid, Southall Black Sisters, Rights of Women & PANDAS",
        urgencyOrder = 3
    ),
    MENS_SUPPORT(
        label = "Men's Support",
        description = "CALM, Men's Advice Line, ManKind, Safeline, SurvivorsUK & male health",
        urgencyOrder = 4
    ),
    CHILD_YOUTH(
        label = "Kids & Youth",
        description = "Childline, NSPCC, PAPYRUS, YoungMinds, Missing People & youth advocacy",
        urgencyOrder = 5
    ),
    VETERANS_FORCES(
        label = "Veterans & Armed Forces",
        description = "Combat Stress, Veterans' Gateway, SSAFA, Royal British Legion & Help for Heroes",
        urgencyOrder = 6
    ),
    LGBTQ_SUPPORT(
        label = "LGBTQ+ Support",
        description = "Switchboard LGBT+, Galop, LGBT Foundation & Mermaids",
        urgencyOrder = 7
    ),
    MEDICAL_ADDICTION(
        label = "Medical, Addiction & Disability",
        description = "FRANK, AA, NA, Drinkline, Beat, GamCare, Macmillan, Scope, RNIB, RNID & Mencap",
        urgencyOrder = 8
    ),
    HOUSING_DEBT(
        label = "Housing, Debt & Food Crisis",
        description = "Shelter, StepChange, National Debtline, Foodbanks & Floodline",
        urgencyOrder = 9
    ),
    LEGAL_RIGHTS(
        label = "Legal, Crime & Victims",
        description = "Victim Support, Crimestoppers, NCDV, Citizens Advice, ACAS & Stop Hate UK",
        urgencyOrder = 10
    ),
    REHABILITATION(
        label = "Rehabilitation & Offender Support",
        description = "Respect, Stop It Now!, Nacro, Unlock, Pact, Hampton Trust, Sacro & restorative diversion",
        urgencyOrder = 11
    ),
    OLDER_BEREAVEMENT(
        label = "Older People, Carers & Grief",
        description = "Age UK, Independent Age, Silver Line, Carers UK, Alzheimer's, Cruse & Marie Curie",
        urgencyOrder = 12
    );

    companion object {
        fun fromName(name: String): ServiceType =
            entries.firstOrNull { it.name == name } ?: SUICIDE_MENTAL

        val directoryFilterTypes: List<ServiceType> = listOf(
            SUICIDE_MENTAL,
            DOMESTIC_ABUSE,
            WOMENS_SUPPORT,
            MENS_SUPPORT,
            CHILD_YOUTH,
            VETERANS_FORCES,
            LGBTQ_SUPPORT,
            MEDICAL_ADDICTION,
            HOUSING_DEBT,
            LEGAL_RIGHTS,
            REHABILITATION,
            OLDER_BEREAVEMENT,
            PERSONAL
        )
    }
}
