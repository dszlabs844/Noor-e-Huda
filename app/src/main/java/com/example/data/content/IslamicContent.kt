package com.example.data.content

data class OfflineCity(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double
)

data class DuaItem(
    val id: String,
    val category: String,
    val title: String,
    val arabic: String,
    val urdu: String,
    val english: String,
    val reference: String
)

data class LearningStep(
    val id: String,
    val number: Int,
    val title: String,
    val arabic: String,
    val instruction: String,
    val tip: String
)

data class ProphetStory(
    val id: String,
    val title: String,
    val prophetName: String,
    val readTime: String,
    val moral: String,
    val paragraphs: List<String>
)

data class DhikrPreset(
    val name: String,
    val arabic: String,
    val meaning: String
)

data class VerseRef(
    val surahId: Int,
    val ayahNumber: Int
)

object IslamicContent {

    val paraMetadata: List<Pair<String, String>> = listOf(
        "الم" to "Alif-Lam-Meem",
        "سَيَقُولُ" to "Sayaqool",
        "تِلْكَ الرُّسُلُ" to "Tilkal Rusul",
        "لَنْ تَنَالُوا" to "Lan Tanaloo",
        "وَالْمُحْصَنَاتُ" to "Wal Mohsanat",
        "لَا يُحِبُّ اللَّهُ" to "La Yuhibbullah",
        "وَإِذَا سَمِعُوا" to "Wa Iza Samiu",
        "وَلَوْ أَنَّنَا" to "Wa Lau Annana",
        "قَالَ الْمَلَأُ" to "Qalal Malao",
        "وَاعْلَمُوا" to "Wa A'lamu",
        "يَعْتَذِرُونَ" to "Yatazeroon",
        "وَمَا مِنْ دَابَّةٍ" to "Wa Mamin Dabbah",
        "وَمَا أُبَرِّئُ" to "Wa Ma Ubarrio",
        "رُبَمَا" to "Rubama",
        "سُبْحَانَ الَّذِي" to "Subhanallazi",
        "قَالَ أَلَمْ" to "Qal Alam",
        "اقْتَرَبَ" to "Aqtarabo",
        "قَدْ أَفْلَحَ" to "Qadd Aflaha",
        "وَقَالَ الَّذِينَ" to "Wa Qalallazina",
        "أَمَّنْ خَلَقَ" to "A'man Khalaq",
        "اتْلُ مَا أُوحِيَ" to "Utlu Ma Oohi",
        "وَمَنْ يَقْنُتْ" to "Wa Manyaqnut",
        "وَمَا لِيَ" to "Wa Mali",
        "فَمَنْ أَظْلَمُ" to "Faman Azlam",
        "إِلَيْهِ يُرَدُّ" to "Elahe Yuruddo",
        "حم" to "Ha-Meem",
        "قَالَ فَمَا خَطْبُكُمْ" to "Qala Fama Khatbukum",
        "قَدْ سَمِعَ اللَّهُ" to "Qadd Sami Allah",
        "تَبَارَكَ الَّذِي" to "Tabarakallazi",
        "عَمَّ يَتَسَاءَلُونَ" to "Amma Yatasa'aloon"
    )

    val verseOfDayRefs: List<VerseRef> = listOf(
        VerseRef(2, 255),  // Ayat al-Kursi
        VerseRef(94, 6),   // With hardship comes ease
        VerseRef(2, 286),  // Allah does not burden a soul beyond its capacity
        VerseRef(13, 28),  // In remembrance hearts find rest
        VerseRef(3, 139),  // Do not weaken or grieve
        VerseRef(39, 53),  // Do not despair of the mercy of Allah
        VerseRef(65, 3),   // Whoever relies upon Allah
        VerseRef(2, 152),  // Remember Me; I will remember you
        VerseRef(40, 60),  // Call upon Me; I will respond
        VerseRef(14, 7),   // If you are grateful, I will increase you
        VerseRef(55, 13),  // Which favors will you deny
        VerseRef(112, 1),  // Say: He is Allah, One
        VerseRef(93, 5),   // Your Lord will give you and you will be satisfied
        VerseRef(16, 97)   // Good life for righteous believer
    )

