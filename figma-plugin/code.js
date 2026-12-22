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
  uiFont.name = pick([['Amiri', 'Bold'], ['Scheherazade New', 'Bold'], [uiFont.family, uiFont.strong]]);
  await figma.loadFontAsync({ family: uiFont.family, style: uiFont.regular });
  await figma.loadFontAsync({ family: uiFont.family, style: uiFont.strong });
  await figma.loadFontAsync(uiFont.ayah);
  await figma.loadFontAsync(uiFont.name);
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
  await ui('h4', 'Heading/h4', 32, true);
  await ui('h5', 'Heading/h5', 24, true);
  await ui('lgb', 'Body/lg-strong', 20, true);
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
  await add('name', 'Surah name', uiFont.name, 32, 48, false);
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
    await item('Language', 'translate', 'اللغة', 'العربية'), await item('Reciter', 'reciter', 'القارئ', 'مشاري العفاسي'), await item('Riwaya', 'riwaya', 'الرواية', 'حفص'), await item('Text size', 'textSize', 'حجم الخط', 'متوسط'), await item('Theme', 'moon', 'المظهر', 'فاتح'), await item('About', 'info', 'عن التطبيق', ' ')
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

async function homeKids() {
  const hero = box('V', { name: 'Last read', p: [16, 16, 16, 16], gap: 8, r: 16, fill: 'pri', clip: true }, [
    box('H', { gap: 8, name: 'label' }, [await icon('book', 'white', 20), await text('آخر قراءة', 'sm', 'white')]),
    await text('سورة الملك', 'h5', 'white'),
    await text('الآية ٣', 'sm', 'white'),
    await button('متابعة القراءة', 'Secondary', 'md')
  ]);
  const deco = starShape(170, 'white');
  deco.opacity = 0.15;
  hero.appendChild(deco);
  deco.layoutPositioning = 'ABSOLUTE';
  deco.x = -36;
  deco.y = 28;
  return [
    use(Q.status), appBar('Home', 'القرآن الكريم'),
    body([
      fill(box('V', { gap: 4, name: 'Greeting' }, [await text('السلام عليكم', 'h5', 'heading'), await text('واصل القراءة من حيث توقفت', 'sm', 'muted')])),
      fill(hero),
      fill(box('H', { name: 'Open Mushaf', p: [12, 16, 12, 16], gap: 12, r: 16, fill: 'priBg' }, [
        await icon('mushaf', 'pri'),
        fill(box('V', { gap: 4, name: 'labels' }, [fill(await text('المصحف الكامل', 'mdb', 'heading')), fill(await text('٦٠٤ صفحات • ٣٠ جزءًا', 'sm', 'muted'))])),
        await icon('caret', 'muted', 20)
      ])),
      await sectionTitle('السور', '١١٤ سورة'),
      fill(box('V', { name: 'Surah list' }, [
        surah('١', 'سورة الفاتحة', 'مكية • ٧ آيات'), surah('٢', 'سورة البقرة', 'مدنية • ٢٨٦ آية'), surah('٣', 'سورة آل عمران', 'مدنية • ٢٠٠ آية'),
        surah('٤', 'سورة النساء', 'مدنية • ١٧٦ آية'), surah('٥', 'سورة المائدة', 'مدنية • ١٢٠ آية'), surah('٦', 'سورة الأنعام', 'مكية • ١٦٥ آية')
      ]))
    ])
  ];
}

async function surahBanner() {
  return fill(box('V', { name: 'Surah header', p: [24, 16, 24, 16], gap: 8, r: 16, fill: 'pri', al: 'CENTER' }, [
    await text('سورة الملك', 'name', 'white', 'CENTER'),
    await text('مكية • ٣٠ آية', 'sm', 'white', 'CENTER'),
    await text(AYAH.bismillah, 'ayah', 'white', 'CENTER'),
    await button('تشغيل السورة', 'Secondary', 'md', 'play')
  ]));
}

async function playerScreen(playing) {
  const art = box('H', { name: 'Artwork', w: 200, h: 200, r: 20, fill: 'priBg', just: 'CENTER' }, [await icon('book', 'pri', 56)]);
  const s = starShape(168, 'pri');
  art.insertChild(0, s);
  s.layoutPositioning = 'ABSOLUTE';
  s.x = 16;
  s.y = (200 - s.height) / 2;
  return screen([
    use(Q.status), appBar('Plain', 'التلاوة'),
    body([
      art,
      fill(box('V', { gap: 4, name: 'Now playing', al: 'CENTER' }, [
        await text('سورة الملك', 'h5', 'heading', 'CENTER'), await text('الآية ٢ من ٣٠', 'sm', 'muted', 'CENTER'),
        box('H', { name: 'Change reciter', p: [8, 12, 8, 12], gap: 8, r: 99, fill: 'priBg' }, [await text('مشاري راشد العفاسي', 'smb', 'pri'), await icon('down', 'pri', 16)])
      ])),
      fill(await text(AYAH.m2, 'ayah', 'heading', 'CENTER', 'ayah')),
      box('V', { gap: 8, name: 'Timeline', w: 333 }, [
        await progress('40'),
        fill(box('H', { just: 'SPACE_BETWEEN', name: 'times' }, [await text('٠:٠٦', 'xs', 'muted'), await text('٠:١٥', 'xs', 'muted')]))
      ]),
      box('H', { gap: 24, name: 'Controls' }, [
        await icon('repeat', 'muted'), await icon('toRight', 'heading', 32),
        await circle(72, 'pri', await icon(playing ? 'pause' : 'play', 'white', 32)),
        await icon('toLeft', 'heading', 32), await icon('volume', 'muted')
      ])
    ], { gap: 24, al: 'CENTER', just: 'CENTER' })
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
    const art = box('H', { name: 'Artwork', w: 240, h: 240, just: 'CENTER' }, [await icon('book', 'pri', 80)]);
    const s = starShape(240, 'pri');
    art.insertChild(0, s);
    s.layoutPositioning = 'ABSOLUTE';
    s.x = 0;
    s.y = (240 - s.height) / 2;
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
    return screen([use(Q.status), appBar('Reader', 'سورة الملك'), body([await surahBanner(), ayahCard('١', AYAH.m1), ayahCard('٢', AYAH.m2), ayahCard('٣', AYAH.m3)])]);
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
  // The new version is complete, so the previous one can go.
  step = 'removing the previous version';
  for (const n of target.mine) if (!n.removed) n.remove();
  figma.currentPage.selection = [];
  figma.viewport.scrollAndZoomIntoView(frames);
  return 'Done: ' + SCREENS.length + ' screens. Font: ' + uiFont.family + '. ' + linked;
}

build().then(function (message) {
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
