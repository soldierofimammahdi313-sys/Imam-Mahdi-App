package com.example.data

object CuratedIslamicCorpora {

    val DHIKR_PRESETS = listOf(
        DhikrPreset("subhanallah", "سُبْحَانَ اللَّهِ", "SubhanAllah", "Glory be to Allah", 33),
        DhikrPreset("alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise belongs to Allah", 33),
        DhikrPreset("allahuakbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", 34),
        DhikrPreset("astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", "I seek forgiveness from Allah", 100),
        DhikrPreset("salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَآلِ مُحَمَّدٍ", "Allahumma Salli 'ala Muhammad", "Blessings upon the Prophet & his Family", 100),
        DhikrPreset("tahlil", "لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illAllah", "There is no deity except Allah", 99)
    )

    val QURANIC_DUAS = listOf(
        QuranicDua(
            id = "q2-201",
            surah = 2,
            ayah = 201,
            surahName = "Al-Baqara",
            theme = "Good in this world and the next",
            transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar",
            arabic = "رَبَّنَآ ءَاتِنَا فِى ٱلدُّنْيَا حَسَنَةًۭ وَفِى ٱلْءَاخِرَةِ حَسَنَةًۭ وَقِنَا عَذَابَ ٱلنَّارِ",
            meaningEn = "O our Sustainer! Grant us good in this world and good in the life to come, and keep us safe from suffering through the fire.",
            meaningUr = "اے پروردگار ہم کو دنیا میں بھی نعمت عطا فرما اور آخرت میں بھی نعمت بخشیو اور دوزخ کے عذاب سے محفوظ رکھیو۔"
        ),
        QuranicDua(
            id = "q3-8",
            surah = 3,
            ayah = 8,
            surahName = "Aal-i-Imraan",
            theme = "Steadfast hearts after guidance",
            transliteration = "Rabbana la tuzigh qulubana ba'da idh hadaytana wa hab lana min ladunka rahmah",
            arabic = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ ٱلْوَهَّابُ",
            meaningEn = "O our Sustainer! Let not our hearts swerve from the truth after Thou hast guided us; and bestow upon us Thy grace.",
            meaningUr = "اے پروردگار جب تو نے ہمیں ہدایت بخشی ہے تو اس کے بعد ہمارے دلوں میں کجی نہ پیدا کر دیجیو اور ہمیں اپنے ہاں سے رحمت عطا فرما۔"
        ),
        QuranicDua(
            id = "q20-114",
            surah = 20,
            ayah = 114,
            surahName = "Taa-Haa",
            theme = "Increase in sacred knowledge",
            transliteration = "Rabbi zidni 'ilma",
            arabic = "رَّبِّ زِدْنِى عِلْمًۭا",
            meaningEn = "O my Sustainer, cause me to grow in knowledge!",
            meaningUr = "اے میرے پروردگار میرے علم میں اضافہ فرما۔"
        ),
        QuranicDua(
            id = "q14-41",
            surah = 14,
            ayah = 41,
            surahName = "Ibrahim",
            theme = "Forgiveness for oneself, parents & believers",
            transliteration = "Rabbana-ghfir li wa li-walidayya wa lil-mu'minina yawma yaqumul-hisab",
            arabic = "رَبَّنَا ٱغْفِرْ لِى وَلِوَٰلِدَىَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ ٱلْحِسَابُ",
            meaningEn = "O our Sustainer! Grant Thy forgiveness unto me, and my parents, and all the believers on the Day of Reckoning.",
            meaningUr = "اے پروردگار حساب کے دن مجھ کو اور میرے ماں باپ کو اور مومنوں کو بخش دے۔"
        ),
        QuranicDua(
            id = "q21-87",
            surah = 21,
            ayah = 87,
            surahName = "Al-Anbiyaa",
            theme = "Supplication of Prophet Yunus in distress",
            transliteration = "La ilaha illa Anta subhanaka inni kuntu minaz-zalimin",
            arabic = "لَّآ إِلَٰهَ إِلَّآ أَنتَ سُبْحَٰنَكَ إِنِّى كُنتُ مِنَ ٱلظَّٰلِمِينَ",
            meaningEn = "There is no deity save Thee! Limitless art Thou in Thy glory: verily, I have been among the wrongdoers.",
            meaningUr = "تیرے سوا کوئی معبود نہیں، تو پاک ہے، بے شک میں قصورواروں میں سے ہوں۔"
        ),
        QuranicDua(
            id = "q28-24",
            surah = 28,
            ayah = 24,
            surahName = "Al-Qasas",
            theme = "Humility & provision (Prophet Musa)",
            transliteration = "Rabbi inni lima anzalta ilayya min khayrin faqir",
            arabic = "رَبِّ إِنِّى لِمَآ أَنزَلْتَ إِلَىَّ مِنْ خَيْرٍۢ فَقِيرٌۭ",
            meaningEn = "O my Sustainer! Verily, in dire need am I of any good which Thou mayest bestow upon me.",
            meaningUr = "اے پروردگار جو بھلائی تو مجھ پر نازل فرمائے میں اس کا محتاج ہوں۔"
        )
    )

