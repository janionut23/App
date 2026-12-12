package com.example.data

data class VictimLanguageCard(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val isRtl: Boolean = false,
    val headline: String,
    val message: String,
    val bulletFreeConfidential: String,
    val bulletIndependent: String,
    val bulletInterpreter: String,
    val helplineHeader: String
)

object VictimLanguageCardCatalog {
    const val ENGLISH_HEADLINE = "Free, Confidential Support"
    const val ENGLISH_MESSAGE =
        "The Police officer is giving you trusted UK charity helpline numbers. Calling is free and confidential—you do not have to give your name, and it will not get you into trouble."
    const val ENGLISH_BULLET_FREE = "Free and confidential — you can stay anonymous."
    const val ENGLISH_BULLET_INDEPENDENT = "Independent charities — separate from the Police and immigration."
    const val ENGLISH_BULLET_INTERPRETER = "Language support — state your language on the call to request an interpreter."

    val allLanguages: List<VictimLanguageCard> = listOf(
        VictimLanguageCard(
            code = "pl",
            englishName = "Polish",
            nativeName = "Polski",
            headline = "Bezpłatna i poufna pomoc",
            message = "Funkcjonariusz policji przekazuje Ci zaufane numery brytyjskich organizacji pomocowych. Połączenie jest bezpłatne i poufne — nie musisz podawać swojego nazwiska i nie grożą Ci żadne konsekwencje.",
            bulletFreeConfidential = "Bezpłatnie i poufnie — możesz zachować anonimowość.",
            bulletIndependent = "Niezależne organizacje — oddzielne od policji i urzędu imigracyjnego.",
            bulletInterpreter = "Pomoc językowa — podczas rozmowy podaj swój język, aby poprosić o tłumacza.",
            helplineHeader = "Numery wsparcia:"
        ),
        VictimLanguageCard(
            code = "ro",
            englishName = "Romanian",
            nativeName = "Română",
            headline = "Sprijin gratuit și confidențial",
            message = "Ofițerul de poliție vă oferă numere de telefon ale unor organizații caritabile de încredere din Marea Britanie. Apelul este gratuit și confidențial — nu trebuie să vă spuneți numele și nu veți avea probleme.",
            bulletFreeConfidential = "Gratuit și confidențial — puteți rămâne anonim.",
            bulletIndependent = "Organizații independente — separate de poliție și imigrări.",
            bulletInterpreter = "Sprijin lingvistic — spuneți limba dvs. la telefon pentru a cere un interpret.",
            helplineHeader = "Numere de ajutor:"
        ),
        VictimLanguageCard(
            code = "uk",
            englishName = "Ukrainian",
            nativeName = "Українська",
            headline = "Безкоштовна та конфіденційна підтримка",
            message = "Офіцер поліції надає вам номери перевірених благодійних служб допомоги у Великій Британії. Дзвінок безкоштовний і конфіденційний — вам не потрібно називати своє ім'я, і це не спричинить жодних проблем.",
            bulletFreeConfidential = "Безкоштовно та конфіденційно — ви можете залишатися анонімними.",
            bulletIndependent = "Незалежні благодійні організації — окремо від поліції та міграційної служби.",
            bulletInterpreter = "Мовна підтримка — назвіть свою мову під час дзвінка, щоб попросити перекладача.",
            helplineHeader = "Номери підтримки:"
        ),
        VictimLanguageCard(
            code = "ar",
            englishName = "Arabic",
            nativeName = "العربية",
            isRtl = true,
            headline = "دعم مجاني وسري",
            message = "يقدّم لك ضابط الشرطة أرقام جمعيات خيرية بريطانية موثوقة للمساعدة. الاتصال مجاني وسري تماماً — لست مضطراً لذكر اسمك، ولن يسبب لك ذلك أي مشاكل.",
            bulletFreeConfidential = "مجاني وسري — يمكنك البقاء مجهول الهوية.",
            bulletIndependent = "جمعيات مستقلة — منفصلة عن الشرطة وشؤون الهجرة.",
            bulletInterpreter = "دعم لغوي — اذكر لغتك أثناء الاتصال لطلب مترجم فوري.",
            helplineHeader = "أرقام الدعم:"
        ),
        VictimLanguageCard(
            code = "ur",
            englishName = "Urdu",
            nativeName = "اردو",
            isRtl = true,
            headline = "مفت اور رازدارانہ مدد",
            message = "پولیس افسر آپ کو برطانیہ کی مستند فلاحی ہیلپ لائن نمبر دے رہا ہے۔ کال کرنا مفت اور مکمل طور پر رازدارانہ ہے — آپ کو اپنا نام بتانے کی ضرورت نہیں اور اس سے آپ کو کوئی مشکل پیش نہیں آئے گی۔",
            bulletFreeConfidential = "مفت اور خفیہ — آپ اپنی شناخت پوشیدہ رکھ سکتے ہیں۔",
            bulletIndependent = "آزاد فلاحی ادارے — پولیس اور امیگریشن سے الگ۔",
            bulletInterpreter = "زبان کی سہولت — کال پر اپنی زبان بتا کر ترجمان کی درخواست کریں۔",
            helplineHeader = "مدد کے نمبرز:"
        ),
        VictimLanguageCard(
            code = "pa",
            englishName = "Punjabi",
            nativeName = "ਪੰਜਾਬੀ",
            headline = "ਮੁਫ਼ਤ ਅਤੇ ਗੁਪਤ ਸਹਾਇਤਾ",
            message = "ਪੁਲਿਸ ਅਧਿਕਾਰੀ ਤੁਹਾਨੂੰ ਭਰੋਸੇਯੋਗ ਯੂਕੇ ਚੈਰਿਟੀ ਹੈਲਪਲਾਈਨ ਨੰਬਰ ਦੇ ਰਿਹਾ ਹੈ। ਕਾਲ ਕਰਨਾ ਮੁਫ਼ਤ ਅਤੇ ਗੁਪਤ ਹੈ — ਤੁਹਾਨੂੰ ਆਪਣਾ ਨਾਮ ਦੱਸਣ ਦੀ ਲੋੜ ਨਹੀਂ ਹੈ ਅਤੇ ਇਸ ਨਾਲ ਤੁਹਾਨੂੰ ਕੋਈ ਪਰੇਸ਼ਾਨੀ ਨਹੀਂ ਹੋਵੇਗੀ।",
            bulletFreeConfidential = "ਮੁਫ਼ਤ ਅਤੇ ਗੁਪਤ — ਤੁਸੀਂ ਗੁਮਨਾਮ ਰਹਿ ਸਕਦੇ ਹੋ।",
            bulletIndependent = "ਆਜ਼ਾਦ ਸੰਸਥਾਵਾਂ — ਪੁਲਿਸ ਅਤੇ ਇਮੀਗ੍ਰੇਸ਼ਨ ਤੋਂ ਵੱਖ।",
            bulletInterpreter = "ਭਾਸ਼ਾ ਸਹਾਇਤਾ — ਦੁਭਾਸ਼ੀਆ ਮੰਗਣ ਲਈ ਕਾਲ 'ਤੇ ਆਪਣੀ ਭਾਸ਼ਾ ਦੱਸੋ।",
            helplineHeader = "ਸਹਾਇਤਾ ਨੰਬਰ:"
        ),
        VictimLanguageCard(
            code = "bn",
            englishName = "Bengali",
            nativeName = "বাংলা",
            headline = "বিনামূল্যে এবং গোপনীয় সহায়তা",
            message = "পুলিশ অফিসার আপনাকে বিশ্বস্ত যুক্তরাজ্যের দাতব্য হেল্পলাইন নম্বর দিচ্ছেন। কল করা বিনামূল্যে এবং সম্পূর্ণ গোপনীয় — আপনাকে আপনার নাম বলতে হবে না এবং এতে আপনার কোনো সমস্যা হবে না।",
            bulletFreeConfidential = "বিনামূল্যে ও গোপনীয় — আপনি নিজের পরিচয় গোপন রাখতে পারেন।",
            bulletIndependent = "স্বাধীন দাতব্য সংস্থা — পুলিশ ও ইমিগ্রেশন থেকে সম্পূর্ণ আলাদা।",
            bulletInterpreter = "ভাষা সহায়তা — অনুবাদক চাইতে কলে আপনার ভাষার নাম বলুন।",
            helplineHeader = "সহায়তা নম্বর:"
        ),
        VictimLanguageCard(
            code = "tr",
            englishName = "Turkish",
            nativeName = "Türkçe",
            headline = "Ücretsiz ve Gizli Destek",
            message = "Polis memuru size güvenilir Birleşik Krallık yardım kuruluşu hatlarını veriyor. Aramak ücretsiz ve gizlidir — adınızı vermek zorunda değilsiniz ve bu durum başınızı derde sokmaz.",
            bulletFreeConfidential = "Ücretsiz ve gizli — kimliğinizi gizli tutabilirsiniz.",
            bulletIndependent = "Bağımsız yardım kuruluşları — polis ve göçmenlik biriminden ayrıdır.",
            bulletInterpreter = "Dil desteği — tercüman istemek için görüşmede dilinizi belirtin.",
            helplineHeader = "Destek Hatları:"
        ),
        VictimLanguageCard(
            code = "cy",
            englishName = "Welsh",
            nativeName = "Cymraeg",
            headline = "Cymorth Cyfrinachol ac Am Ddim",
            message = "Mae'r swyddog heddlu yn rhoi rhifau llinellau cymorth elusennol dibynadwy yn y DU i chi. Mae galw yn rhad ac am ddim ac yn gyfrinachol — nid oes rhaid i chi roi eich enw, ac ni fydd yn rhoi chi mewn trafferth.",
            bulletFreeConfidential = "Am ddim a chyfrinachol — gallwch aros yn ddienw.",
            bulletIndependent = "Elusennau annibynnol — ar wahân i'r Heddlu a mewnfudo.",
            bulletInterpreter = "Cymorth iaith — dywedwch eich iaith ar yr alwad i ofyn am gyfieithydd.",
            helplineHeader = "Rhifau cymorth:"
        ),
        VictimLanguageCard(
            code = "pt",
            englishName = "Portuguese",
            nativeName = "Português",
            headline = "Apoio Gratuito e Confidencial",
            message = "O agente da polícia está a fornecer-lhe números de linhas de apoio de instituições de solidariedade no Reino Unido. A chamada é gratuita e confidencial — não precisa de dizer o seu nome e não terá qualquer problema.",
            bulletFreeConfidential = "Gratuito e confidencial — pode permanecer anónimo.",
            bulletIndependent = "Instituições independentes — separadas da Polícia e da imigração.",
            bulletInterpreter = "Apoio linguístico — indique o seu idioma na chamada para pedir intérprete.",
            helplineHeader = "Números de apoio:"
        ),
        VictimLanguageCard(
            code = "es",
            englishName = "Spanish",
            nativeName = "Español",
            headline = "Apoyo Gratuito y Confidencial",
            message = "El agente de policía le entrega teléfonos de organizaciones benéficas de confianza del Reino Unido. Llamar es gratuito y confidencial — no tiene que dar su nombre y no le causará ningún problema.",
            bulletFreeConfidential = "Gratis y confidencial — puede mantener el anonimato.",
            bulletIndependent = "Organizaciones independientes — ajenas a la Policía e inmigración.",
            bulletInterpreter = "Ayuda con el idioma — indique su idioma al llamar para pedir intérprete.",
            helplineHeader = "Teléfonos de ayuda:"
        ),
        VictimLanguageCard(
            code = "fr",
            englishName = "French",
            nativeName = "Français",
            headline = "Soutien Gratuit et Confidentiel",
            message = "L'agent de police vous remet des numéros d'associations caritatives reconnues au Royaume-Uni. L'appel est gratuit et confidentiel — vous n'avez pas à donner votre nom et cela ne vous attirera aucun ennui.",
            bulletFreeConfidential = "Gratuit et confidentiel — vous pouvez rester anonyme.",
            bulletIndependent = "Associations indépendantes — distinctes de la Police et de l'immigration.",
            bulletInterpreter = "Aide linguistique — indiquez votre langue lors de l'appel pour demander un interprète.",
            helplineHeader = "Numéros d'aide :"
        ),
        VictimLanguageCard(
            code = "sq",
            englishName = "Albanian",
            nativeName = "Shqip",
            headline = "Mbështetje Falas dhe Konfidenciale",
            message = "Oficeri i policisë po ju jep numra të besuar të organizatave bamirëse në Mbretërinë e Bashkuar. Telefonata është falas dhe konfidenciale — nuk keni pse të jepni emrin tuaj dhe nuk do t'ju sjellë asnjë problem.",
            bulletFreeConfidential = "Falas dhe konfidenciale — mund të qëndroni anonim.",
            bulletIndependent = "Organizata të pavarura — të ndara nga Policia dhe emigracioni.",
            bulletInterpreter = "Mbështetje gjuhësore — thoni gjuhën tuaj në telefonatë për të kërkuar përkthyes.",
            helplineHeader = "Numrat e ndihmës:"
        ),
        VictimLanguageCard(
            code = "zh",
            englishName = "Mandarin",
            nativeName = "中文",
            headline = "免费保密支持服务",
            message = "警官正在为您提供可信赖的英国慈善求助热线电话。拨打这些电话完全免费且严格保密——您无需提供姓名，也不会因此惹上任何麻烦。",
            bulletFreeConfidential = "免费且保密 — 您可以保持匿名。",
            bulletIndependent = "独立慈善机构 — 与警方及移民局完全分开。",
            bulletInterpreter = "语言协助 — 接通后请说出您的语言以申请口译员。",
            helplineHeader = "求助热线："
        )
    )

