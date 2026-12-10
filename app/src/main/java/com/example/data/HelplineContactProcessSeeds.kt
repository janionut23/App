package com.example.data

internal object HelplineContactProcessSeeds {

    private fun steps(
        s1Title: String, s1Desc: String,
        s2Title: String, s2Desc: String,
        s3Title: String, s3Desc: String,
        s4Title: String, s4Desc: String
    ): List<ContactProcessStep> = listOf(
        ContactProcessStep(1, s1Title, s1Desc, isOfficerTip = false),
        ContactProcessStep(2, s2Title, s2Desc, isOfficerTip = false),
        ContactProcessStep(3, s3Title, s3Desc, isOfficerTip = false),
        ContactProcessStep(4, s4Title, s4Desc, isOfficerTip = true)
    )

    val bySeedKey: Map<String, List<ContactProcessStep>> by lazy {
        primaryCharities + HelplineContactProcessSeedsExtra.charities
    }

    private val primaryCharities: Map<String, List<ContactProcessStep>> = mapOf(
        "uk_samaritans" to steps(
            "Dial 116 123 Anytime (Free)",
            "Calls are free from mobiles and landlines, 24/7, and never appear on itemised phone bills.",
            "Unhurried Volunteer Listening",
            "You speak directly with a trained volunteer who listens without pressure, interruption, or judgement.",
            "Explore Safe Next Options",
            "Only if you want to, volunteers help talk through coping steps or local support—there is no script or time limit.",
            "Officer Tip: No Automatic Police Trace",
            "Samaritans stays strictly confidential even during suicidal distress unless the caller explicitly asks for help; let the person dial privately."
        ),
        "uk_shout" to steps(
            "Text SHOUT to 85258",
            "Free and silent on all major UK networks and hidden from mobile bills; no app or registration needed.",
            "4 Automated Handshake Replies",
            "Within seconds, automated texts confirm receipt, queue position (usually under 5 mins), and flag acute risk to the front.",
            "Live Volunteer Text Triage",
            "A supervised Shout Volunteer texts back and forth for 45–60 minutes to calm crisis and build a simple next-step safety plan.",
            "Officer Tip: Ideal for Deaf or Silent Callers",
            "Use when someone cannot speak aloud safely (e.g. domestic abuse proximity or sensory overload); Shout only escalates to 999 if imminent life-risk cannot be de-escalated."
        ),
        "uk_papyrus" to steps(
            "Call 0800 068 4141 or Text 88247",
            "24/7 freephone and SMS line dedicated to under-35s with suicidal thoughts or anyone worried about a young person.",
            "Suicide Prevention Adviser Intake",
            "Specialist advisers check immediate physical safety and listen calmly to either the young person or a concerned parent/professional.",
            "Safety Plan & Ongoing Debriefs",
            "Together you create a practical Stay Alive safety plan and arrange follow-up calls if needed.",
            "Officer Tip: Both Youth & Officer Consults",
            "Officers or parents can also call HOPELINE247 for guidance on approaching a distressed young person; calls remain confidential unless immediate harm is identified."
        ),
        "uk_calm" to steps(
            "Call 0800 58 58 58 (5pm–Midnight)",
            "Free evening crisis helpline or anonymous webchat via thecalmzone.net—no caller ID is required.",
            "Direct Practical Conversation",
            "Trained helpline workers talk plainly and calmly without clinical jargon, focusing on getting through tonight safely.",
            "Safety Steps & Ongoing Signposting",
            "Advisers help narrow down immediate actions for tomorrow and link callers to bereavement or male mental health support.",
            "Officer Tip: Out-of-Hours Male Engagement",
            "Strong option for men resistant to NHS/clinical services during evening hours; pair with Samaritans 116 123 after midnight."
        ),
        "uk_mind" to steps(
            "Call 0300 102 1234 (Mon–Fri 9am–6pm)",
            "Speak with Mind's information and support advisers during weekday daytime hours.",
            "Discuss Symptoms & Local Options",
            "Advisers explain NHS crisis pathways, Mental Health Act rights, and how to access local Mind hubs.",
            "Local Mind Branch Match",
            "Callers receive direct contact details or self-referral steps for county Mind wellbeing centres and peer groups.",
            "Officer Tip: Best for Daytime Follow-Up",
            "Mind is an advice and navigation line rather than a 24/7 crisis line—use Samaritans or Shout after 6pm."
        ),
        "uk_breathing_space" to steps(
            "Call 0800 83 85 87 (Scotland)",
            "Free Scottish listening line open evenings Mon–Thu (6pm–2am) and continuously all weekend (Fri 6pm–Mon 6am).",
            "Calm Non-Clinical Check-In",
            "Trained advisers provide space to talk through low mood, panic, or stress with BSL/interpreter options available.",
            "Scottish Support & NHS 24 Links",
            "Staff signpost to local Scottish community mental health resources or NHS 24 (111) if clinical triage is needed.",
            "Officer Tip: Scottish Out-of-Hours Anchor",
            "Useful when someone in Scotland needs calm de-escalation without attending A&E; does not record routine GP notes."
        ),
        "uk_call_wales" to steps(
            "Call 0800 132 737 or Text HELP to 81066",
            "Free 24/7 bilingual Welsh/English mental health listening and local signposting line across Wales.",
            "Bilingual Triage & Listening",
            "Support staff listen confidentially and explore local support in the caller's Welsh county.",
            "Welsh Services Directory Match",
            "Advisers provide verified local charity contacts, housing/debt help, or GP/crisis team guidance.",
            "Officer Tip: Welsh SMS & Language Access",
            "Texting HELP to 81066 works silently across all Welsh counties; specify Welsh language preference if needed."
        ),
        "uk_lifeline_ni" to steps(
            "Call 0808 808 8000 (24/7 Northern Ireland)",
            "Freephone crisis line answered immediately across all 6 Northern Ireland counties.",
            "Qualified Counsellor Risk Assessment",
            "A qualified crisis counsellor conducts an immediate emotional and safety check on the first call.",
            "Short-Term Counselling & Local Trusts",
            "Callers can be scheduled for follow-up face-to-face or phone counselling and linked into Health & Social Care Trusts.",
            "Officer Tip: Direct Clinician-Backed Line",
            "Officers in NI can sit with the caller while Lifeline conducts triage; confirm whether PSNI welfare check is already in place."
        ),
        "cnty_lon_maytree" to steps(
            "Call 020 7263 7070 (North London)",
            "Anyone in suicidal crisis—or supporting someone—calls directly to check respite bed availability.",
            "Initial Respite Suitability Chat",
            "Trained staff talk calmly to assess whether a non-medical, 4-night residential sanctuary stay fits safely.",
            "Free 4-Night Residential Stay",
            "If accepted, guests stay free of charge in a quiet North London house with continuous listening support.",
            "Officer Tip: Sanctuary Alternative to A&E",
            "Non-medical respite requires guest consent and self-mobility; ideal for someone in crisis who does not meet s136 criteria."
        ),
        "uk_refuge" to steps(
            "Call 0808 2000 247 (24/7 Freephone)",
            "National Domestic Abuse Helpline answered 24/7 by female advisers; Language Line and BSL are supported.",
            "Safe-Time & Risk Discussion",
            "Advisers first check it is safe to speak, listen confidentially, and discuss immediate safety options.",
            "Refuge Vacancy Search & IDVA Link",
            "Staff search live UK-wide refuge spaces (including with children/pets) and connect callers to local borough IDVAs.",
            "Officer Tip: Safe Number & Pet Planning",
            "Note a safe callback number and time away from the abuser; ask about children or pets so Refuge searches matching refuges."
        ),
        "uk_solace_womens_aid" to steps(
            "Call 0808 802 5565 (Mon–Fri)",
            "Freephone London & regional advice line for women and children experiencing domestic or sexual abuse.",
            "Borough Safety & Risk Triage",
            "Specialist advisers check immediate danger and discuss borough-specific housing, legal, and therapeutic routes.",
            "IDVA Advocacy & Refuge Allocation",
            "Callers are linked to Solace caseworkers, emergency accommodation, or MARAC advocacy.",
            "Officer Tip: London Borough Coverage",
            "Confirm which London borough the survivor is staying in so Solace can route directly to the borough IDVA team."
        ),
        "uk_southall_black_sisters" to steps(
            "Call 020 8571 0800 (Mon–Fri Daytime)",
            "Multilingual specialist charity line supporting Black, Asian, and minoritised women.",
            "Culturally & Immigration-Aware Intake",
            "Advisers handle domestic abuse, forced marriage, honour-based harm, and visa/NRPF (No Recourse to Public Funds) barriers.",
            "Specialist Advocacy & Refuge Aid",
            "Caseworkers assist with DDVC immigration concessions, emergency housing, and culturally safe refuges.",
            "Officer Tip: NRPF & Immigration Fear",
            "Victims with insecure visa status often fear police contact—reassure them SBS gives independent immigration and safety advocacy."
        ),
        "uk_rights_of_women" to steps(
            "Call 020 7251 6577 (Scheduled Lines)",
            "Check live session times on rightsofwomen.org.uk for family, criminal, or immigration legal advice lines.",
            "Confidential Legal Query Triage",
            "Qualified female legal advisers clarify legal standing without charging fees.",
            "Rights Breakdown & Court Options",
            "Callers learn practical steps for child arrangements, non-molestation orders, or navigating police/CPS criminal cases.",
            "Officer Tip: Legal Info, Not Emergency Shelter",
            "Pair with Refuge (0808 2000 247) if urgent housing or physical protection is needed today."
        ),
        "uk_mwn_helpline" to steps(
            "Call 0800 999 5786 or Text 07415 206 936",
            "Mon–Fri 10am–4pm freephone and SMS line run by trained female staff in English, Urdu, Punjabi, Mirpuri, and more.",
            "Faith & Culturally Sensitive Listening",
            "Staff listen safely without family or community pressure on forced marriage, abuse, or mental distress.",
            "Advocacy & Safe Refuge Referrals",
            "Caseworkers provide safety plans, onward refuge/legal referrals, and ongoing emotional check-ins.",
            "Officer Tip: Avoid Family Interpreters",
            "Never use family members to interpret at scene—MWN provides independent female multilingual staff directly."
        ),
        "uk_pandas" to steps(
            "Call 0808 1961 776 or Text PANDAS to 85258",
            "Freephone daily 11am–10pm for parents/mothers in perinatal distress, plus 24/7 crisis SMS via 85258.",
            "Non-Judgemental Parent Support",
            "Trained peer volunteers listen without stigma to antenatal anxiety, postnatal depression, or birth trauma.",
            "GP & Perinatal Team Signposting",
            "Staff help callers prepare for GP, midwife, or health visitor discussions and connect to local peer support.",
            "Officer Tip: Reassure Around Child Removal Fears",
            "New mothers often fear calling for help will trigger child removal; PANDAS provides confidential, stigma-free peer support."
        ),
        "uk_mens_advice" to steps(
            "Call 0808 8010 327 (Mon–Fri 10am–5pm)",
            "Freephone confidential helpline for male victims of domestic abuse and coercive control.",
            "Safe Assessment & Listening",
            "Respect advisers listen without judgement or disbelief and assess immediate risk at home.",
            "Male Refuge & Legal Signposting",
            "Callers receive safety planning, details of male-inclusive refuges, and local IDVA/police liaison contacts.",
            "Officer Tip: Overcome Stigma at Scene",
            "Male victims frequently minimize abuse or fear not being believed—hand over a printed slip/QR for private calling later."
        ),
        "uk_mankind_initiative" to steps(
            "Call 0808 800 1170 (Mon–Fri 10am–4pm)",
            "Freephone confidential line for male domestic abuse victims; hidden from itemised landline/mobile bills.",
            "Non-Judgemental Practical Listening",
            "Trained advisers validate the caller's experience and check safety for the caller and any children.",
            "Refuge, Housing & Court Signposting",
            "Staff outline male refuge spaces across the UK, child contact options, and evidence-logging steps.",
            "Officer Tip: Bill-Safe Handout Option",
            "Highlight that 0808 800 1170 is freephone and unitemised—useful if an abusive partner monitors phone records."
        ),
        "uk_safeline_male" to steps(
            "Call 0808 800 5005 (Mon–Fri Freephone)",
            "Dedicated national freephone line for men, boys, and non-binary survivors of sexual abuse or rape.",
            "Trauma-Informed Initial Chat",
            "Male-support specialists listen at the caller's pace without pressing for graphic incident details.",
            "Counselling & ISVA Referral",
            "Callers can be referred to specialist therapy, Independent Sexual Violence Advisers (ISVAs), or local support.",
            "Officer Tip: Historic & Recent Abuse",
            "No police report is required to access Safeline—share both phone and website for survivors not ready for formal statements."
        ),
        "uk_survivors_uk" to steps(
            "Call 020 3598 3898 or Text 020 3322 1860",
            "Direct phone line, SMS support, and online webchat via survivorsuk.org for men, boys, and non-binary survivors.",
            "Gentle Survivor Check-In",
            "Specialist workers listen confidentially and explain medical/SARC and emotional support choices.",
            "ISVA & Group Therapy Access",
            "Callers can access Independent Sexual Violence Advisers, one-to-one therapy, or peer groups.",
            "Officer Tip: Forensic Window Reminder",
            "If an assault occurred within 7 days, remind the survivor they can access NHS SARC evidence capture without committing immediately to police action."
        ),
        "uk_respect_phoneline" to steps(
            "Call 0808 8024 040 (Mon–Fri 10am–5pm)",
            "Freephone line for people worried about their own abusive, controlling, or violent behaviour.",
            "Accountable Risk Conversation",
            "Advisers challenge harmful behaviour constructively while checking whether anyone is in immediate danger.",
            "Behaviour-Change Programme Match",
            "Callers are matched with accredited Respect domestic abuse perpetrator programmes in their area.",
            "Officer Tip: For Perpetrators Seeking Help",
            "Do not give to victims—use specifically when someone admits struggling to control anger or domestic behaviour."
        ),
        "uk_karma_nirvana" to steps(
            "Call 0800 5999 247 (Mon–Fri 9am–5pm)",
            "Freephone UK helpline for victims and professionals handling honour-based abuse (HBA) and forced marriage.",
            "Specialist HBA & Forced Marriage Triage",
            "Caseworkers assess family/community tracking risks, passport retention, or imminent travel coercion.",
            "Emergency Protection & Refuge Plan",
            "Staff guide Forced Marriage Protection Orders, secure relocation, and specialist refuge placements.",
            "Officer Tip: 'One Chance Rule' & Officer Advice",
            "Officers can call Karma Nirvana directly for live HBA risk guidance—never mediate with family elders or reveal victim whereabouts."
        ),
        "uk_rape_crisis_ew" to steps(
            "Call 0808 500 2222 (24/7 Freephone)",
            "Answered 24/7 across England and Wales by trained female specialist sexual violence support workers.",
            "Confidential Survivor-Led Listening",
            "Callers share only what they wish; staff validate trauma and check immediate physical and emotional safety.",
            "Local Rape Crisis & SARC Links",
            "Advisers connect callers to their nearest county Rape Crisis centre for counselling or ISVA advocacy.",
            "Officer Tip: Independent of Police Reporting",
            "Works whether or not a crime is reported; let survivors control when and how they disclose."
        ),
        "uk_stalking" to steps(
            "Call 0808 802 0300 (Mon–Fri Daytime)",
            "National Stalking Helpline run by Suzy Lamplugh Trust (extended Wed until 8pm).",
            "Stalking Risk & Pattern Assessment",
            "Specialist advisers review digital, physical, and third-party fixation behaviours to gauge escalation risk.",
            "Evidence Log & SPO Guidance",
            "Callers receive structured incident-logging templates and advice on Stalking Protection Orders (SPOs).",
            "Officer Tip: Support for Evidence Gathering",
            "Encouraging victims to log every contact/sighting using Suzy Lamplugh templates strengthens future SPO or stalking charges."
        ),
        "uk_modern_slavery" to steps(
            "Call 08000 121 700 (24/7 Freephone)",
            "Answered 24/7 with 200+ languages available for victims, witnesses, or professionals.",
            "Confidential Exploitation Screening",
            "Advisers screen for forced labour, domestic servitude, sexual exploitation, or criminal/county-lines coercion.",
            "NRM Referral & Safe Accommodation",
            "Staff coordinate National Referral Mechanism (NRM) signposting, emergency safe houses, and multi-agency rescue.",
            "Officer Tip: First Responder NRM Support",
            "Officers can also call 08000 121 700 on scene for live guidance on National Referral Mechanism indicators and trauma-informed interviewing."
        ),
        "uk_childline" to steps(
            "Call 0800 1111 (24/7) or 1-2-1 Chat Online",
            "Free for under-19s 24/7; calls never show on mobile or landline bills.",
            "Child-Led Counsellor Conversation",
            "A trained Childline counsellor lets the child talk at their own pace via voice or silent webchat.",
            "Coping Tools & Safe Options",
            "Counsellors help the young person identify trusted adults, safety steps, or ongoing support.",
            "Officer Tip: Confidentiality Rule for Under-19s",
            "Childline only breaks confidentiality if a child faces immediate life-threatening harm; ideal when a young person refuses to speak directly to adults."
        ),
        "uk_nspcc" to steps(
            "Call 0808 800 5000 (Mon–Fri 8am–10pm)",
            "Freephone helpline for adults, family members, or professionals worried about a child's safety (Weekends 9am–6pm).",
            "Child Protection Specialist Assessment",
            "Trained social-work practitioners discuss signs of abuse, neglect, or online harm confidentially.",
            "Safeguarding Action & Local Referral",
            "Advisers decide whether to refer to local county children's social care/police or guide family support.",
            "Officer Tip: Public Reporting Channel",
            "Great signposting option for neighbours, teachers, or relatives unsure whether concerns meet 999 thresholds."
        ),
        "uk_missing_people" to steps(
            "Call or Text 116 000 (Daily 10am–10pm)",
            "Free helpline and text service for missing children, adults away from home, or anxious relatives.",
            "Safe Option Check & Reconnection",
            "Advisers check whether the person is safe, cold, or in danger without forcing their location if they prefer confidentiality.",
            "Safe Message Home & Police Liaison",
            "Staff can pass a 'safe and well' message to family, link to safe shelter, or support return interviews.",
            "Officer Tip: Bridge During Return Interviews",
            "Young people reluctant to talk to police often accept confidential 116 000 check-ins and Safe & Well message relay."
        ),
        "uk_runaway" to steps(
            "Call or Text 116 000 (24/7 Free)",
            "Free 24/7 phone and text support for young people thinking of running away or already away from home.",
            "Immediate Safety & Shelter Check",
            "Runaway Helpline staff verify where the young person is and whether they have food, warmth, and safety tonight.",
            "Safe Return or Youth Accommodation",
            "Advisers relay safe-and-well messages or connect young people to emergency youth hostels and social care.",
            "Officer Tip: Non-Judgemental Option for Runaways",
            "Reassure runaway youths that 116 000 listens first rather than automatically forcing them back without support."
        ),
        "uk_youngminds_parents" to steps(
            "Parents Call 0808 802 5544 | Youth Text YM to 85258",
            "Parents line open Mon–Fri 9:30am–4pm; young people can text YM to 85258 silently 24/7.",
            "Parent Guidance or Crisis Text Triage",
            "Parents receive practical advice from child mental health specialists; youth texters connect to Shout crisis volunteers.",
            "CAMHS Navigation & Family Strategies",
            "Parents get clear steps for GP/CAMHS referrals and de-escalating self-harm or panic at home.",
            "Officer Tip: Split Card for Parent & Teen",
            "Give the parent the 0808 advice line and show the young person text YM to 85258 for silent 24/7 help."
        )
    )
}
