// Builds the Quran app screens from the variables, icons and components of the
// "Arabic Design System" file. Only adds content to a blank divider page, and
// only ever deletes nodes that it created itself (tagged with plugin data).

const TAG = 'quran-generated';
const PAGES = ['4:9', '4:10']; // the two blank divider pages
const W = 390;
const H = 844;
const INNER = 358;

const COLOR = {
  bg: '21:2461', overlay: '22:2463', pri: '23:2467', heading: '30:136', body: '30:137',
  muted: '53:8924', line: '88:2283', sec: '41:102', white: '64:5576', priBg: '106:219', inverse: '68:6581'
};
const SPACE = { 2: '9:69', 4: '9:74', 8: '9:65', 12: '9:63', 16: '9:62', 24: '9:64', 32: '9:68', 40: '9:72', 48: '9:61' };
const RADIUS = { 8: '8:1049', 12: '8:1047', 16: '8:1050', 20: '8:1048', 99: '8:1051' };
// size -> [font size variable, line height variable, line height]
const TYPE = {
  12: ['18:883', '18:887', 16], 14: ['12:81100', '12:81111', 20], 16: ['12:81109', '12:81088', 24],
  20: ['17:875', '17:879', 28], 24: ['12:81105', '12:81091', 32], 32: ['12:81103', '12:81106', 40]
};
const ICON = {
  menu: '50:6326', search: '50:5921', back: '50:7343', caret: '50:7393', play: '50:6481', pause: '50:6477',
  bookmark: '50:6892', share: '50:7053', toRight: '50:6473', toLeft: '50:6469', repeat: '50:6465', volume: '50:6435',
  book: '50:6902', bookmarks: '50:6895', home: '50:6600', translate: '50:7062', moon: '50:6052', info: '50:6091',
  offline: '50:5975', clock: '50:6012', close: '50:6405', battery: '50:5839', wifi: '50:5991', signal: '50:5940',
  textSize: '50:6285', check: '50:5864', down: '50:7385', reciter: '50:6502', riwaya: '50:6889', mushaf: '50:6888', list: '50:6266'
};
const STAR = 'M31.453 12.622V5.977C31.453 5.394 30.981 4.922 30.398 4.922H23.753L19.119 0.307C18.708 -0.102 18.042 -0.102 17.631 0.307L12.997 4.922H6.352C5.769 4.922 5.297 5.394 5.297 5.977V12.622L0.682 17.256C0.273 17.667 0.273 18.333 0.682 18.744L5.297 23.378V30.023C5.297 30.606 5.769 31.078 6.352 31.078H12.997L17.631 35.693C17.837 35.898 18.106 36 18.375 36C18.644 36 18.913 35.898 19.119 35.693L23.753 31.078H30.398C30.981 31.078 31.453 30.606 31.453 30.023V23.378L36.068 18.744C36.477 18.333 36.477 17.667 36.068 17.256L31.453 12.622ZM29.651 22.198C29.454 22.396 29.344 22.663 29.344 22.942V28.969H23.317C23.039 28.969 22.771 29.079 22.573 29.276L18.375 33.457L14.177 29.276C13.979 29.079 13.712 28.969 13.432 28.969H7.406V22.942C7.406 22.664 7.296 22.396 7.099 22.198L2.918 18L7.099 13.802C7.296 13.604 7.406 13.337 7.406 13.057V7.031H13.432C13.711 7.031 13.979 6.921 14.177 6.724L18.375 2.543L22.573 6.724C22.771 6.921 23.039 7.031 23.317 7.031H29.344V13.057C29.344 13.336 29.454 13.604 29.651 13.802L33.832 18L29.651 22.198Z';

// Text from alquran.cloud (quran-simple edition).
const AYAH = {
  bismillah: 'بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ',
  m1: 'تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ',
  m2: 'الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ',
  m3: 'الَّذِي خَلَقَ سَبْعَ سَمَاوَاتٍ طِبَاقًا ۖ مَا تَرَىٰ فِي خَلْقِ الرَّحْمَٰنِ مِنْ تَفَاوُتٍ ۖ فَارْجِعِ الْبَصَرَ هَلْ تَرَىٰ مِنْ فُطُورٍ',
  sharh6: 'إِنَّ مَعَ الْعُسْرِ يُسْرًا',
  raad28: 'الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُمْ بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ',
  baqara152: 'فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ'
};

// Printed lines of the Madinah Mushaf (604 pages, 15 lines), Uthmani text and line numbers from
// the Quran.com API. Empty lines hold the surah title and the bismillah.
const HAFS_PAGES = {
  "562": [
    "",
    "",
    "تَبَـٰرَكَ ٱلَّذِى بِيَدِهِ ٱلْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَىْءٍۢ قَدِيرٌ ۝١ ٱلَّذِى خَلَقَ",
    "ٱلْمَوْتَ وَٱلْحَيَوٰةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًۭاۚ وَهُوَ ٱلْعَزِيزُ ٱلْغَفُورُ ۝٢",
    "ٱلَّذِى خَلَقَ سَبْعَ سَمَـٰوَٰتٍۢ طِبَاقًۭاۖ مَّا تَرَىٰ فِى خَلْقِ ٱلرَّحْمَـٰنِ مِن",
    "تَفَـٰوُتٍۢۖ فَٱرْجِعِ ٱلْبَصَرَ هَلْ تَرَىٰ مِن فُطُورٍۢ ۝٣ ثُمَّ ٱرْجِعِ ٱلْبَصَرَ كَرَّتَيْنِ",
    "يَنقَلِبْ إِلَيْكَ ٱلْبَصَرُ خَاسِئًۭا وَهُوَ حَسِيرٌۭ ۝٤ وَلَقَدْ زَيَّنَّا ٱلسَّمَآءَ",
    "ٱلدُّنْيَا بِمَصَـٰبِيحَ وَجَعَلْنَـٰهَا رُجُومًۭا لِّلشَّيَـٰطِينِۖ وَأَعْتَدْنَا لَهُمْ عَذَابَ",
    "ٱلسَّعِيرِ ۝٥ وَلِلَّذِينَ كَفَرُوا۟ بِرَبِّهِمْ عَذَابُ جَهَنَّمَۖ وَبِئْسَ ٱلْمَصِيرُ",
    "۝٦ إِذَآ أُلْقُوا۟ فِيهَا سَمِعُوا۟ لَهَا شَهِيقًۭا وَهِىَ تَفُورُ ۝٧ تَكَادُ تَمَيَّزُ",
    "مِنَ ٱلْغَيْظِۖ كُلَّمَآ أُلْقِىَ فِيهَا فَوْجٌۭ سَأَلَهُمْ خَزَنَتُهَآ أَلَمْ يَأْتِكُمْ نَذِيرٌۭ ۝٨",
    "قَالُوا۟ بَلَىٰ قَدْ جَآءَنَا نَذِيرٌۭ فَكَذَّبْنَا وَقُلْنَا مَا نَزَّلَ ٱللَّهُ مِن شَىْءٍ إِنْ أَنتُمْ",
    "إِلَّا فِى ضَلَـٰلٍۢ كَبِيرٍۢ ۝٩ وَقَالُوا۟ لَوْ كُنَّا نَسْمَعُ أَوْ نَعْقِلُ مَا كُنَّا فِىٓ أَصْحَـٰبِ",
    "ٱلسَّعِيرِ ۝١٠ فَٱعْتَرَفُوا۟ بِذَنۢبِهِمْ فَسُحْقًۭا لِّأَصْحَـٰبِ ٱلسَّعِيرِ ۝١١",
    "إِنَّ ٱلَّذِينَ يَخْشَوْنَ رَبَّهُم بِٱلْغَيْبِ لَهُم مَّغْفِرَةٌۭ وَأَجْرٌۭ كَبِيرٌۭ ۝١٢"
  ],
  "563": [
    "وَأَسِرُّوا۟ قَوْلَكُمْ أَوِ ٱجْهَرُوا۟ بِهِۦٓۖ إِنَّهُۥ عَلِيمٌۢ بِذَاتِ ٱلصُّدُورِ ۝١٣ أَلَا",
    "يَعْلَمُ مَنْ خَلَقَ وَهُوَ ٱللَّطِيفُ ٱلْخَبِيرُ ۝١٤ هُوَ ٱلَّذِى جَعَلَ لَكُمُ",
    "ٱلْأَرْضَ ذَلُولًۭا فَٱمْشُوا۟ فِى مَنَاكِبِهَا وَكُلُوا۟ مِن رِّزْقِهِۦۖ وَإِلَيْهِ ٱلنُّشُورُ",
    "۝١٥ ءَأَمِنتُم مَّن فِى ٱلسَّمَآءِ أَن يَخْسِفَ بِكُمُ ٱلْأَرْضَ فَإِذَا هِىَ",
    "تَمُورُ ۝١٦ أَمْ أَمِنتُم مَّن فِى ٱلسَّمَآءِ أَن يُرْسِلَ عَلَيْكُمْ حَاصِبًۭاۖ",
    "فَسَتَعْلَمُونَ كَيْفَ نَذِيرِ ۝١٧ وَلَقَدْ كَذَّبَ ٱلَّذِينَ مِن قَبْلِهِمْ فَكَيْفَ",
    "كَانَ نَكِيرِ ۝١٨ أَوَلَمْ يَرَوْا۟ إِلَى ٱلطَّيْرِ فَوْقَهُمْ صَـٰٓفَّـٰتٍۢ وَيَقْبِضْنَۚ مَا",
    "يُمْسِكُهُنَّ إِلَّا ٱلرَّحْمَـٰنُۚ إِنَّهُۥ بِكُلِّ شَىْءٍۭ بَصِيرٌ ۝١٩ أَمَّنْ هَـٰذَا ٱلَّذِى",
    "هُوَ جُندٌۭ لَّكُمْ يَنصُرُكُم مِّن دُونِ ٱلرَّحْمَـٰنِۚ إِنِ ٱلْكَـٰفِرُونَ إِلَّا فِى غُرُورٍ",
    "۝٢٠ أَمَّنْ هَـٰذَا ٱلَّذِى يَرْزُقُكُمْ إِنْ أَمْسَكَ رِزْقَهُۥۚ بَل لَّجُّوا۟ فِى عُتُوٍّۢ",
    "وَنُفُورٍ ۝٢١ أَفَمَن يَمْشِى مُكِبًّا عَلَىٰ وَجْهِهِۦٓ أَهْدَىٰٓ أَمَّن يَمْشِى سَوِيًّا",
    "عَلَىٰ صِرَٰطٍۢ مُّسْتَقِيمٍۢ ۝٢٢ قُلْ هُوَ ٱلَّذِىٓ أَنشَأَكُمْ وَجَعَلَ لَكُمُ ٱلسَّمْعَ",
    "وَٱلْأَبْصَـٰرَ وَٱلْأَفْـِٔدَةَۖ قَلِيلًۭا مَّا تَشْكُرُونَ ۝٢٣ قُلْ هُوَ ٱلَّذِى ذَرَأَكُمْ",
    "فِى ٱلْأَرْضِ وَإِلَيْهِ تُحْشَرُونَ ۝٢٤ وَيَقُولُونَ مَتَىٰ هَـٰذَا ٱلْوَعْدُ إِن كُنتُمْ",
    "صَـٰدِقِينَ ۝٢٥ قُلْ إِنَّمَا ٱلْعِلْمُ عِندَ ٱللَّهِ وَإِنَّمَآ أَنَا۠ نَذِيرٌۭ مُّبِينٌۭ ۝٢٦"
  ],
  "564": [
    "فَلَمَّا رَأَوْهُ زُلْفَةًۭ سِيٓـَٔتْ وُجُوهُ ٱلَّذِينَ كَفَرُوا۟ وَقِيلَ هَـٰذَا ٱلَّذِى",
    "كُنتُم بِهِۦ تَدَّعُونَ ۝٢٧ قُلْ أَرَءَيْتُمْ إِنْ أَهْلَكَنِىَ ٱللَّهُ وَمَن مَّعِىَ",
    "أَوْ رَحِمَنَا فَمَن يُجِيرُ ٱلْكَـٰفِرِينَ مِنْ عَذَابٍ أَلِيمٍۢ ۝٢٨ قُلْ هُوَ",
    "ٱلرَّحْمَـٰنُ ءَامَنَّا بِهِۦ وَعَلَيْهِ تَوَكَّلْنَاۖ فَسَتَعْلَمُونَ مَنْ هُوَ فِى ضَلَـٰلٍۢ مُّبِينٍۢ",
    "۝٢٩ قُلْ أَرَءَيْتُمْ إِنْ أَصْبَحَ مَآؤُكُمْ غَوْرًۭا فَمَن يَأْتِيكُم بِمَآءٍۢ مَّعِينٍۭ ۝٣٠",
    "",
    "",
    "نٓۚ وَٱلْقَلَمِ وَمَا يَسْطُرُونَ ۝١ مَآ أَنتَ بِنِعْمَةِ رَبِّكَ بِمَجْنُونٍۢ ۝٢",
    "وَإِنَّ لَكَ لَأَجْرًا غَيْرَ مَمْنُونٍۢ ۝٣ وَإِنَّكَ لَعَلَىٰ خُلُقٍ عَظِيمٍۢ ۝٤",
    "فَسَتُبْصِرُ وَيُبْصِرُونَ ۝٥ بِأَييِّكُمُ ٱلْمَفْتُونُ ۝٦ إِنَّ رَبَّكَ هُوَ",
    "أَعْلَمُ بِمَن ضَلَّ عَن سَبِيلِهِۦ وَهُوَ أَعْلَمُ بِٱلْمُهْتَدِينَ ۝٧ فَلَا تُطِعِ",
    "ٱلْمُكَذِّبِينَ ۝٨ وَدُّوا۟ لَوْ تُدْهِنُ فَيُدْهِنُونَ ۝٩ وَلَا تُطِعْ كُلَّ",
    "حَلَّافٍۢ مَّهِينٍ ۝١٠ هَمَّازٍۢ مَّشَّآءٍۭ بِنَمِيمٍۢ ۝١١ مَّنَّاعٍۢ لِّلْخَيْرِ مُعْتَدٍ",
    "أَثِيمٍ ۝١٢ عُتُلٍّۭ بَعْدَ ذَٰلِكَ زَنِيمٍ ۝١٣ أَن كَانَ ذَا مَالٍۢ وَبَنِينَ",
    "۝١٤ إِذَا تُتْلَىٰ عَلَيْهِ ءَايَـٰتُنَا قَالَ أَسَـٰطِيرُ ٱلْأَوَّلِينَ ۝١٥"
  ]
};
// Page 562 in the riwaya of Warsh: King Fahd Complex text, numbering and first/last line of each
// ayah. The data has no word positions, so breaks inside an ayah are spread evenly.
const WARSH_562 = [
  "",
  "",
  "تَبَٰرَكَ اَ۬لذِے بِيَدِهِ اِ۬لْمُلْكُ وَهُوَ عَلَيٰ كُلِّ شَےْءࣲ قَدِيرٌۖ ۝١ اِ۬لذِے خَلَقَ اَ۬لْمَوْتَ",
  "وَالْحَيَوٰةَ لِيَبْلُوَكُمُۥٓ أَيُّكُمُۥٓ أَحْسَنُ عَمَلاࣰۖ وَهُوَ اَ۬لْعَزِيزُ اُ۬لْغَفُورُۖ ۝٢",
  "اُ۬لذِے خَلَقَ سَبْعَ سَمَٰوَٰتࣲ طِبَاقاࣰۖ مَّا تَر۪يٰ فِے خَلْقِ اِ۬لرَّحْمَٰنِ مِن تَفَٰوُتࣲۖ",
  "فَارْجِعِ اِ۬لْبَصَرَ هَلْ تَر۪يٰ مِن فُطُورࣲۖ ۝٣ ثُمَّ اَ۪رْجِعِ اِ۬لْبَصَرَ كَرَّتَيْنِ",
  "يَنقَلِبِ اِلَيْكَ اَ۬لْبَصَرُ خَاسِئاࣰ وَهُوَ حَسِيرࣱۖ ۝٤ وَلَقَدْ زَيَّنَّا اَ۬لسَّمَآءَ",
  "اَ۬لدُّنْي۪ا بِمَصَٰبِيحَ وَجَعَلْنَٰهَا رُجُوماࣰ لِّلشَّيَٰطِينِ وَأَعْتَدْنَا لَهُمْ عَذَابَ",
  "اَ۬لسَّعِيرِۖ ۝٥ وَلِلذِينَ كَفَرُواْ بِرَبِّهِمْ عَذَابُ جَهَنَّمَۖ وَبِيسَ اَ۬لْمَصِيرُۖ ۝٦",
  "إِذَآ أُلْقُواْ فِيهَا سَمِعُواْ لَهَا شَهِيقاࣰ وَهِيَ تَفُورُ ۝٧ تَكَادُ تَمَيَّزُ مِنَ اَ۬لْغَيْظِۖ",
  "كُلَّمَآ أُلْقِيَ فِيهَا فَوْجࣱ سَأَلَهُمْ خَزَنَتُهَآ أَلَمْ يَاتِكُمْ نَذِيرࣱۖ ۝٨ قَالُواْ",
  "بَل۪يٰ قَدْ جَآءَنَا نَذِيرࣱ ۝٩ فَكَذَّبْنَا وَقُلْنَا مَا نَزَّلَ اَ۬للَّهُ مِن شَےْءٍ اِنَ",
  "اَنتُمُۥٓ إِلَّا فِے ضَلَٰلࣲ كَبِيرࣲۖ ۝١٠ وَقَالُواْ لَوْ كُنَّا نَسْمَعُ أَوْ نَعْقِلُ مَا كُنَّا",
  "فِےٓ أَصْحَٰبِ اِ۬لسَّعِيرِۖ ۝١١ فَاعْتَرَفُواْ بِذَنۢبِهِمْۖ فَسُحْقاࣰ لِّأَصْحَٰبِ اِ۬لسَّعِيرِۖ ۝١٢ إِنَّ",
  "اَ۬لذِينَ يَخْشَوْنَ رَبَّهُم بِالْغَيْبِ لَهُم مَّغْفِرَةࣱ وَأَجْرࣱ كَبِيرࣱۖ ۝١٣"
];
const BISMILLAH = 'بِسْـــــــــــــمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ';
const BISMILLAH_WARSH = "بِسْـــــــــــــمِ اِ۬للَّهِ اِ۬لرَّحْمَٰنِ اِ۬لرَّحِيمِ";