    val BATTLE_SITES = listOf(
        BattleSite(
            id = "badr",
            name = "Battle of Badr",
            arabic = "غزوة بدر الكبرى",
            year = "2 AH / 624 CE",
            place = "Badr Valley, SW of Madinah",
            terrain = "Oasis wells and sandy valley basin flanked by al-'Udwat al-Dunya and al-'Udwat al-Quswa.",
            strategicAnalysis = "Controlling the strategic wells shifted endurance and tactical initiative. Qur'an 3:123–127 reflects on divine succor despite numerical disparity.",
            muslimStrength = "~313 Companions",
            opponentStrength = "~1,000 Quraysh",
            commanders = "Prophet Muhammad ﷺ · Imam Ali (a.s.) · Hamza (a.s.)",
            outcome = "Decisive Muslim victory; establishment of the Madinan community's sovereignty.",
            lesson = "Sincere resolve, tactical discipline around water access, and reliance upon Allah outweigh material numbers.",
            sourceNote = "Qur'an 3:123–127; 8:9–17; Al-Tabari 2 AH; Sahih al-Bukhari Kitab al-Maghazi.",
            markers = listOf(
                TacticalMarker("Prophet's Command", "Al-Arish Ridge", 0.25f, 0.35f, true),
                TacticalMarker("Badr Wells", "Water Control", 0.48f, 0.52f, true),
                TacticalMarker("Quraysh Camp", "Al-'Udwat al-Quswa", 0.78f, 0.68f, false)
            )
        ),
        BattleSite(
            id = "uhud",
            name = "Battle of Uhud",
            arabic = "غزوة أحد",
            year = "3 AH / 625 CE",
            place = "Mount Uhud, North of Madinah",
            terrain = "Volcanic ridge of Mount Uhud with the elevated Archers' Pass (Jabal al-Rumat) guarding the left flank.",
            strategicAnalysis = "Holding the elevated Archers' Pass prevented cavalry encirclement; vacating the ridge exposed the rear flank to Khalid ibn al-Walid's cavalry maneuver.",
            muslimStrength = "~700 Defenders",
            opponentStrength = "~3,000 Quraysh & Cavalry",
            commanders = "Prophet Muhammad ﷺ · Hamza (a.s.) · Imam Ali (a.s.)",
            outcome = "Heavy Muslim losses including Hamza ibn Abd al-Muttalib (a.s.); community regrouped on the mountain slopes.",
            lesson = "Steadfastness under setback and adherence to prophetic command during apparent triumph.",
            sourceNote = "Qur'an 3:121–180; Sahih al-Bukhari; Ibn Hisham Sirah.",
            markers = listOf(
                TacticalMarker("Archers' Hill", "Jabal al-Rumat", 0.30f, 0.65f, true),
                TacticalMarker("Main Line", "Base of Uhud", 0.48f, 0.42f, true),
                TacticalMarker("Cavalry Flank", "Wadi Qanat Sweep", 0.74f, 0.60f, false)
            )
        ),
        BattleSite(
            id = "khaybar",
            name = "Campaign of Khaybar",
            arabic = "غزوة خيبر",
            year = "7 AH / 628 CE",
            place = "Fortified Oases North of Madinah",
            terrain = "Black basalt harrat ridges surrounding sequential stone citadels (Na'im, Qamus, Watih, Sulalim).",
            strategicAnalysis = "Sequential siege of isolated oasis fortresses culminating at Al-Qamus, where the banner was entrusted to Imam Ali ibn Abi Talib (a.s.).",
            muslimStrength = "~1,400–1,600",
            opponentStrength = "Garrisoned Oasis Citadels",
            commanders = "Prophet Muhammad ﷺ · Imam Ali ibn Abi Talib (a.s.)",
            outcome = "Surrender of the citadels and agricultural sharecropping treaty.",
            lesson = "Courageous leadership paired with post-conflict civic & agricultural covenants.",
            sourceNote = "Sahih al-Bukhari Kitab al-Maghazi; Sahih Muslim 2406–2407; Al-Tabari 7 AH.",
            markers = listOf(
                TacticalMarker("Al-Natah Sector", "Forward Siege", 0.32f, 0.38f, true),
                TacticalMarker("Fort Al-Qamus", "Central Citadel", 0.58f, 0.48f, false),
                TacticalMarker("Palm Groves", "Supply Oasis", 0.76f, 0.72f, true)
            )
        ),
        BattleSite(
            id = "karbala",
            name = "Plain of Karbala",
            arabic = "موقعة كربلاء",
            year = "61 AH / 680 CE",
            place = "Nineveh / Karbala Plain on the Euphrates",
            terrain = "Arid riverside plain near the Alqami branch of the Euphrates; camp positioned on elevated ground.",
            strategicAnalysis = "Blockade of Euphrates water access isolated the small camp of Imam Husayn (a.s.); defense focused on protecting the family tents along a guarded perimeter.",
            muslimStrength = "~72 Family & Companions",
            opponentStrength = "State Expeditionary Army",
            commanders = "Imam Husayn (a.s.) · Al-Abbas (a.s.) · Ali al-Akbar (a.s.)",
            outcome = "Martyrdom of Imam Husayn (a.s.) on 10 Muharram 61 AH; moral testimony preserved by Zaynab (a.s.) & Imam al-Sajjad (a.s.).",
            lesson = "Uncompromising moral conscience, dignity against tyranny, and safeguarding human honor.",
            sourceNote = "Al-Tabari 61 AH (Abu Mikhnaf); Maqtal al-Husayn; Shaykh al-Mufid Kitab al-Irshad.",
            markers = listOf(
                TacticalMarker("Al-Mukhayyam", "Husayni Camp", 0.28f, 0.58f, true),
                TacticalMarker("Tall al-Zaynabiyyah", "Vantage Ridge", 0.40f, 0.44f, true),
                TacticalMarker("Alqami River", "Blockaded Water", 0.78f, 0.35f, false)
            )
        )
    )

