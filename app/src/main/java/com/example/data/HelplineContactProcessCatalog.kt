package com.example.data

data class ContactProcessStep(
    val number: Int,
    val title: String,
    val description: String,
    val isOfficerTip: Boolean = false
)

object HelplineContactProcessCatalog {

    fun resolveSteps(helpline: HelplineEntity): List<ContactProcessStep> {
        val customRaw = helpline.contactSteps.trim()
        if (customRaw.isNotEmpty()) {
            val parsed = parseCustomSteps(customRaw, fallback = synthesizeSteps(helpline))
            if (parsed.size == 4) return parsed
        }

        val bespoke = helpline.seedKey?.let { HelplineContactProcessSeeds.bySeedKey[it] }
        if (bespoke != null && bespoke.size == 4) {
            return bespoke
        }

        return synthesizeSteps(helpline)
    }

    fun parseCustomSteps(
        rawText: String,
        fallback: List<ContactProcessStep>
    ): List<ContactProcessStep> {
        val lines = rawText.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(4)

        if (lines.isEmpty()) return fallback

        val base = fallback.take(4)
        return List(4) { index ->
            val rawLine = lines.getOrNull(index)
            if (rawLine == null) {
                base[index].copy(number = index + 1, isOfficerTip = index == 3)
            } else {
                val stripped = rawLine.replace(Regex("^\\d+[.)\\-:]\\s*"), "").trim()
                val colonIdx = stripped.indexOf(':')
                val pipeIdx = stripped.indexOf('|')
                val sepIdx = when {
                    pipeIdx in 2..48 -> pipeIdx
                    colonIdx in 2..48 -> colonIdx
                    else -> -1
                }
                val title: String
                val desc: String
                if (sepIdx > 0) {
                    title = stripped.substring(0, sepIdx).trim().ifEmpty { base[index].title }
                    desc = stripped.substring(sepIdx + 1).trim().ifEmpty { stripped }
                } else {
                    title = base[index].title
                    desc = stripped
                }
                ContactProcessStep(
                    number = index + 1,
                    title = title,
                    description = desc,
                    isOfficerTip = index == 3
                )
            }
        }
    }

    fun formatStepsForEditor(steps: List<ContactProcessStep>): String =
        steps.joinToString("\n") { "${it.number}. ${it.title}: ${it.description}" }