// The same ayah of Al-Fatiha in both, to show how they differ.
const COMPARE = {
  "hafs": "مَٰلِكِ يَوْمِ ٱلدِّينِ",
  "warsh": "مَلِكِ يَوْمِ اِ۬لدِّينِۖ"
};
// Reciters with recordings on everyayah.com, by riwaya.
const RECITERS = {
  hafs: [['مشاري راشد العفاسي', 'م'], ['عبد الرحمن السديس', 'ع'], ['محمود خليل الحصري', 'م'], ['محمد صديق المنشاوي', 'م'], ['ماهر المعيقلي', 'م'], ['عبد الباسط عبد الصمد', 'ع']],
  warsh: [['عبد الباسط عبد الصمد', 'ع'], ['ياسين الجزائري', 'ي'], ['إبراهيم الدوسري', 'إ']]
};
// First ayah and page of each juz in the 604-page Madinah Mushaf.
const JUZ = [
  ['١', 'الجزء الأول', 'سورة الفاتحة، الآية ١ • صفحة ١'], ['٢', 'الجزء الثاني', 'سورة البقرة، الآية ١٤٢ • صفحة ٢٢'],
  ['٣', 'الجزء الثالث', 'سورة البقرة، الآية ٢٥٣ • صفحة ٤٢'], ['٤', 'الجزء الرابع', 'سورة آل عمران، الآية ٩٣ • صفحة ٦٢'],
  ['٥', 'الجزء الخامس', 'سورة النساء، الآية ٢٤ • صفحة ٨٢'], ['٦', 'الجزء السادس', 'سورة النساء، الآية ١٤٨ • صفحة ١٠٢'],
  ['٧', 'الجزء السابع', 'سورة المائدة، الآية ٨٢ • صفحة ١٢١'], ['٨', 'الجزء الثامن', 'سورة الأنعام، الآية ١١١ • صفحة ١٤٢'],
  ['٩', 'الجزء التاسع', 'سورة الأعراف، الآية ٨٨ • صفحة ١٦٢']
];

const SURAH_TITLE = 'سُورَةُ المُلۡكِ';
const PAGE_W = 362; // text width of a Mushaf page
const LINE_H = 40;  // every page has 15 lines of this height

let step = 'starting';
let page = null;
let before = null;           // ids on the page before this run; never deleted on failure
const vars = {};
const styles = {};
const made = [];            // top-level nodes, removed again if the build fails
const newStyles = [];
const fillWidth = new Set();
const fillHeight = new Set();
let uiFont = null;          // { family, regular, strong, native }

// ---------- setup ----------

async function loadVariables() {
  step = 'reading design system variables';
  const ids = Object.values(COLOR).concat(Object.values(SPACE), Object.values(RADIUS));
  Object.values(TYPE).forEach(function (t) { ids.push(t[0], t[1]); });
  for (const id of ids) {
    const v = await figma.variables.getVariableByIdAsync('VariableID:' + id);
    if (!v) throw new Error('This is not the Arabic Design System file (variable ' + id + ' is missing).');
    vars[id] = v;
  }
}

async function choosePage() {
  step = 'choosing a page';
  for (const id of PAGES) {
    const p = await figma.getNodeByIdAsync(id);
    if (!p || p.type !== 'PAGE') continue;
    await p.loadAsync();
    const foreign = p.children.filter(function (n) { return n.getPluginData(TAG) !== '1'; });
    const mine = p.children.filter(function (n) { return n.getPluginData(TAG) === '1'; });
    if (mine.length) return { page: p, mine: mine, foreign: foreign };
    if (!foreign.length) return { page: p, mine: [], foreign: [] };
  }
  throw new Error('Neither blank divider page is empty, so nothing was added.');
}

function findTitleFont(all) {
  return all.find(function (f) { return f.family.toLowerCase() === 'thmanyah serif display' && f.style === 'Bold'; });
}

async function loadFonts() {
  step = 'loading fonts';
  const all = (await figma.listAvailableFontsAsync()).map(function (f) { return f.fontName; });
  const has = function (family, style) { return all.some(function (f) { return f.family === family && f.style === style; }); };
  const pick = function (list) {
    for (const f of list) if (has(f[0], f[1])) return { family: f[0], style: f[1] };
    throw new Error('None of these fonts is available: ' + list.map(function (f) { return f.join(' '); }).join(', '));
  };
  for (const c of [['IBM Plex Sans Arabic', 'SemiBold'], ['IBM Plex Sans Arabic', 'Semi Bold'], ['Noto Sans Arabic', 'SemiBold']]) {
    if (!uiFont && has(c[0], c[1]) && has(c[0], 'Regular')) uiFont = { family: c[0], regular: 'Regular', strong: c[1], native: c[0] === 'IBM Plex Sans Arabic' };
  }
  if (!uiFont) throw new Error('Neither IBM Plex Sans Arabic nor Noto Sans Arabic is available.');
  uiFont.ayah = pick([['Amiri Quran', 'Regular'], ['Amiri', 'Regular'], ['Scheherazade New', 'Regular']]);
  // Titles use the font of the logo. It is too fine for small text and lacks some Quran marks.
  uiFont.title = findTitleFont(all) || { family: uiFont.family, style: uiFont.strong };
  await figma.loadFontAsync({ family: uiFont.family, style: uiFont.regular });
  await figma.loadFontAsync({ family: uiFont.family, style: uiFont.strong });
  await figma.loadFontAsync(uiFont.ayah);
  await figma.loadFontAsync(uiFont.title);
}

async function makeStyles() {
  step = 'creating text styles';
  const existing = await figma.getLocalTextStylesAsync();
  const add = async function (key, name, font, size, lineHeight, bind) {
    let s = existing.find(function (e) { return e.name === 'Quran/' + name; });
    // A reused style may still use a font from an earlier run.
    if (s) await figma.loadFontAsync(s.fontName);
    else { s = figma.createTextStyle(); s.name = 'Quran/' + name; newStyles.push(s); }
    s.fontName = font;
    s.fontSize = size;
    s.lineHeight = { unit: 'PIXELS', value: lineHeight };
    if (bind) {
      s.setBoundVariable('fontSize', vars[TYPE[size][0]]);
      s.setBoundVariable('lineHeight', vars[TYPE[size][1]]);
    }
    styles[key] = s;
  };
  const ui = async function (key, name, size, strong) {
    await add(key, name, { family: uiFont.family, style: strong ? uiFont.strong : uiFont.regular }, size, TYPE[size][2], true);
  };
  await add('h4', 'Heading/h4', uiFont.title, 32, 40, true);
  await add('h5', 'Heading/h5', uiFont.title, 24, 32, true);
  await add('lgb', 'Body/lg-strong', uiFont.title, 20, 28, true);
  await ui('mdb', 'Body/md-strong', 16, true);
  await ui('md', 'Body/md', 16, false);
  await ui('smb', 'Body/sm-strong', 14, true);
  await ui('sm', 'Body/sm', 14, false);
  await ui('xs', 'Body/xs', 12, false);
  await add('ayah', 'Ayah/md', uiFont.ayah, 24, 56, false);
  await add('ayahSmall', 'Ayah/sm', uiFont.ayah, 18, 40, false);
  await add('ayahLarge', 'Ayah/lg', uiFont.ayah, 32, 72, false);
  // The longest printed line decides the size, so no line ever has to wrap.
  const probe = figma.createText();
  probe.fontName = uiFont.ayah;
  probe.fontSize = 20;
  let widest = 0;
  for (const key of Object.keys(HAFS_PAGES)) {
    for (const line of HAFS_PAGES[key]) if (line) { probe.characters = line; widest = Math.max(widest, probe.width); }
  }
  for (const line of WARSH_562) if (line) { probe.characters = line; widest = Math.max(widest, probe.width); }
  probe.remove();
  const size = Math.max(12, Math.min(17, Math.floor(40 * PAGE_W / widest) / 2));
  await add('mushaf', 'Mushaf/md', uiFont.ayah, size, LINE_H, false);
  await add('surahTitle', 'Mushaf/Surah title', uiFont.ayah, 18, 32, false);
  await add('bismillah', 'Mushaf/Bismillah', uiFont.ayah, 20, LINE_H, false);
  await add('mushafLarge', 'Mushaf/lg', uiFont.ayah, 28, 54, false);
  await add('name', 'Surah name', uiFont.title, 32, 48, false);
}

// ---------- building blocks ----------

function paint(key) {
  return figma.variables.setBoundVariableForPaint({ type: 'SOLID', color: { r: 0, g: 0, b: 0 } }, 'color', vars[COLOR[key]]);
}
function fill(node) { fillWidth.add(node.id); return node; }
function stretch(node) { fillHeight.add(node.id); return node; }

async function text(content, style, color, align, name) {
  const t = figma.createText();
  t.fontName = styles[style].fontName;
  t.characters = content;
  await t.setTextStyleIdAsync(styles[style].id);
  t.fills = [paint(color)];
  t.textAlignHorizontal = align || 'RIGHT';
  t.name = name || content.slice(0, 24);
  return t;
}

// Auto-layout frame. Rows take their children in reading order (right to left).
function box(dir, o, kids) {
  const f = figma.createFrame();
  f.name = o.name || 'Group';
  f.layoutMode = dir === 'H' ? 'HORIZONTAL' : 'VERTICAL';
  f.primaryAxisSizingMode = 'AUTO';
  f.counterAxisSizingMode = 'AUTO';
  f.clipsContent = !!o.clip;
  f.fills = o.fill ? [paint(o.fill)] : [];
  const pad = o.p || [0, 0, 0, 0];
  const values = { itemSpacing: o.gap || 0, paddingTop: pad[0], paddingRight: pad[1], paddingBottom: pad[2], paddingLeft: pad[3] };
  for (const k of Object.keys(values)) {
    f[k] = values[k];
    if (SPACE[values[k]]) f.setBoundVariable(k, vars[SPACE[values[k]]]);
  }
  if (o.r) {
    for (const k of ['topLeftRadius', 'topRightRadius', 'bottomLeftRadius', 'bottomRightRadius']) {
      f[k] = o.r;
      f.setBoundVariable(k, vars[RADIUS[o.r]]);
    }
  }
  if (o.stroke) { f.strokes = [paint(o.stroke)]; f.strokeWeight = 1; f.strokeAlign = 'INSIDE'; }
  f.primaryAxisAlignItems = o.just || (dir === 'H' ? 'MAX' : 'MIN');
  f.counterAxisAlignItems = o.al || (dir === 'H' ? 'CENTER' : 'MAX');
  const ordered = dir === 'H' ? kids.slice().reverse() : kids;
  for (const k of ordered) f.appendChild(k);
  if (o.w || o.h) {
    f.resize(o.w || f.width, o.h || f.height);
    f.layoutSizingHorizontal = o.w ? 'FIXED' : 'HUG';
    f.layoutSizingVertical = o.h ? 'FIXED' : 'HUG';
  }
  return f;
}

// Applies "fill" sizing from the outside in, once every parent exists.
function finish(root) {
  for (const n of root.findAll(function () { return true; })) {
    if (fillWidth.has(n.id)) {
      if (n.type === 'TEXT') n.textAutoResize = 'HEIGHT';
      n.layoutSizingHorizontal = 'FILL';
    }
    if (fillHeight.has(n.id)) n.layoutSizingVertical = 'FILL';
  }
  return root;
}

function recolor(node, color) {
  for (const v of node.findAll(function (n) { return n.type === 'VECTOR' || n.type === 'BOOLEAN_OPERATION'; })) {
    if (Array.isArray(v.fills) && v.fills.length) v.fills = [paint(color)];
    if (Array.isArray(v.strokes) && v.strokes.length) v.strokes = [paint(color)];
  }
}

async function icon(name, color, size) {
  const main = await figma.getNodeByIdAsync(ICON[name]);
  if (!main || main.type !== 'COMPONENT') throw new Error('Icon "' + name + '" was not found.');
  const i = main.createInstance();
  i.resize(size || 24, size || 24);
  i.name = 'icon/' + name;
  recolor(i, color);
  return i;
}

function starShape(size, color) {
  const s = figma.createNodeFromSvg('<svg width="37" height="36" viewBox="0 0 37 36" fill="none" xmlns="http://www.w3.org/2000/svg"><path fill-rule="evenodd" clip-rule="evenodd" d="' + STAR + '" fill="#000000"/></svg>');
  s.name = 'star';
  s.fills = [];
  s.resize(size, size * 36 / 37);
  recolor(s, color);
  return s;
}

// The app logo: the letter qaf with its damma, white on a circle in the primary color.
const LOGO = 'M271.98,343.09C210.61,343.09 131.16,336.02 60.18,292.76L57.35,297.28L98.64,359.49C148.12,383.53 203.26,393.99 265.47,393.99C341.82,393.99 406.29,378.16 441.07,359.78C452.39,332.91 454.65,304.92 454.65,284.84C454.65,212.45 425.24,189.55 398.94,189.55C364.73,189.55 346.35,228.29 346.35,261.09C346.35,287.11 356.24,308.60 385.93,308.60C407.42,308.60 428.63,297.57 442.49,282.86C445.03,292.19 446.73,303.22 447.58,316.51C395.83,332.07 348.04,343.09 271.98,343.09ZM443.90,146.00C444.19,145.72 444.19,142.04 443.90,141.76L420.15,118.01L398.94,139.21L377.73,118.01L353.70,142.04L353.70,145.72L377.73,169.75L398.94,148.55L420.15,169.75ZM385.09,238.47C401.77,238.47 418.45,242.43 430.33,257.41C419.30,258.83 400.36,260.52 383.95,260.52C366.42,260.52 351.72,257.70 351.72,249.21C351.72,243.28 366.42,238.47 385.09,238.47ZM248.77,164.95L257.53,168.34C244.24,180.22 232.65,188.98 218.23,197.18L219.64,200.86L242.55,198.03C250.46,191.81 258.10,181.35 263.47,170.32L275.07,174.84L281.85,157.60L269.41,153.07C274.50,131.86 268.00,120.83 259.23,120.83C251.88,120.83 243.40,127.90 237.74,142.04C234.06,150.53 233.50,159.01 248.77,164.95ZM265.45,151.66L240.28,142.61C242.55,138.37 245.66,136.67 249.33,136.67C256.40,136.67 264.04,143.17 265.45,151.66Z';
function logo(size) {
  const s = figma.createNodeFromSvg('<svg width="512" height="512" viewBox="0 0 512 512" fill="none" xmlns="http://www.w3.org/2000/svg"><circle cx="256" cy="256" r="256" fill="#3B86FE"/><path fill="#FFFFFF" d="' + LOGO + '"/></svg>');
  s.name = 'Logo';
  s.fills = [];
  const shapes = s.findAll(function (n) { return 'fills' in n && Array.isArray(n.fills) && n.fills.length > 0; });
  if (shapes.length !== 2) { s.remove(); throw new Error('The logo was not imported correctly.'); }
  shapes[0].name = 'circle';
  shapes[0].fills = [paint('pri')];
  shapes[1].name = 'qaf';
  shapes[1].fills = [paint('white')];
  s.resize(size, size);
  return s;
}

// Simple 24px line icons in the Phosphor style, for actions the icon set was not checked for.
function lineIcon(name, d, color, size) {
  const s = figma.createNodeFromSvg('<svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="' + d + '" stroke="#000000" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>');
  s.name = 'icon/' + name;
  s.fills = [];
  s.findAll(function (v) { return v.type === 'VECTOR'; }).forEach(function (v) { v.fills = []; v.strokes = [paint(color)]; });
  if (size) s.resize(size, size);
  return s;
}
const SCROLL_DOWN = 'M6 5L12 11L18 5M6 12L12 18L18 12';
const MINUS = 'M5 12H19';
const PLUS = 'M5 12H19M12 5V19';

// Surah title frame laid out like the Madinah Mushaf: one line high and as wide as the text, with
// arabesque at both ends, a round medallion on each side and a wide plaque for the name.
function titleOrnament(w, h) {
  const n = function (v) { return Math.round(v * 100) / 100; };
  const cx = w / 2, cy = h / 2;
  const parts = []; // [path, fill, stroke width, stroke colour]
  const rect = function (i) { return 'M' + n(i) + ' ' + n(i) + 'H' + n(w - i) + 'V' + n(h - i) + 'H' + n(i) + 'Z'; };
  const circle = function (x, y, q) { return 'M' + n(x - q) + ' ' + n(y) + 'A' + n(q) + ' ' + n(q) + ' 0 1 0 ' + n(x + q) + ' ' + n(y) + 'A' + n(q) + ' ' + n(q) + ' 0 1 0 ' + n(x - q) + ' ' + n(y) + 'Z'; };
  const leaf = function (x, y, a, len, wide) {
    const c = Math.cos(a), s = Math.sin(a);
    const pt = function (u, v) { return n(x + u * c - v * s) + ' ' + n(y + u * s + v * c); };
    return 'M' + n(x) + ' ' + n(y) + 'C' + pt(len * 0.3, wide) + ' ' + pt(len * 0.7, wide * 0.8) + ' ' + pt(len, 0) + 'C' + pt(len * 0.7, -wide * 0.8) + ' ' + pt(len * 0.3, -wide) + ' ' + n(x) + ' ' + n(y) + 'Z';
  };
  parts.push([rect(0.75), 'bg', 1.5, 'pri']);
  parts.push([rect(3.5), 'pri', 0, 'pri']);
  const half = 86, tip = 95, medal = 112, q = 13.5;
  [-1, 1].forEach(function (side) {
    const X = function (v) { return cx + side * v; };
    const from = medal + q + 2, to = w / 2 - 5, mid = (from + to) / 2, dx = (to - from) / 4;
    // Four curling vines around a flower.
    let vines = '', leaves = '';
    [-1, 1].forEach(function (sx) {
      [-1, 1].forEach(function (sy) {
        let x = mid + sx * 1.5;
        const y = cy + sy * 8;
        vines += 'M' + n(X(x)) + ' ' + n(cy) + 'L' + n(X(x)) + ' ' + n(y);
        let dir = sx, up = sy;
        [dx * 0.92, dx * 0.62, dx * 0.36].forEach(function (rad) {
          const x1 = x + dir * 2 * rad;
          vines += 'A' + n(rad) + ' ' + n(rad) + ' 0 0 ' + (dir * up * side > 0 ? 0 : 1) + ' ' + n(X(x1)) + ' ' + n(y);
          x = x1; dir = -dir; up = -up;
        });
        const a = function (deg) { const t = deg * Math.PI / 180; return Math.atan2(sy * Math.sin(t), side * sx * Math.cos(t)); };
        leaves += leaf(X(mid + sx * dx * 1.9), cy + sy * 5, a(-60), 6.5, 2);
        leaves += leaf(X(mid + sx * dx * 1.75), cy + sy * 12.5, a(35), 5.5, 1.8);
        leaves += leaf(X(mid + sx * 2.5), cy + sy * 13, a(125), 4.5, 1.6);
      });
      leaves += leaf(X(mid + sx * 5), cy, side * sx > 0 ? 0 : Math.PI, dx * 2 - 6, 2.2);
    });
    let flower = '';
    for (let k = 0; k < 8; k++) flower += leaf(X(mid), cy, (k + 0.5) * Math.PI / 4, 7, 2.1);
    parts.push([vines, null, 1.1, 'bg']);
    parts.push([leaves, 'bg', 0, 'bg']);
    parts.push([circle(X(mid), cy, 7.6), 'pri', 0, 'pri']);
    parts.push([flower, 'bg', 0, 'bg']);
    parts.push([circle(X(medal), cy, q + 1.6), 'bg', 0, 'bg']);
    parts.push([circle(X(medal), cy, q), 'bg', 1, 'pri']);
    parts.push([circle(X(medal), cy, q - 2.5), null, 0.5, 'pri']);
  });
  // The plaque: straight top and bottom, stepped shoulders and rounded ends.
  const plaque = function (i) {
    const t = 3.5 + i, b = h - 3.5 - i, a = half - i, e = tip - i;
    const end = function (sd, down) {
      const y0 = down ? t : b, y1 = down ? b : t, z = down ? 1 : -1;
      return 'C' + n(cx + sd * a) + ' ' + n(y0 + z * 5) + ' ' + n(cx + sd * (a + 4)) + ' ' + n(y0 + z * 7) + ' ' + n(cx + sd * e) + ' ' + n(y0 + z * 8) +
        'V' + n(y1 - z * 8) + 'C' + n(cx + sd * (a + 4)) + ' ' + n(y1 - z * 7) + ' ' + n(cx + sd * a) + ' ' + n(y1 - z * 5) + ' ' + n(cx + sd * (a - 3)) + ' ' + n(y1);
    };
    return 'M' + n(cx - a + 3) + ' ' + n(t) + 'H' + n(cx + a - 3) + end(1, true) + 'H' + n(cx - a + 3) + end(-1, false) + 'Z';
  };
  parts.push([plaque(0), 'bg', 0, 'bg']);
  parts.push([plaque(1.8), null, 1, 'pri']);
  const art = figma.createNodeFromSvg('<svg width="' + w + '" height="' + h + '" viewBox="0 0 ' + w + ' ' + h + '" fill="none" xmlns="http://www.w3.org/2000/svg">' +
    parts.map(function (x) {
      return '<path d="' + x[0] + '" fill="' + (x[1] ? '#000000' : 'none') + '"' + (x[2] ? ' stroke="#000000" stroke-width="' + x[2] + '"' : '') + '/>';
    }).join('') + '</svg>');
  art.name = 'ornament';
  art.fills = [];
  const vectors = art.findAll(function (v) { return v.type === 'VECTOR'; });
  if (vectors.length !== parts.length) throw new Error('the title ornament was not imported as expected');
  vectors.forEach(function (v, i) {
    v.fills = parts[i][1] ? [paint(parts[i][1])] : [];
    v.strokes = parts[i][2] ? [paint(parts[i][3])] : [];
  });
  return art;
}