    val NAHJ_AL_BALAGHA_CHAPTERS = listOf(
        ClassicChapter(
            id = "nahj-sermon-1",
            bookId = "nahj-al-balagha",
            number = 1,
            title = "Sermon 1: Creation & Divine Transcendence (Tawhid)",
            arabicText = "اَلْحَمْدُ لِلّٰهِ الَّذِي لاَ يَبْلُغُ مِدْحَتَهُ الْقَائِلُونَ، وَلاَ يُحْصِي نَعْمَاءَهُ الْعَادُّونَ، وَلاَ يُؤَدِّي حَقَّهُ الْمُجْتَهِدُونَ، الَّذِي لاَ يُدْرِكُهُ بُعْدُ الْهِمَمِ، وَلاَ يَنَالُهُ غَوْصُ الْفِطَنِ...",
            translation = "Praise is due to Allah whose worth cannot be described by speakers, whose blessings cannot be counted by calculators, and whose claim to obedience cannot be satisfied by those who strive; Whom the height of intellectual courage cannot appreciate, and the divings of understanding cannot reach. Foremost in religion is the acknowledgement of Him, the perfection of acknowledging Him is to testify to Him, and the perfection of testifying to Him is to believe in His Oneness.",
            category = "Sermons (Khutab)"
        ),
        ClassicChapter(
            id = "nahj-sermon-193",
            bookId = "nahj-al-balagha",
            number = 193,
            title = "Sermon 193 (Muttaqin): Qualities of the God-Conscious",
            arabicText = "فَالْمُتَّقُونَ فِيهَا هُمْ أَهْلُ الْفَضَائِلِ، مَنْطِقُهُمُ الصَّوَابُ، وَمَلْبَسُهُمُ الْاِقْتِصَادُ، وَمَشْيُهُمُ التَّوَاضُعُ، غَضُّوا أَبْصَارَهُمْ عَمَّا حَرَّمَ اللّٰهُ عَلَيْهِمْ، وَوَقَفُوا أَسْمَاعَهُمْ عَلَى الْعِلْمِ النَّافِعِ لَهُمْ...",
            translation = "The God-conscious (Muttaqin) are the people of virtue. Their speech is to the point, their dress is moderate, and their gait is humility. They lower their eyes from what Allah has forbidden and turn their ears strictly toward beneficial knowledge. Their hearts are sorrowful over the trials of creation, yet their souls are content and their hands withhold harm.",
            category = "Sermons (Khutab)"
        ),
        ClassicChapter(
            id = "nahj-letter-53",
            bookId = "nahj-al-balagha",
            number = 53,
            title = "Letter 53: Charter of Justice to Malik al-Ashtar",
            arabicText = "أَشْعِرْ قَلْبَكَ الرَّحْمَةَ لِلرَّعِيَّةِ، وَالْمَحَبَّةَ لَهُمْ، وَاللُّطْفَ بِهِمْ، وَلاَ تَكُونَنَّ عَلَيْهِمْ سَبُعاً ضَارِياً تَغْتَنِمُ أَكْلَهُمْ، فَإِنَّهُمْ صِنْفَانِ: إِمَّا أَخٌ لَكَ فِي الدِّينِ، وَإِمَّا نَظِيرٌ لَكَ فِي الْخَلْقِ...",
            translation = "Infuse your heart with mercy for the citizens, love for them, and kindness toward them. Do not stand over them like a predatory beast seeking to devour them, for they are of two kinds: either your brother in faith, or your equal in humanity. Pay greater attention to developing the land and uplifting the poor than to extracting taxes, for revenue grows only through prosperity and justice.",
            category = "Letters (Kutub)"
        ),
        ClassicChapter(
            id = "nahj-letter-31",
            bookId = "nahj-al-balagha",
            number = 31,
            title = "Letter 31: Moral Testament to Imam al-Hasan (a.s.)",
            arabicText = "يَا بُنَيَّ، اجْعَلْ نَفْسَكَ مِيزَاناً فِيمَا بَيْنَكَ وَبَيْنَ غَيْرِكَ، فَأَحْبِبْ لِغَيْرِكَ مَا تُحِبُّ لِنَفْسِكَ، وَاكْرَهْ لَهُ مَا تَكْرَهُ لَهَا، وَلاَ تَظْلِمْ كَمَا لاَ تُحِبُّ أَنْ تُظْلَمَ...",
            translation = "O my son! Make your own soul the scale between yourself and others. Love for others what you love for yourself, and dislike for them what you dislike for yourself. Do not oppress, just as you do not wish to be oppressed; do good, just as you wish good to be done to you.",
            category = "Letters (Kutub)"
        ),
        ClassicChapter(
            id = "nahj-hikam-147",
            bookId = "nahj-al-balagha",
            number = 147,
            title = "Maxim 147: On Knowledge vs. Wealth (to Kumayl ibn Ziyad)",
            arabicText = "الْعِلْمُ خَيْرٌ مِنَ الْمَالِ، الْعِلْمُ يَحْرُسُكَ وَأَنْتَ تَحْرُسُ الْمَالَ، وَالْمَالُ تَنْقُصُهُ النَّفَقَةُ، وَالْعِلْمُ يَزْكُو عَلَى الْإِنْفَاقِ...",
            translation = "Knowledge is better than wealth: knowledge guards you while you must guard wealth; wealth diminishes when spent, whereas knowledge multiplies when shared. Scholars endure as long as time endures—their physical forms vanish, yet their luminous ideals remain alive in hearts.",
            category = "Sayings (Hikam)"
        )
    )