    private fun synthesizeSteps(helpline: HelplineEntity): List<ContactProcessStep> {
        if (helpline.isUserCreated || helpline.type == ServiceType.PERSONAL) {
            return synthesizePersonalSteps(helpline)
        }

        val areaLabel = helpline.county?.displayName
            ?: helpline.subRegion.takeIf { it.isNotBlank() }
            ?: helpline.region.displayName
        val smsHint = if (!helpline.smsNumber.isNullOrBlank()) {
            if (!helpline.smsKeyword.isNullOrBlank()) {
                " You can also text \"${helpline.smsKeyword}\" to ${helpline.smsNumber} silently."
            } else {
                " SMS support is also open via ${helpline.smsNumber}."
            }
        } else {
            ""
        }
        val webHint = helpline.websiteUrl?.let { " Online info and referral forms are available via their website." }.orEmpty()
        val channelStep = ContactProcessStep(
            number = 1,
            title = "Make First Contact",
            description = "Call ${helpline.phoneNumber} (${helpline.availability}).$smsHint$webHint".trim()
        )

        val triageStep: ContactProcessStep
        val supportStep: ContactProcessStep
        val officerTipStep: ContactProcessStep

        when (helpline.type) {
            ServiceType.SUICIDE_MENTAL -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Confidential Listening & Check-In",
                    description = "A trained mental health responder listens without judgement, assesses immediate distress, and moves at the caller's pace."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "De-escalation & Local Signposting",
                    description = "Together you agree a short-term coping plan and link into local $areaLabel crisis cafés or NHS mental health pathways."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Quiet Space & Capacity",
                    description = "Offer a quiet space or let the person dial/text themselves; non-statutory helplines will not dispatch police unless immediate life-risk is disclosed."
                )
            }
            ServiceType.DOMESTIC_ABUSE, ServiceType.WOMENS_SUPPORT -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Safe-Time Check & Risk Triage",
                    description = "An Independent Domestic Violence Adviser (IDVA) or specialist worker checks it is safe to talk and listens confidentially."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Safety Planning & Refuge Access",
                    description = "Staff assess emergency refuge vacancies across $areaLabel, arrange local casework, and explain civil protection or housing options."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Safe Callback & MARAC",
                    description = "Record a safe contact number/window away from the perpetrator, capture explicit referral consent, and note DARA risk or MARAC links."
                )
            }
            ServiceType.MENS_SUPPORT -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Non-Judgemental Intake",
                    description = "Advisers trained in male support listen privately without stigma, focusing on safety, emotional distress, or practical needs."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Tailored Signposting & Casework",
                    description = "The service connects callers to specialist $areaLabel support—such as male refuge spaces, counselling, or medical follow-up."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Discreet Follow-Up",
                    description = "Male callers often hesitate to re-engage—check safe callback times, provide the direct number on a slip/QR, and document consent if referring."
                )
            }
            ServiceType.CHILD_YOUTH -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Youth-Friendly Assessment",
                    description = "Child and youth practitioners speak calmly in plain language, checking immediate safety and whether an adult or carer is involved."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Advocacy & Family Support",
                    description = "Options include ongoing counselling, independent youth advocacy, parenting guidance, or safe accommodation links in $areaLabel."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Safeguarding Thresholds",
                    description = "Charities keep youth calls confidential unless serious harm is imminent; log MASH/Early Help referrals separately when statutory thresholds apply."
                )
            }
            ServiceType.VETERANS_FORCES -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Armed Forces Welfare Screen",
                    description = "Ex-service or specialist welfare staff verify military background (no paperwork needed on the first call) and listen to immediate needs."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Caseworker & Clinical Pathway",
                    description = "Callers are matched with regional veteran caseworkers, trauma-informed psychological support, or emergency welfare/housing grants."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Independent of Chain of Command",
                    description = "Reassure serving or ex-forces individuals that charity lines are confidential and separate from military discipline; record regiment/service branch if they consent."
                )
            }
            ServiceType.LGBTQ_SUPPORT -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Affirming Peer Intake",
                    description = "Trained LGBTQ+ advisers provide an affirming, zero-judgement conversation respecting chosen names, pronouns, and privacy."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Specialist Advocacy & Safety Options",
                    description = "Staff offer hate-crime or domestic abuse advocacy, safe housing signposting, or local LGBTQ+ community support in $areaLabel."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Avoid Outing Risk",
                    description = "Never disclose sexual orientation or gender identity to family or third parties at scene; ask whether a safe/non-identifiable callback method is needed."
                )
            }
            ServiceType.MEDICAL_ADDICTION -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Health or Harm-Reduction Triage",
                    description = "Specialist nurses, peer volunteers, or advisers gather brief context on symptoms, substance use, or accessibility needs."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Treatment, Peer Groups & Practical Aid",
                    description = "Callers receive harm-reduction guidance, GP/clinic preparation steps, local $areaLabel peer meetings, or disability/carer adjustments."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Non-Enforcement Reassurance",
                    description = "Make clear that addiction and health charities are confidential and non-punitive—use QR/print slips when the person isn't ready to call in front of officers."
                )
            }
            ServiceType.HOUSING_DEBT -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Urgent Situation & Eligibility Check",
                    description = "Advisers check whether the caller faces rough sleeping tonight, imminent eviction, bailiff action, or acute food/utility hardship."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Council Duty, Breathing Space or Vouchers",
                    description = "Staff prepare local $areaLabel council homelessness submissions, Breathing Space debt protections, or emergency food bank vouchers."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Priority Need & Location Notes",
                    description = "If referring someone sleeping rough or at risk tonight, note vulnerability indicators (age, mental health, abuse) and exact location details for outreach teams."
                )
            }
            ServiceType.LEGAL_RIGHTS -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Independent Options & Rights Check",
                    description = "Advisers explain legal rights, reporting routes, or protective orders independently of criminal proceedings."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Needs Assessment & Case Follow-Up",
                    description = "Local teams typically follow up within 24–72 hours for structured support, witness/court guidance, or specialist legal signposting."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Crime Ref & Consent Box",
                    description = "Providing the crime reference number and confirming explicit consent lets the person trigger faster civil injunctions or local victim support contact."
                )
            }
            ServiceType.REHABILITATION -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Eligibility & Accountability Check",
                    description = "Practitioners check whether the person is self-referring, on bail/licence, or referred under an out-of-court disposal, assessing safeguarding risk."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Behaviour-Change or Resettlement Plan",
                    description = "Matches the caller to accredited behaviour-change groups, clinical prevention therapy, restorative dialogue, or $areaLabel housing and employment mentoring."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Voluntary Engagement & Risk",
                    description = "Note whether self-referral is open or whether custody/diversion/MAPPA referral paperwork is needed—pair domestic perpetrator referrals with separate victim safety planning."
                )
            }
            ServiceType.OLDER_BEREAVEMENT -> {
                triageStep = ContactProcessStep(
                    number = 2,
                    title = "Unhurried Compassionate Check-In",
                    description = "Patient advisers speak clearly at a comfortable pace, checking immediate welfare, caring strain, or recent bereavement."
                )
                supportStep = ContactProcessStep(
                    number = 3,
                    title = "Local Welfare & Grief Support",
                    description = "The team links callers to $areaLabel social care checks, benefits entitlement reviews, dementia support, or grief counselling."
                )
                officerTipStep = ContactProcessStep(
                    number = 4,
                    title = "Officer Tip: Carer & Cognitive Checks",
                    description = "Confirm whether a carer or trusted family member should receive the printed slip, and escalate adult safeguarding concerns if exploitation is suspected."
                )
            }
            ServiceType.PERSONAL -> {
                return synthesizePersonalSteps(helpline)
            }
        }

        return listOf(channelStep, triageStep, supportStep, officerTipStep.copy(isOfficerTip = true))
    }

    private fun synthesizePersonalSteps(helpline: HelplineEntity): List<ContactProcessStep> {
        val orgLabel = helpline.organization.ifBlank { "personal or local contact" }
        val areaLabel = helpline.county?.displayName ?: helpline.region.displayName
        val notesHint = helpline.notes.takeIf { it.isNotBlank() }?.let { " Notes: $it" }.orEmpty()
        return listOf(
            ContactProcessStep(
                number = 1,
                title = "Dial Saved Number",
                description = "Call ${helpline.phoneNumber} directly for ${helpline.name} ($orgLabel)."
            ),
            ContactProcessStep(
                number = 2,
                title = "Verify Context & Caller Identity",
                description = "Confirm who is calling and why, referencing local area ($areaLabel) if coordinating support."
            ),
            ContactProcessStep(
                number = 3,
                title = "Agree Immediate Action",
                description = "Arrange callback, safe pickup, or handover.$notesHint".trim()
            ),
            ContactProcessStep(
                number = 4,
                title = "Officer Tip: Local Entry Only",
                description = "Personal contacts are stored only on this device—confirm caller consent before sharing this number with third parties.",
                isOfficerTip = true
            )
        )
    }
}