async function medallion(number, size, style) {
  const f = box('H', { name: 'number', w: size, h: size, just: 'CENTER' }, [await text(number, style, 'heading', 'CENTER', 'num')]);
  const s = starShape(size, 'pri');
  f.insertChild(0, s);
  s.layoutPositioning = 'ABSOLUTE';
  s.x = 0;
  s.y = (size - s.height) / 2;
  return f;
}

async function circle(size, bg, child) {
  return box('H', { name: 'circle', w: size, h: size, r: 99, fill: bg, just: 'CENTER' }, [child]);
}

function block(w, h, r) { return box('H', { name: 'skeleton', w: w, h: h, r: r || 8, fill: 'sec' }, []); }

// Instance of one of the design system's own components.
async function ds(setId, match, props, iconColor) {
  const set = await figma.getNodeByIdAsync(setId);
  if (!set || set.type !== 'COMPONENT_SET') throw new Error('Design system component ' + setId + ' was not found.');
  const variant = set.children.find(function (c) {
    const parts = c.name.split(', ');
    return match.every(function (m) { return parts.indexOf(m) >= 0; });
  });
  if (!variant) throw new Error('Variant ' + match.join(', ') + ' of ' + set.name + ' was not found.');
  const i = variant.createInstance();
  for (const t of i.findAll(function (n) { return n.type === 'TEXT'; })) {
    if (t.fontName !== figma.mixed && uiFont.native) {
      await figma.loadFontAsync(t.fontName);
    } else {
      const strong = t.fontName !== figma.mixed && /bold/i.test(t.fontName.style);
      t.fontName = { family: uiFont.family, style: strong ? uiFont.strong : uiFont.regular };
    }
  }
  i.setProperties(props);
  if (iconColor) for (const n of i.findAll(function (x) { return x.type === 'INSTANCE'; })) recolor(n, iconColor);
  return i;
}

async function button(label, type, size, iconName) {
  const props = { 'Button Text#40:8': label, '--> Leading Icon#50:49': !!iconName, '--> Trailing Icon#50:147': false };
  if (iconName) props['LeadingIcon#50:0'] = ICON[iconName];
  const b = await ds('40:74883', ['Type=' + type, 'Size=' + size, 'State=Default'], props, iconName ? (type === 'Primary' ? 'white' : 'heading') : null);
  b.name = 'Button';
  return b;
}

async function searchField(value, state, clear) {
  const i = await ds('64:3759', ['State=' + state], {
    '--> HelperIcon#64:16': false, '--> TrailingIcon#64:17': !!clear, 'Trailing Icon#64:23': ICON.close,
    '--> Optional#64:19': false, '--> LeadingIcon#64:21': true, 'Leading Icon#64:26': ICON.search,
    'HelperText#64:27': false, 'Required#64:28': false, '--> Title#64:29': false, 'Phone#64:30': false,
    'Text#64:25': value
  }, 'muted');
  i.name = 'Search field';
  i.resize(INNER, i.height);
  return i;
}

async function progress(variant) {
  const i = await ds('80:107', ['Progress=' + variant], { '--> Text#80:4': false, '--> HelperText#80:5': false });
  for (const t of i.findAll(function (n) { return n.type === 'TEXT'; })) t.visible = false;
  for (const f of i.findAll(function (n) { return n.type === 'FRAME'; })) {
    if (f.children.length && f.children.every(function (c) { return !c.visible; })) f.visible = false;
  }
  i.name = 'Progress';
  return i;
}

// ---------- reusable Quran components ----------

function own(node, x, y) {
  if (node.parent !== page) page.appendChild(node);
  node.x = x;
  node.y = y;
  node.setPluginData(TAG, '1');
  made.push(node);
  return node;
}
function component(frame, name, description) {
  finish(frame);
  const c = figma.createComponentFromNode(frame);
  c.name = name;
  c.description = description || '';
  return c;
}
function variants(list, name, description, x, y) {
  const s = figma.combineAsVariants(list, page);
  s.name = name;
  s.description = description;
  s.layoutMode = 'VERTICAL';
  s.primaryAxisSizingMode = 'AUTO';
  s.counterAxisSizingMode = 'AUTO';
  s.itemSpacing = 24;
  s.paddingTop = s.paddingBottom = s.paddingLeft = s.paddingRight = 24;
  s.fills = [paint('overlay')];
  return own(s, x, y);
}
// Exposes text layers as editable component properties: { layerName: 'Label' }
function textProps(owner, map) {
  const keys = {};
  const comps = owner.type === 'COMPONENT_SET' ? owner.children : [owner];
  for (const layer of Object.keys(map)) {
    let key = null;
    for (const c of comps) {
      const t = c.findOne(function (n) { return n.type === 'TEXT' && n.name === layer; });
      if (!t) continue;
      if (!key) key = owner.addComponentProperty(map[layer], 'TEXT', t.characters);
      t.componentPropertyReferences = { characters: key };
    }
    keys[layer] = key;
  }
  return keys;
}
function use(def, values, variant) {
  const main = variant ? def.node.children.find(function (c) { return c.name === variant; }) : def.node;
  const i = main.createInstance();
  const props = {};
  for (const k of Object.keys(values || {})) props[def.keys[k]] = values[k];
  if (Object.keys(props).length) i.setProperties(props);
  return i;
}

const Q = {};

async function makeComponents(y) {
  step = 'building the status and app bars';
  const status = component(box('H', { w: W, h: 40, p: [0, 24, 0, 24], just: 'SPACE_BETWEEN' }, [
    await text('٩:٤١', 'smb', 'heading'),
    box('H', { gap: 4, name: 'signals' }, [await icon('battery', 'heading', 20), await icon('wifi', 'heading', 20), await icon('signal', 'heading', 20)])
  ]), 'Quran/Status Bar', 'Phone status bar.');
  Q.status = { node: own(status, 0, y), keys: {} };

  const bar = async function (type, right, title) {
    const kids = [await icon(right, 'heading'), fill(await text(title, 'lgb', 'heading', 'RIGHT', 'title'))];
    if (type === 'Reader') kids.push(await icon('textSize', 'heading'));
    if (type !== 'Plain') kids.push(await icon('search', 'heading'));
    return component(box('H', { w: W, h: 56, p: [8, 16, 8, 16], gap: 12 }, kids), 'Type=' + type);
  };
  const bars = variants([await bar('Home', 'menu', 'القرآن الكريم'), await bar('Back', 'back', 'سورة الملك'), await bar('Plain', 'back', 'البحث'), await bar('Reader', 'back', 'سورة الملك')],
    'Quran/App Bar', 'Top bar. Home opens the menu, Back returns to the previous screen, Plain is Back without search, Reader adds the text size button.', 0, y + 100);
  Q.bar = { node: bars, keys: textProps(bars, { title: 'Title' }) };

  step = 'building the surah row';
  const row = component(box('H', { w: INNER, p: [12, 0, 12, 0], gap: 12 }, [
    await medallion('٦٧', 44, 'xs'),
    fill(box('V', { gap: 4, name: 'labels' }, [fill(await text('سورة الملك', 'mdb', 'heading', 'RIGHT', 'name')), fill(await text('مكية • ٣٠ آية', 'sm', 'muted', 'RIGHT', 'meta'))])),
    await icon('caret', 'muted', 20)
  ]), 'Quran/Surah Row', 'One surah in a list.');
  row.strokes = [paint('line')];
  row.strokeAlign = 'INSIDE';
  row.strokeTopWeight = row.strokeLeftWeight = row.strokeRightWeight = 0;
  row.strokeBottomWeight = 1;
  own(row, 520, y);
  Q.row = { node: row, keys: textProps(row, { name: 'Name', meta: 'Details', num: 'Number' }) };

  step = 'building the ayah card';
  const card = async function (state, size) {
    const on = state === 'Playing';
    return component(box('V', { w: INNER, p: [16, 16, 16, 16], gap: 8, r: 16, fill: on ? 'priBg' : 'bg', stroke: on ? 'pri' : 'line' }, [
      fill(box('H', { name: 'actions', gap: 16 }, [
        await medallion('١', 40, 'xs'), fill(await text(on ? 'يُتلى الآن' : ' ', 'sm', 'pri', 'RIGHT', 'status')),
        await icon(on ? 'pause' : 'play', 'pri'), await icon('bookmark', 'muted'), await icon('share', 'muted')
      ])),
      fill(await text(AYAH.sharh6, size === 'Small' ? 'ayahSmall' : size === 'Large' ? 'ayahLarge' : 'ayah', 'heading', 'RIGHT', 'ayah'))
    ]), 'State=' + state + ', Text=' + size);
  };
  const cards = variants([
    await card('Default', 'Medium'), await card('Playing', 'Medium'), await card('Default', 'Small'),
    await card('Playing', 'Small'), await card('Default', 'Large'), await card('Playing', 'Large')
  ], 'Quran/Ayah Card', 'One ayah with play, bookmark and share. Playing marks the ayah being recited. Text follows the chosen text size.', 960, y);
  Q.ayah = { node: cards, keys: textProps(cards, { ayah: 'Ayah', num: 'Number' }) };

  step = 'building the bookmark card';
  const saved = component(box('V', { w: INNER, p: [16, 16, 16, 16], gap: 8, r: 16, fill: 'bg', stroke: 'line' }, [
    fill(box('H', { gap: 8, name: 'head' }, [fill(await text('سورة الشرح • الآية ٦', 'smb', 'pri', 'RIGHT', 'ref')), await icon('bookmark', 'pri')])),
    fill(await text(AYAH.sharh6, 'ayah', 'heading', 'RIGHT', 'ayah'))
  ]), 'Quran/Bookmark Card', 'A saved ayah.');
  own(saved, 520, y + 140);
  Q.saved = { node: saved, keys: textProps(saved, { ref: 'Reference', ayah: 'Ayah' }) };

  step = 'building the menu items';
  const item = async function (type, iconName, label, value) {
    return component(box('H', { w: 264, h: 56, gap: 12 }, [
      await icon(iconName, 'heading'), fill(await text(label, 'md', 'heading', 'RIGHT', 'label')), await text(value, 'sm', 'muted', 'LEFT', 'value')
    ]), 'Item=' + type);
  };
  const items = variants([
    await item('Home', 'home', 'الرئيسية', ' '), await item('Mushaf', 'mushaf', 'المصحف', '٦٠٤ صفحات'), await item('Bookmarks', 'bookmarks', 'العلامات المرجعية', '٣'),
    await item('Language', 'translate', 'اللغة والأرقام', 'العربية'), await item('Reciter', 'reciter', 'القارئ', 'مشاري العفاسي'), await item('Riwaya', 'riwaya', 'الرواية', 'حفص'), await item('Text size', 'textSize', 'حجم الخط', 'متوسط'), await item('Theme', 'moon', 'المظهر', 'فاتح'), await item('About', 'info', 'عن التطبيق', ' ')
  ], 'Quran/Menu Item', 'Entries of the side menu.', 1460, y);
  Q.item = { node: items, keys: {} };

  step = 'building the reciter row';
  const reciter = async function (state) {
    const on = state === 'Selected';
    return component(box('H', { w: INNER, p: [12, 16, 12, 16], gap: 12, r: 16, fill: on ? 'priBg' : 'bg', stroke: on ? 'pri' : 'line' }, [
      await circle(44, on ? 'pri' : 'sec', await text('م', 'mdb', on ? 'white' : 'heading', 'CENTER', 'initial')),
      fill(box('V', { gap: 4, name: 'labels' }, [fill(await text('مشاري راشد العفاسي', 'mdb', 'heading', 'RIGHT', 'name')), fill(await text('حفص عن عاصم', 'sm', 'muted', 'RIGHT', 'detail'))])),
      await icon('play', on ? 'pri' : 'muted')
    ].concat(on ? [await icon('check', 'pri')] : [])), 'State=' + state);
  };
  const reciters = variants([await reciter('Default'), await reciter('Selected')], 'Quran/Reciter Row', 'One reciter. Play previews the voice, tapping the row selects it.', 1860, y);
  Q.reciter = { node: reciters, keys: textProps(reciters, { name: 'Name', detail: 'Riwaya', initial: 'Initial' }) };

  step = 'building the riwaya card';
  const riwaya = async function (state) {
    const on = state === 'Selected';
    return component(box('V', { w: INNER, p: [16, 16, 16, 16], gap: 8, r: 16, fill: on ? 'priBg' : 'bg', stroke: on ? 'pri' : 'line' }, [
      fill(box('H', { gap: 12, name: 'head' }, [fill(await text('حفص عن عاصم', 'mdb', 'heading', 'RIGHT', 'name'))].concat(on ? [await icon('check', 'pri')] : []))),
      fill(await text(COMPARE.hafs, 'ayah', 'heading', 'CENTER', 'sample')),
      fill(await text('٦ قرّاء', 'sm', 'muted', 'RIGHT', 'detail'))
    ]), 'State=' + state);
  };
  const riwayas = variants([await riwaya('Default'), await riwaya('Selected')], 'Quran/Riwaya Card', 'A riwaya with a sample ayah, so the difference is visible before choosing.', 1860, y + 260);
  Q.riwaya = { node: riwayas, keys: textProps(riwayas, { name: 'Name', sample: 'Sample ayah', detail: 'Details' }) };

  step = 'building the surah title';
  const titleFrame = box('H', { w: PAGE_W, h: 44, p: [0, 0, 8, 0], just: 'CENTER' }, [await text(SURAH_TITLE, 'surahTitle', 'heading', 'CENTER', 'title')]);
  const ornament = titleOrnament(PAGE_W, 44);
  titleFrame.insertChild(0, ornament);
  ornament.layoutPositioning = 'ABSOLUTE';
  ornament.x = 0;
  ornament.y = 0;
  const title = component(titleFrame, 'Quran/Surah Title', 'Ornamental title shown where a surah starts in the Mushaf.');
  own(title, 520, y + 700);
  Q.title = { node: title, keys: textProps(title, { title: 'Surah' }) };

  step = 'building the Mushaf pages';
  // One row per printed line; the words are spread so both edges line up, as in print.
  const mushafLine = async function (words, number) {
    const kids = [];
    for (const w of words) kids.push(await text(w, 'mushaf', 'heading', 'CENTER'));
    return box('H', { name: 'line ' + number, w: PAGE_W, h: LINE_H, just: 'SPACE_BETWEEN' }, kids);
  };
  const mushafSheet = async function (name, lines, o) {
    const rows = [];
    for (let i = 0; i < 15; i++) {
      if (lines[i]) rows.push(await mushafLine(lines[i].split(' '), i + 1));
      else if (!lines[i + 1]) rows.push(use(Q.title, { title: o.title }));
      else rows.push(box('H', { name: 'line ' + (i + 1), w: PAGE_W, h: LINE_H, just: 'CENTER' }, [await text(o.bismillah, 'bismillah', 'heading', 'CENTER', 'bismillah')]));
    }
    const rule = function () { return fill(box('H', { name: 'rule', h: 1, w: 40, fill: 'line' }, [])); };
    const c = component(box('V', { name: 'Page', w: W, p: [8, 14, 8, 14], gap: 4, fill: 'bg', al: 'CENTER' }, [
      fill(box('H', { name: 'Page header', just: 'SPACE_BETWEEN' }, [await text(o.surah, 'xs', 'muted'), await text('الجزء التاسع والعشرون', 'xs', 'muted', 'LEFT')])),
      box('V', { name: 'Lines', al: 'CENTER' }, rows),
      fill(box('H', { name: 'Page footer', gap: 12 }, [rule(), await text(o.number, 'xs', 'heading', 'CENTER', 'page'), rule()]))
    ]), name, 'Same 15 lines and line breaks as the printed Mushaf. Pages are stacked vertically.');
    return own(c, 2040 + o.at * (W + 80), y);
  };
  Q.pages = {
    562: { node: await mushafSheet('Quran/Mushaf Page/Hafs 562', HAFS_PAGES[562], { at: 0, number: '٥٦٢', surah: 'سورة الملك', title: SURAH_TITLE, bismillah: BISMILLAH }), keys: {} },
    563: { node: await mushafSheet('Quran/Mushaf Page/Hafs 563', HAFS_PAGES[563], { at: 1, number: '٥٦٣', surah: 'سورة الملك' }), keys: {} },
    564: { node: await mushafSheet('Quran/Mushaf Page/Hafs 564', HAFS_PAGES[564], { at: 2, number: '٥٦٤', surah: 'سورة القلم', title: 'سُورَةُ القَلَمِ', bismillah: BISMILLAH }), keys: {} },
    warsh: { node: await mushafSheet('Quran/Mushaf Page/Warsh 562', WARSH_562, { at: 3, number: '٥٦٢', surah: 'سورة الملك', title: SURAH_TITLE, bismillah: BISMILLAH_WARSH }), keys: {} }
  };

  step = 'building the tabs';
  const oneTab = async function (state) {
    const on = state === 'Active';
    const label = box('V', { name: 'content', w: 130, h: 48, just: 'CENTER', al: 'CENTER' }, [await text('تبويب', on ? 'smb' : 'sm', on ? 'pri' : 'body', 'CENTER', 'label')]);
    label.strokes = [paint(on ? 'pri' : 'line')];
    label.strokeAlign = 'INSIDE';
    label.strokeTopWeight = label.strokeLeftWeight = label.strokeRightWeight = 0;
    label.strokeBottomWeight = on ? 2 : 1;
    return component(label, 'State=' + state);
  };
  const tabs = variants([await oneTab('Active'), await oneTab('Normal')], 'Quran/Tab', 'Equal-width tab with a centred label. Sits directly under the app bar.', 1460, y + 860);
  Q.tab = { node: tabs, keys: textProps(tabs, { label: 'Label' }) };

  step = 'building the text size slider';
  const slider = function (name, stop) {
    const w = 240, h = 28, gap = (w - h) / 4;
    const f = box('H', { w: w, h: h }, []);
    const put = function (node, x) { f.appendChild(node); node.layoutPositioning = 'ABSOLUTE'; node.x = x; node.y = (h - node.height) / 2; };
    const thumbX = w - h - stop * gap; // right to left: the smallest size is on the right
    put(box('H', { name: 'track', w: w, h: 4, r: 99, fill: 'line' }, []), 0);
    put(box('H', { name: 'filled', w: w - thumbX - h / 2, h: 4, r: 99, fill: 'pri' }, []), thumbX + h / 2);
    for (let i = 0; i < 5; i++) put(box('H', { name: 'stop', w: 8, h: 8, r: 99, fill: i <= stop ? 'pri' : 'muted' }, []), w - h / 2 - i * gap - 4);
    put(box('H', { name: 'thumb', w: h, h: h, r: 99, fill: 'pri', just: 'CENTER' }, [box('H', { name: 'dot', w: 12, h: 12, r: 99, fill: 'white' }, [])]), thumbX);
    return component(f, 'Size=' + name);
  };
  const sliders = variants([slider('Small', 0), slider('Medium', 2), slider('Large', 4)], 'Quran/Text Size Slider', 'Five text sizes. The smallest is on the right.', 1460, y + 640);
  Q.slider = { node: sliders, keys: {} };

  step = 'building the Mushaf toolbar';
  const tool = async function (name, label) {
    return fill(box('V', { gap: 4, name: label, al: 'CENTER' }, [await icon(name, 'heading'), await text(label, 'xs', 'body', 'CENTER')]));
  };
  const tools = component(box('H', { w: W, p: [12, 16, 16, 16], fill: 'bg', stroke: 'line' }, [
    await tool('list', 'الفهرس'), await tool('textSize', 'حجم الخط'), fill(box('V', { gap: 4, name: 'تمرير تلقائي', al: 'CENTER' }, [lineIcon('scroll-down', SCROLL_DOWN, 'heading'), await text('تمرير تلقائي', 'xs', 'body', 'CENTER')])),
    await tool('play', 'استماع'), await tool('bookmark', 'علامة')
  ]), 'Quran/Mushaf Toolbar', 'Shown with the top bar when the reader taps the page.');
  own(tools, 520, y + 560);
  Q.tools = { node: tools, keys: {} };

  step = 'building the mini player';
  const mini = component(box('V', { w: W, p: [16, 16, 24, 16], gap: 12, fill: 'bg', al: 'CENTER' }, [
    await progress('40'),
    fill(box('H', { gap: 16, name: 'controls' }, [
      fill(box('V', { gap: 4, name: 'labels' }, [fill(await text('سورة الملك • الآية ٢', 'smb', 'heading', 'RIGHT', 'title')), fill(await text('مشاري راشد العفاسي', 'xs', 'muted', 'RIGHT', 'reciter'))])),
      await icon('toRight', 'heading'), await circle(48, 'pri', await icon('pause', 'white')), await icon('toLeft', 'heading')
    ]))
  ]), 'Quran/Mini Player', 'Playback bar shown while an ayah is recited.');
  const shadow = (await figma.getLocalEffectStylesAsync()).find(function (e) { return e.name === 'lg'; });
  if (shadow) await mini.setEffectStyleIdAsync(shadow.id);
  own(mini, 520, y + 380);
  Q.mini = { node: mini, keys: textProps(mini, { title: 'Title', reciter: 'Reciter' }) };

  step = 'building the auto scroll controls';
  const scrollBar = async function (state) {
    const on = state === 'Playing';
    const f = box('H', { w: INNER, h: 64, p: [8, 12, 8, 12], gap: 12, r: 16, fill: 'bg', stroke: 'line' }, [
      await circle(48, 'pri', await icon(on ? 'pause' : 'play', 'white')),
      fill(box('V', { name: 'labels' }, [fill(await text(on ? 'تمرير تلقائي' : 'التمرير متوقف', 'smb', 'heading', 'RIGHT', 'status')), fill(await text('حوالي دقيقتين للصفحة', 'xs', 'muted', 'RIGHT', 'pace'))])),
      box('H', { name: 'Speed', gap: 4 }, [
        await circle(32, 'sec', lineIcon('plus', PLUS, 'heading', 16)),
        box('H', { name: 'value', w: 40, h: 32, just: 'CENTER' }, [await text('١×', 'mdb', 'pri', 'CENTER', 'speed')]),
        await circle(32, 'sec', lineIcon('minus', MINUS, 'heading', 16))
      ]),
      await icon('close', 'muted')
    ]);
    const c = component(f, 'State=' + state);
    if (shadow) await c.setEffectStyleIdAsync(shadow.id);
    return c;
  };
  const bars2 = variants([await scrollBar('Playing'), await scrollBar('Paused')], 'Quran/Auto Scroll Bar', 'Floats over the Mushaf while it scrolls by itself. Minus and plus step through the five speeds; tapping the speed opens the speed sheet.', 1000, y + 700);
  Q.scrollBar = { node: bars2, keys: textProps(bars2, { status: 'Status', pace: 'Pace', speed: 'Speed' }) };
  const chip = async function (state) {
    const on = state === 'Selected';
    return component(box('H', { w: 64, h: 48, r: 12, fill: on ? 'pri' : 'sec', just: 'CENTER' }, [await text('١×', 'mdb', on ? 'white' : 'body', 'CENTER', 'speed')]), 'State=' + state);
  };
  const chips = variants([await chip('Selected'), await chip('Default')], 'Quran/Speed Chip', 'One of the five auto scroll speeds.', 1460, y + 1080);
  Q.chip = { node: chips, keys: textProps(chips, { speed: 'Speed' }) };
}