    fun findByCode(code: String?): VictimLanguageCard {
        return allLanguages.firstOrNull { it.code == code } ?: allLanguages.first()
    }

    fun filterLanguages(query: String): List<VictimLanguageCard> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allLanguages
        return allLanguages.filter { card ->
            card.englishName.lowercase().contains(q) ||
                card.nativeName.lowercase().contains(q) ||
                card.code.lowercase().contains(q)
        }
    }

    fun buildShareableMessage(
        card: VictimLanguageCard,
        helplines: List<HelplineEntity> = emptyList()
    ): String {
        return buildString {
            appendLine("${card.headline} (${card.englishName} / ${card.nativeName})")
            appendLine(card.message)
            appendLine("• ${card.bulletFreeConfidential}")
            appendLine("• ${card.bulletIndependent}")
            appendLine("• ${card.bulletInterpreter}")
            if (helplines.isNotEmpty()) {
                appendLine()
                appendLine(card.helplineHeader)
                helplines.forEach { helpline ->
                    append("• ${helpline.name}: ${helpline.phoneNumber}")
                    if (!helpline.smsNumber.isNullOrBlank()) {
                        val smsPart = if (!helpline.smsKeyword.isNullOrBlank()) {
                            " | Text ${helpline.smsKeyword} to ${helpline.smsNumber}"
                        } else {
                            " | SMS ${helpline.smsNumber}"
                        }
                        append(smsPart)
                    }
                    appendLine(" (${helpline.availability})")
                }
            }
            appendLine()
            append("[$ENGLISH_HEADLINE] $ENGLISH_MESSAGE")
        }.trim()
    }
}
