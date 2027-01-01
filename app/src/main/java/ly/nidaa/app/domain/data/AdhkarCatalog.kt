package ly.nidaa.app.domain.data

enum class AdhkarCategory(val id: String, val titleAr: String) {
    MORNING("morning", "الصباح"),
    EVENING("evening", "المساء"),
    AFTER_PRAYER("after_prayer", "بعد الصلاة"),
    SLEEP("sleep", "النوم"),
    DAILY("daily", "يومية")
}

data class DhikrItem(
    val id: String,
    val category: AdhkarCategory,
    val titleAr: String,
    val textAr: String,
    val fadlAr: String,
    val targetCount: Int
)

object AdhkarCatalog {

    val items: List<DhikrItem> = listOf(
        // ==================== أذكار الصباح ====================
        DhikrItem(
            id = "m_kursi",
            category = AdhkarCategory.MORNING,
            titleAr = "آية الكرسي",
            textAr = "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            fadlAr = "من قالها حين يصبح أُجير من الجن حتى يمسي.",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_muawwidhat",
            category = AdhkarCategory.MORNING,
            titleAr = "الإخلاص والمعوذتان",
            textAr = "قراءة سورة الإخلاص، وسورة الفلق، وسورة الناس.",
            fadlAr = "من قالها ثلاث مرات حين يصبح وحين يمسي كفته من كل شيء.",
            targetCount = 3
        ),
        DhikrItem(
            id = "m_asbahna",
            category = AdhkarCategory.MORNING,
            titleAr = "أصبحنا وأصبح الملك لله",
            textAr = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ.",
            fadlAr = "أذكار الصباح الثابتة في صحيح مسلم.",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_sayyid",
            category = AdhkarCategory.MORNING,
            titleAr = "سيد الاستغفار",
            textAr = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي، فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            fadlAr = "من قالها موقنًا بها فمات من يومه دخل الجنة.",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_bismillah",
            category = AdhkarCategory.MORNING,
            titleAr = "بسم الله الذي لا يضر",
            textAr = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            fadlAr = "لم يضره من الله شيء.",
            targetCount = 3
        ),
        DhikrItem(
            id = "m_radiytu",
            category = AdhkarCategory.MORNING,
            titleAr = "رضيت بالله ربًا",
            textAr = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            fadlAr = "كان حقًا على الله أن يرضيه يوم القيامة.",
            targetCount = 3
        ),
        DhikrItem(
            id = "m_hasbi",
            category = AdhkarCategory.MORNING,
            titleAr = "حسبي الله لا إله إلا هو",
            textAr = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            fadlAr = "كفاه الله ما أهمه من أمر الدنيا والآخرة.",
            targetCount = 7
        ),
        DhikrItem(
            id = "m_afiyah",
            category = AdhkarCategory.MORNING,
            titleAr = "دعاء العافية",
            textAr = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي، اللَّهُمَّ اسْتُرْ عَوْرَاتِي وَآمِنْ رَوْعَاتِي.",
            fadlAr = "لم يكن النبي يدع هذه الكلمات حين يصبح وحين يمسي.",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_subhanallah",
            category = AdhkarCategory.MORNING,
            titleAr = "سبحان الله وبحمده",
            textAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.",
            fadlAr = "لم يأتِ أحد يوم القيامة بأفضل مما جاء به إلا أحد قال مثل ما قال أو زاد.",
            targetCount = 100
        ),

        // ==================== أذكار المساء ====================
        DhikrItem(
            id = "e_kursi",
            category = AdhkarCategory.EVENING,
            titleAr = "آية الكرسي",
            textAr = "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            fadlAr = "من قالها حين يمسي أُجير من الجن حتى يصبح.",
            targetCount = 1
        ),
        DhikrItem(
            id = "e_muawwidhat",
            category = AdhkarCategory.EVENING,
            titleAr = "الإخلاص والمعوذتان",
            textAr = "قراءة سورة الإخلاص، وسورة الفلق، وسورة الناس.",
            fadlAr = "تكفيه من كل شيء بإذن الله.",
            targetCount = 3
        ),
        DhikrItem(
            id = "e_amsayna",
            category = AdhkarCategory.EVENING,
            titleAr = "أمسينا وأمسى الملك لله",
            textAr = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا.",
            fadlAr = "أذكار المساء الثابتة في صحيح مسلم.",
            targetCount = 1
        ),
        DhikrItem(
            id = "e_kalimat",
            category = AdhkarCategory.EVENING,
            titleAr = "أعوذ بكلمات الله التامات",
            textAr = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            fadlAr = "حفظ ووقاية في المساء والليل.",
            targetCount = 3
        ),
        DhikrItem(
            id = "e_bismillah",
            category = AdhkarCategory.EVENING,
            titleAr = "بسم الله الذي لا يضر",
            textAr = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            fadlAr = "لم يضره شيء بإذن الله.",
            targetCount = 3
        ),
        DhikrItem(
            id = "e_sayyid",
            category = AdhkarCategory.EVENING,
            titleAr = "سيد الاستغفار",
            textAr = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي، فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            fadlAr = "من قالها من الليل وهو موقن بها فمات من ليلته دخل الجنة.",
            targetCount = 1
        ),
        DhikrItem(
            id = "e_salawat",
            category = AdhkarCategory.EVENING,
            titleAr = "الصلاة على النبي",
            textAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ.",
            fadlAr = "من صلى عليَّ حين يصبح عشرًا وحين يمسي عشرًا أدركته شفاعتي.",
            targetCount = 10
        ),

        // ==================== أذكار بعد الصلاة ====================
        DhikrItem(
            id = "p_istighfar",
            category = AdhkarCategory.AFTER_PRAYER,
            titleAr = "الاستغفار ثلاثًا",
            textAr = "أَسْتَغْفِرُ اللَّهَ (ثلاثًا). اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            fadlAr = "أول ما يُقال دبر السلام من المكتوبة.",
            targetCount = 3
        ),
        DhikrItem(
            id = "p_subhan",
            category = AdhkarCategory.AFTER_PRAYER,
            titleAr = "سبحان الله",
            textAr = "سُبْحَانَ اللَّهِ.",
            fadlAr = "ثلاثٌ وثلاثون دبر كل صلاة.",
            targetCount = 33
        ),
        DhikrItem(
            id = "p_hamd",
            category = AdhkarCategory.AFTER_PRAYER,
            titleAr = "الحمد لله",
            textAr = "الْحَمْدُ لِلَّهِ.",
            fadlAr = "ثلاثٌ وثلاثون دبر كل صلاة.",
            targetCount = 33
        ),
        DhikrItem(
            id = "p_akbar",
            category = AdhkarCategory.AFTER_PRAYER,
            titleAr = "الله أكبر",
            textAr = "اللَّهُ أَكْبَرُ.",
            fadlAr = "ثلاثٌ وثلاثون دبر كل صلاة.",
            targetCount = 33
        ),
        DhikrItem(
            id = "p_tahlil",
            category = AdhkarCategory.AFTER_PRAYER,
            titleAr = "تمام المئة",
            textAr = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            fadlAr = "غُفرت خطاياه وإن كانت مثل زبد البحر.",
            targetCount = 1
        ),
        DhikrItem(
            id = "p_kursi",
            category = AdhkarCategory.AFTER_PRAYER,
            titleAr = "آية الكرسي",
            textAr = "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ... وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            fadlAr = "لم يمنعه من دخول الجنة إلا أن يموت.",
            targetCount = 1
        ),

        // ==================== أذكار النوم ====================
        DhikrItem(
            id = "s_bismika",
            category = AdhkarCategory.SLEEP,
            titleAr = "باسمك ربي وضعت جنبي",
            textAr = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ.",
            fadlAr = "من أذكار النوم الصحيحة عند الاضطجاع.",
            targetCount = 1
        ),
        DhikrItem(
            id = "s_tasbih",
            category = AdhkarCategory.SLEEP,
            titleAr = "تسبيح فاطمة رضي الله عنها",
            textAr = "سُبْحَانَ اللَّهِ (33)، وَالْحَمْدُ لِلَّهِ (33)، وَاللَّهُ أَكْبَرُ (34).",
            fadlAr = "خير من خادم كما أوصى النبي صلى الله عليه وسلم.",
            targetCount = 34
        ),
        DhikrItem(
            id = "s_aslamtu",
            category = AdhkarCategory.SLEEP,
            titleAr = "دعاء تسليم النفس",
            textAr = "اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ رَغْبَةً وَرَهْبَةً إِلَيْكَ، لَا مَلْجَأَ وَلَا مَنْجَا مِنْكَ إِلَّا إِلَيْكَ.",
            fadlAr = "من مات من ليلته مات على الفطرة.",
            targetCount = 1
        ),
        DhikrItem(
            id = "s_baqarah",
            category = AdhkarCategory.SLEEP,
            titleAr = "خواتيم سورة البقرة",
            textAr = "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ...",
            fadlAr = "من قرأ بالآيتين من آخر سورة البقرة في ليلة كفتاه.",
            targetCount = 1
        ),

        // ==================== أذكار يومية عامة ====================
        DhikrItem(
            id = "d_tahlil100",
            category = AdhkarCategory.DAILY,
            titleAr = "التهليل المضاعف",
            textAr = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            fadlAr = "من قالها مئة مرة كانت له عدل عشر رقاب وحُطّت عنه مئة سيئة.",
            targetCount = 100
        ),
        DhikrItem(
            id = "d_hawqala",
            category = AdhkarCategory.DAILY,
            titleAr = "الحوقلة",
            textAr = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.",
            fadlAr = "كنز من كنوز الجنة.",
            targetCount = 33
        ),
        DhikrItem(
            id = "d_istighfar",
            category = AdhkarCategory.DAILY,
            titleAr = "الاستغفار والتوبة",
            textAr = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ.",
            fadlAr = "طوبى لمن وجد في صحيفته استغفارًا كثيرًا.",
            targetCount = 100
        ),
        DhikrItem(
            id = "d_salawat",
            category = AdhkarCategory.DAILY,
            titleAr = "الصلاة الإبراهيمية",
            textAr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ.",
            fadlAr = "من صلى عليَّ صلاة صلى الله عليه بها عشرًا.",
            targetCount = 10
        )
    )

    fun byCategory(category: AdhkarCategory): List<DhikrItem> =
        items.filter { it.category == category }
}