// ---------- screens ----------

function screen(kids) {
  return box('V', { name: 'Screen', w: W, h: H, fill: 'bg', clip: true, al: 'CENTER' }, kids);
}
function body(kids, o) {
  o = o || {};
  const c = fill(stretch(box('V', { name: 'Content', p: [16, 16, 16, 16], gap: o.gap === undefined ? 16 : o.gap, clip: true, just: o.just, al: o.al }, kids)));
  if (!o.just) c.overflowDirection = 'VERTICAL';
  return c;
}
function appBar(type, title) { return use(Q.bar, { title: title }, 'Type=' + type); }
function surah(num, name, meta) { return fill(use(Q.row, { num: num, name: name, meta: meta })); }
function ayahCard(num, value, playing, size) { return fill(use(Q.ayah, { num: num, ayah: value }, 'State=' + (playing ? 'Playing' : 'Default') + ', Text=' + (size || 'Medium'))); }

async function sectionTitle(title, note) {
  return fill(box('H', { name: 'Section title', just: 'SPACE_BETWEEN' }, [await text(title, 'mdb', 'heading'), await text(note, 'sm', 'muted', 'LEFT')]));
}
async function emptyState(iconName, title, message, action, type) {
  return body([
    await circle(96, 'priBg', await icon(iconName, 'pri', 40)),
    fill(await text(title, 'lgb', 'heading', 'CENTER')),
    fill(await text(message, 'md', 'muted', 'CENTER')),
    await button(action, type, 'lg')
  ], { just: 'CENTER', al: 'CENTER' });
}

// ---------- top of the home screen ----------

function setSpacing(node, gap, pad) {
  const values = { itemSpacing: gap, paddingTop: pad[0], paddingRight: pad[1], paddingBottom: pad[2], paddingLeft: pad[3] };
  for (const k of Object.keys(values)) {
    node[k] = values[k];
    node.setBoundVariable(k, SPACE[values[k]] ? vars[SPACE[values[k]]] : null);
  }
}

// Last read: the surah with its number, then the way back in and how far along the reader is.
async function lastReadParts() {
  const w = 152, done = Math.round(w * 3 / 30);
  const bar = box('H', { name: 'Progress', w: w, h: 4 }, []);
  const put = function (name, width, opacity) {
    const n = box('H', { name: name, w: width, h: 4, r: 99, fill: 'white' }, []);
    n.opacity = opacity;
    bar.appendChild(n);
    n.layoutPositioning = 'ABSOLUTE';
    n.x = w - width;
    n.y = 0;
  };
  put('track', w, 0.35);
  put('read', done, 1);
  return {
    top: fill(box('H', { name: 'Surah', gap: 16 }, [
      fill(box('V', { name: 'labels', gap: 4 }, [
        box('H', { gap: 8, name: 'label' }, [await icon('book', 'white', 20), await text('آخر قراءة', 'sm', 'white')]),
        await text('سورة الملك', 'h5', 'white')
      ])),
      await numberStar()
    ])),
    progress: box('V', { name: 'Reading progress', w: w, gap: 8 }, [await text('الآية ٣ من ٣٠', 'sm', 'white'), bar])
  };
}
function fillLastRead(card, resume, parts) {
  const row = fill(box('H', { name: 'Continue', gap: 16 }, [fill(resume), parts.progress]));
  card.appendChild(parts.top);
  card.appendChild(row);
  setSpacing(card, 16, [16, 16, 16, 16]);
  card.clipsContent = true;
  starRipple(card);
}

// An open Mushaf: two decorated pages, like the opening pages of a printed one.
function openMushaf() {
  const parts = [];
  const add = function (d, color, stroke, opacity) { parts.push({ d: d, color: color, stroke: stroke, opacity: opacity || 1 }); };
  const bar = function (x, y, w, h) { return 'M' + x + ' ' + y + 'H' + (x + w) + 'V' + (y + h) + 'H' + x + 'Z'; };
  add('M4 14C24 4 52 4 70 13C88 4 116 4 136 14V120H4Z', 'pri', 0, 0.25);
  [[8, 'M8 10C28 1 54 2 70 11V120H8Z'], [70, 'M132 10C112 1 86 2 70 11V120H132Z']].forEach(function (p) { add(p[1], 'bg', 0); add(p[1], 'pri', 1.5); });
  const star = function (cx, cy, r) {
    let d = '';
    for (let i = 0; i < 16; i++) {
      const q = i % 2 ? r * 0.765 : r, t = i * Math.PI / 8;
      d += (i ? 'L' : 'M') + (cx + q * Math.sin(t)).toFixed(2) + ' ' + (cy - q * Math.cos(t)).toFixed(2);
    }
    return d + 'Z';
  };
  [16, 78].forEach(function (x) {
    const cx = x + 23, cy = 66;
    add(bar(x, 19, 46, 101), 'pri', 1.5);
    add(bar(x + 3, 22, 40, 98), 'pri', 0, 0.12);
    add(bar(x + 3, 22, 40, 11), 'pri', 0);
    add(bar(x + 13, 26, 20, 3), 'bg', 0);
    add(star(cx, cy, 21), 'pri', 0);
    add(star(cx, cy, 18), 'bg', 0);
    [[-7, 14], [-2.5, 20], [2, 20], [6.5, 14]].forEach(function (l) { add(bar(cx - l[1] / 2, cy + l[0], l[1], 2), 'pri', 0, 0.5); });
    add(bar(x + 3, 99, 40, 11), 'pri', 0);
  });
  const art = figma.createNodeFromSvg('<svg width="140" height="120" viewBox="0 0 140 120" fill="none" xmlns="http://www.w3.org/2000/svg">' + parts.map(function (p) {
    return '<path d="' + p.d + '" fill="' + (p.stroke ? 'none' : '#000000') + '"' + (p.stroke ? ' stroke="#000000" stroke-width="' + p.stroke + '"' : '') + '/>';
  }).join('') + '</svg>');
  art.name = 'open Mushaf';
  art.fills = [];
  const vectors = art.findAll(function (v) { return v.type === 'VECTOR'; });
  if (vectors.length !== parts.length) { art.remove(); throw new Error('The Mushaf drawing was not imported correctly.'); }
  vectors.forEach(function (v, i) {
    v.fills = parts[i].stroke ? [] : [paint(parts[i].color)];
    v.strokes = parts[i].stroke ? [paint(parts[i].color)] : [];
    v.opacity = parts[i].opacity;
  });
  return art;
}
async function mushafCardParts() {
  return {
    labels: fill(box('V', { name: 'labels', gap: 4 }, [
      await text('المصحف الكامل', 'lgb', 'heading'), await text('٦٠٤ صفحات • ٣٠ جزءًا', 'sm', 'muted'),
      box('H', { name: 'Resume page', gap: 4, p: [12, 0, 0, 0] }, [await text('تابع من صفحة ٥٦٢', 'smb', 'pri'), await icon('caret', 'pri', 16)])
    ])),
    art: openMushaf()
  };
}
function fillMushafCard(card, parts) {
  card.appendChild(parts.labels);
  // The book rises from the bottom edge, on the left. The text keeps clear of it.
  setSpacing(card, 0, [16, 16, 16, 172]);
  card.clipsContent = true;
  card.appendChild(parts.art);
  parts.art.layoutPositioning = 'ABSOLUTE';
  parts.art.x = 16;
  parts.art.y = 16;
}

async function homeKids() {
  const hero = box('V', { name: 'Last read', r: 16, fill: 'pri', clip: true }, []);
  const mushaf = box('H', { name: 'Open Mushaf', r: 16, fill: 'priBg', clip: true }, []);
  fillLastRead(hero, await button('متابعة القراءة', 'Secondary', 'md'), await lastReadParts());
  fillMushafCard(mushaf, await mushafCardParts());
  return [
    use(Q.status), appBar('Home', 'القرآن الكريم'),
    body([
      fill(box('V', { gap: 4, name: 'Greeting' }, [await text('السلام عليكم', 'h5', 'heading'), await text('واصل القراءة من حيث توقفت', 'sm', 'muted')])),
      fill(hero),
      fill(mushaf),
      await sectionTitle('السور', '١١٤ سورة'),
      fill(box('V', { name: 'Surah list' }, [
        surah('١', 'سورة الفاتحة', 'مكية • ٧ آيات'), surah('٢', 'سورة البقرة', 'مدنية • ٢٨٦ آية'), surah('٣', 'سورة آل عمران', 'مدنية • ٢٠٠ آية'),
        surah('٤', 'سورة النساء', 'مدنية • ١٧٦ آية'), surah('٥', 'سورة المائدة', 'مدنية • ١٢٠ آية'), surah('٦', 'سورة الأنعام', 'مكية • ١٦٥ آية')
      ]))
    ])
  ];
}

async function numberStar() {
  const number = box('H', { name: 'number', w: 72, h: 72, just: 'CENTER' }, [await text('٦٧', 'lgb', 'white', 'CENTER', 'num')]);
  const star = starShape(72, 'white');
  number.insertChild(0, star);
  star.layoutPositioning = 'ABSOLUTE';
  star.x = 0;
  star.y = (72 - star.height) / 2;
  return number;
}

// Surah card: name and details on the right, the number in its star on the left.
async function surahCardTop() {
  const number = await numberStar();
  return fill(box('H', { name: 'Surah', gap: 16 }, [
    fill(box('V', { gap: 4, name: 'labels' }, [
      fill(await text('سورة الملك', 'name', 'white', 'RIGHT', 'name')),
      fill(await text('مكية • ٣٠ آية • الجزء ٢٩', 'sm', 'white', 'RIGHT', 'meta'))
    ])),
    number
  ]));
}
// Fainter copies of the star spread out from the number, behind the content.
function starRipple(card) {
  [[112, 0.28], [176, 0.16], [256, 0.09]].forEach(function (r) {
    const s = starShape(r[0], 'white');
    s.name = 'star ripple';
    s.opacity = r[1];
    card.insertChild(0, s);
    s.layoutPositioning = 'ABSOLUTE';
    s.x = 52 - s.width / 2;
    s.y = 52 - s.height / 2;
  });
}
// Stands above the first ayah, as in a printed Mushaf. Not shown for At-Tawbah, nor for
// Al-Fatihah, where it is the first ayah.
function basmala() { return text(AYAH.bismillah, 'ayah', 'heading', 'CENTER', 'Basmala'); }

async function surahBanner() {
  const card = fill(box('V', { name: 'Surah header', p: [16, 16, 16, 16], gap: 16, r: 16, fill: 'pri', clip: true }, [
    await surahCardTop(), fill(await button('تشغيل السورة', 'Secondary', 'md', 'play'))
  ]));
  starRipple(card);
  return [card, fill(await basmala())];
}

// Player, top to bottom: cover, title, current ayah, timeline, controls, listening tools.
async function playerCover() {
  const w = INNER, h = 184;
  const cover = box('H', { name: 'Cover', w: w, h: h, r: 20, fill: 'pri', clip: true, just: 'CENTER' }, [await text('الملك', 'name', 'white', 'CENTER', 'name')]);
  [[144, 1], [208, 0.28], [288, 0.16], [384, 0.09]].forEach(function (r) {
    const s = starShape(r[0], 'white');
    s.name = r[1] === 1 ? 'star' : 'star ripple';
    s.opacity = r[1];
    cover.insertChild(0, s);
    s.layoutPositioning = 'ABSOLUTE';
    s.x = (w - s.width) / 2;
    s.y = (h - s.height) / 2;
  });
  return cover;
}
// Runs from right to left, like the times under it.
function scrubber(part) {
  const f = box('H', { name: 'Scrubber', w: INNER, h: 16 }, []);
  const put = function (name, color, w, h, x) {
    const n = box('H', { name: name, w: w, h: h, r: 99, fill: color }, []);
    f.appendChild(n);
    n.layoutPositioning = 'ABSOLUTE';
    n.x = x;
    n.y = (16 - h) / 2;
  };
  const done = Math.round(INNER * part);
  put('track', 'line', INNER, 4, 0);
  put('played', 'pri', done, 4, INNER - done);
  put('thumb', 'pri', 16, 16, INNER - done - 8);
  return f;
}
function changeReciter(name, caret) { return box('H', { name: 'Change reciter', p: [8, 12, 8, 12], gap: 8, r: 99, fill: 'priBg' }, [name, caret]); }