    val RESEARCH_ARTICLES = listOf(
        ResearchArticle(
            id = "tathir-3333",
            title = "Ayat al-Tathir (Qur'an 33:33): Language, Context & Ahl al-Bayt",
            category = "Qur'anic Exegesis",
            readingMinutes = 8,
            excerpt = "A source-led study of Arabic pronouns, Hadith al-Kisa (Sahih Muslim 2424), and Sunni & Imami exegetical readings.",
            urduSummary = "آیتِ تطہیر سورۂ احزاب 33:33 میں اہلِ بیت کی پاکیزگی، عربی ضمیروں کے سیاق، اور حدیثِ کسا کی مستند روایات کا علمی جائزہ۔",
            body = "The closing clause of Surah al-Ahzab (33:33) uses a distinct shift from feminine plural household commands to the masculine plural pronouns 'ankum and yutahhirakum. Sahih Muslim (2424) and classic Imami collections preserve the Hadith al-Kisa report where the Prophet ﷺ gathered Ali, Fatimah, Hasan, and Husayn (a.s.) beneath his cloak. Both Al-Tabari and Allamah Tabataba'i in Al-Mizan analyze this grammatical transition, demonstrating how careful citation nurtures scholarly honesty across Islamic traditions.",
            citations = listOf("Qur'an 33:28–34", "Sahih Muslim 2424", "Tafsir al-Mizan Vol. 16", "Jami' al-Bayan al-Tabari")
        ),
        ResearchArticle(
            id = "nahj-letter-53",
            title = "Justice in Governance: Imam Ali's Letter 53 to Malik al-Ashtar",
            category = "Political Ethics",
            readingMinutes = 7,
            excerpt = "Public trust, equitable taxation, independent judiciary, and human dignity across faith and citizenship.",
            urduSummary = "نہج البلاغہ کا خط 53 امام علیؑ کی طرف سے مالک اشتر کے لیے منصفانہ حکمرانی، عدلِ اجتماعی اور انسانی وقار کا عالمی منشور ہے۔",
            body = "Imam Ali ibn Abi Talib (a.s.) framed public office not as personal ownership of state wealth, but as an accountable covenant before Allah and the citizenry. His famous maxim — 'People are of two kinds: either your brother in religion, or your equal in creation' — establishes civic protection for all inhabitants, instructs governors to prioritize land prosperity over coercive taxation, and insists on accessible courts free from intimidation.",
            citations = listOf("Nahj al-Balagha Letter 53", "Tuhaf al-'Uqul", "Qur'an 4:58")
        ),
        ResearchArticle(
            id = "ghadir-thaqalayn",
            title = "Ghadir Khumm & Hadith al-Thaqalayn: Shared Canonical Transmission",
            category = "Hadith Studies",
            readingMinutes = 9,
            excerpt = "Examining Sahih Muslim 2408, Jami' at-Tirmidhi 3788, and Al-Kafi on the Book of Allah and the Prophetic Household.",
            urduSummary = "حدیثِ ثقلین اور خطبۂ غدیر کی اسنادی حیثیت، کتاب اللہ اور عترتِ رسولﷺ سے تمسک کی مشترکہ اسلامی روایات۔",
            body = "Transmitted across Sahih Muslim (2408), Sunan at-Tirmidhi (3788), Musnad Ahmad, and Usul al-Kafi, Hadith al-Thaqalayn anchors Muslim unity around two inseparable weights: the Noble Qur'an and the Ahl al-Bayt (a.s.). Studying these narrations alongside their chains of transmission illuminates how devotion to revelation and prophetic lineage fosters unity rather than sectarianism.",
            citations = listOf("Sahih Muslim 2408", "Jami' at-Tirmidhi 3788", "Al-Kafi Vol. 1", "Musnad Ahmad 3:17")
        ),
        ResearchArticle(
            id = "islamic-economic-justice",
            title = "Zakat, Khums & Riba-Free Civilization: Islamic Fiscal Ethics",
            category = "Economics & Fiqh",
            readingMinutes = 6,
            excerpt = "How Qur'an 2:275, 8:41, and 9:60 circulate capital from hoarding toward communal solidarity.",
            urduSummary = "سود کی حرمت، زکوٰۃ کے آٹھ مصارف اور خمس کے ذریعے دولت کی منصفانہ گردش کا اسلامی معاشی نظام۔",
            body = "All five schools of Islamic jurisprudence concur unanimously (Ijma) on prohibiting interest-bearing usury (Riba) and channeling surplus wealth into productive enterprise and social welfare. Through Zakat's eight Qur'anic categories (9:60), Waqf endowments, and Qard Hasan, Islamic fiscal jurisprudence builds resilient communities protected from predatory debt.",
            citations = listOf("Qur'an 2:275", "Qur'an 9:60", "Qur'an 8:41", "Comparative Fiqh Compendium")
        )
    )

