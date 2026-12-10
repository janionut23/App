package com.example.data

internal object HelplineContactProcessSeedsExtra {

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

    val charities: Map<String, List<ContactProcessStep>> = mapOf(
        "uk_the_mix" to steps(
            "Call 0808 808 4994 (Daily 4pm–11pm)",
            "Freephone helpline and online live chat for under-25s facing housing, relationship, or mental health stress.",
            "Youth Practitioner Triage",
            "Staff speak in clear, friendly language without clinical jargon to unpack the immediate worry.",
            "Short-Term Counselling & Peer Tools",
            "Young adults can book free 8-session phone/webchat counselling or receive local youth support links.",
            "Officer Tip: Strong Transition-Age Option",
            "Ideal for 18–24 year olds who have aged out of Childline/CAMHS but feel overwhelmed by adult services."
        ),
        "uk_coram_voice" to steps(
            "Call 0808 800 5792 or Text 07758 670 369",
            "Freephone advocacy line Mon–Fri 9:30am–6pm & Sat 10am–4pm for children in care and care leavers.",
            "Care Entitlements Intake",
            "Independent children's advocates review placement breakdowns, leaving-care grants, or unmet social worker duties.",
            "Independent Statutory Advocacy",
            "Coram Voice assigns an advocate to attend looked-after-child reviews or challenge council housing decisions.",
            "Officer Tip: Care Leaver Support",
            "If encountering a distressed care leaver facing eviction or placement dispute, Coram Voice can advocate directly."
        ),
        "uk_nyas" to steps(
            "Call 0808 808 1001 (Freephone)",
            "Open Mon–Fri 9am–8pm and Sat 10am–4pm; calls are free and hidden from itemised bills.",
            "Children's Rights Screening",
            "Advocates listen confidentially to children in care, family-court disputes, or vulnerable young adults.",
            "Socio-Legal & Advocacy Support",
            "NYAS assigns independent visitors, safeguarding advocates, or legal representation where appropriate.",
            "Officer Tip: Bill-Hidden Youth Rights",
            "Useful when a young person in care feels unheard by local services and wants independent advocacy."
        ),
        "uk_combat_stress" to steps(
            "Call 0800 138 1619 (24/7 Freephone)",
            "Free 24-hour mental health helpline for military veterans, reservists, and serving families.",
            "Veteran-Aware Mental Health Triage",
            "Trained staff—familiar with service culture and operational trauma—listen calmly and assess urgent risk.",
            "Clinical PTSD & Therapy Referral",
            "Callers are linked to Combat Stress specialist clinicians, residential treatment, or Op COURAGE.",
            "Officer Tip: Military Culture Sensitivity",
            "Veterans may hesitate around civilian authority—mentioning Combat Stress's military-specialist team builds instant rapport."
        ),
        "uk_veterans_gateway" to steps(
            "Call 0808 802 1212 or Text 81212 (24/7)",
            "24/7 single point of contact for UK armed forces veterans and families needing housing, money, or health aid.",
            "Ex-Service Adviser Assessment",
            "Advisers (many ex-forces) identify urgent priorities—rough sleeping, mental distress, or welfare debt.",
            "Warm Handover to Partner Charities",
            "Gateway connects the caller directly into SSAFA, Royal British Legion, Shelter, or NHS Op COURAGE.",
            "Officer Tip: Fastest All-Round Veteran Hub",
            "When unsure which military charity fits best on patrol, start with Veterans' Gateway 24/7."
        ),
        "uk_ssafa" to steps(
            "Call 0800 260 6767 (Mon–Fri 9am–5pm)",
            "Confidential Forcesline independent of the military chain of command for serving personnel, veterans, and families.",
            "Confidential Welfare Assessment",
            "Trained staff assess housing instability, relationship strain, bereavement, or urgent financial hardship.",
            "Local Branch Caseworker Visit",
            "SSAFA assigns a local county volunteer caseworker to arrange practical support, grants, and housing advocacy.",
            "Officer Tip: Safe for Serving Personnel",
            "Serving personnel worried about career repercussions can speak to SSAFA in strict confidence away from unit command."
        ),
        "uk_royal_british_legion" to steps(
            "Call 0808 802 8080 (Daily 8am–8pm)",
            "Freephone 7-day helpline for veterans, reservists, and dependants (including spouses and children).",
            "Welfare & Eligibility Check",
            "Advisers verify service history verbally (no discharge papers required immediately) and review urgent living needs.",
            "Crisis Grants & Housing Aid",
            "RBL can issue emergency supermarket/utility grants, benefits advocacy, and specialist veteran housing links.",
            "Officer Tip: Covers Dependants Too",
            "Remember spouses, widows, and adult dependants of ex-service personnel qualify for RBL support."
        ),
        "uk_op_courage" to steps(
            "Call 0300 373 3332 (England Daytime)",
            "NHS specialist mental health service for serving personnel leaving the forces, reservists, and veterans.",
            "Military Trauma & Clinical Screen",
            "NHS clinicians trained in military culture assess PTSD, moral injury, depression, and substance links.",
            "Tailored NHS Veteran Care Plan",
            "Provides rapid psychiatric assessment, trauma-focused therapy, and crisis liaison across NHS Trusts.",
            "Officer Tip: Self-Referral Works",
            "Veterans do not need a GP letter first—they can self-refer or officers can assist with consent; use 0800 138 1619 out of hours."
        ),
        "uk_switchboard" to steps(
            "Call 0800 0119 100 (Daily 10am–10pm)",
            "Freephone helpline (plus webchat via switchboard.lgbt) staffed by trained LGBT+ volunteers.",
            "Confidential Peer Conversation",
            "Volunteers listen calmly without assumptions about identity, pronouns, relationships, or family pressures.",
            "LGBTQ+ Community Signposting",
            "Callers receive verified contacts for trans healthcare guidance, safe housing, or local LGBTQ+ youth/adult groups.",
            "Officer Tip: Safe Privacy Guarantee",
            "Never out a caller to relatives at scene; offer Switchboard's number discreetly if family tension is present."
        ),
        "uk_galop" to steps(
            "Call 0800 999 5428 (Mon–Fri Freephone)",
            "Open Mon–Fri 10am–5pm (Wed–Thu until 8pm) for LGBT+ victims of domestic abuse, hate crime, or conversion abuse.",
            "LGBTQ+-Specialist Safety Triage",
            "Trained LGBT+ advisers assess coercive control, outing threats, family rejection, and hate incidents.",
            "Advocacy & Safe Relocation",
            "Staff assign caseworkers for IDVA advocacy, hate crime reporting support, and safe refuge matching.",
            "Officer Tip: Outing & Blackmail Risk",
            "Abusers often threaten to out LGBT+ victims to employers or family; capture explicit consent before sharing referral details."
        ),
        "uk_mermaids" to steps(
            "Call 0808 801 0400 (Mon–Fri 1pm–8:30pm)",
            "Freephone helpline and webchat for trans, non-binary, and gender-diverse young people and their parents.",
            "Affirming Family & Youth Check-In",
            "Staff listen supportively to bullying, school issues, family conflict, or emotional distress.",
            "Advocacy & Local Support Groups",
            "Callers receive practical school/healthcare guides and links to moderated youth and parent peer communities.",
            "Officer Tip: Pronouns & De-escalation",
            "Using the young person's chosen name and pronouns helps de-escalate distress before handing over Mermaids contact details."
        ),
        "uk_frank" to steps(
            "Call 0300 123 6600 or Text 82111 (24/7)",
            "24/7 confidential helpline plus anonymous SMS on 82111 and live webchat (2pm–6pm daily).",
            "Non-Judgemental Drug Information",
            "Advisers ask what substance was taken and check for red-flag overdose symptoms—without lecturing.",
            "Harm Reduction & Local Clinics",
            "Callers get practical safety steps and signposting to free local NHS/charity drug recovery centres.",
            "Officer Tip: Zero-Enforcement Harm Reduction",
            "Reassure callers that FRANK never reports drug possession to police; call 999 if someone is unresponsive or fitting."
        ),
        "uk_aa" to steps(
            "Call 0800 917 7650 (24/7 Freephone)",
            "Free 24-hour national helpline answered by recovering Alcoholics Anonymous members.",
            "Peer Recovery Conversation",
            "Talk confidentially with someone with lived alcohol-recovery experience—only a first name is needed.",
            "Local Meeting & Buddy Signposting",
            "Advisers provide same-day local or online AA meeting times and can arrange a peer contact if requested.",
            "Officer Tip: Immediate Sober Support",
            "Strong option when someone expresses a wish to stop drinking after an alcohol-related callout."
        ),
        "uk_na" to steps(
            "Call 0300 999 1212 (Daily 10am–Midnight)",
            "Answered daily by recovering addicts; note that Narcotics Anonymous requires caller ID not to be withheld.",
            "Anonymous Peer Check-In",
            "Volunteers offer lived-experience support without judgement, forms, or clinical gatekeeping.",
            "Same-Day UK Meeting Finder",
            "Callers get times and locations of nearby in-person or Zoom NA meetings across their county.",
            "Officer Tip: Disable Withheld-Number Block",
            "Remind callers to enable caller ID (or dial without 141 prefix) so the NA helpline connects smoothly."
        ),
        "uk_gamcare" to steps(
            "Call 0808 8020 133 (24/7 Freephone)",
            "24/7 free National Gambling Helpline (plus live chat) for gamblers and affected partners or families.",
            "Financial & Crisis Risk Screen",
            "Advisers check immediate emotional distress, suicidal thoughts, and urgent household financial impact.",
            "Blocking Tools & Free Therapy",
            "Callers receive GAMSTOP self-exclusion help, bank gambling-block guidance, debt referrals, and free CBT.",
            "Officer Tip: Often Behind Debt & Domestic Strain",
            "Affected family members can call GamCare in their own right even if the gambler refuses support."
        ),
        "uk_shelter_eng" to steps(
            "Call 0808 800 4444 (Mon–Fri 8am–6pm)",
            "Freephone emergency housing line for anyone sleeping rough tonight, facing illegal eviction, or unsafe at home.",
            "Homelessness & Priority Need Check",
            "Housing advisers check tenancy status, eviction notice validity, and statutory 'priority need' criteria.",
            "Council Duty & Emergency Shelter Steps",
            "Callers learn exact legal wording to present to the local council homelessness team for emergency interim accommodation.",
            "Officer Tip: Domestic Abuse = Automatic Priority",
            "Under UK homelessness law, anyone fleeing domestic abuse is automatically in priority need—highlight this for council referrals."
        ),
        "uk_stepchange" to steps(
            "Call 0800 138 1111 (Mon–Fri 8am–8pm, Sat 9am–2pm)",
            "Free UK debt charity helpline; online debt tool is also available 24/7 at stepchange.org.",
            "Income, Essentials & Bailiff Triage",
            "Advisers separate urgent priority debts (rent, council tax, energy, bailiffs) from non-priority credit.",
            "60-Day Breathing Space & Budget Plan",
            "StepChange can initiate statutory 60-day Breathing Space (pausing bailiff/creditor action) or set up free debt plans.",
            "Officer Tip: Bailiff & Mental Health Moratorium",
            "If debt is driving suicidal crisis, mention StepChange's Mental Health Crisis Breathing Space which freezes enforcement longer."
        ),
        "uk_national_debtline" to steps(
            "Call 0808 808 4000 (Mon–Fri 9am–8pm, Sat 9:30am–1pm)",
            "Freephone advice charity across England, Wales, and Scotland for arrears, enforcement agents, and utility debts.",
            "Urgent Enforcement Triage",
            "Debt advisers check bailiff warrants, eviction dates, or disconnection notices to rank immediate actions.",
            "Creditor Letters & Debt Solutions",
            "Callers receive tailored budget packs, template letters, and debt relief order or Breathing Space options.",
            "Officer Tip: Distinguish Civil Enforcement",
            "Give this slip when attending civil bailiff disputes so residents know how to freeze fees legally."
        ),
        "uk_trussell" to steps(
            "Call 0808 208 2138 (England) or 0800 702 2020 (Wales)",
            "Mon–Fri 9am–5pm freephone Help Through Hardship line run jointly by Trussell Trust and Citizens Advice.",
            "Household Hardship Assessment",
            "Advisers check immediate food, baby essentials, and prepaid energy meter shortfalls without shame.",
            "Food Bank Voucher & Grant Issuing",
            "Staff issue a digital or paper referral voucher for the nearest local food bank and check household support grants.",
            "Officer Tip: Direct Officer Food Voucher Route",
            "Many local food banks accept direct police referral vouchers—check local custody/neighbourhood hub codes too."
        ),
        "uk_victim_support" to steps(
            "Call 0808 16 89 111 (24/7 Freephone)",
            "24/7 independent charity line for victims and witnesses of crime in England & Wales—no police report needed.",
            "Independent Confidentiality & Safety Check",
            "Support workers listen at your pace, explain victims' rights under the Victims' Code, and log support preferences.",
            "48-Hour Local Needs Assessment",
            "With consent, a local county team follows up within 48 hours to arrange 1-to-1 emotional support, home security, or Witness Service court prep.",
            "Officer Tip: Explicit Consent & Crime Ref",
            "Ensure the victim explicitly opts in on your referral form and note the crime reference number—local Victim Support teams reach out within 2 working days."
        ),
        "uk_crimestoppers" to steps(
            "Call 0800 555 111 (24/7) or Use Online Form",
            "Freephone 24/7 independent charity line; 140+ languages supported with zero call tracing or voice recording.",
            "Share What You Know Safely",
            "Call operators never ask for your name, address, or phone number and strip out identifying metadata.",
            "Sanitised Intelligence Package",
            "Crimestoppers passes an anonymous intelligence summary to the relevant police force without ever exposing the source.",
            "Officer Tip: Not for Live Emergencies",
            "Never advise Crimestoppers for crimes in progress (always 999); use for witnesses who fear retaliation and refuse formal statements."
        ),
        "uk_ncdv" to steps(
            "Call 0800 970 2070 or Text NCDV to 60777",
            "Mon–Fri 9am–5pm direct phone line, or text NCDV to 60777 anytime for an urgent callback.",
            "First Steps Eligibility & Safety Call",
            "NCDV's First Steps team contacts the victim (typically within 24 hours) to confirm consent and active police safeguards.",
            "FL401 Statement & Emergency Injunction",
            "Caseworkers and specialist solicitors draft the FL401 court application—often 'without notice'—and arrange safe service of the order.",
            "Officer Tip: Submit via NCDV Police Portal",
            "With the victim's consent on scene, submit via the NCDV Police & Agency Portal noting any DVPN/DVPO or bail conditions—breach of a served order is an arrestable offence."
        ),
        "uk_stop_hate" to steps(
            "Call 0800 138 1625 (24/7 Freephone)",
            "24-hour independent charity helpline covering race, disability, faith, sexual orientation, and trans hate crime.",
            "Independent Incident Listening",
            "Trained staff take details empathetically and respect whether the caller wants third-party reporting or only emotional support.",
            "Third-Party Reporting & Advocacy",
            "With permission, Stop Hate UK can pass an anonymous or named hate-crime report to local police/housing partners.",
            "Officer Tip: Alternative Reporting Route",
            "Helpful for victims hesitant to engage directly with a station—provide alongside the local hate-crime liaison contact."
        ),
        "uk_age_uk" to steps(
            "Call 0800 678 1602 (Daily 8am–7pm, 365 Days)",
            "Freephone national advice line for older adults, carers, and relatives open every day of the year.",
            "Clear Welfare & Social Care Screen",
            "Advisers speak clearly and patiently about care assessments, heating support, scams, or hospital discharge.",
            "Local County Age UK Connection",
            "Callers receive tailored welfare guidance and warm handovers to county Age UK befriending or advocacy teams.",
            "Officer Tip: Good for Lonely or Struggling Elders",
            "Pairs well with The Silver Line (0800 4 70 80 90) when an older resident needs both daytime care advice and night-time company."
        ),
        "uk_silver_line" to steps(
            "Call 0800 4 70 80 90 (24/7 Freephone)",
            "Free, confidential 24-hour friendship and helpline specifically for older people feeling isolated or worried.",
            "Unhurried Warm Conversation",
            "Friendly staff listen patiently day or night, reducing loneliness, fear after a fall, or late-night anxiety.",
            "Weekly Friendship Calls & Age UK Links",
            "Callers can opt into regular matched telephone friendship calls or Age UK practical local support.",
            "Officer Tip: Reassurance After Non-Crime Callouts",
            "Leave a printed slip after welfare checks on isolated older residents—easy to dial 24/7 without feeling like a burden."
        ),
        "uk_hourglass" to steps(
            "Call 0808 808 8141 (Mon–Fri 9am–5pm)",
            "Freephone UK helpline dedicated exclusively to older-adult abuse (financial, neglect, physical, or coercive).",
            "Elder-Abuse Risk Triage",
            "Specialist caseworkers review suspected financial grooming, Power of Attorney misuse, or care-home neglect.",
            "Safeguarding & Recovery Guidance",
            "Staff outline adult safeguarding referrals, bank fraud protection, and protective legal options.",
            "Officer Tip: Suspect Financial Grooming",
            "Helpful for officers or concerned relatives spotting unusual carer/relative bank withdrawals around vulnerable older adults."
        ),
        "uk_cruse" to steps(
            "Call 0808 808 1677 (Mon–Fri Daytime & Tue–Thu Eve)",
            "Freephone bereavement helpline supporting adults and families after any loss.",
            "Gentle Bereavement Check-In",
            "Trained bereavement volunteers listen empathetically to acute shock, grief, or traumatic loss.",
            "1-to-1 Grief Sessions & Local Groups",
            "Callers can register for local Cruse branch bereavement counselling or traumatic-loss support.",
            "Officer Tip: Sudden Death Notification Support",
            "Include on bereavement handoff cards alongside Family Liaison Officer details—Cruse supports long after the first week."
        ),
        "uk_stop_it_now" to steps(
            "Call 0808 1000 900 or Anonymous Live Chat",
            "Freephone Mon–Thu 9am–9pm & Fri 9am–5pm; callers do not need to give their real name unless immediate child risk requires escalation.",
            "Non-Judgemental Risk & Trigger Check",
            "Specialist child-protection practitioners talk calmly through sexual thoughts, online behaviour, or arrest/bail distress.",
            "Deter & Prevent Self-Help Modules",
            "Callers access structured Get Help behavioural modules, Inform Plus/Engage group work, and ongoing therapy options.",
            "Officer Tip: High-Value Custody & Bail Handout",
            "Give to suspects released under investigation or bail for online sexual/IIOC offences—self-referral reduces acute suicide and reoffending risk."
        ),
        "uk_safer_living_foundation" to steps(
            "Call 0115 848 4707 (Mon–Fri 9am–5pm)",
            "Direct prevention & self-referral line for adults concerned about sexual thoughts toward children or reoffending risk.",
            "Confidential Clinical Intake Screen",
            "Psychologists and trained staff assess readiness, risk triggers, and suitability for the Aurora Prevention Project.",
            "Therapy Groups & Community Circles",
            "Accepted callers receive free CBT-informed prevention sessions, emotional-regulation coaching, or prison/community Circles.",
            "Officer Tip: Complements MOSOVO & Probation",
            "Self-referrals are welcomed without a conviction; highlight SLF alongside Stop It Now! across Nottinghamshire and nationally."
        ),
        "uk_circles_uk" to steps(
            "Call 0118 950 0068 (Mon–Fri 9am–5pm)",
            "Connects probation, police public-protection teams, and local CoSA providers across England and Wales.",
            "Statutory & Risk Suitability Screen",
            "CoSA coordinators review OASys/ARMS risk assessments, accommodation stability, and licence conditions with supervising officers.",
            "Weekly Volunteer Accountability Circle",
            "A vetted circle of 3–5 local volunteers meets the core member weekly to challenge distorted thinking and prevent isolation.",
            "Officer Tip: Share with MOSOVO / MAPPA Leads",
            "CoSA works best alongside police offender management—flag high-isolation prison leavers early to local regional Circles hubs."
        ),
        "uk_hampton_trust" to steps(
            "Call 023 8000 9898 (Mon–Fri 9am–5pm)",
            "Direct programmes office for Hampton Trust perpetrator interventions and police CARA conditional-caution schemes.",
            "Conditional Caution or Readiness Screen",
            "Practitioners verify CARA conditional-caution eligibility (first-time standard/medium DA) or Pathways to Change suitability.",
            "Structured Behaviour-Change Workshops",
            "Participants attend two group workshops (CARA) or longer accountability programmes while partner support runs separately.",
            "Officer Tip: Out-of-Court Disposal Option",
            "Where force policy permits a CARA conditional caution for first-time domestic incidents, verify victim views and record referral on custody systems."
        ),
        "uk_make_a_change" to steps(
            "Call 03000 20 25 25 (Mon–Fri 9am–5pm)",
            "Hub enquiry & referral line (use Respect 0808 8024 040 if outside Durham, Newcastle, Sunderland, or Coventry hubs).",
            "Early-Intervention Assessment",
            "Dedicated practitioners explore relationship triggers, coercive behaviour, and motivation to change before harm escalates.",
            "1-to-1 / Group Work + Partner Support",
            "Participants join tailored behaviour-change sessions while an independent partner worker supports the current or ex-partner.",
            "Officer Tip: Pre-Conviction Self-Referral",
            "No criminal charge is needed to join Make a Change—encourage early self-referral during low-level verbal/domestic callouts."
        ),
        "wales_make_a_change" to steps(
            "Call 01495 291 202 (Mon–Fri 9am–5pm)",
            "Phoenix DAS Make a Change desk serving Newport, Torfaen, Caerphilly, Blaenau Gwent, and Monmouthshire.",
            "Welsh-Area Intake & Safety Screen",
            "Advisers check motivation to stop abusive behaviour and establish safe independent contact for any affected partner.",
            "Guided Behaviour-Change Coaching",
            "Delivering 1-to-1 and group early-intervention sessions in English and Welsh across Gwent.",
            "Officer Tip: South Wales Early Intervention",
            "For Gwent Police attendances where someone asks for anger/relationship help, provide both this hub and Respect 0808 8024 040."
        ),
        "uk_nacro" to steps(
            "Call 0300 123 1999 (Mon–Fri 9am–5pm)",
            "Nacro Resettlement Advice Service for prison leavers, people with convictions, and probation/support staff.",
            "Housing & Disclosure Triage",
            "Advisers check immediate release homelessness risk, licence conditions, and which cautions/convictions are legally spent.",
            "Supported Accommodation & Work Links",
            "Callers receive council housing priority templates, disclosure scripts for employers, and links to local Nacro centres.",
            "Officer Tip: Reduces Release Reoffending",
            "Stable housing is the biggest factor preventing repeat offending—hand Nacro details to custody releases facing sofa-surfing."
        ),
        "uk_unlock" to steps(
            "Call 01634 247350 or Text 07824 113848",
            "Available Mon–Fri 8:45am–4:45pm by phone, SMS, WhatsApp, or confidential web contact at unlock.org.uk.",
            "Conviction & DBS Period Check",
            "Peer advisers calculate exact rehabilitation periods under the Rehabilitation of Offenders Act and Police Act filtering rules.",
            "Practical Employment & Housing Scripts",
            "Callers receive tailored disclosure letters, insurance options, and guidance to challenge unfair DBS rejections.",
            "Officer Tip: Helps Desistance After Cautions",
            "People issued cautions or short sentences often panic about work—Unlock helps them re-enter lawful employment cleanly."
        ),
        "uk_prisoners_families" to steps(
            "Call 0808 808 2003 (Mon–Fri 9am–8pm, Wknd 10am–3pm)",
            "Freephone helpline run by Pact for partners, parents, and children of people remanded or sentenced into custody.",
            "Family Stability & Safer Custody Check",
            "Specialists listen empathetically and flag urgent medical, medication, or self-harm concerns to the prison's safer custody team.",
            "Visits, Money & Through-the-Gate Links",
            "Staff guide booking first visits, Assisted Prison Visits travel support, and Pact family-ties release planning.",
            "Officer Tip: Family Support On Arrest/Remand",
            "Maintaining positive family ties cuts reoffending—hand this freephone slip to relatives when someone is remanded at court."
        ),
        "uk_forward_trust" to steps(
            "Call 020 3981 5525 (Mon–Fri 9am–5pm)",
            "Central contact for Forward Trust prison recovery units, community hubs, and employment/enterprise support.",
            "Substance & Reoffending Assessment",
            "Recovery workers review drug/alcohol dependence, mental health triggers, and prison-release or probation timelines.",
            "Integrated Recovery & Desistance Plan",
            "Connects individuals to detox/recovery groups, sober housing advice, apprenticeships, and lived-experience mentors.",
            "Officer Tip: Dual Addiction & Crime Driver",
            "Best suited when acquisitive crime or repeat arrests are driven by alcohol or substance dependence."
        ),
        "uk_st_giles" to steps(
            "Call 020 7708 8000 (Mon–Fri 9am–5pm)",
            "Main St Giles Trust enquiry hub covering Through the Gate prison leaver aid and SOS+ gang/exploitation exit.",
            "Peer-Led Lived-Experience Triage",
            "Caseworkers—many with lived experience of custody—build rapid trust and identify housing, debt, or gang threats.",
            "Intensive Practical Casework",
            "Supports ID/bank setup, emergency accommodation, universal credit, and safe exit from county lines networks.",
            "Officer Tip: Strong Credibility With Repeat Offenders",
            "Individuals who distrust statutory agencies often engage better with St Giles peer mentors who have lived through prison."
        ),
        "scot_sacro" to steps(
            "Call 0131 624 7270 (Mon–Fri 9am–5pm)",
            "Scottish national office routing callers to local Sacro throughcare, bail supervision, restorative justice, and Caledonian hubs.",
            "Scottish Justice & Risk Triage",
            "Staff assess whether the individual fits Bail Supervision, Diversion from Prosecution, or Caledonian perpetrator work.",
            "Community Support & Conflict Mediation",
            "Assigns local Scottish mentors for housing/benefit stability, restorative mediation, or structured domestic behaviour work.",
            "Officer Tip: Police Scotland Diversion Link",
            "Ideal across Scotland when considering Fiscal Diversion, bail support, or directing domestic perpetrators toward change."
        ),
        "scot_apex_scotland" to steps(
            "Call 0131 220 0130 (Mon–Fri 9am–5pm)",
            "Head office connecting callers to Apex Scotland employability and desistance centres across Scottish regions.",
            "Desistance & Skills Screen",
            "Advisers check conviction history, disclosure barriers, literacy needs, and work or training goals.",
            "Employment & Mentoring Pathway",
            "Builds tailored CVs, conviction-disclosure statements, CSCS/trade training, and long-term mentoring.",
            "Officer Tip: Scotland Self-Referral Welcome",
            "Available to anyone 16+ in Scotland with convictions or justice contact—no probation order required to self-refer."
        ),
        "ni_niacro" to steps(
            "Call 028 9032 0157 (Mon–Thu 9am–5pm, Fri 9am–4pm)",
            "NIACRO Belfast/NI hub supporting people with convictions, prison leavers, and families across all 6 counties.",
            "Needs, Housing & Disclosure Check",
            "Staff review post-release accommodation, AccessNI disclosure concerns, and family transport needs (Maghaberry/Magilligan/Hydebank).",
            "Resettlement, Youth & APAC Links",
            "Connects callers to NIACRO housing advocacy, job-coaching, youth diversion, and family resettlement support.",
            "Officer Tip: Key NI Resettlement Partner",
            "Essential contact for PSNI custody/neighbourhood teams alongside PBNI when individuals need housing or employment post-release."
        ),
        "uk_why_me" to steps(
            "Call 020 4591 1970 (Mon–Fri 9am–5pm)",
            "Why Me? central team connecting callers with local Restorative Justice services across England and Wales.",
            "Voluntary Accountability Check",
            "Trained RJ facilitators check both parties participate voluntarily and the perpetrator accepts responsibility for harm caused.",
            "Facilitated Restorative Conference",
            "After careful preparation, facilitators run safe indirect letters or face-to-face meetings focused on accountability and repair.",
            "Officer Tip: Requires Full Victim Consent",
            "Restorative Justice is strictly victim-led—explain Why Me? to suspects taking responsibility while never pressuring victims."
        ),
        "uk_coram_leap" to steps(
            "Call 020 7561 3700 (Mon–Fri 9am–5pm)",
            "Coram Leap programme desk delivering youth conflict-management, anger-regulation, and knife-crime diversion courses.",
            "Youth Conflict Trigger Assessment",
            "Youth practitioners assess patterns of peer violence, school exclusion, and emotional escalation triggers.",
            "De-Escalation & Peer Leadership Groups",
            "Young people (11–25) complete practical conflict-resolution training to pause reactions and exit cycles of violence.",
            "Officer Tip: Youth Diversion & Schools Link",
            "Share with Youth Offending Teams, schools officers, or parents of teens struggling with anger or peer retaliation."
        ),
        "uk_catch22" to steps(
            "Call 020 7336 4800 (Mon–Fri 9am–5pm)",
            "Catch22 central desk linking callers to regional youth justice diversion, county lines exit, and probation resettlement hubs.",
            "Justice Diversion & Exploitation Triage",
            "Specialist caseworkers screen for criminal exploitation (CCE), out-of-court diversion eligibility, or resettlement gaps.",
            "1-to-1 Mentoring & Education/Work Plan",
            "Delivers structured weekly mentoring, safe relocation support, and links back into training or lawful employment.",
            "Officer Tip: Dual Offender & Exploited Check",
            "Young people arrested for drug/weapon supply may be victims of criminal exploitation—flag NRM indicators alongside Catch22 diversion."
        ),
        "uk_switchback" to steps(
            "Call 020 7650 8989 (Mon–Fri 9am–5pm)",
            "Switchback referral & enquiry line for young men aged 18–30 in or leaving London prisons.",
            "Voluntary Custody Opt-In",
            "Mentors meet the young man inside prison before release to confirm voluntary commitment to building a stable life.",
            "Long-Term Gate-to-Community Mentoring",
            "Mentors meet them at the prison gate and provide daily support across housing, real-job training, and routine.",
            "Officer Tip: London Young Men (18–30)",
            "Recommend to London custody/IOM teams or families of young men preparing to leave HMP Isis, Pentonville, Thameside, or Wormwood Scrubs."
        ),
        "uk_key4life" to steps(
            "Call 0117 941 5858 (Mon–Fri 9am–5pm)",
            "Key4Life office coordinating prison and community rehabilitation cohorts across London and the South West.",
            "7-Step Resilience Screening",
            "Programme staff assess young men (18–30) inside custody or via community diversion for commitment to emotional change.",
            "Mentoring, Trauma Work & Employment",
            "Graduates receive bespoke mental-resilience coaching, dedicated mentors, and guaranteed work-experience interviews.",
            "Officer Tip: Diversion & Prison Cohort Link",
            "Effective for young adult repeat offenders motivated to break cycles—coordinate referrals through Probation, Prison OMU, or YJS."
        )
    )
}