// Everything is created before it is put together, so a failure leaves an existing screen as it was.
async function playerParts() {
  const tool = async function (label, top) {
    return fill(box('V', { name: label, gap: 4, al: 'CENTER' }, [top, await text(label, 'xs', 'muted', 'CENTER', 'label')]));
  };
  return {
    cover: await playerCover(),
    title: await text('سورة الملك', 'h5', 'heading'),
    save: await circle(48, 'sec', await icon('bookmark', 'heading')),
    ayah: fill(box('V', { name: 'Current ayah', gap: 4, al: 'CENTER' }, [
      await text('الآية ٢ من ٣٠', 'smb', 'pri', 'CENTER'), fill(await text(AYAH.m2, 'ayah', 'heading', 'CENTER', 'ayah'))
    ])),
    time: box('V', { name: 'Timeline', gap: 8, w: INNER }, [
      scrubber(0.4), fill(box('H', { just: 'SPACE_BETWEEN', name: 'times' }, [await text('٠:٠٦', 'xs', 'muted'), await text('٠:١٥', 'xs', 'muted')]))
    ]),
    toRight: await icon('toRight', 'heading', 32),
    toLeft: await icon('toLeft', 'heading', 32),
    tools: fill(box('H', { name: 'Listening tools' }, [
      await tool('السرعة', await text('١×', 'mdb', 'heading', 'CENTER')),
      await tool('تكرار الآية', await icon('repeat', 'heading')),
      await tool('مؤقت النوم', await icon('moon', 'heading'))
    ]))
  };
}
function playerKids(p, reciter, play) {
  return [
    p.cover,
    fill(box('H', { name: 'Now playing', gap: 16 }, [fill(box('V', { name: 'labels', gap: 8 }, [p.title, reciter])), p.save])),
    p.ayah, p.time,
    box('H', { gap: 40, name: 'Controls' }, [p.toRight, play, p.toLeft]),
    p.tools
  ];
}

async function playerScreen(playing) {
  const reciter = changeReciter(await text('مشاري راشد العفاسي', 'smb', 'pri'), await icon('down', 'pri', 16));
  const play = await circle(72, 'pri', await icon(playing ? 'pause' : 'play', 'white', 32));
  return screen([
    use(Q.status), appBar('Plain', 'التلاوة'),
    body(playerKids(await playerParts(), reciter, play), { gap: 16, al: 'CENTER', just: 'SPACE_BETWEEN' })
  ]);
}

function recent(label) {
  return (async function () {
    return fill(box('H', { gap: 12, p: [12, 0, 12, 0], name: 'Recent search' }, [await icon('clock', 'muted', 20), fill(await text(label, 'md', 'body'))]));
  })();
}

function surahAt(size) {
  return screen([use(Q.status), appBar('Reader', 'سورة الملك'), body([
    ayahCard('١', AYAH.m1, false, size), ayahCard('٢', AYAH.m2, false, size), ayahCard('٣', AYAH.m3, false, size)
  ])]);
}

// One framed Mushaf page. With large text the page scrolls instead of shrinking.
// Pages stacked one under the other. The frame scrolls vertically in Figma's prototype view.
function mushafScroll(keys, offset) {
  const pages = box('V', { name: 'Pages', w: W }, keys.map(function (k) { return use(Q.pages[k]); }));
  const view = fill(stretch(box('V', { name: 'Mushaf (scrolls vertically)', clip: true, al: 'CENTER' }, [pages])));
  if (offset !== undefined) {
    pages.layoutPositioning = 'ABSOLUTE';
    pages.x = 0;
    pages.y = -offset;
  } else {
    view.overflowDirection = 'VERTICAL';
  }
  return view;
}
// Text larger than the printed size cannot keep the printed lines, so it flows and scrolls.
async function mushafLarge() {
  const all = HAFS_PAGES[562].filter(function (l) { return l; }).join(' ').replace(/ \u06dd/g, '\u00a0\u06dd');
  const view = fill(stretch(box('V', { name: 'Mushaf (scrolls vertically)', p: [8, 14, 0, 14], gap: 8, clip: true, al: 'CENTER' }, [
    fill(box('H', { name: 'Page header', just: 'SPACE_BETWEEN' }, [await text('سورة الملك', 'xs', 'muted'), await text('الجزء التاسع والعشرون', 'xs', 'muted', 'LEFT')])),
    use(Q.title, { title: SURAH_TITLE }),
    fill(await text(BISMILLAH, 'mushafLarge', 'heading', 'CENTER', 'bismillah')),
    fill(await text(all, 'mushafLarge', 'heading', 'JUSTIFIED', 'ayahs'))
  ])));
  view.overflowDirection = 'VERTICAL';
  return view;
}
function over(s, node, x, y) {
  s.appendChild(node);
  node.layoutPositioning = 'ABSOLUTE';
  node.x = x;
  node.y = y;
  return node;
}
// The five auto scroll speeds: label, reading pace, and how far the prototype moves in one run.
// Figma allows 10 seconds per move, so the prototype runs four times faster than the real pace.
const SPEEDS = [
  { label: '٠٫٥×', name: '0.5x', pace: 'حوالي ٤ دقائق للصفحة', distance: 115 },
  { label: '٠٫٧٥×', name: '0.75x', pace: 'حوالي ٢:٤٠ د للصفحة', distance: 172 },
  { label: '١×', name: '1x', pace: 'حوالي دقيقتين للصفحة', distance: 230 },
  { label: '١٫٥×', name: '1.5x', pace: 'حوالي ٨٠ ثانية للصفحة', distance: 345 },
  { label: '٢×', name: '2x', pace: 'حوالي دقيقة للصفحة', distance: 460 }
];
function autoScroll(state, offset, speed) {
  const v = SPEEDS[speed === undefined ? 2 : speed];
  const s = screen([use(Q.status), mushafScroll([562, 563], offset)]);
  over(s, use(Q.scrollBar, { status: state === 'Playing' ? 'تمرير تلقائي' : 'التمرير متوقف', pace: v.pace, speed: v.label }, 'State=' + state), 16, H - 64 - 24);
  return s;
}
async function speedSheet(offset, speed) {
  const s = autoScroll('Paused', offset, speed);
  const scrim = over(s, box('H', { name: 'Scrim', w: W, h: H, fill: 'inverse' }, []), 0, 0);
  scrim.opacity = 0.5;
  const sheet = box('V', { name: 'Speed sheet', w: W, h: 296, fill: 'bg', p: [12, 16, 24, 16], gap: 16, al: 'CENTER' }, [
    box('H', { name: 'handle', w: 40, h: 4, r: 99, fill: 'line' }, []),
    fill(await text('سرعة التمرير', 'lgb', 'heading')),
    fill(box('V', { name: 'Speeds', gap: 8 }, [
      fill(box('H', { name: 'Chips', gap: 8 }, SPEEDS.map(function (v, i) { return fill(use(Q.chip, { speed: v.label }, 'State=' + (i === speed ? 'Selected' : 'Default'))); }))),
      fill(box('H', { name: 'Ends', just: 'SPACE_BETWEEN' }, [await text('أبطأ', 'xs', 'muted'), await text('أسرع', 'xs', 'muted', 'LEFT')]))
    ])),
    fill(await text(SPEEDS[speed].pace, 'sm', 'muted', 'CENTER', 'pace')),
    fill(await button('بدء التمرير', 'Primary', 'lg'))
  ]);
  sheet.topLeftRadius = sheet.topRightRadius = 20;
  over(s, sheet, 0, H - 296);
  return s;
}

async function textSizeSheet(s) {
  const scrim = box('H', { name: 'Scrim', w: W, h: H, fill: 'inverse' }, []);
  scrim.opacity = 0.5;
  const sheet = box('V', { name: 'Text size sheet', w: W, h: 352, fill: 'bg', p: [12, 16, 24, 16], gap: 16, al: 'CENTER' }, [
    box('H', { name: 'handle', w: 40, h: 4, r: 99, fill: 'line' }, []),
    fill(box('H', { name: 'Title', just: 'SPACE_BETWEEN' }, [await text('حجم الخط', 'lgb', 'heading'), await text('متوسط', 'sm', 'pri', 'LEFT')])),
    fill(box('V', { name: 'Preview', p: [16, 16, 16, 16], r: 16, fill: 'priBg', al: 'CENTER' }, [fill(await text(AYAH.sharh6, 'ayah', 'heading', 'CENTER', 'preview'))])),
    fill(box('H', { name: 'Slider', gap: 16, just: 'CENTER' }, [await text('أ', 'md', 'heading', 'CENTER', 'smaller'), use(Q.slider, null, 'Size=Medium'), await text('أ', 'h4', 'heading', 'CENTER', 'bigger')])),
    fill(await text('يُطبَّق على المصحف وصفحات السور', 'sm', 'muted', 'CENTER')),
    fill(box('H', { name: 'Actions', gap: 12 }, [fill(await button('تم', 'Primary', 'lg')), fill(await button('إعادة الضبط', 'Secondary', 'lg'))]))
  ]);
  sheet.topLeftRadius = sheet.topRightRadius = 20;
  s.appendChild(scrim);
  scrim.layoutPositioning = 'ABSOLUTE';
  scrim.x = 0;
  scrim.y = 0;
  s.appendChild(sheet);
  sheet.layoutPositioning = 'ABSOLUTE';
  sheet.x = 0;
  sheet.y = H - 352;
  return s;
}

function tabBar(name, labels, selected) {
  return fill(box('H', { name: name }, labels.map(function (label, i) {
    return fill(use(Q.tab, { label: label }, 'State=' + (i === selected ? 'Active' : 'Normal')));
  })));
}

async function reciterScreen(edition) {
  const label = edition === 'warsh' ? 'ورش عن نافع' : 'حفص عن عاصم';
  return screen([use(Q.status), appBar('Back', 'اختيار القارئ'), tabBar('Riwaya', ['حفص عن عاصم', 'ورش عن نافع'], edition === 'warsh' ? 1 : 0), body([
    fill(box('V', { name: 'Reciters', gap: 12 }, RECITERS[edition].map(function (x, i) {
      return fill(use(Q.reciter, { name: x[0], detail: label, initial: x[1] }, 'State=' + (i === 0 ? 'Selected' : 'Default')));
    })))
  ])]);
}
async function riwayaScreen(edition) {
  const option = function (key, name, count) {
    return fill(use(Q.riwaya, { name: name, sample: COMPARE[key], detail: count }, 'State=' + (key === edition ? 'Selected' : 'Default')));
  };
  return screen([use(Q.status), appBar('Plain', 'رواية المصحف'), body([
    fill(await text('اختر الرواية التي تقرأ بها. يتغيّر معها نص المصحف وترقيم الآيات وقائمة القرّاء.', 'md', 'muted')),
    option('hafs', 'حفص عن عاصم', '٦ قرّاء'), option('warsh', 'ورش عن نافع', '٣ قرّاء')
  ]), fill(box('V', { name: 'Actions', p: [16, 16, 40, 16] }, [fill(await button('حفظ', 'Primary', 'lg'))]))]);
}

const SCREENS = [
  ['01 Welcome', async function () {
    const art = box('H', { name: 'Artwork', w: 240, h: 240, just: 'CENTER' }, [logo(200)]);
    return screen([
      use(Q.status),
      body([art, fill(await text('القرآن الكريم', 'h4', 'heading', 'CENTER')), fill(await text('اقرأ القرآن الكريم، واستمع إلى التلاوة، واحفظ آياتك المفضلة في مكان واحد', 'md', 'muted', 'CENTER'))], { gap: 24, just: 'CENTER', al: 'CENTER' }),
      fill(box('V', { name: 'Actions', p: [16, 16, 40, 16] }, [fill(await button('ابدأ القراءة', 'Primary', 'lg'))]))
    ]);
  }],
  ['02 Home', async function () { return screen(await homeKids()); }],
  ['03 Home - loading', async function () {
    const rows = [];
    for (let i = 0; i < 6; i++) {
      rows.push(fill(box('H', { gap: 12, name: 'Row' }, [block(44, 44, 99), fill(box('V', { gap: 8, name: 'labels' }, [block(140, 16), block(90, 12)]))])));
    }
    return screen([use(Q.status), appBar('Home', 'القرآن الكريم'), body([block(180, 32), fill(block(INNER, 172, 16)), block(80, 24)].concat(rows))]);
  }],
  ['04 Home - offline', async function () {
    return screen([use(Q.status), appBar('Home', 'القرآن الكريم'),
      await emptyState('offline', 'لا يوجد اتصال بالإنترنت', 'تحقق من اتصالك بالشبكة ثم حاول مرة أخرى', 'إعادة المحاولة', 'Primary')]);
  }],
  ['05 Search', async function () {
    return screen([use(Q.status), appBar('Plain', 'البحث'), body([
      fill(await searchField('ابحث باسم السورة', 'Default', false)), await sectionTitle('عمليات البحث الأخيرة', 'مسح'),
      fill(box('V', { name: 'Recent searches' }, [await recent('الكهف'), await recent('الملك'), await recent('البقرة')]))
    ])]);
  }],
  ['06 Search - results', async function () {
    return screen([use(Q.status), appBar('Plain', 'البحث'), body([
      fill(await searchField('الأ', 'Active', true)), await sectionTitle('السور', '٧ نتائج'),
      fill(box('V', { name: 'Results' }, [
        surah('٦', 'سورة الأنعام', 'مكية • ١٦٥ آية'), surah('٧', 'سورة الأعراف', 'مكية • ٢٠٦ آيات'), surah('٨', 'سورة الأنفال', 'مدنية • ٧٥ آية'),
        surah('٢١', 'سورة الأنبياء', 'مكية • ١١٢ آية'), surah('٣٣', 'سورة الأحزاب', 'مدنية • ٧٣ آية'), surah('٤٦', 'سورة الأحقاف', 'مكية • ٣٥ آية'), surah('٨٧', 'سورة الأعلى', 'مكية • ١٩ آية')
      ]))
    ])]);
  }],
  ['07 Search - no results', async function () {
    return screen([use(Q.status), appBar('Plain', 'البحث'),
      fill(box('V', { name: 'Search', p: [16, 16, 0, 16] }, [fill(await searchField('الملكك', 'Active', true))])),
      await emptyState('search', 'لا توجد نتائج', 'تحقق من كتابة اسم السورة ثم حاول مرة أخرى', 'مسح البحث', 'Secondary')]);
  }],
  ['08 Surah', async function () {
    return screen([use(Q.status), appBar('Reader', 'سورة الملك'), body((await surahBanner()).concat([ayahCard('١', AYAH.m1), ayahCard('٢', AYAH.m2), ayahCard('٣', AYAH.m3)]))]);
  }],
  ['09 Surah - playing', async function () {
    return screen([use(Q.status), appBar('Reader', 'سورة الملك'), body([ayahCard('١', AYAH.m1), ayahCard('٢', AYAH.m2, true), ayahCard('٣', AYAH.m3)]), use(Q.mini)]);
  }],
  ['10 Player - playing', async function () { return playerScreen(true); }],
  ['11 Player - paused', async function () { return playerScreen(false); }],
  ['12 Bookmarks', async function () {
    const card = function (ref, value) { return fill(use(Q.saved, { ref: ref, ayah: value })); };
    return screen([use(Q.status), appBar('Back', 'العلامات المرجعية'), body([
      await sectionTitle('الآيات المحفوظة', '٣ آيات'), card('سورة البقرة • الآية ١٥٢', AYAH.baqara152), card('سورة الرعد • الآية ٢٨', AYAH.raad28), card('سورة الشرح • الآية ٦', AYAH.sharh6)
    ])]);
  }],
  ['13 Bookmarks - empty', async function () {
    return screen([use(Q.status), appBar('Back', 'العلامات المرجعية'),
      await emptyState('bookmark', 'لا توجد علامات مرجعية', 'اضغط على رمز العلامة بجانب أي آية لحفظها هنا', 'تصفح السور', 'Primary')]);
  }],
  ['14 Menu', async function () {
    const s = screen(await homeKids());
    const scrim = box('H', { name: 'Scrim', w: W, h: H, fill: 'inverse' }, []);
    scrim.opacity = 0.5;
    const drawer = box('V', { name: 'Menu', w: 312, h: H, fill: 'bg', p: [48, 24, 24, 24], gap: 8 }, [
      fill(box('H', { gap: 12, name: 'Header', p: [0, 0, 16, 0] }, [await circle(48, 'priBg', await icon('book', 'pri')), fill(await text('القرآن الكريم', 'lgb', 'heading'))])),
      use(Q.item, null, 'Item=Home'), use(Q.item, null, 'Item=Mushaf'), use(Q.item, null, 'Item=Bookmarks'), use(Q.item, null, 'Item=Language'), use(Q.item, null, 'Item=Reciter'), use(Q.item, null, 'Item=Riwaya'), use(Q.item, null, 'Item=Text size'), use(Q.item, null, 'Item=Theme'), use(Q.item, null, 'Item=About')
    ]);
    s.appendChild(scrim);
    scrim.layoutPositioning = 'ABSOLUTE';
    scrim.x = 0;
    scrim.y = 0;
    s.appendChild(drawer);
    drawer.layoutPositioning = 'ABSOLUTE';
    drawer.x = W - 312;
    drawer.y = 0;
    return s;
  }],
  ['15 Text size', async function () { return textSizeSheet(surahAt('Medium')); }],
  ['16 Surah - small text', async function () { return surahAt('Small'); }],
  ['17 Surah - large text', async function () { return surahAt('Large'); }],
  ['18 Mushaf', async function () { return screen([use(Q.status), appBar('Plain', 'مصحف حفص'), mushafScroll([562, 563, 564]), use(Q.tools)]); }],
  ['19 Mushaf - full screen', async function () { return screen([use(Q.status), mushafScroll([562, 563, 564])]); }],
  ['20 Mushaf - large text', async function () { return screen([use(Q.status), await mushafLarge()]); }],
  ['21 Mushaf index', async function () {
    return screen([use(Q.status), appBar('Back', 'فهرس المصحف'), tabBar('Tabs', ['السور', 'الأجزاء', 'الصفحات'], 1), body([
      fill(box('V', { name: 'Juz list' }, JUZ.map(function (j) { return surah(j[0], j[1], j[2]); })))
    ])]);
  }],
  ['22 Reciters - Hafs', async function () { return reciterScreen('hafs'); }],
  ['23 Reciters - Warsh', async function () { return reciterScreen('warsh'); }],
  ['24 Riwaya', async function () { return riwayaScreen('hafs'); }],
  ['25 Riwaya - reciter not available', async function () {
    const s = await riwayaScreen('warsh');
    const scrim = box('H', { name: 'Scrim', w: W, h: H, fill: 'inverse' }, []);
    scrim.opacity = 0.5;
    const sheet = box('V', { name: 'Reciter notice', w: W, h: 320, fill: 'bg', p: [24, 16, 24, 16], gap: 16, just: 'CENTER', al: 'CENTER' }, [
      await circle(64, 'priBg', await icon('reciter', 'pri', 32)),
      fill(await text('القارئ غير متاح برواية ورش', 'lgb', 'heading', 'CENTER')),
      fill(await text('لا تتوفر تلاوة مشاري راشد العفاسي بهذه الرواية. اختر قارئًا آخر للمتابعة.', 'md', 'muted', 'CENTER')),
      fill(box('H', { name: 'Actions', gap: 12 }, [fill(await button('اختيار قارئ', 'Primary', 'lg')), fill(await button('إلغاء', 'Secondary', 'lg'))]))
    ]);
    sheet.topLeftRadius = sheet.topRightRadius = 20;
    s.appendChild(scrim);
    scrim.layoutPositioning = 'ABSOLUTE';
    scrim.x = 0;
    scrim.y = 0;
    s.appendChild(sheet);
    sheet.layoutPositioning = 'ABSOLUTE';
    sheet.x = 0;
    sheet.y = H - 320;
    return s;
  }],
  ['26 Mushaf - Warsh', async function () { return screen([use(Q.status), appBar('Plain', 'مصحف ورش'), mushafScroll(['warsh']), use(Q.tools)]); }],
  ['27 Mushaf - auto scroll', async function () { return autoScroll('Playing', 330); }],
  ['28 Mushaf - auto scroll paused', async function () { return autoScroll('Paused', 520); }],
  ['29 Auto scroll speed', async function () { return speedSheet(520, 2); }]
];