    val dhikrPresets: List<DhikrPreset> = listOf(
        DhikrPreset("SubhanAllah", "سُبْحَانَ اللَّهِ", "Glory be to Allah"),
        DhikrPreset("Alhamdulillah", "الْحَمْدُ لِلَّهِ", "All praise is due to Allah"),
        DhikrPreset("Allahu Akbar", "اللَّهُ أَكْبَرُ", "Allah is the Greatest"),
        DhikrPreset("Astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "I seek forgiveness from Allah"),
        DhikrPreset("Durood Sharif", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "O Allah, send blessings upon Muhammad (SAW)"),
        DhikrPreset("Kalma Tayyaba", "لَا إِلَٰهَ إِلَّا اللَّهُ مُحَمَّدٌ رَسُولُ اللَّهِ", "There is no god but Allah, Muhammad is His Messenger")
    )

    val supportedLanguages: List<Triple<String, String, Boolean>> = listOf(
        Triple("en", "English", false),
        Triple("ur", "اردو (Urdu)", true),
        Triple("ar", "العربية (Arabic)", true),
        Triple("hi", "हिन्दी (Hindi)", false),
        Triple("bn", "বাংলা (Bengali)", false)
    )

    val offlineCities: List<OfflineCity> = listOf(
        OfflineCity("Karachi", "Pakistan", 24.8607, 67.0011, 5.0),
        OfflineCity("Lahore", "Pakistan", 31.5204, 74.3587, 5.0),
        OfflineCity("Islamabad", "Pakistan", 33.6844, 73.0479, 5.0),
        OfflineCity("Peshawar", "Pakistan", 34.0151, 71.5249, 5.0),
        OfflineCity("Quetta", "Pakistan", 30.1798, 66.9750, 5.0),
        OfflineCity("Multan", "Pakistan", 30.1575, 71.5249, 5.0),
        OfflineCity("Faisalabad", "Pakistan", 31.4504, 73.1350, 5.0),
        OfflineCity("Rawalpindi", "Pakistan", 33.5651, 73.0169, 5.0),
        OfflineCity("Makkah", "Saudi Arabia", 21.4225, 39.8262, 3.0),
        OfflineCity("Madinah", "Saudi Arabia", 24.5247, 39.5692, 3.0),
        OfflineCity("Riyadh", "Saudi Arabia", 24.7136, 46.6753, 3.0),
        OfflineCity("Jeddah", "Saudi Arabia", 21.4858, 39.1925, 3.0),
        OfflineCity("Dubai", "UAE", 25.2048, 55.2708, 4.0),
        OfflineCity("Abu Dhabi", "UAE", 24.4539, 54.3773, 4.0),
        OfflineCity("Doha", "Qatar", 25.2854, 51.5310, 3.0),
        OfflineCity("Kuwait City", "Kuwait", 29.3759, 47.9774, 3.0),
        OfflineCity("Delhi", "India", 28.6139, 77.2090, 5.5),
        OfflineCity("Mumbai", "India", 19.0760, 72.8777, 5.5),
        OfflineCity("Hyderabad", "India", 17.3850, 78.4867, 5.5),
        OfflineCity("Lucknow", "India", 26.8467, 80.9462, 5.5),
        OfflineCity("Kolkata", "India", 22.5726, 88.3639, 5.5),
        OfflineCity("Bengaluru", "India", 12.9716, 77.5946, 5.5),
        OfflineCity("Dhaka", "Bangladesh", 23.8103, 90.4125, 6.0),
        OfflineCity("Chattogram", "Bangladesh", 22.3569, 91.7832, 6.0),
        OfflineCity("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, 8.0),
        OfflineCity("Jakarta", "Indonesia", -6.2088, 106.8456, 7.0),
        OfflineCity("Istanbul", "Turkey", 41.0082, 28.9784, 3.0),
        OfflineCity("Cairo", "Egypt", 30.0444, 31.2357, 2.0),
        OfflineCity("London", "United Kingdom", 51.5074, -0.1278, 0.0),
        OfflineCity("New York", "United States", 40.7128, -74.0060, -5.0),
        OfflineCity("Chicago", "United States", 41.8781, -87.6298, -6.0),
        OfflineCity("Toronto", "Canada", 43.6532, -79.3832, -5.0),
        OfflineCity("Sydney", "Australia", -33.8688, 151.2093, 10.0)
    )

    val duaCategories: List<String> = listOf(
        "Morning & Evening",
        "Travel & Safety",
        "Food & Home",
        "Forgiveness & Mercy",
        "Prayer & Mosque",
        "Distress & Protection"
    )

    val dailyDuas: List<DuaItem> = listOf(
        // Morning & Evening
        DuaItem(
            id = "me_1",
            category = "Morning & Evening",
            title = "Upon Waking Up",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            urdu = "تمام تعریفیں اللہ کے لیے ہیں جس نے ہمیں موت (نیند) کے بعد زندہ کیا اور اسی کی طرف لوٹ کر جانا ہے۔",
            english = "All praise is for Allah who gave us life after having taken it from us and unto Him is the resurrection.",
            reference = "Sahih al-Bukhari"
        ),
        DuaItem(
            id = "me_2",
            category = "Morning & Evening",
            title = "Before Sleeping",
            arabic = "اللَّهُمَّ بِاسْمِكَ أَمُوتُ وَأَحْيَا",
            urdu = "اے اللہ! میں تیرے نام کے ساتھ مرتا (سوتا) ہوں اور جیتا (جاگتا) ہوں۔",
            english = "O Allah, in Your name I die and I live.",
            reference = "Sahih al-Bukhari"
        ),
        DuaItem(
            id = "me_3",
            category = "Morning & Evening",
            title = "Seeking Beneficial Knowledge",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            urdu = "اے اللہ! بے شک میں تجھ سے نفع بخش علم، پاکیزہ رزق اور قبول ہونے والے عمل کا سوال کرتا ہوں۔",
            english = "O Allah, I ask You for beneficial knowledge, goodly provision, and acceptable deeds.",
            reference = "Sunan Ibn Majah"
        ),
        // Travel & Safety
        DuaItem(
            id = "tr_1",
            category = "Travel & Safety",
            title = "Dua for Travelling",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ",
            urdu = "پاک ہے وہ ذات جس نے اسے ہمارے قابو میں کر دیا حالانکہ ہم اسے قابو کرنے والے نہ تھے، اور بے شک ہم اپنے رب کی طرف لوٹنے والے ہیں۔",
            english = "Glory to Him who has subjected this to us, and we could never have done it by ourselves. Indeed, to our Lord we will return.",
            reference = "Surah Az-Zukhruf 43:13-14"
        ),
        DuaItem(
            id = "tr_2",
            category = "Travel & Safety",
            title = "Leaving the House",
            arabic = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            urdu = "اللہ کے نام سے، میں نے اللہ پر بھروسہ کیا، اور اللہ کی مدد کے بغیر نہ کوئی طاقت ہے نہ قوت۔",
            english = "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
            reference = "Sunan Abi Dawud"
        ),
        DuaItem(
            id = "tr_3",
            category = "Travel & Safety",
            title = "Safe Return",
            arabic = "آيِبُونَ تَائِبُونَ عَابِدُونَ لِرَبِّنَا حَامِدُونَ",
            urdu = "ہم واپس لوٹنے والے ہیں، توبہ کرنے والے، عبادت کرنے والے اور اپنے رب کی حمد کرنے والے۔",
            english = "We return, repenting, worshipping, and praising our Lord.",
            reference = "Sahih Muslim"
        ),
        // Food & Home
        DuaItem(
            id = "fh_1",
            category = "Food & Home",
            title = "Before Eating",
            arabic = "بِسْمِ اللَّهِ وَعَلَى بَرَكَةِ اللَّهِ",
            urdu = "اللہ کے نام سے اور اللہ کی برکت کے ساتھ شروع کرتا ہوں۔",
            english = "In the name of Allah and with the blessings of Allah.",
            reference = "Hisn al-Muslim"
        ),
        DuaItem(
            id = "fh_2",
            category = "Food & Home",
            title = "After Eating",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            urdu = "تمام تعریفیں اللہ کے لیے ہیں جس نے ہمیں کھلایا اور پلایا اور ہمیں مسلمان بنایا۔",
            english = "All praise is due to Allah who has fed us and given us drink, and made us Muslims.",
            reference = "Sunan Abi Dawud"
        ),
        DuaItem(
            id = "fh_3",
            category = "Food & Home",
            title = "Entering the Home",
            arabic = "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا",
            urdu = "اللہ کے نام سے ہم داخل ہوئے اور اللہ کے نام سے ہم نکلے، اور ہم نے اپنے رب اللہ پر بھروسہ کیا۔",
            english = "In the name of Allah we enter, in the name of Allah we leave, and upon our Lord we rely.",
            reference = "Sunan Abi Dawud"
        ),
        // Forgiveness & Mercy
        DuaItem(
            id = "fm_1",
            category = "Forgiveness & Mercy",
            title = "Dua of Prophet Adam (AS)",
            arabic = "رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            urdu = "اے ہمارے رب! ہم نے اپنی جانوں پر ظلم کیا اور اگر تو ہمیں نہ بخشے اور ہم پر رحم نہ کرے تو ہم ضرور خسارہ پانے والوں میں ہو جائیں گے۔",
            english = "Our Lord, we have wronged ourselves, and if You do not forgive us and have mercy upon us, we will surely be among the losers.",
            reference = "Surah Al-A'raf 7:23"
        ),
        DuaItem(
            id = "fm_2",
            category = "Forgiveness & Mercy",
            title = "Seeking Mercy for Parents",
            arabic = "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            urdu = "اے میرے رب! ان دونوں پر رحم فرما جیسا کہ انہوں نے بچپن میں میری پرورش کی۔",
            english = "My Lord, have mercy upon them as they brought me up when I was small.",
            reference = "Surah Al-Isra 17:24"
        ),
        DuaItem(
            id = "fm_3",
            category = "Forgiveness & Mercy",
            title = "Good in Both Worlds",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            urdu = "اے ہمارے رب! ہمیں دنیا میں بھلائی دے اور آخرت میں بھی بھلائی عطا فرما اور ہمیں آگ کے عذاب سے بچا۔",
            english = "Our Lord, give us in this world that which is good and in the Hereafter that which is good, and protect us from the punishment of the Fire.",
            reference = "Surah Al-Baqarah 2:201"
        ),
        // Prayer & Mosque
        DuaItem(
            id = "pm_1",
            category = "Prayer & Mosque",
            title = "Entering the Mosque",
            arabic = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            urdu = "اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔",
            english = "O Allah, open for me the gates of Your mercy.",
            reference = "Sahih Muslim"
        ),
        DuaItem(
            id = "pm_2",
            category = "Prayer & Mosque",
            title = "Leaving the Mosque",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            urdu = "اے اللہ! بے شک میں تجھ سے تیرے فضل کا سوال کرتا ہوں۔",
            english = "O Allah, I ask You from Your bounty.",
            reference = "Sahih Muslim"
        ),
        DuaItem(
            id = "pm_3",
            category = "Prayer & Mosque",
            title = "Steadfastness in Prayer",
            arabic = "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي ۚ رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
            urdu = "اے میرے رب! مجھے اور میری اولاد کو نماز قائم کرنے والا بنا۔ اے ہمارے رب! اور میری دعا قبول فرما۔",
            english = "My Lord, make me an establisher of prayer, and from my descendants. Our Lord, and accept my supplication.",
            reference = "Surah Ibrahim 14:40"
        ),
        // Distress & Protection
        DuaItem(
            id = "dp_1",
            category = "Distress & Protection",
            title = "Dua of Prophet Yunus (AS)",
            arabic = "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            urdu = "تیرے سوا کوئی معبود نہیں، تو پاک ہے، بے شک میں ہی ظالموں میں سے تھا۔",
            english = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            reference = "Surah Al-Anbiya 21:87"
        ),
        DuaItem(
            id = "dp_2",
            category = "Distress & Protection",
            title = "Protection from Anxiety",
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ",
            urdu = "اے اللہ! میں تیری پناہ مانگتا ہوں فکر اور غم سے۔",
            english = "O Allah, I seek refuge in You from worry and grief.",
            reference = "Sahih al-Bukhari"
        ),
        DuaItem(
            id = "dp_3",
            category = "Distress & Protection",
            title = "Ease in Difficult Tasks",
            arabic = "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا",
            urdu = "اے اللہ! کوئی چیز آسان نہیں مگر وہ جسے تو آسان بنا دے، اور تو جب چاہے مشکل کو آسان بنا دیتا ہے۔",
            english = "O Allah, there is no ease except in that which You have made easy, and You make the difficulty easy if You wish.",
            reference = "Sahih Ibn Hibban"
        )
    )

    val kidsDuas: List<DuaItem> = listOf(
        DuaItem(
            id = "kd_1",
            category = "Kids",
            title = "Increase My Knowledge",
            arabic = "رَّبِّ زِدْنِي عِلْمًا",
            urdu = "اے میرے رب! میرے علم میں اضافہ فرما۔",
            english = "My Lord, increase me in knowledge.",
            reference = "Surah Ta-Ha 20:114"
        ),
        DuaItem(
            id = "kd_2",
            category = "Kids",
            title = "Before Eating",
            arabic = "بِسْمِ اللَّهِ",
            urdu = "اللہ کے نام سے شروع۔",
            english = "In the name of Allah.",
            reference = "Sunnah"
        ),
        DuaItem(
            id = "kd_3",
            category = "Kids",
            title = "After Sneezing",
            arabic = "الْحَمْدُ لِلَّهِ",
            urdu = "تمام تعریفیں اللہ کے لیے ہیں۔",
            english = "All praise is for Allah.",
            reference = "Sahih al-Bukhari"
        ),
        DuaItem(
            id = "kd_4",
            category = "Kids",
            title = "For Mom and Dad",
            arabic = "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            urdu = "اے اللہ! میرے امی ابو پر رحم فرما۔",
            english = "My Lord, be merciful to my parents just as they cared for me.",
            reference = "Surah Al-Isra 17:24"
        )
    )

    val wuduSteps: List<LearningStep> = listOf(
        LearningStep("wudu_1", 1, "Niyyah & Bismillah", "بِسْمِ اللَّهِ", "Make the intention in your heart to perform Wudu for Allah and softly say Bismillah.", "Start with clean water and a calm smile."),
        LearningStep("wudu_2", 2, "Wash Both Hands", "غَسْلُ الْيَدَيْنِ", "Wash both hands up to the wrists three times, cleaning gently between fingers.", "Always start with your right hand."),
        LearningStep("wudu_3", 3, "Rinse the Mouth", "الْمَضْمَضَةُ", "Take water into your right hand, swirl it inside your mouth, and spit it out three times.", "Helps keep your mouth fresh and clean."),
        LearningStep("wudu_4", 4, "Clean the Nose", "الِاسْتِنْشَاقُ", "Gently sniff water into your nose with your right hand and blow it out with your left hand three times.", "Do this gently without discomfort."),
        LearningStep("wudu_5", 5, "Wash the Face", "غَسْلُ الْوَجْهِ", "Wash your entire face from the hairline to the chin and ear to ear three times.", "Use both hands like cupping rain water."),
        LearningStep("wudu_6", 6, "Wash Both Arms", "غَسْلُ الْيَدَيْنِ إِلَى الْمِرْفَقَيْنِ", "Wash your right arm from fingertips up to and including the elbow 3 times, then the left arm 3 times.", "Make sure no dry spot remains."),
        LearningStep("wudu_7", 7, "Wipe Head & Ears", "مَسْحُ الرَّأْسِ وَالْأُذُنَيْنِ", "Wet your hands and wipe once over your head from front to back and back to front, then gently clean inside and behind your ears.", "One smooth wipe is Sunnah."),
        LearningStep("wudu_8", 8, "Wash Both Feet", "غَسْلُ الرِّجْلَيْنِ", "Wash your right foot including the ankle three times, cleaning between toes, then wash the left foot three times.", "Save water — use only what you need!")
    )

    val namazSteps: List<LearningStep> = listOf(
        LearningStep("namaz_1", 1, "Qiyam & Takbeer", "اللَّهُ أَكْبَرُ", "Face the Qibla, stand straight, raise your hands to your ears, and say Allahu Akbar to begin prayer.", "Keep your eyes on the spot of Sajdah."),
        LearningStep("namaz_2", 2, "Sana & Surah Al-Fatiha", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Place right hand over left on your chest/navel, recite Sana, Surah Al-Fatiha, and a short Surah like Al-Ikhlas.", "Recite slowly and listen to your own voice."),
        LearningStep("namaz_3", 3, "Ruku (Bowing)", "سُبْحَانَ رَبِّيَ الْعَظِيمِ", "Say Allahu Akbar, bow with a flat back and hands resting on knees. Say Subhana Rabbiyal Azeem three times.", "Pause calmly before standing up."),
        LearningStep("namaz_4", 4, "Qawmah (Standing Back Up)", "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ", "Rise straight saying Sami' Allahu liman hamidah, then say Rabbana wa lakal hamd.", "Stand completely straight for a moment."),
        LearningStep("namaz_5", 5, "First Sajdah (Prostration)", "سُبْحَانَ رَبِّيَ الْأَعْلَى", "Say Allahu Akbar and place knees, palms, forehead, and nose on the prayer mat. Say Subhana Rabbiyal A'la 3 times.", "You are closest to Allah in Sajdah."),
        LearningStep("namaz_6", 6, "Jalsah (Sitting Briefly)", "رَبِّ اغْفِرْ لِي", "Sit upright saying Allahu Akbar and softly ask: Rabbighfir li (My Lord, forgive me).", "Rest hands gently on your thighs."),
        LearningStep("namaz_7", 7, "Second Sajdah", "سُبْحَانَ رَبِّيَ الْأَعْلَى", "Bow back down into Sajdah and repeat Subhana Rabbiyal A'la three times.", "This completes one Rakah."),
        LearningStep("namaz_8", 8, "Tashahhud & Salam", "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ", "In the final sitting, read Tashahhud, Durood Ibrahim, and Dua. Turn head right then left saying Assalamu Alaikum wa Rahmatullah.", "MashaAllah, you completed your prayer!")
    )

    val quranStories: List<ProphetStory> = listOf(
        ProphetStory(
            id = "story_nuh",
            title = "The Great Ark of Patience",
            prophetName = "Prophet Nuh (AS)",
            readTime = "3 min read",
            moral = "Patience and trust in Allah always lead to safety.",
            paragraphs = listOf(
                "Long ago, Prophet Nuh (AS) invited his people to worship Allah alone with kindness and wisdom for hundreds of years. Even when only a few listened, he never gave up or lost hope.",
                "Allah commanded Nuh (AS) to build a huge wooden ark far from the sea. When people laughed at him, he smiled patiently and kept hammering each plank with care.",
                "When the rains began and water rose across the valley, Allah protected Nuh (AS), the believers, and pairs of animals safely inside the ark until calm waters returned and life blossomed anew."
            )
        ),
        ProphetStory(
            id = "story_ibrahim",
            title = "The Cool Fire & Brave Heart",
            prophetName = "Prophet Ibrahim (AS)",
            readTime = "3 min read",
            moral = "Standing up for truth brings Allah's protection.",
            paragraphs = listOf(
                "Young Ibrahim (AS) looked up at the stars, moon, and sun and realized none of them could be the Creator because they all faded away. His heart knew only Allah lasts forever.",
                "He gently encouraged his community to think clearly and speak the truth. When angry leaders built a blazing fire against him, Ibrahim (AS) simply said: Hasbunallahu wa Ni'mal Wakeel — Allah is enough for me.",
                "By Allah's miracle, the fire turned cool and peaceful around Ibrahim (AS). Later, he and his son Ismail (AS) rebuilt the sacred Kaaba in Makkah."
            )
        ),
        ProphetStory(
            id = "story_yunus",
            title = "A Prayer Under the Sea",
            prophetName = "Prophet Yunus (AS)",
            readTime = "2 min read",
            moral = "Saying sorry sincerely opens the doors of mercy.",
            paragraphs = listOf(
                "Prophet Yunus (AS) boarded a ship during a fierce storm and was swallowed by a giant whale. Inside the quiet darkness of the sea, he remembered Allah immediately.",
                "He whispered the beautiful dua: La ilaha illa Anta, Subhanaka inni kuntu minaz-zalimin — There is no god but You, Glory be to You, I made a mistake.",
                "Allah heard his sincere repentance right away and brought him safely back onto a sunny shore where a leafy gourd plant shaded and healed him."
            )
        ),
        ProphetStory(
            id = "story_yusuf",
            title = "Kindness & Forgiveness",
            prophetName = "Prophet Yusuf (AS)",
            readTime = "3 min read",
            moral = "Forgiving others is the strength of a noble heart.",
            paragraphs = listOf(
                "As a boy, Prophet Yusuf (AS) saw eleven stars, the sun, and the moon bowing to him in a dream. His father Yaqub (AS) loved him deeply and taught him gratitude.",
                "Even after facing unfair tests far from home, Yusuf (AS) stayed honest, helpful, and wise. Because of his trustworthiness, Allah elevated him to help feed thousands of families during a drought.",
                "When his brothers finally stood before him years later, Yusuf (AS) chose kindness over anger and forgave them completely, reuniting his entire family in joy."
            )
        )
    )
}