    val COMPARATIVE_FIQH_TOPICS = listOf(
        FiqhTopic(
            id = "wudu-feet",
            title = "Washing vs. Wiping the Feet in Wudu",
            arabicTitle = "غسل الرجلين أو مسحهما في الوضوء",
            category = "Taharah",
            summary = "Syntactic reading of Surah al-Ma'idah 5:6 regarding purification of the feet during ritual ablution.",
            isIjma = false,
            statusNote = "Grammatical conjunction in Qur'an 5:6 yields two authentic historical practices across the schools.",
            evidenceArabic = "وَامْسَحُوا بِرُءُوسِكُمْ وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ",
            evidenceTranslation = "…and wipe over your heads and [wash/wipe] your feet up to the ankles.",
            evidenceSource = "Qur'an 5:6; Sahih al-Bukhari 163; Al-Kafi Vol. 3, p. 30",
            corePrinciples = mapOf(
                FiqhSchoolId.HANAFI to "Accusative reading ('arjulakum') conjoined to washing the face and arms.",
                FiqhSchoolId.JAFARI to "Genitive reading ('arjulikum') conjoined to wiping the head per Ahl al-Bayt practice.",
                FiqhSchoolId.SHAFII to "Accusative qira'ah & Sunnah mandate washing bare feet up to the ankles.",
                FiqhSchoolId.MALIKI to "Mandates washing bare feet with rubbing (Dalk); permits leather Khuffayn.",
                FiqhSchoolId.HANBALI to "Mandates washing bare feet; permits wiping thick durable socks under conditions."
            ),
            positions = mapOf(
                FiqhSchoolId.HANAFI to "Wash both bare feet including the ankles; wiping over valid leather Khuffayn is permitted (24h resident / 72h traveler).",
                FiqhSchoolId.JAFARI to "Wipe the top of both bare feet from toes to the ankle bone using remaining wudu moisture; wiping over socks is invalid without necessity.",
                FiqhSchoolId.SHAFII to "Mandatory to wash bare feet up to ankles; wiping leather Khuffayn valid for 24h / 72h.",
                FiqhSchoolId.MALIKI to "Wash bare feet with light rubbing (Dalk); leather Khuffayn wiping permitted without fixed day cap.",
                FiqhSchoolId.HANBALI to "Wash feet thoroughly; permits wiping over leather or thick socks meeting coverage rules."
            ),
            nuance = "All five schools agree unanimously (Ijma) on washing the face and arms and wiping the head from Qur'an 5:6."
        ),
        FiqhTopic(
            id = "wudu-touch",
            title = "Skin Contact Between Opposite Sexes in Wudu",
            arabicTitle = "نقض الوضوء بلمس غير المحرم",
            category = "Taharah",
            summary = "Whether incidental skin contact with a non-mahram adult nullifies Wudu.",
            isIjma = false,
            statusNote = "Linguistic interpretation of Qur'an 4:43 ('laamastum'): literal touch vs. conjugal intimacy.",
            evidenceArabic = "أَوْ لَامَسْتُمُ النِّسَاءَ فَلَمْ تَجِدُوا مَاءً فَتَيَمَّمُوا صَعِيدًا طَيِّبًا",
            evidenceTranslation = "…or you have touched women and find no water, then perform tayammum with clean earth…",
            evidenceSource = "Qur'an 4:43 & 5:6; Sahih al-Bukhari 382; Al-Kafi Vol. 3, p. 36",
            corePrinciples = mapOf(
                FiqhSchoolId.HANAFI to "Metaphorical reading (Ibn Abbas): 'mulamasa' refers to conjugal intercourse.",
                FiqhSchoolId.JAFARI to "Nullifiers strictly restricted to explicit bodily discharges established by Ahl al-Bayt.",
                FiqhSchoolId.SHAFII to "Literal meaning of touching skin applied without qualification.",
                FiqhSchoolId.MALIKI to "Evaluated through intent and physical desire (Shahwah).",
                FiqhSchoolId.HANBALI to "Hadith reconciliation: nullifies only if accompanied by lust/desire."
            ),
            positions = mapOf(
                FiqhSchoolId.HANAFI to "Ordinary skin contact does not break wudu; only sexual intercourse or bodily discharge does.",
                FiqhSchoolId.JAFARI to "Skin contact never breaks wudu under any circumstance.",
                FiqhSchoolId.SHAFII to "Direct skin-to-skin contact between non-mahram adults invalidates wudu unconditionally.",
                FiqhSchoolId.MALIKI to "Invalidates wudu only when accompanied by physical desire or intent of pleasure.",
                FiqhSchoolId.HANBALI to "Invalidates wudu only if touched with physical desire/lust."
            ),
            nuance = "All five schools agree on the obligation of Ghusl after conjugal intercourse (Ijma)."
        ),
        FiqhTopic(
            id = "salah-qabd-sadl",
            title = "Hand Placement in Salah (Qabd vs. Sadl)",
            arabicTitle = "القبض والسدل ورفع اليدين في الصلاة",
            category = "Salah",
            summary = "Folding arms vs. releasing arms naturally at the sides during standing (Qiyam) and raising hands.",
            isIjma = false,
            statusNote = "All 5 schools raise hands at opening Takbir (Ijma); Qiyam posture reflects legitimate Sunnah transmissions.",
            evidenceArabic = "كَانَ رَسُولُ اللَّهِ ﷺ إِذَا قَامَ إِلَى الصَّلَاةِ رَفَعَ يَدَيْهِ حَتَّى يَكُونَ حَذْوَ مَنْكِبَيْهِ",
            evidenceTranslation = "When the Messenger of Allah ﷺ stood for prayer, he raised his hands level with his shoulders.",
            evidenceSource = "Sahih al-Bukhari 735; Sahih Muslim 390; Al-Muwatta 1:75; Al-Kafi Vol. 3, p. 308",
            corePrinciples = mapOf(
                FiqhSchoolId.HANAFI to "Kufan transmission (Ibn Mas'ud): stillness and folding below the navel.",
                FiqhSchoolId.JAFARI to "Ahl al-Bayt practice: relaxed arms at sides (Sadl) as standing humility before Allah.",
                FiqhSchoolId.SHAFII to "Ibn Umar's 4-point hand-raising; fold between chest and navel.",
                FiqhSchoolId.MALIKI to "Relied-upon 'Amal Ahl al-Madinah favors Sadl (arms at sides) in obligatory prayer.",
                FiqhSchoolId.HANBALI to "4-point raising of hands; folding below navel or on chest."
            ),
            positions = mapOf(
                FiqhSchoolId.HANAFI to "Raise hands only at opening Takbir; fold hands below navel (men) / chest (women).",
                FiqhSchoolId.JAFARI to "Raise hands at opening Takbir (and Qunut); keep arms relaxed at sides (Sadl) with stillness.",
                FiqhSchoolId.SHAFII to "Raise hands at 4 transitions; fold hands above navel and below chest.",
                FiqhSchoolId.MALIKI to "Dominant Madinan practice raises hands at opening Takbir and keeps arms at sides (Sadl) in Fard.",
                FiqhSchoolId.HANBALI to "Raise hands at 4 transitions; fold hands below navel."
            ),
            nuance = "Notice the historic convergence between Maliki Mashhur and Ja'fari Sadl posture during standing."
        ),
        FiqhTopic(
            id = "sawm-hilal",
            title = "Crescent Sighting (Ru'yat al-Hilal) & Horizons",
            arabicTitle = "رؤية الهلال واختلاف المطالع",
            category = "Sawm",
            summary = "Criteria for beginning Ramadan and Eid through visual sighting versus regional horizons.",
            isIjma = false,
            statusNote = "All schools agree astronomical math can falsify impossible claims; divergence on horizon unity.",
            evidenceArabic = "صُومُوا لِرُؤْيَتِهِ وَأَفْطِرُوا لِرُؤْيَتِهِ فَإِنْ غُبِّيَ عَلَيْكُمْ فَأَكْمِلُوا عِدَّةَ شَعْبَانَ ثَلَاثِينَ",
            evidenceTranslation = "Fast upon sighting it and break fast upon sighting it; if obscured, complete thirty days of Sha'ban.",
            evidenceSource = "Sahih al-Bukhari 1909; Sahih Muslim 1081; Al-Kafi Vol. 4, p. 75",
            corePrinciples = mapOf(
                FiqhSchoolId.HANAFI to "Global unity of horizon (Ittihad al-Matali') for reliable reports.",
                FiqhSchoolId.JAFARI to "Visual sighting (unaided per majority; optical aids valid per some) across shared night horizons.",
                FiqhSchoolId.SHAFII to "Distinct regional horizons (Ikhtilaf al-Matali') apply to distant regions.",
                FiqhSchoolId.MALIKI to "Global horizon binding when attested by trustworthy witnesses.",
                FiqhSchoolId.HANBALI to "Global sighting validity; physical observation prioritized."
            ),
            positions = mapOf(
                FiqhSchoolId.HANAFI to "Naked-eye sighting; confirmed eastern sighting binds western lands.",
                FiqhSchoolId.JAFARI to "Confirmed visual sighting required; shared-night regions share the same crescent date.",
                FiqhSchoolId.SHAFII to "Local/regional horizon applies; each region follows its own sighting zone.",
                FiqhSchoolId.MALIKI to "Confirmed sighting anywhere in the Muslim world binds connected regions.",
                FiqhSchoolId.HANBALI to "Physical sighting or completing 30 days; pure astronomical birth alone does not begin fasting."
            ),
            nuance = "Our Almanac header supports -2 to +2 regional moon sighting offsets so every community stays synced."
        ),
        FiqhTopic(
            id = "zakah-khums",
            title = "Zakat on Jewelry & Annual Khums Surplus",
            arabicTitle = "زكاة الحلي ووجوب الخمس في الأرباح",
            category = "Zakah / Khums",
            summary = "Annual 2.5% Zakat on worn gold jewelry vs. 20% Khums on annual unspent surplus.",
            isIjma = false,
            statusNote = "Consensus (Ijma) that trade bullion is taxable; schools differ on personal worn jewelry and Khums scope.",
            evidenceArabic = "وَاعْلَمُوا أَنَّمَا غَنِمْتُم مِّن شَيْءٍ فَأَنَّ لِلَّهِ خُمُسَهُ",
            evidenceTranslation = "And know that whatever gain you acquire, one-fifth (Khums) belongs to Allah, the Messenger, near kin, orphans, needy, and wayfarer.",
            evidenceSource = "Qur'an 8:41 & 9:34; Sunan Abi Dawud 1563; Al-Kafi Vol. 3, p. 518",
            corePrinciples = mapOf(
                FiqhSchoolId.HANAFI to "Generality of Qur'an 9:34 covers all gold/silver meeting Nisab.",
                FiqhSchoolId.JAFARI to "Zakat applies to 9 canonical items; annual unspent savings fall under 20% Khums (Qur'an 8:41).",
                FiqhSchoolId.SHAFII to "Lawful personal utility exempts worn jewelry from productive capital.",
                FiqhSchoolId.MALIKI to "Customary everyday wear is exempt like clothing.",
                FiqhSchoolId.HANBALI to "Exempts moderate customary personal jewelry."
            ),
            positions = mapOf(
                FiqhSchoolId.HANAFI to "2.5% annual Zakat due on all gold (85g+) or silver (595g+), even if regularly worn.",
                FiqhSchoolId.JAFARI to "Customary worn jewelry is exempt from Zakat and Khums; unspent annual income surplus is subject to 20% Khums.",
                FiqhSchoolId.SHAFII to "Exempt when worn lawfully in moderation; Zakat due on hoarded bullion.",
                FiqhSchoolId.MALIKI to "No Zakat on lawful personal jewelry; taxable if held as commercial stock.",
                FiqhSchoolId.HANBALI to "No Zakat on customary personal jewelry; obligatory if kept for investment."
            ),
            nuance = "All 5 schools unite on the eight Qur'anic Zakat recipient categories in Surah al-Tawbah 9:60."
        ),
        FiqhTopic(
            id = "hajj-types",
            title = "Types of Hajj: Tamattu', Qiran & Ifrad",
            arabicTitle = "أنواع الحج: التمتع والقران والإفراد",
            category = "Hajj",
            summary = "Priority between combining Umrah and Hajj or performing them in sequence.",
            isIjma = false,
            statusNote = "All 5 schools affirm all three forms as valid (Ijma); they differ on priority for non-Makkah residents.",
            evidenceArabic = "فَمَن تَمَتَّعَ بِالْعُمْرَةِ إِلَى الْحَجِّ فَمَا اسْتَيْسَرَ مِنَ الْهَدْيِ",
            evidenceTranslation = "Whoever enjoys 'Umrah followed by Hajj must offer whatever sacrificial animal is easily obtained.",
            evidenceSource = "Qur'an 2:196; Sahih al-Bukhari 1556; Sahih Muslim 1216; Al-Kafi Vol. 4",
            corePrinciples = mapOf(
                FiqhSchoolId.HANAFI to "Prefers Qiran (single Ihram) as highest reward, then Tamattu'.",
                FiqhSchoolId.JAFARI to "Mandates Hajj al-Tamattu' for all pilgrims residing beyond ~88 km of Makkah.",
                FiqhSchoolId.SHAFII to "Favors Ifrad first, then Tamattu', provided Hady sacrifice is offered.",
                FiqhSchoolId.MALIKI to "Prefers Ifrad first following historic Madinan practice.",
                FiqhSchoolId.HANBALI to "Deems Tamattu' most virtuous based on the Farewell Pilgrimage."
            ),
            positions = mapOf(
                FiqhSchoolId.HANAFI to "Qiran is most virtuous, then Tamattu', then Ifrad; Hady required for Tamattu'/Qiran.",
                FiqhSchoolId.JAFARI to "Pilgrims beyond ~88 km must perform Hajj al-Tamattu'; Makkans perform Qiran or Ifrad.",
                FiqhSchoolId.SHAFII to "Ifrad is superior; Tamattu' and Qiran are valid with Hady.",
                FiqhSchoolId.MALIKI to "Ifrad is superior; Tamattu' and Qiran remain valid.",
                FiqhSchoolId.HANBALI to "Tamattu' is most meritorious following the Prophet's command to exit Ihram after Umrah."
            ),
            nuance = "All five schools mandate Wuquf at Arafah on 9th Dhu al-Hijjah as the supreme pillar of Hajj."
        ),
        FiqhTopic(
            id = "nikah-witnesses-guardian",
            title = "Marriage Contract (Nikah): Guardian (Wali) & Witnesses",
            arabicTitle = "عقد النكاح: الولي والشهود والمهر",
            category = "Nikah",
            summary = "Role of the bride's guardian (Wali) and witness requirements for a valid marriage contract.",
            isIjma = false,
            statusNote = "Unanimous consensus (Ijma) on explicit offer & acceptance (Ijab & Qabul), Mahr, and bride's consent.",
            evidenceArabic = "وَآتُوا النِّسَاءَ صَدُقَاتِهِنَّ نِحْلَةً",
            evidenceTranslation = "And give the women their bridal gifts (Mahr) graciously as an obligation.",
            evidenceSource = "Qur'an 4:4 & 4:24; Sunan Abi Dawud 2085; Al-Kafi Vol. 5, p. 363",
            corePrinciples = mapOf(
                FiqhSchoolId.HANAFI to "Adult sane woman may contract her own marriage (with Kafa'ah safeguards); 2 witnesses required.",
                FiqhSchoolId.JAFARI to "Offer & acceptance alone establish validity (witnesses required at divorce, recommended at Nikah); virgin bride needs father's/grandfather's consent per majority.",
                FiqhSchoolId.SHAFII to "Both Wali and two upright male witnesses are mandatory pillars of Nikah.",
                FiqhSchoolId.MALIKI to "Wali is mandatory; public announcement / witnesses required before consummation.",
                FiqhSchoolId.HANBALI to "Wali and two upright witnesses are required for contract validity."
            ),
            positions = mapOf(
                FiqhSchoolId.HANAFI to "Valid with Ijab/Qabul and two witnesses; adult woman can represent herself, though Wali involvement is Sunnah.",
                FiqhSchoolId.JAFARI to "Requires explicit Arabic/understood Ijab & Qabul and Mahr; father/paternal grandfather consent required for never-married daughter; witnesses recommended at Nikah (mandatory at Talaq).",
                FiqhSchoolId.SHAFII to "Requires Wali, two male witnesses, Ijab/Qabul, and Mahr.",
                FiqhSchoolId.MALIKI to "Requires Wali, Mahr, and public witnessing before consummation.",
                FiqhSchoolId.HANBALI to "Requires Wali, two upright witnesses, and free consent of both spouses."
            ),
            nuance = "Forced marriage without the bride's genuine consent is invalid across every school of Islamic law."
        )
    )
}