// Extra frames the prototype needs. They repeat existing screens in other states.
const STATES = [['P Mushaf text size', async function () {
  return textSizeSheet(screen([use(Q.status), appBar('Plain', 'مصحف حفص'), mushafScroll([562]), use(Q.tools)]));
}]];
SPEEDS.forEach(function (v, i) {
  STATES.push(
    ['P Scroll ' + v.name + ' start', async function () { return autoScroll('Playing', 0, i); }],
    ['P Scroll ' + v.name + ' end', async function () { return autoScroll('Playing', v.distance, i); }],
    ['P Scroll ' + v.name + ' paused', async function () { return autoScroll('Paused', v.distance, i); }],
    ['P Scroll ' + v.name + ' speed', async function () { return speedSheet(v.distance, i); }]
  );
});

// ---------- settings: language and numbers, theme, about ----------

// Changes ٠١٢ to 012 in everything on a screen. Mushaf pages are not used here: they stay as printed.
async function latinNumbers(root) {
  const has = /[٠-٩٫]/;
  const latin = function (v) { return v.replace(/[٠-٩]/g, function (d) { return String(d.charCodeAt(0) - 0x660); }).replace(/٫/g, '.'); };
  for (const t of root.findAll(function (n) { return n.type === 'TEXT' && has.test(n.characters); })) {
    if (t.fontName === figma.mixed) throw new Error('"' + t.characters + '" uses more than one font.');
    await figma.loadFontAsync(t.fontName);
    t.characters = latin(t.characters);
  }
}

async function themeModes() {
  const tokens = await figma.variables.getVariableCollectionByIdAsync(vars[COLOR.bg].variableCollectionId);
  const mode = function (name) {
    const m = tokens && tokens.modes.find(function (x) { return x.name.toLowerCase() === name; });
    if (!m) throw new Error('The design system colors have no "' + name + '" mode.');
    return function (node) { node.setExplicitVariableModeForCollection(tokens, m.modeId); return node; };
  };
  return { light: mode('light'), dark: mode('dark') };
}

// The blue cards and the logo keep their light colors in the dark theme, so what is on them stays white.
async function keepCardsWhite(roots) {
  step = 'keeping the blue cards white in the dark theme';
  const modes = await themeModes();
  let count = 0;
  for (const root of roots) {
    for (const n of root.findAll(function (x) { return x.type === 'FRAME' && ['Last read', 'Surah header', 'Cover', 'Logo'].indexOf(x.name) >= 0; })) {
      modes.light(n);
      count++;
    }
  }
  return count;
}

async function settingsComponents(x, y) {
  step = 'building the option components';
  const look = function (on, o) { return Object.assign({ fill: on ? 'priBg' : 'bg', stroke: on ? 'pri' : 'line', r: 16 }, o); };
  const option = async function (state) {
    const on = state === 'Selected';
    return component(box('H', look(on, { w: INNER, h: 56, p: [12, 16, 12, 16], gap: 12 }), [fill(await text('العربية', 'mdb', 'heading', 'RIGHT', 'label'))]
      .concat(on ? [await icon('check', 'pri')] : [])), 'State=' + state);
  };
  const options = variants([await option('Default'), await option('Selected')], 'Quran/Option Row', 'One choice in a settings list.', x, y);
  Q.option = { node: options, keys: textProps(options, { label: 'Label' }) };
  const digits = async function (state) {
    const on = state === 'Selected';
    return component(box('V', look(on, { w: 173, p: [16, 12, 16, 12], gap: 4, al: 'CENTER' }), [
      await text('١٢٣', 'h4', on ? 'pri' : 'heading', 'CENTER', 'sample'), await text('أرقام عربية', on ? 'smb' : 'sm', 'heading', 'CENTER', 'label')
    ]), 'State=' + state);
  };
  const numbers = variants([await digits('Default'), await digits('Selected')], 'Quran/Number Style', 'The digits used across the app, shown by example.', x + 440, y);
  Q.digits = { node: numbers, keys: textProps(numbers, { sample: 'Sample', label: 'Label' }) };
  const link = async function (type, symbol, label) {
    const row = component(box('H', { w: INNER, h: 56, p: [12, 16, 12, 16], gap: 12 }, [symbol, fill(await text(label, 'md', 'heading', 'RIGHT', 'label')), await icon('caret', 'muted', 20)]), 'Item=' + type);
    return row;
  };
  const links = variants([
    await link('Rate', starShape(24, 'heading'), 'تقييم التطبيق'), await link('Share', await icon('share', 'heading'), 'مشاركة التطبيق'),
    await link('Contact', lineIcon('mail', 'M3 6H21V18H3ZM3 7L12 13.5L21 7', 'heading'), 'تواصل معنا'),
    await link('Privacy', lineIcon('shield', 'M12 3L20 6V11C20 16 16.5 19.5 12 21C7.5 19.5 4 16 4 11V6Z', 'heading'), 'سياسة الخصوصية'),
    await link('Licenses', await icon('book', 'heading'), 'المصادر والتراخيص')
  ], 'Quran/About Item', 'Entries of the About screen.', x + 860, y);
  Q.about = { node: links, keys: {} };
}

async function languageScreen(latin) {
  const group = function (name, kids) { return fill(box('V', { name: name, gap: 8 }, kids)); };
  const n = latin ? 'State=Selected' : 'State=Default', a = latin ? 'State=Default' : 'State=Selected';
  const s = screen([use(Q.status), appBar('Plain', 'اللغة والأرقام'), body([
    group('App language', [
      fill(await text('لغة التطبيق', 'mdb', 'heading')),
      fill(use(Q.option, { label: 'العربية' }, 'State=Selected')), fill(use(Q.option, { label: 'English' }, 'State=Default'))
    ]),
    group('Number style', [
      fill(await text('شكل الأرقام', 'mdb', 'heading')),
      fill(box('H', { name: 'Numbers', gap: 12 }, [fill(use(Q.digits, { sample: '١٢٣', label: 'أرقام عربية' }, a)), fill(use(Q.digits, { sample: '123', label: 'أرقام لاتينية' }, n))])),
      fill(await text('تتغيّر الأرقام في كل شاشات التطبيق، أما صفحات المصحف فتبقى كما طُبعت.', 'sm', 'muted'))
    ]),
    group('Preview', [
      fill(await text('معاينة', 'mdb', 'heading')),
      fill(box('V', { name: 'Sample', p: [4, 16, 4, 16], r: 16, fill: 'overlay' }, [surah('٦٧', 'سورة الملك', 'مكية • ٣٠ آية')]))
    ])
  ], { gap: 24 })]);
  if (latin) {
    // Not the whole screen: one of the two cards has to keep offering the Arabic digits.
    for (const k of s.findAll(function (x) { return x.name === 'Quran/Status Bar' || x.name === 'Preview'; })) await latinNumbers(k);
  }
  return s;
}

// A tiny screen, drawn in the light or dark colors whatever the theme around it is.
function miniScreen(w, inTheme) {
  const bar = function (width, color, h) { return box('H', { name: 'line', w: width, h: h || 6, r: 99, fill: color }, []); };
  return inTheme(box('V', { name: 'Mini screen', w: w, h: 168, p: [16, 8, 8, 8], gap: 8, fill: 'bg', clip: true }, [
    bar(Math.min(40, w - 16), 'heading'), box('H', { name: 'card', w: w - 16, h: 48, r: 8, fill: 'pri' }, []),
    bar(w - 16, 'line'), bar(Math.round((w - 16) * 0.7), 'line'), bar(w - 16, 'line'), bar(Math.round((w - 16) * 0.5), 'line')
  ]));
}
async function themeScreen(dark, modes) {
  const w = 104;
  const option = async function (label, minis, on) {
    const frame = box('H', { name: 'Frame', w: w, h: 168, r: 16, clip: true, stroke: on ? 'pri' : 'line' }, minis);
    frame.strokeAlign = 'OUTSIDE'; // the mini screens would cover it
    if (on) frame.strokeWeight = 2;
    return fill(box('V', { name: 'Theme ' + label, gap: 8, al: 'CENTER' }, [
      frame, await text(label, on ? 'mdb' : 'md', on ? 'pri' : 'heading', 'CENTER', 'label'),
      on ? await icon('check', 'pri') : box('H', { name: 'empty radio', w: 20, h: 20, r: 99, stroke: 'line' }, [])
    ]));
  };
  return screen([use(Q.status), appBar('Plain', 'المظهر'), body([
    fill(await text('اختر مظهر التطبيق', 'mdb', 'heading')),
    fill(box('H', { name: 'Themes', gap: 12, al: 'MIN' }, [
      await option('فاتح', [miniScreen(w, modes.light)], !dark),
      await option('داكن', [miniScreen(w, modes.dark)], dark),
      await option('تلقائي', [miniScreen(w / 2, modes.light), miniScreen(w / 2, modes.dark)], false)
    ])),
    fill(await text('يتبع المظهر التلقائي إعدادات جهازك.', 'sm', 'muted'))
  ])]);
}

async function aboutScreen() {
  const row = function (type) { return fill(use(Q.about, null, 'Item=' + type)); };
  const group = function (name, rows) { return fill(box('V', { name: name, r: 16, stroke: 'line', clip: true }, rows)); };
  return screen([use(Q.status), appBar('Plain', 'عن التطبيق'), body([
    fill(box('V', { name: 'App', p: [16, 0, 8, 0], gap: 8, al: 'CENTER' }, [
      logo(96), await text('القرآن الكريم', 'h5', 'heading', 'CENTER'), await text('الإصدار ١٫٠', 'sm', 'muted', 'CENTER'),
      fill(await text('تطبيق لقراءة القرآن الكريم والاستماع إلى تلاوته وحفظ آياتك المفضلة.', 'md', 'body', 'CENTER'))
    ])),
    group('Support', [row('Rate'), row('Share'), row('Contact')]),
    group('Legal', [row('Privacy'), row('Licenses')])
  ])]);
}

// Adds the settings screens, and copies of three main screens that show each choice at work.
async function addSettings(byName, x, y) {
  const pick = function (key) {
    const name = Object.keys(byName).find(function (n) { return n.slice(0, 3) === key + ' '; });
    if (!name) throw new Error('Screen ' + key + ' was not found.');
    return byName[name];
  };
  const home = pick('02'), reader = pick('08'), playing = pick('09'), player = pick('10'), paused = pick('11'), menu = pick('14');
  const modes = await themeModes();
  await settingsComponents(x, y + 2 * (H + 160));
  const out = {};
  const put = async function (node, name, col, row) {
    step = 'building screen ' + name;
    node.name = name;
    own(node, x + col * (W + 80), y + row * (H + 160));
    own(await text(name, 'mdb', 'muted', 'LEFT'), node.x, node.y - 40);
    out[name.slice(0, 2)] = node;
    return node;
  };
  await put(finish(await languageScreen(false)), '30 Language and numbers', 0, 0);
  await put(finish(await languageScreen(true)), '31 Language - Latin numbers', 1, 0);
  await put(home.clone(), '32 Home - Latin numbers', 2, 0);
  await put(reader.clone(), '33 Surah - Latin numbers', 3, 0);
  await put(player.clone(), '34 Player - Latin numbers', 4, 0);
  for (const k of ['32', '33', '34']) await latinNumbers(out[k]);
  await put(finish(await themeScreen(false, modes)), '35 Theme', 0, 1);
  await put(finish(await themeScreen(true, modes)), '36 Theme - dark', 1, 1);
  await put(home.clone(), '37 Home - dark', 2, 1);
  await put(reader.clone(), '38 Surah - dark', 3, 1);
  await put(player.clone(), '39 Player - dark', 4, 1);
  for (const k of ['36', '37', '38', '39']) modes.dark(out[k]);
  await put(finish(await aboutScreen()), '40 About', 5, 0);

  step = 'linking the settings screens';
  const go = async function (node, to) {
    await node.setReactionsAsync([{ trigger: { type: 'ON_CLICK' }, actions: [{
      type: 'NODE', destinationId: to.id, navigation: 'NAVIGATE', transition: { type: 'DISSOLVE', easing: { type: 'EASE_OUT' }, duration: 0.2 }, resetScrollPosition: true
    }] }]);
  };
  const named = function (root, name) {
    const n = root.findOne(function (x) { return x.name === name; });
    if (!n) throw new Error('"' + name + '" was not found on "' + root.name + '".');
    return n;
  };
  const backs = [['30', home], ['31', out['32']], ['35', home], ['36', out['37']], ['40', menu]];
  for (const b of backs) await go(named(out[b[0]], 'icon/back'), b[1]);
  // Rows are stored left to right, so the Arabic digits come last.
  await go(named(out['30'], 'Numbers').children[0], out['31']);
  await go(named(out['31'], 'Numbers').children[1], out['30']);
  await go(named(out['35'], 'Theme داكن'), out['36']);
  await go(named(out['36'], 'Theme فاتح'), out['35']);

  // The copies lead to each other, so the choice does not get lost on the way.
  for (const set of [['32', '33', '34'], ['37', '38', '39']]) {
    const h = out[set[0]], r = out[set[1]], p = out[set[2]];
    const usual = [[home.id, h], [reader.id, r], [playing.id, p], [player.id, p]];
    for (const root of [h, r, p]) {
      const map = {};
      usual.forEach(function (u) { map[u[0]] = u[1].id; });
      if (root === p) map[playing.id] = r.id;
      for (const n of root.findAll(function (x) { return 'reactions' in x && x.reactions.length > 0; })) {
        const next = [];
        let changed = false;
        for (const re of n.reactions) {
          const actions = (re.actions || []).map(function (a) {
            if (a.type !== 'NODE' || !map[a.destinationId]) return a;
            changed = true;
            return Object.assign({}, a, { destinationId: map[a.destinationId] });
          }).filter(function (a) {
            // The paused player has no copy, so its button stays put.
            const drop = a.type === 'NODE' && (a.destinationId === paused.id && root === p || a.destinationId === root.id);
            changed = changed || drop;
            return !drop;
          });
          if (actions.length) next.push({ trigger: re.trigger, actions: actions });
        }
        if (changed) await n.setReactionsAsync(next);
      }
    }
  }
  const entry = async function (label, to) {
    const t = menu.findOne(function (n) { return n.type === 'TEXT' && n.characters === label; });
    if (!t) throw new Error('"' + label + '" was not found in the menu.');
    let row = t;
    for (let q = t; q && q.id !== menu.id; q = q.parent) if (q.type === 'INSTANCE') row = q;
    await go(row, to);
  };
  await entry('اللغة والأرقام', out['30']);
  await entry('المظهر', out['35']);
  await entry('عن التطبيق', out['40']);
  return Object.keys(out).length;
}

// ---------- recitation check: recite from memory while the app follows ----------

const MIC = 'M12 15A4 4 0 0 0 16 11V6A4 4 0 0 0 8 6V11A4 4 0 0 0 12 15ZM12 18V22M19 11A7 7 0 0 1 5 11';
const EYE = 'M12 5C7 5 3.5 8.5 2 12C3.5 15.5 7 19 12 19C17 19 20.5 15.5 22 12C20.5 8.5 17 5 12 5ZM12 15A3 3 0 0 0 12 9A3 3 0 0 0 12 15Z';
const STOP = 'M7 7H17V17H7Z';
const DOWNLOAD = 'M12 4V15M7 10L12 15L17 10M5 20H19';
const CHECK_SCREENS = ['41 Surah - check button', '42 Check - first use', '43 Check - preparing', '44 Check - listening', '45 Check - mistake', '46 Check - result', '47 Check - no microphone'];

// The design system has no red among the colors used so far, so this is the error color of Material 3, as in the app.
function red(opacity) { return { type: 'SOLID', color: { r: 179 / 255, g: 38 / 255, b: 30 / 255 }, opacity: opacity || 1 }; }

function checkBar(title, tools) {
  return async function () {
    const kids = [await icon('back', 'heading'), fill(await text(title, 'lgb', 'heading', 'RIGHT', 'title'))];
    if (tools) kids.push(lineIcon('microphone', MIC, 'pri'), await icon('textSize', 'heading'));
    return box('H', { name: 'App bar', w: W, h: 56, p: [8, 16, 8, 16], gap: 12 }, kids);
  };
}

// The words of an ayah. A pause sign stays with the word before it.
function wordsOf(ayah) {
  return ayah.split(' ').reduce(function (all, w) {
    if (/^[\u06D6-\u06DC]$/.test(w)) all[all.length - 1] += ' ' + w; else all.push(w);
    return all;
  }, []);
}

// One word: 'said', 'now', 'wrong' or 'hidden'.
async function checkWord(value, state) {
  const t = await text(value, 'ayah', state === 'now' ? 'pri' : 'heading', 'CENTER', 'word');
  if (state === 'hidden') {
    const w = Math.max(24, Math.round(t.width));
    t.remove();
    return box('H', { name: 'hidden word', h: 48, p: [0, 4, 0, 4] }, [block(w, 24, 8)]);
  }
  const b = box('H', { name: state + ' word', h: 48, p: [0, 4, 0, 4], r: 8, fill: state === 'now' ? 'priBg' : null }, [t]);
  if (state === 'wrong') { t.fills = [red()]; b.fills = [red(0.12)]; }
  return b;
}

// Words in lines from right to left. Figma wraps from left to right only, so the lines are cut here.
async function checkText(ayahs, width) {
  const lines = [[]];
  let used = 0;
  for (const a of ayahs) {
    const words = wordsOf(a.text);
    const kids = [];
    for (let i = 0; i < words.length; i++) kids.push(await checkWord(words[i], a.states[i] || a.rest));
    kids.push(box('H', { name: 'ayah number', h: 48, p: [0, 4, 0, 4] }, [await medallion(a.number, 32, 'xs')]));
    for (const k of kids) {
      if (used + k.width > width) { lines.push([]); used = 0; }
      lines[lines.length - 1].push(k);
      used += k.width;
    }
  }
  return fill(box('V', { name: 'Ayahs', gap: 8 }, lines.map(function (l) { return box('H', { name: 'line' }, l); })));
}

// What was recited so far: ayah 1 and part of ayah 2.
function recited(upTo, wrong) {
  const second = wordsOf(AYAH.m2).map(function (w, i) {
    return wrong.indexOf(i) >= 0 ? 'wrong' : i < upTo ? 'said' : i === upTo ? 'now' : 'hidden';
  });
  return [{ number: '١', text: AYAH.m1, states: [], rest: 'said' }, { number: '٢', text: AYAH.m2, states: second }, { number: '٣', text: AYAH.m3, states: [], rest: 'hidden' }];
}

async function listeningBar(title, note, wrong) {
  const heading = fill(await text(title, 'smb', 'heading', 'RIGHT', 'status'));
  if (wrong) heading.fills = [red()];
  const level = box('H', { name: 'Voice level', gap: 4 }, [12, 24, 16, 28, 12].map(function (h) { return box('H', { name: 'bar', w: 4, h: h, r: 99, fill: 'pri' }, []); }));
  const stop = await circle(48, 'pri', lineIcon('stop', STOP, 'white'));
  stop.name = 'Stop';
  const show = await circle(48, 'sec', lineIcon('eye', EYE, 'heading'));
  show.name = 'Show words';
  const bar = box('H', { name: 'Listening bar', w: W, p: [16, 16, 24, 16], gap: 12, fill: 'bg', stroke: 'line' }, [
    stop, fill(box('V', { name: 'labels', gap: 4 }, [heading, fill(await text(note, 'xs', 'muted', 'RIGHT', 'note'))])), level, show
  ]);
  return bar;
}

async function listeningScreen(upTo, wrong, title, note, atMistake) {
  return screen([use(Q.status), await checkBar('تسميع سورة الملك')(), body([await checkText(recited(upTo, wrong), INNER)]), await listeningBar(title, note, atMistake)]);
}

async function checkIntro(root) {
  const scrim = over(root, box('H', { name: 'Scrim', w: W, h: H, fill: 'inverse' }, []), 0, 0);
  scrim.opacity = 0.5;
  const point = async function (mark, value) { return fill(box('H', { name: 'Point', gap: 12 }, [mark, fill(await text(value, 'md', 'body'))])); };
  const sheet = box('V', { name: 'Check sheet', w: W, h: 424, fill: 'bg', p: [12, 16, 24, 16], gap: 16, al: 'CENTER' }, [
    box('H', { name: 'handle', w: 40, h: 4, r: 99, fill: 'line' }, []),
    await circle(64, 'priBg', lineIcon('microphone', MIC, 'pri', 32)),
    fill(await text('سمّع من حفظك', 'lgb', 'heading', 'CENTER')),
    fill(await text('اقرأ بصوتك، ويتابعك التطبيق كلمة كلمة وينبّهك إلى ما قد يكون خطأً.', 'md', 'muted', 'CENTER')),
    fill(box('V', { name: 'Points', gap: 12 }, [
      await point(await icon('check', 'pri'), 'يبقى صوتك على هاتفك ولا يُرسل إلى أحد'),
      await point(lineIcon('download', DOWNLOAD, 'pri'), 'يُنزَّل ملف التعرّف مرة واحدة (٣٣ م.ب)'),
      await point(await icon('info', 'pri'), 'قد يخطئ التطبيق، ولا يغني عن معلّم')
    ])),
    fill(box('H', { name: 'Actions', gap: 12 }, [fill(await button('تنزيل وبدء', 'Primary', 'lg')), fill(await button('إلغاء', 'Secondary', 'lg'))]))
  ]);
  sheet.topLeftRadius = sheet.topRightRadius = 20;
  over(root, sheet, 0, H - 424);
  return root;
}

async function checkResult() {
  const stat = async function (value, label, wrong) {
    const number = await text(value, 'h5', 'heading', 'CENTER', 'value');
    if (wrong) number.fills = [red()];
    return fill(box('V', { name: 'Stat', p: [16, 8, 16, 8], gap: 4, r: 16, fill: 'sec', al: 'CENTER' }, [number, await text(label, 'sm', 'muted', 'CENTER')]));
  };
  const words = wordsOf(AYAH.m2);
  const mistake = async function (kind, from, to, at) {
    const states = words.slice(from, to).map(function (w, i) { return i + from === at ? 'wrong' : 'said'; });
    const line = [];
    for (let i = from; i < to; i++) line.push(await checkWord(words[i], states[i - from]));
    return fill(box('V', { name: 'Mistake', p: [16, 16, 16, 16], gap: 8, r: 16, fill: 'bg', stroke: 'line' }, [
      fill(box('H', { name: 'head', just: 'SPACE_BETWEEN' }, [await text(kind, 'smb', 'heading'), await text('الآية ٢', 'sm', 'muted', 'LEFT')])),
      box('H', { name: 'words' }, line)
    ]));
  };
  return screen([use(Q.status), await checkBar('نتيجة التسميع')(), body([
    fill(box('H', { name: 'Stats', gap: 12 }, [await stat('٢', 'الآيات'), await stat('٢', 'للمراجعة', true)])),
    fill(await text('كلمات للمراجعة', 'mdb', 'heading')),
    await mistake('كلمة مختلفة', 1, 5, 3), await mistake('كلمة لم تُسمع', 5, 8, 6),
    fill(await text('قد يخطئ التطبيق، فراجع المصحف أو معلّمك.', 'sm', 'muted', 'CENTER'))
  ]), fill(box('H', { name: 'Actions', p: [16, 16, 40, 16], gap: 12 }, [fill(await button('إعادة التسميع', 'Primary', 'lg')), fill(await button('تم', 'Secondary', 'lg'))]))]);
}

async function addCheck(byName, x, y) {
  const reader = byName['08 Surah'], home = byName['02 Home'];
  if (!reader || !home) throw new Error('"08 Surah" or "02 Home" was not found.');
  const withButton = async function () {
    const s = reader.clone();
    page.appendChild(s);
    let old = null;
    for (const n of s.children) {
      const main = n.type === 'INSTANCE' ? await n.getMainComponentAsync() : null;
      if (main && main.parent && main.parent.id === Q.bar.node.id) old = n;
    }
    if (!old) throw new Error('The top bar was not found on "08 Surah".');
    s.insertChild(s.children.indexOf(old), await checkBar('سورة الملك', true)());
    old.remove();
    return s;
  };
  const message = async function (mark, title, note, kids) {
    return body([mark, fill(await text(title, 'lgb', 'heading', 'CENTER')), fill(await text(note, 'md', 'muted', 'CENTER'))].concat(kids), { just: 'CENTER', al: 'CENTER' });
  };
  const makers = [
    withButton,
    async function () { return checkIntro(await withButton()); },
    async function () {
      return screen([use(Q.status), await checkBar('تسميع سورة الملك')(), await message(await circle(96, 'priBg', lineIcon('microphone', MIC, 'pri', 40)), 'جارٍ تجهيز التسميع', 'يُنزَّل الملف في المرة الأولى فقط، ثم يعمل دون إنترنت.', [fill(await progress('40')), await button('إلغاء', 'Secondary', 'lg')])]);
    },
    async function () { return listeningScreen(4, [], 'أستمع إليك', 'الآية ٢ من ٣٠'); },
    async function () { return listeningScreen(8, [3, 6], 'راجع الكلمة الملوّنة', 'أعد قراءتها أو تابع', true); },
    checkResult,
    async function () {
      return screen([use(Q.status), await checkBar('تسميع سورة الملك')(), await message(await circle(96, 'priBg', lineIcon('microphone', MIC, 'pri', 40)), 'الميكروفون غير مسموح به', 'يحتاج التسميع إلى سماع قراءتك. اسمح باستخدام الميكروفون من إعدادات الهاتف.', [await button('فتح الإعدادات', 'Primary', 'lg')])]);
    }
  ];
  const out = {};
  for (let i = 0; i < CHECK_SCREENS.length; i++) {
    const name = CHECK_SCREENS[i];
    step = 'building screen ' + name;
    const s = finish(await makers[i]());
    s.name = name;
    own(s, x + i * (W + 80), y);
    own(await text(name, 'mdb', 'muted', 'LEFT'), s.x, y - 40);
    out[name.slice(0, 2)] = s;
  }

  step = 'linking the recitation check';
  const go = async function (from, name, to) {
    const root = out[from];
    const n = root.findOne(function (q) { return q.name === name; }) || root.findOne(function (q) { return q.type === 'TEXT' && q.characters === name; });
    if (!n) throw new Error('"' + name + '" was not found on "' + root.name + '".');
    let target = n;
    for (let p = n; p && p.id !== root.id; p = p.parent) if (p.type === 'INSTANCE' && p.name === 'Button') target = p;
    await target.setReactionsAsync([{ trigger: { type: 'ON_CLICK' }, actions: [{
      type: 'NODE', destinationId: to.id, navigation: 'NAVIGATE', transition: { type: 'DISSOLVE', easing: { type: 'EASE_OUT' }, duration: 0.2 }, resetScrollPosition: true
    }] }]);
  };
  await go('41', 'icon/back', home);
  await go('41', 'icon/microphone', out['42']);
  await go('42', 'تنزيل وبدء', out['43']);
  await go('42', 'إلغاء', out['41']);
  await go('43', 'إلغاء', out['41']);
  await go('43', 'Progress', out['44']);
  await go('44', 'Ayahs', out['45']);
  await go('44', 'Stop', out['46']);
  await go('45', 'Stop', out['46']);
  await go('46', 'إعادة التسميع', out['44']);
  await go('46', 'تم', out['41']);
  for (const k of ['43', '44', '45', '46', '47']) await go(k, 'icon/back', out['41']);
  page.flowStartingPoints = page.flowStartingPoints.filter(function (f) { return f.name !== 'Recitation check'; })
    .map(function (f) { return { nodeId: f.nodeId, name: f.name }; }).concat([{ nodeId: out['41'].id, name: 'Recitation check' }]);
  return CHECK_SCREENS.length;
}

// ---------- prototype ----------

async function linkPrototype(byName, mine) {
  const found = function (key) {
    const name = Object.keys(byName).find(function (n) { return n === key || n.slice(0, 3) === key + ' '; });
    if (!name) throw new Error('screen ' + key + ' is missing');
    return byName[name];
  };
  const jobs = new Map();
  const add = function (node, trigger, to, motion) {
    if (!jobs.has(node.id)) jobs.set(node.id, { node: node, reactions: [] });
    const move = {
      fade: { type: 'DISSOLVE', easing: { type: 'EASE_OUT' }, duration: 0.2 },
      push: { type: 'MOVE_IN', direction: 'RIGHT', matchLayers: false, easing: { type: 'EASE_OUT' }, duration: 0.3 },
      scroll: { type: 'SMART_ANIMATE', easing: { type: 'LINEAR' }, duration: 10 }
    }[motion];
    jobs.get(node.id).reactions.push({ trigger: trigger, actions: [to === 'BACK' ? { type: 'BACK' } : {
      type: 'NODE', destinationId: found(to).id, navigation: 'NAVIGATE', transition: move || null, resetScrollPosition: true
    }] });
  };
  const click = { type: 'ON_CLICK' };
  // Kept below 1 so the wait is short whether Figma reads it as seconds or milliseconds.
  const wait = function (from, t, to, motion) { add(found(from), { type: 'AFTER_TIMEOUT', timeout: t }, to, motion); };
  const need = function (node, from, what) { if (!node) throw new Error('"' + what + '" was not found on screen ' + from); return node; };
  const outer = function (node, root) {
    let best = node;
    for (let p = node; p && p.id !== root.id; p = p.parent) if (p.type === 'INSTANCE') best = p;
    return best;
  };
  // An icon; "up" links the round button or the row around it instead.
  const icons = function (from, name, to, motion, up) {
    const all = found(from).findAll(function (n) { return n.name === 'icon/' + name; });
    need(all[0], from, name);
    all.forEach(function (n) { add(up ? n.parent : n, click, to, motion); });
  };
  const label = function (from, value, to, motion, pick) {
    const root = found(from);
    const t = need(root.findOne(function (n) { return n.type === 'TEXT' && n.characters === value; }), from, value);
    add(pick === 'group' ? t.parent : pick === 'text' ? t : outer(t, root), click, to, motion);
  };
  const layer = function (from, name, to, motion) {
    add(need(found(from).findOne(function (n) { return n.name === name; }), from, name), click, to, motion);
  };
  // Every row of a list opens the same sample.
  const list = function (from, name, to, motion) {
    need(found(from).findOne(function (n) { return n.name === name; }), from, name).children.forEach(function (c) { add(c, click, to, motion); });
  };
  const back = function (from, to) { icons(from, 'back', to, 'fade'); };

  label('01', 'ابدأ القراءة', '03', 'fade');
  wait('03', 0.9, '02', 'fade');
  label('04', 'إعادة المحاولة', '03', 'fade');

  icons('02', 'menu', '14', 'fade');
  ['02', '08', '09', '12', '13', '16', '17', '21', '22', '23'].forEach(function (n) { icons(n, 'search', '05', 'fade'); });
  label('02', 'متابعة القراءة', '08', 'push');
  layer('02', 'Open Mushaf', '18', 'push');
  list('02', 'Surah list', '08', 'push');

  back('05', '02'); back('06', '05'); back('07', '05');
  layer('05', 'Search field', '06', 'fade');
  list('05', 'Recent searches', '08', 'push');
  layer('06', 'Search field', '07', 'fade');
  list('06', 'Results', '08', 'push');
  layer('07', 'Search field', '05', 'fade');
  label('07', 'مسح البحث', '05', 'fade');

  ['08', '09', '16', '17'].forEach(function (n) { back(n, '02'); icons(n, 'textSize', '15', 'fade'); });
  label('08', 'تشغيل السورة', '09', 'fade');
  ['08', '16', '17'].forEach(function (n) { icons(n, 'play', '09', 'fade'); });
  const mini = need(found('09').findOne(function (n) { return n.type === 'TEXT' && n.characters === 'سورة الملك • الآية ٢'; }), '09', 'mini player');
  add(outer(mini, found('09')), click, '10', 'fade');
  icons('09', 'pause', '08', 'fade');

  back('10', '09'); back('11', '08');
  icons('10', 'pause', '11', null, true);
  icons('11', 'play', '10', null, true);
  layer('10', 'Change reciter', '22', 'push');
  layer('11', 'Change reciter', '22', 'push');

  back('12', 'BACK'); back('13', '02');
  ['سورة البقرة • الآية ١٥٢', 'سورة الرعد • الآية ٢٨', 'سورة الشرح • الآية ٦'].forEach(function (v) { label('12', v, '08', 'push'); });
  label('13', 'تصفح السور', '02', 'fade');

  layer('14', 'Scrim', '02', 'fade');
  [['الرئيسية', '02'], ['المصحف', '18'], ['العلامات المرجعية', '12'], ['القارئ', '22'], ['الرواية', '24'], ['حجم الخط', '15']].forEach(function (x) { label('14', x[0], x[1], 'fade'); });

  [['15', '08', '16', '17'], ['P Mushaf text size', '18', '18', '20']].forEach(function (x) {
    layer(x[0], 'Scrim', x[1], 'fade');
    label(x[0], 'تم', x[1], 'fade');
    label(x[0], 'إعادة الضبط', x[1], 'fade');
    layer(x[0], 'smaller', x[2], 'fade');
    layer(x[0], 'bigger', x[3], 'fade');
  });

  ['18', '26'].forEach(function (n) {
    back(n, '02');
    label(n, 'الفهرس', '21', 'fade', 'group');
    label(n, 'استماع', '10', 'fade', 'group');
    label(n, 'علامة', '12', 'fade', 'group');
  });
  label('18', 'حجم الخط', 'P Mushaf text size', 'fade', 'group');
  label('18', 'تمرير تلقائي', 'P Scroll 1x start', 'fade', 'group');
  layer('18', 'Mushaf (scrolls vertically)', '19', 'fade');
  layer('19', 'Mushaf (scrolls vertically)', '18', 'fade');
  layer('20', 'Mushaf (scrolls vertically)', '18', 'fade');
  back('21', '18');
  list('21', 'Juz list', '18', 'fade');

  ['22', '23'].forEach(function (n) { back(n, 'BACK'); });
  label('22', 'ورش عن نافع', '23');
  label('23', 'حفص عن عاصم', '22');
  list('22', 'Reciters', '10', 'fade');
  list('23', 'Reciters', '26', 'fade');
  back('24', '02');
  label('24', 'ورش عن نافع', '25', 'fade');
  label('24', 'حفظ', '18', 'fade');
  label('25', 'اختيار قارئ', '23', 'fade');
  label('25', 'إلغاء', '24', 'fade');
  layer('25', 'Scrim', '24', 'fade');

  // Auto scroll: each speed runs from its start frame to its end frame, then stops.
  const state = function (i, name) { return 'P Scroll ' + SPEEDS[i].name + ' ' + name; };
  const controls = function (from, i, toggle, stateName) {
    icons(from, stateName === 'start' ? 'pause' : 'play', toggle, null, true);
    if (i > 0) icons(from, 'minus', state(i - 1, stateName), null, true);
    if (i < 4) icons(from, 'plus', state(i + 1, stateName), null, true);
    layer(from, 'value', state(i, 'speed'), 'fade');
    icons(from, 'close', '18', 'fade');
  };
  SPEEDS.forEach(function (v, i) {
    wait(state(i, 'start'), 0.5, state(i, 'end'), 'scroll');
    wait(state(i, 'end'), 0.1, state(i, 'paused'), null);
    controls(state(i, 'start'), i, state(i, 'paused'), 'start');
    controls(state(i, 'end'), i, state(i, 'paused'), 'start');
    controls(state(i, 'paused'), i, state(i, 'start'), 'paused');
  });
  controls('27', 2, '28', 'start');
  controls('28', 2, '27', 'paused');
  const sheet = function (from, i, closed) {
    const chips = need(found(from).findOne(function (n) { return n.name === 'Chips'; }), from, 'Chips').children.slice().reverse();
    chips.forEach(function (c, k) { if (k !== i) add(c, click, state(k, 'speed'), null); });
    label(from, 'بدء التمرير', state(i, 'start'), 'fade');
    layer(from, 'Scrim', closed, 'fade');
  };
  SPEEDS.forEach(function (v, i) { sheet(state(i, 'speed'), i, state(i, 'paused')); });
  sheet('29', 2, '28');

  for (const job of Array.from(jobs.values())) await job.node.setReactionsAsync(job.reactions);

  const old = new Set(mine.map(function (n) { return n.id; }));
  const others = page.flowStartingPoints.filter(function (f) { return !old.has(f.nodeId); });
  page.flowStartingPoints = [
    { nodeId: found('01').id, name: 'Quran app' }, { nodeId: found('18').id, name: 'Mushaf' },
    { nodeId: found(state(2, 'start')).id, name: 'Auto scroll' },
    { nodeId: found('04').id, name: 'No connection' }, { nodeId: found('13').id, name: 'No bookmarks yet' }
  ].map(function (f) { return { nodeId: f.nodeId, name: f.name }; }).concat(others);
  return jobs.size;
}

async function build() {
  await loadVariables();
  const target = await choosePage();
  page = target.page;
  before = new Set(page.children.map(function (n) { return n.id; }));
  if (target.mine.length && figma.command !== 'rebuild') {
    await figma.setCurrentPageAsync(page);
    return 'The screens are already here. To replace them, run "Rebuild screens".';
  }
  await figma.setCurrentPageAsync(page);
  await loadFonts();
  await makeStyles();
  // Leave room if someone added their own work to this page.
  const offset = target.foreign.reduce(function (m, n) { return Math.max(m, n.y + n.height + 400); }, 0);
  await makeComponents(offset + (Math.ceil(SCREENS.length / 7) + Math.ceil(STATES.length / 7)) * (H + 160) + 300);
  const frames = [];
  const byName = {};
  const place = async function (list, firstRow) {
    for (let i = 0; i < list.length; i++) {
      step = 'building screen ' + list[i][0];
      const s = finish(await list[i][1]());
      s.name = list[i][0];
      const x = (i % 7) * (W + 80);
      const y = offset + (firstRow + Math.floor(i / 7)) * (H + 160);
      own(s, x, y);
      const label = await text(list[i][0], 'mdb', 'muted', 'LEFT');
      own(label, x, y - 40);
      byName[s.name] = s;
      frames.push(s);
    }
  };
  await place(SCREENS, 0);
  await place(STATES, Math.ceil(SCREENS.length / 7));
  // A problem with the links should not cost the user the finished screens.
  step = 'linking the prototype';
  let linked;
  try { linked = 'Prototype ready with ' + (await linkPrototype(byName, target.mine)) + ' links.'; }
  catch (e) { console.error(e); linked = 'The screens are complete, but the prototype links stopped: ' + (e && e.message ? e.message : e); }
  let extra;
  try {
    extra = (await addSettings(byName, 7 * (W + 80) + 120, offset)) + ' settings screens added.';
    extra += ' ' + (await addCheck(byName, 13 * (W + 80) + 240, offset)) + ' recitation check screens added.';
    await keepCardsWhite(made.filter(function (n) { return n.type === 'FRAME'; }));
  }
  catch (e) { console.error(e); extra = 'Stopped while ' + step + ': ' + (e && e.message ? e.message : e); }
  // The new version is complete, so the previous one can go.
  step = 'removing the previous version';
  for (const n of target.mine) if (!n.removed) n.remove();
  figma.currentPage.selection = [];
  figma.viewport.scrollAndZoomIntoView(frames);
  return 'Done: ' + SCREENS.length + ' screens. Font: ' + uiFont.family + '. ' + linked + ' ' + extra;
}

// Puts the logo on the existing Welcome screen and changes nothing else.
async function updateLogo() {
  await loadVariables();
  const target = await choosePage();
  step = 'finding the Welcome screen';
  const welcome = target.mine.find(function (n) { return n.name === '01 Welcome'; });
  if (!welcome) throw new Error('"01 Welcome" was not found. Run "Build screens" first.');
  const art = welcome.findOne(function (n) { return n.type === 'FRAME' && n.name === 'Artwork'; });
  if (!art) throw new Error('The "Artwork" layer was not found on "01 Welcome".');
  await figma.setCurrentPageAsync(target.page);
  step = 'adding the logo';
  const old = art.children.filter(function (n) { return ['star', 'icon/book', 'Logo'].indexOf(n.name) >= 0; });
  const mark = logo(200);
  try { art.appendChild(mark); } catch (e) { mark.remove(); throw e; }
  for (const n of old) n.remove();
  figma.currentPage.selection = [mark];
  figma.viewport.scrollAndZoomIntoView([welcome]);
  return 'Done: the new logo is on the Welcome screen.';
}

// Changes the font of the title styles, so every title on every screen follows. Sizes stay the same.
async function updateTitleFont() {
  step = 'changing the title font';
  const font = findTitleFont((await figma.listAvailableFontsAsync()).map(function (f) { return f.fontName; }));
  if (!font) throw new Error('Figma cannot see "thmanyah serif display" Bold. Restart the Figma desktop app and try again.');
  const names = ['Quran/Heading/h4', 'Quran/Heading/h5', 'Quran/Body/lg-strong', 'Quran/Surah name'];
  const found = (await figma.getLocalTextStylesAsync()).filter(function (s) { return names.indexOf(s.name) >= 0; });
  const missing = names.filter(function (n) { return !found.some(function (s) { return s.name === n; }); });
  if (missing.length) throw new Error('These text styles were not found: ' + missing.join(', '));
  await figma.loadFontAsync(font);
  for (const s of found) await figma.loadFontAsync(s.fontName);
  const old = found.map(function (s) { return s.fontName; });
  try { for (const s of found) s.fontName = font; }
  catch (e) { found.forEach(function (s, i) { s.fontName = old[i]; }); throw e; }
  return 'Done: all titles now use the font of the logo.';
}

// Reads text styles that an earlier build created.
async function useStyles(list) {
  step = 'loading the text styles';
  const local = await figma.getLocalTextStylesAsync();
  for (const x of list) {
    const s = local.find(function (l) { return l.name === 'Quran/' + x[1]; });
    if (!s) throw new Error('The text style "Quran/' + x[1] + '" was not found.');
    await figma.loadFontAsync(s.fontName);
    styles[x[0]] = s;
  }
}

// Redesigns the card on the existing Surah screen. Keeps the card and its button, and so their links.
async function updateSurahCard() {
  await loadVariables();
  const target = await choosePage();
  step = 'finding the surah card';
  const root = target.mine.find(function (n) { return n.name === '08 Surah'; });
  if (!root) throw new Error('"08 Surah" was not found. Run "Build screens" first.');
  const card = root.findOne(function (n) { return n.type === 'FRAME' && n.name === 'Surah header'; });
  const play = card && card.findOne(function (n) { return n.name === 'Button'; });
  if (!play) throw new Error('The "Surah header" card or its "Button" was not found on "08 Surah".');
  await useStyles([['name', 'Surah name'], ['lgb', 'Body/lg-strong'], ['sm', 'Body/sm'], ['ayah', 'Ayah/md']]);
  await figma.setCurrentPageAsync(target.page);
  step = 'redesigning the surah card';
  const parts = [];
  try {
    parts.push(await surahCardTop());
    parts.push(await basmala());
  } catch (e) { parts.forEach(function (n) { n.remove(); }); throw e; }
  const content = card.parent;
  const old = card.children.filter(function (n) { return n.id !== play.id; })
    .concat(content.children.filter(function (n) { return n.name === 'Basmala'; }));
  card.insertChild(0, parts[0]);
  for (const n of old) n.remove();
  for (const k of ['itemSpacing', 'paddingTop', 'paddingRight', 'paddingBottom', 'paddingLeft']) {
    card[k] = 16;
    card.setBoundVariable(k, vars[SPACE[16]]);
  }
  card.clipsContent = true;
  fill(play);
  finish(card);
  starRipple(card);
  content.insertChild(content.children.indexOf(card) + 1, parts[1]);
  parts[1].textAutoResize = 'HEIGHT';
  parts[1].layoutSizingHorizontal = 'FILL';
  figma.currentPage.selection = [card];
  figma.viewport.scrollAndZoomIntoView([root]);
  return 'Done: the surah card has its new design.';
}

// Redesigns the cards above the surah list, on every copy of the home screen. The surah list, the
// button and the Mushaf card itself stay, and so do their links.
async function updateHome() {
  await loadVariables();
  const target = await choosePage();
  step = 'finding the home screen';
  const jobs = [];
  target.mine.forEach(function (root) {
    if (root.type !== 'FRAME') return;
    const find = function (name) { return root.findOne(function (n) { return n.type === 'FRAME' && n.name === name; }); };
    const hero = find('Last read'), mushaf = find('Open Mushaf');
    const resume = hero && hero.findOne(function (n) { return n.name === 'Button'; });
    if (hero && mushaf && resume) jobs.push({ root: root, hero: hero, mushaf: mushaf, resume: resume });
  });
  if (!jobs.some(function (j) { return j.root.name === '02 Home'; })) throw new Error('The cards were not found on "02 Home".');
  await useStyles([['h5', 'Heading/h5'], ['lgb', 'Body/lg-strong'], ['smb', 'Body/sm-strong'], ['sm', 'Body/sm']]);
  await figma.setCurrentPageAsync(target.page);
  step = 'redesigning the top of the home screen';
  for (const j of jobs) {
    const loose = [];
    let last, book;
    try {
      last = await lastReadParts();
      loose.push(last.top, last.progress);
      book = await mushafCardParts();
      loose.push(book.labels, book.art);
      if (/Latin numbers/.test(j.root.name)) for (const n of [last.top, last.progress, book.labels]) await latinNumbers(n);
    } catch (e) { loose.forEach(function (n) { n.remove(); }); throw e; }
    const old = j.hero.children.concat(j.mushaf.children).filter(function (n) { return n.id !== j.resume.id; });
    fillLastRead(j.hero, j.resume, last);
    fillMushafCard(j.mushaf, book);
    for (const n of old) n.remove();
    finish(j.hero);
    finish(j.mushaf);
  }
  figma.currentPage.selection = [];
  figma.viewport.scrollAndZoomIntoView([jobs.find(function (j) { return j.root.name === '02 Home'; }).root]);
  return 'Done: the top of the home screen has its new design.';
}

// Redesigns the two existing player screens. Keeps the reciter and play buttons, and so their links.
async function updatePlayer() {
  await loadVariables();
  const target = await choosePage();
  step = 'finding the player screens';
  const jobs = [['10 Player - playing', 'icon/pause'], ['11 Player - paused', 'icon/play']].map(function (x) {
    const root = target.mine.find(function (n) { return n.name === x[0]; });
    if (!root) throw new Error('"' + x[0] + '" was not found. Run "Build screens" first.');
    const content = root.findOne(function (n) { return n.type === 'FRAME' && n.name === 'Content'; });
    const reciter = content && content.findOne(function (n) { return n.name === 'Change reciter'; });
    const symbol = content && content.findOne(function (n) { return n.name === x[1]; });
    if (!reciter || !symbol || symbol.parent.name !== 'circle') throw new Error('The reciter or play button was not found on "' + x[0] + '".');
    return { root: root, content: content, reciter: reciter, play: symbol.parent };
  });
  await useStyles([['name', 'Surah name'], ['h5', 'Heading/h5'], ['mdb', 'Body/md-strong'], ['smb', 'Body/sm-strong'], ['xs', 'Body/xs'], ['ayah', 'Ayah/md']]);
  await figma.setCurrentPageAsync(target.page);
  step = 'redesigning the player';
  for (const j of jobs) {
    const parts = await playerParts();
    const old = j.content.children.slice();
    for (const k of playerKids(parts, j.reciter, j.play)) j.content.appendChild(k);
    for (const n of old) n.remove();
    j.content.itemSpacing = 16;
    j.content.setBoundVariable('itemSpacing', vars[SPACE[16]]);
    j.content.primaryAxisAlignItems = 'SPACE_BETWEEN';
    finish(j.content);
  }
  figma.currentPage.selection = jobs.map(function (j) { return j.root; });
  figma.viewport.scrollAndZoomIntoView(figma.currentPage.selection);
  return 'Done: the player has its new design.';
}

// Adds the settings screens to a file that was built without them.
async function updateSettings() {
  await loadVariables();
  const target = await choosePage();
  page = target.page;
  if (page.children.some(function (n) { return n.name === '30 Language and numbers'; })) return 'The settings screens are already here.';
  step = 'finding the existing screens and components';
  await figma.setCurrentPageAsync(page);
  const component = function (name) {
    const n = target.mine.find(function (m) { return m.name === name; });
    if (!n) throw new Error('"' + name + '" was not found. Run "Build screens" first.');
    return n;
  };
  const reuse = function (name, map) {
    const node = component(name);
    const all = Object.keys(node.componentPropertyDefinitions);
    const keys = {};
    Object.keys(map).forEach(function (k) {
      keys[k] = all.find(function (d) { return d.split('#')[0] === map[k]; });
      if (!keys[k]) throw new Error('"' + name + '" has no property "' + map[k] + '".');
    });
    return { node: node, keys: keys };
  };
  Q.status = reuse('Quran/Status Bar', {});
  Q.bar = reuse('Quran/App Bar', { title: 'Title' });
  Q.row = reuse('Quran/Surah Row', { name: 'Name', meta: 'Details', num: 'Number' });
  const menuLabel = component('Quran/Menu Item').findOne(function (n) { return n.type === 'TEXT' && (n.characters === 'اللغة' || n.characters === 'اللغة والأرقام'); });
  if (!menuLabel) throw new Error('The language entry was not found in "Quran/Menu Item".');
  await useStyles([['h4', 'Heading/h4'], ['h5', 'Heading/h5'], ['mdb', 'Body/md-strong'], ['md', 'Body/md'], ['smb', 'Body/sm-strong'], ['sm', 'Body/sm'], ['xs', 'Body/xs']]);
  const byName = {};
  target.mine.forEach(function (n) { if (n.type === 'FRAME') byName[n.name] = n; });
  // To the right of whatever is on those rows already.
  const y = byName['01 Welcome'] ? byName['01 Welcome'].y : 0;
  const x = page.children.reduce(function (m, n) { return n.y < y + 3 * (H + 160) && n.y + n.height > y - 60 ? Math.max(m, n.x + n.width) : m; }, 0) + 160;
  const had = menuLabel.characters;
  const start = made.length;
  const existing = new Set(page.children.map(function (n) { return n.id; }));
  try {
    await figma.loadFontAsync(menuLabel.fontName);
    menuLabel.characters = 'اللغة والأرقام';
    const count = await addSettings(byName, x, y);
    figma.currentPage.selection = [];
    figma.viewport.scrollAndZoomIntoView(made.slice(start));
    return 'Done: ' + count + ' new screens for language, numbers, theme and about.';
  } catch (e) {
    for (const n of made.splice(start)) if (!n.removed) n.remove();
    for (const n of page.children.slice()) if (!existing.has(n.id)) n.remove();
    if (menuLabel.characters !== had) menuLabel.characters = had;
    throw e;
  }
}

async function updateCardColors() {
  await loadVariables();
  const target = await choosePage();
  const count = await keepCardsWhite(target.mine.filter(function (n) { return n.type === 'FRAME'; }));
  if (!count) throw new Error('No blue cards were found.');
  return 'Done: the blue cards stay white in the dark theme.';
}

// Adds the recitation check, or replaces the version of an earlier run.
async function updateCheck() {
  await loadVariables();
  const target = await choosePage();
  page = target.page;
  step = 'finding the existing screens and components';
  await figma.setCurrentPageAsync(page);
  await loadFonts();
  await useStyles([['h5', 'Heading/h5'], ['lgb', 'Body/lg-strong'], ['mdb', 'Body/md-strong'], ['md', 'Body/md'], ['smb', 'Body/sm-strong'], ['sm', 'Body/sm'], ['xs', 'Body/xs'], ['ayah', 'Ayah/md']]);
  const component = function (name) {
    const n = target.mine.find(function (m) { return m.name === name; });
    if (!n) throw new Error('"' + name + '" was not found. Run "Build screens" first.');
    return n;
  };
  Q.status = { node: component('Quran/Status Bar'), keys: {} };
  Q.bar = { node: component('Quran/App Bar'), keys: {} };
  const byName = {};
  const current = page.children.slice();
  current.forEach(function (n) { if (n.type === 'FRAME' && n.getPluginData(TAG) === '1') byName[n.name] = n; });
  // The screens of an earlier run and their labels, which carry the same names.
  const old = current.filter(function (n) {
    return n.getPluginData(TAG) === '1' && CHECK_SCREENS.indexOf(n.type === 'TEXT' ? n.characters : n.name) >= 0;
  });
  const first = byName[CHECK_SCREENS[0]];
  const y = first ? first.y : byName['01 Welcome'] ? byName['01 Welcome'].y : 0;
  const x = first ? first.x : current.reduce(function (m, n) { return n.y < y + H && n.y + n.height > y - 60 ? Math.max(m, n.x + n.width) : m; }, 0) + 160;
  const start = made.length;
  const existing = new Set(current.map(function (n) { return n.id; }));
  try {
    const count = await addCheck(byName, x, y);
    for (const n of old) n.remove();
    figma.currentPage.selection = [];
    figma.viewport.scrollAndZoomIntoView(made.slice(start));
    return 'Done: ' + count + ' screens for the recitation check.';
  } catch (e) {
    for (const n of made.splice(start)) if (!n.removed) n.remove();
    for (const n of page.children.slice()) if (!existing.has(n.id)) n.remove();
    throw e;
  }
}

// The parts are independent, so a problem in one does not stop the others.
async function updateDesign() {
  const messages = [];
  for (const part of [updateTitleFont, updateLogo, updateSurahCard, updatePlayer, updateHome, updateSettings, updateCardColors, updateCheck]) {
    try { messages.push(await part()); }
    catch (e) { console.error(e); messages.push('Stopped while ' + step + ': ' + (e && e.message ? e.message : e)); }
  }
  return messages.join(' ');
}

(figma.command === 'update' ? updateDesign() : build()).then(function (message) {
  figma.closePlugin(message);
}).catch(function (e) {
  const message = 'Stopped while ' + step + ': ' + (e && e.message ? e.message : e);
  console.error(message, e);
  // Undo the partial build, including loose layers not yet placed in a screen.
  try {
    for (const n of made) if (!n.removed) n.remove();
    for (const s of newStyles) s.remove();
    if (page && before && figma.currentPage.id === page.id) {
      for (const n of page.children.slice()) if (!before.has(n.id)) n.remove();
    }
  } catch (err) { console.error(err); }
  figma.closePlugin(message);
});
