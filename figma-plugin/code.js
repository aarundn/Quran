// Builds the Quran app screens from the variables, icons and components of the
// "Arabic Design System" file. Only adds content to a blank divider page, and
// only ever deletes nodes that it created itself (tagged with plugin data).

// "Build glass style" draws the same screens in the style of the glass-style skill, on the other blank page.
const GLASS = figma.command === 'glass';
if (GLASS) figma.skipInvisibleInstanceChildren = true; // much faster searches
const TAG = GLASS ? 'quran-glass' : 'quran-generated';
const PAGES = GLASS ? ['4:10'] : ['4:9', '4:10']; // the two blank divider pages
const STYLE_PREFIX = GLASS ? 'Quran Glass/' : 'Quran/';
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

const SHEET = GLASS ? { speed: 320, size: 392, notice: 344, check: 464 } : { speed: 296, size: 352, notice: 320, check: 424 };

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
  if (GLASS) useThmanyah(all);
  if (!uiFont) throw new Error('Neither IBM Plex Sans Arabic nor Noto Sans Arabic is available.');
  uiFont.ayah = pick([['Amiri Quran', 'Regular'], ['Amiri', 'Regular'], ['Scheherazade New', 'Regular']]);
  // Titles use the font of the logo. It is too fine for small text and lacks some Quran marks.
  if (!GLASS) uiFont.title = findTitleFont(all) || { family: uiFont.family, style: uiFont.strong };
  await figma.loadFontAsync({ family: uiFont.family, style: uiFont.regular });
  await figma.loadFontAsync({ family: uiFont.family, style: uiFont.strong });
  await figma.loadFontAsync(uiFont.ayah);
  await figma.loadFontAsync(uiFont.title);
  if (GLASS) await figma.loadFontAsync(uiFont.strongTitle);
}

async function makeStyles() {
  step = 'creating text styles';
  const existing = await figma.getLocalTextStylesAsync();
  const add = async function (key, name, font, size, lineHeight, bind) {
    let s = existing.find(function (e) { return e.name === STYLE_PREFIX + name; });
    // A reused style may still use a font from an earlier run.
    if (s) await figma.loadFontAsync(s.fontName);
    else { s = figma.createTextStyle(); s.name = STYLE_PREFIX + name; newStyles.push(s); }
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
  if (GLASS) {
    await add('display', 'Display', uiFont.title, 52, 68, false);
    await add('h4', 'Heading/h4', uiFont.title, 40, 56, false);
    await add('h5', 'Heading/h5', uiFont.title, 28, 40, false);
    await add('lgb', 'Body/lg-strong', uiFont.title, 22, 32, false);
    await add('mdb', 'Body/md-strong', uiFont.strongTitle, 18, 28, false);
  } else {
    await add('h4', 'Heading/h4', uiFont.title, 32, 40, true);
    await add('h5', 'Heading/h5', uiFont.title, 24, 32, true);
    await add('lgb', 'Body/lg-strong', uiFont.title, 20, 28, true);
    await ui('mdb', 'Body/md-strong', 16, true);
  }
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
  const look = GLASS ? glassLook(o) : null;
  if (look && look.options) o = Object.assign({}, o, look.options);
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
  if (look && look.kind) glass(f, look.kind);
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
  if (GLASS && bg === 'priBg') { recolor(child, 'white'); return box('H', { name: 'icon tile', w: size, h: size, r: size > 48 ? 20 : 12, fill: 'pri', just: 'CENTER' }, [child]); }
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
  if (GLASS) glassButton(b, type);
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
  if (GLASS) glassField(i);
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

// ---------- glass style ----------
// Frosted glass over soft light, with Thmanyah for all text. The colors are still
// the variables of the design system, so the dark theme follows by itself.

const GRAIN = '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';
const QUIET = /Mushaf|[Ss]croll|Check - (listening|mistake)/; // the pages of the Mushaf: a plain background
const LISTS = ['Surah list', 'Results', 'Juz list', 'Recent searches'];
let quiet = false;
let grainHash = null;

// The font files are licensed for use, not for sharing: they have to be installed on the computer.
function useThmanyah(all) {
  const need = function (family, style) {
    const f = all.find(function (x) { return x.family.toLowerCase() === family && x.style === style; });
    if (!f) throw new Error('Figma cannot see "' + family + '" ' + style + '. Install it, restart the Figma desktop app and try again.');
    return f;
  };
  const regular = need('thmanyah serif text', 'Regular');
  need('thmanyah serif text', 'Bold');
  uiFont = { family: regular.family, regular: 'Regular', strong: 'Bold', native: false };
  uiFont.title = need('thmanyah serif display', 'Black');
  uiFont.strongTitle = need('thmanyah serif display', 'Bold');
}

// Figma ignores the opacity of a paint whose color is a variable. See-through paints use the value of
// the variable instead, and `darkTints` changes them on the dark screens.
const tintColors = {}; // key -> { light, dark }
async function loadTints() {
  step = 'reading the colors for the glass';
  const tokens = await figma.variables.getVariableCollectionByIdAsync(vars[COLOR.bg].variableCollectionId);
  for (const key of ['bg', 'pri', 'heading']) {
    tintColors[key] = {};
    for (const name of ['light', 'dark']) {
      const mode = tokens.modes.find(function (m) { return m.name.toLowerCase() === name; });
      if (!mode) throw new Error('The design system colors have no "' + name + '" mode.');
      let value = vars[COLOR[key]].valuesByMode[mode.modeId];
      while (value.type === 'VARIABLE_ALIAS') {
        const v = await figma.variables.getVariableByIdAsync(value.id);
        value = v.valuesByMode[mode.modeId] || Object.values(v.valuesByMode)[0];
      }
      tintColors[key][name] = { r: value.r, g: value.g, b: value.b };
    }
  }
}
function tint(key, opacity) {
  return opacity === 1 ? paint(key) : { type: 'SOLID', color: tintColors[key].light, opacity: opacity };
}
function darkTints(root) {
  const near = function (a, b) { return Math.abs(a.r - b.r) + Math.abs(a.g - b.g) + Math.abs(a.b - b.b) < 0.01; };
  const swap = function (p) {
    if (p.type === 'GRADIENT_LINEAR') return Object.assign({}, p, { opacity: 0.35 }); // the white shine of the edges
    if (p.type !== 'SOLID' || (p.boundVariables && p.boundVariables.color)) return p;
    const key = Object.keys(tintColors).find(function (k) { return near(p.color, tintColors[k].light); });
    return key ? Object.assign({}, p, { color: tintColors[key].dark }) : p;
  };
  for (const n of root.findAll(function (x) { return 'fills' in x; })) {
    for (const side of ['fills', 'strokes']) {
      if (!Array.isArray(n[side]) || !n[side].length) continue;
      const next = n[side].map(swap);
      if (JSON.stringify(next) !== JSON.stringify(n[side])) n[side] = next;
    }
  }
}
function fade(stops, transform, type) {
  return { type: type || 'GRADIENT_LINEAR', gradientTransform: transform, gradientStops: stops.map(function (s) { return { position: s[0], color: { r: 1, g: 1, b: 1, a: s[1] } }; }) };
}
// 'card', 'selected', or 'bar' for bars and sheets, which cover other content and so are less clear.
function glass(node, kind) {
  if (!grainHash) grainHash = figma.createImage(figma.base64Decode(GRAIN)).hash;
  const bar = kind === 'bar';
  node.fills = [
    tint('bg', bar ? 0.93 : 0.5), tint('pri', kind === 'selected' ? 0.2 : bar ? 0.06 : 0.1),
    { type: 'IMAGE', imageHash: grainHash, scaleMode: 'TILE', scalingFactor: 0.5, opacity: bar ? 0.25 : 0.5 }
  ];
  // A blue edge that shines white at two corners.
  node.strokes = kind === 'selected' ? [tint('pri', 1)] : [tint('pri', 0.4), fade([[0, 1], [0.3, 0], [0.65, 0], [1, 0.9]], [[0.5, 0.5, 0], [-0.5, 0.5, 0.5]])];
  node.strokeWeight = 1.5;
  node.strokeAlign = 'INSIDE';
  node.effects = [{ type: 'BACKGROUND_BLUR', blurType: 'NORMAL', radius: 26, visible: true }];
  return node;
}
// Which boxes of the normal design become glass, by what they looked like there.
function glassLook(o) {
  if (LISTS.indexOf(o.name) >= 0) return { kind: 'card', options: { p: [4, 16, 4, 16], r: 20 } };
  if (o.name === 'Page') return { options: { fill: null } };
  if (o.name === 'Screen' || o.name === 'Frame' || o.name === 'Mini screen') return null;
  if (o.fill === 'bg' && (o.w === W || o.name === 'Menu')) return { kind: 'bar', options: { stroke: null } };
  if (o.r === 16 && o.fill !== 'pri' && (o.fill || o.stroke)) return { kind: o.stroke === 'pri' ? 'selected' : 'card', options: { r: 20, stroke: null } };
  if (o.r === 99 && o.fill === 'sec' && o.w >= 32) return { kind: 'card' };
  return null;
}
function glassButton(b, type) {
  b.cornerRadius = 12;
  if (type === 'Primary') return;
  b.fills = [tint('bg', 0.45)];
  b.strokes = [tint('heading', 1)];
  b.strokeWeight = 1.5;
  b.strokeAlign = 'INSIDE';
}
function glassField(field) {
  const input = field.findOne(function (n) { return n.type === 'FRAME' && Array.isArray(n.strokes) && n.strokes.length > 0; });
  if (!input) return;
  glass(input, 'card');
  input.cornerRadius = 12;
}

// Puts a layer behind the content of an auto layout frame.
function behind(frame, node, x, y) {
  frame.insertChild(0, node);
  node.layoutPositioning = 'ABSOLUTE';
  node.x = x;
  node.y = y;
  return node;
}
function plain(name, w, h, clip) {
  const f = figma.createFrame();
  f.name = name;
  f.resize(w, h);
  f.fills = [];
  f.clipsContent = !!clip;
  return f;
}
function put(frame, node, x, y) { frame.appendChild(node); node.x = x; node.y = y; return node; }
function glow(frame, cx, cy, w, h, opacity, blur) {
  const e = figma.createEllipse();
  e.name = 'glow';
  e.resize(w, h);
  e.fills = [tint('pri', opacity)];
  e.effects = [{ type: 'LAYER_BLUR', blurType: 'NORMAL', radius: blur, visible: true }];
  return put(frame, e, cx - w / 2, cy - h / 2);
}
// A blue sun with light around it. It stands half behind a glass card.
function sun(size) {
  const f = plain('Sun', size, size);
  glow(f, size / 2, size / 2, size * 1.35, size * 1.35, 0.5, size * 0.5);
  const e = figma.createEllipse();
  e.name = 'sun';
  e.resize(size, size);
  e.fills = [tint('pri', 1)];
  put(f, e, 0, 0);
  return f;
}
// The content of a screen is clipped under the app bar, so the light of a sun goes behind the whole screen.
function liftGlow(s) {
  s.findAll(function (n) { return n.name === 'Sun'; }).forEach(function (n) {
    const light = n.findChild(function (c) { return c.name === 'glow'; });
    const x = light.absoluteTransform[0][2] - s.absoluteTransform[0][2], y = light.absoluteTransform[1][2] - s.absoluteTransform[1][2];
    behind(s, light, x, y);
  });
}
function makeScenes(y) {
  step = 'building the lit backgrounds';
  const f = plain('Quran/Scene/Light', W, H, true);
  glow(f, W, 20, 300, 260, 0.34, 130);
  glow(f, 0, 620, 260, 320, 0.26, 130);
  glow(f, W, H, 300, 240, 0.3, 130);
  const c = figma.createComponentFromNode(f);
  c.description = 'Background of the screens: soft light from the corners. The pages of the Mushaf stay plain.';
  own(c, 3920, y);
  Q.sceneLight = { node: c, keys: {} };
}

function glassPath(name, d, w, h, kind) {
  const s = figma.createNodeFromSvg('<svg width="' + w + '" height="' + h + '" viewBox="0 0 ' + w + ' ' + h + '" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="' + d + '" fill="#000000"/></svg>');
  s.name = name;
  s.fills = [];
  s.clipsContent = false;
  glass(s.findOne(function (v) { return v.type === 'VECTOR'; }), kind || 'card');
  return s;
}
// A glass card with a tab on the right, like a paper folder. The first row of the content is the tab.
function folder(name, h, kids) {
  const w = INNER, t = 48, tab = 184, r = 22;
  const f = box('V', { name: name, w: w, h: h, p: [0, 16, 16, 16], gap: 12 }, kids);
  const a = w - tab;
  behind(f, glassPath('glass', 'M' + (w - r) + ' 0H' + (a + r) + 'C' + a + ' 0 ' + a + ' ' + t + ' ' + (a - r) + ' ' + t + 'H' + r + 'Q0 ' + t + ' 0 ' + (t + r) +
    'V' + (h - r) + 'Q0 ' + h + ' ' + r + ' ' + h + 'H' + (w - r) + 'Q' + w + ' ' + h + ' ' + w + ' ' + (h - r) + 'V' + r + 'Q' + w + ' 0 ' + (w - r) + ' 0Z', w, h), 0, 0);
  return f;
}
async function folderTab(iconName, label) {
  return box('H', { name: 'Tab', h: 48, gap: 8 }, [await icon(iconName, 'pri', 20), await text(label, 'mdb', 'pri')]);
}

async function glassHomeKids() {
  const w = 152, done = Math.round(w * 3 / 30);
  const bar = plain('Progress', w, 4);
  [['track', w, 0.25], ['read', done, 1]].forEach(function (x) {
    const n = box('H', { name: x[0], w: x[1], h: 4, r: 99, fill: 'pri' }, []);
    n.opacity = x[2];
    put(bar, n, w - x[1], 0);
  });
  const hero = folder('Last read', 212, [
    await folderTab('book', 'آخر قراءة'),
    fill(box('H', { name: 'Surah', gap: 16 }, [fill(await text('سورة الملك', 'name', 'heading')), await medallion('٦٧', 64, 'lgb')])),
    fill(box('H', { name: 'Continue', gap: 16 }, [
      fill(await button('متابعة القراءة', 'Primary', 'md')),
      box('V', { name: 'Reading progress', w: w, gap: 8 }, [await text('الآية ٣ من ٣٠', 'sm', 'body'), bar])
    ]))
  ]);
  const mushaf = box('H', { name: 'Open Mushaf', r: 16, fill: 'priBg', clip: true }, []);
  fillMushafCard(mushaf, await mushafCardParts());
  const content = body([
    fill(box('V', { name: 'Greeting' }, [await text('الســـلام عليكم', 'h4', 'heading'), await text('واصل القراءة من حيث توقفت', 'md', 'muted')])),
    fill(hero), fill(mushaf),
    await sectionTitle('السور', '١١٤ سورة'),
    fill(box('V', { name: 'Surah list' }, [
      surah('١', 'سورة الفاتحة', 'مكية • ٧ آيات'), surah('٢', 'سورة البقرة', 'مدنية • ٢٨٦ آية'), surah('٣', 'سورة آل عمران', 'مدنية • ٢٠٠ آية'),
      surah('٤', 'سورة النساء', 'مدنية • ١٧٦ آية'), surah('٥', 'سورة المائدة', 'مدنية • ١٢٠ آية'), surah('٦', 'سورة الأنعام', 'مكية • ١٦٥ آية')
    ]))
  ]);
  behind(content, sun(140), 36, 76);
  return [use(Q.status), appBar('Home', 'القرآن الكريم'), content];
}

async function glassSurahBanner() {
  const card = folder('Surah header', 212, [
    await folderTab('book', 'الجزء ٢٩'),
    fill(box('H', { name: 'Surah', gap: 16 }, [
      fill(box('V', { name: 'labels' }, [fill(await text('سورة الملك', 'name', 'heading', 'RIGHT', 'name')), fill(await text('مكية • ٣٠ آية', 'sm', 'body', 'RIGHT', 'meta'))])),
      await medallion('٦٧', 64, 'lgb')
    ])),
    fill(await button('تشغيل السورة', 'Primary', 'md', 'play'))
  ]);
  return [fill(card), fill(await basmala())];
}

async function glassCover() {
  const w = INNER, h = 184;
  const cover = box('H', { name: 'Cover', w: w, h: h, just: 'CENTER' }, [await text('الملك', 'name', 'white', 'CENTER', 'name')]);
  const star = starShape(148, 'white');
  star.name = 'star';
  behind(cover, star, (w - star.width) / 2, (h - star.height) / 2);
  behind(cover, sun(h), (w - h) / 2, 0);
  return cover;
}

// ---------- glass style: onboarding ----------

// As on the first screen of the portfolio: the picture in its light, big words under it, one button.
async function welcome(at, art, title, message, action) {
  const dots = box('H', { name: 'Pages', gap: 8 }, [0, 1, 2].map(function (i) {
    const d = box('H', { name: 'dot', w: i === at ? 24 : 8, h: 8, r: 99, fill: 'pri' }, []);
    d.opacity = i === at ? 1 : 0.3;
    return d;
  }));
  const s = screen([
    use(Q.status),
    fill(stretch(box('V', { name: 'Content', p: [420, 24, 0, 24], gap: 8, just: 'CENTER', al: 'CENTER' }, [
      fill(await text(title, 'display', 'heading', 'CENTER', 'title')),
      fill(await text(message, at === 2 ? 'md' : 'mdb', at === 2 ? 'body' : 'pri', 'CENTER', 'message'))
    ]))),
    dots,
    fill(box('V', { name: 'Actions', p: [24, 24, 32, 24] }, [fill(await button(action, 'Primary', 'lg'))]))
  ]);
  s.insertChild(1, art);
  art.layoutPositioning = 'ABSOLUTE';
  art.x = 0;
  art.y = 48;
  return s;
}
function artwork() {
  const f = plain('Artwork', W, 420);
  return f;
}
// Turns a layer around its middle.
function turned(frame, node, cx, cy, degrees) {
  frame.appendChild(node);
  const a = degrees * Math.PI / 180, c = Math.cos(a), s = Math.sin(a), w = node.width / 2, h = node.height / 2;
  node.relativeTransform = [[c, -s, cx - w * c + h * s], [s, c, cy - w * s - h * c]];
  return node;
}

// One line through the three pages, from the Mushaf to the small heart. Each page shows its part.
function joiningLine(art, at) {
  const H = 420, heart = 0.5 - 88 / W;
  const p = function (pages, part) { return ((1 - (pages - at)) * W).toFixed(1) + ' ' + (part * H).toFixed(1); };
  const d = 'M' + p(0.5, 0.75) + 'C' + [p(0.15, 0.98), p(0.6, 1.08), p(1, 0.94), p(1.3, 0.835), p(1.6, 1.06), p(2, 0.94),
    p(2 + heart * 0.45, 0.94 - heart * 0.135), p(2 + heart, 1.05), p(2 + heart, 0.79)].join(' ');
  const part = plain('Joining line', W, H + 24, true);
  [[12, 0.15], [3, 0.7]].forEach(function (s) {
    const svg = figma.createNodeFromSvg('<svg width="' + W + '" height="' + H + '" viewBox="0 0 ' + W + ' ' + H + '" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="' + d + '" stroke="#000" stroke-width="' + s[0] + '" stroke-linecap="round"/></svg>');
    svg.clipsContent = false;
    svg.findAll(function (n) { return n.type === 'VECTOR'; }).forEach(function (v) { v.strokes = [tint('pri', s[1])]; });
    put(part, svg, 0, 0);
  });
  put(art, part, 0, 0);
}

// The same page in both riwayat, in front of the sun.
async function welcomeRead() {
  const art = artwork();
  joiningLine(art, 0);
  put(art, sun(270), 60, 70);
  const pages = plain('Mushaf pages', W, 420);
  const mask = figma.createRectangle();
  mask.name = 'fade';
  mask.resize(W, 420);
  mask.fills = [fade([[0, 1], [0.72, 1], [0.97, 0]], [[0, 1, 0], [-1, 0, 1]])];
  put(pages, mask, 0, 0);
  mask.isMask = true;
  [['warsh', 118, 9], [562, 232, -5]].forEach(function (p) {
    const inside = use(Q.pages[p[0]]);
    inside.rescale(0.58);
    const sheet = plain('Page ' + p[0], inside.width, inside.height, true);
    sheet.fills = [tint('bg', 1)];
    sheet.cornerRadius = 14;
    sheet.strokes = [tint('pri', 0.5)];
    sheet.strokeWeight = 1.5;
    sheet.effects = [{ type: 'DROP_SHADOW', color: { r: 0.05, g: 0.15, b: 0.4, a: 0.22 }, offset: { x: 0, y: 8 }, radius: 28, spread: 0, visible: true, blendMode: 'NORMAL' }];
    put(sheet, inside, 0, 0);
    turned(pages, sheet, p[1], 232, p[2]);
  });
  put(art, pages, 0, 0);
  return welcome(0, art, 'اقـــرأ\nالقرآن الكريم', 'بصفحات المصحف كما طُبعت،\nبروايتي حفص وورش', 'التالي');
}

// The real components: the chosen reciter, the ayah being recited and the player.
async function welcomeListen() {
  const art = artwork();
  joiningLine(art, 1);
  glow(art, W / 2, 210, 250, 250, 0.5, 90);
  const reciter = 'مشاري راشد العفاسي';
  const player = use(Q.mini, { title: 'سورة الإخلاص • الآية ١', reciter: reciter });
  player.cornerRadius = 20;
  const parts = box('V', { name: 'Listening', w: 342, gap: 12 }, [
    fill(use(Q.reciter, { name: reciter, detail: 'حفص عن عاصم', initial: 'م' }, 'State=Selected')),
    ayahCard('١', 'قُلۡ هُوَ ٱللَّهُ أَحَدٌ', true),
    fill(player)
  ]);
  put(art, parts, (W - 342) / 2, Math.max(0, (420 - parts.height) / 2));
  return welcome(1, art, 'استمـــع\nوتدبّـــر', 'اختر قارئك، وتابع التلاوة آية آية', 'التالي');
}

const HEART = 'M100 176C38 134 0 98 0 55C0 23 24 0 53 0C73 0 91 11 100 29C109 11 127 0 147 0C176 0 200 23 200 55C200 98 162 134 100 176Z';
function heart(name, w, solid) {
  const s = glassPath(name, HEART, 200, 176);
  const v = s.findOne(function (n) { return n.type === 'VECTOR'; });
  if (solid) { v.fills = [tint('pri', 1)]; v.effects = []; }
  s.rescale(w / 200);
  return s;
}
async function welcomePrayer() {
  const art = artwork();
  joiningLine(art, 2);
  put(art, sun(190), 158, 50);
  turned(art, heart('Glass heart', 236), 168, 220, -8);
  turned(art, heart('Small heart', 96, true), 292, 292, 12);
  return welcome(2, art, 'دعـــوة لأمي', 'صُنع هذا التطبيق بطلب من أمي، وهي مريضة. نرجو منكم الدعاء لها بالشفاء، وأن يحفظها الله هي وأبي.', 'ابدأ القراءة');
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
  if (GLASS) makeScenes(y);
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
  const shadow = GLASS ? null : (await figma.getLocalEffectStylesAsync()).find(function (e) { return e.name === 'lg'; });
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
  const s = box('V', { name: 'Screen', w: W, h: H, fill: 'bg', clip: true, al: 'CENTER' }, kids);
  if (GLASS && !quiet) {
    liftGlow(s);
    behind(s, use(Q.sceneLight), 0, 0);
  }
  return s;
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
  return fill(box('H', { name: 'Section title', just: 'SPACE_BETWEEN' }, [await text(title, GLASS ? 'lgb' : 'mdb', 'heading'), await text(note, 'sm', 'muted', 'LEFT')]));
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
  if (GLASS) return glassHomeKids();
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
  if (GLASS) return glassSurahBanner();
  const card = fill(box('V', { name: 'Surah header', p: [16, 16, 16, 16], gap: 16, r: 16, fill: 'pri', clip: true }, [
    await surahCardTop(), fill(await button('تشغيل السورة', 'Secondary', 'md', 'play'))
  ]));
  starRipple(card);
  return [card, fill(await basmala())];
}

// Player, top to bottom: cover, title, current ayah, timeline, controls, listening tools.
async function playerCover() {
  if (GLASS) return glassCover();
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
  const sheet = box('V', { name: 'Speed sheet', w: W, h: SHEET.speed, fill: 'bg', p: [12, 16, 24, 16], gap: 16, al: 'CENTER' }, [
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
  over(s, sheet, 0, H - SHEET.speed);
  return s;
}

async function textSizeSheet(s) {
  const scrim = box('H', { name: 'Scrim', w: W, h: H, fill: 'inverse' }, []);
  scrim.opacity = 0.5;
  const sheet = box('V', { name: 'Text size sheet', w: W, h: SHEET.size, fill: 'bg', p: [12, 16, 24, 16], gap: 16, al: 'CENTER' }, [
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
  sheet.y = H - SHEET.size;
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
    const content = body((await surahBanner()).concat([ayahCard('١', AYAH.m1), ayahCard('٢', AYAH.m2), ayahCard('٣', AYAH.m3)]));
    if (GLASS) behind(content, sun(150), 36, 8);
    return screen([use(Q.status), appBar('Reader', 'سورة الملك'), content]);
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
    const sheet = box('V', { name: 'Reciter notice', w: W, h: SHEET.notice, fill: 'bg', p: [24, 16, 24, 16], gap: 16, just: 'CENTER', al: 'CENTER' }, [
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
    sheet.y = H - SHEET.notice;
    return s;
  }],
  ['26 Mushaf - Warsh', async function () { return screen([use(Q.status), appBar('Plain', 'مصحف ورش'), mushafScroll(['warsh']), use(Q.tools)]); }],
  ['27 Mushaf - auto scroll', async function () { return autoScroll('Playing', 330); }],
  ['28 Mushaf - auto scroll paused', async function () { return autoScroll('Paused', 520); }],
  ['29 Auto scroll speed', async function () { return speedSheet(520, 2); }]
];

if (GLASS) SCREENS.splice(0, 1, ['01 Welcome - read', welcomeRead], ['01 Welcome - listen', welcomeListen], ['01 Welcome - prayer', welcomePrayer]);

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
    for (const n of root.findAll(function (x) { return x.type === 'FRAME' && (GLASS ? ['Cover', 'Logo'] : ['Last read', 'Surah header', 'Cover', 'Logo']).indexOf(x.name) >= 0; })) {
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
  for (const k of ['36', '37', '38', '39']) {
    modes.dark(out[k]);
    if (GLASS) darkTints(out[k]);
  }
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
  const sheet = box('V', { name: 'Check sheet', w: W, h: SHEET.check, fill: 'bg', p: [12, 16, 24, 16], gap: 16, al: 'CENTER' }, [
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
  over(root, sheet, 0, H - SHEET.check);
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
    quiet = QUIET.test(name);
    const s = finish(await makers[i]());
    quiet = false;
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

  if (GLASS) {
    label('01 Welcome - read', 'التالي', '01 Welcome - listen', 'fade');
    label('01 Welcome - listen', 'التالي', '01 Welcome - prayer', 'fade');
    label('01 Welcome - prayer', 'ابدأ القراءة', '03', 'fade');
  } else label('01', 'ابدأ القراءة', '03', 'fade');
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
    { nodeId: found(GLASS ? '01 Welcome - read' : '01').id, name: 'Quran app' }, { nodeId: found('18').id, name: 'Mushaf' },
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
  if (target.mine.length && figma.command !== 'rebuild' && !GLASS) {
    await figma.setCurrentPageAsync(page);
    return 'The screens are already here. To replace them, run "Rebuild screens".';
  }
  await figma.setCurrentPageAsync(page);
  await loadFonts();
  await makeStyles();
  if (GLASS) await loadTints();
  // Leave room if someone added their own work to this page.
  const offset = target.foreign.reduce(function (m, n) { return Math.max(m, n.y + n.height + 400); }, 0);
  await makeComponents(offset + (Math.ceil(SCREENS.length / 7) + Math.ceil(STATES.length / 7)) * (H + 160) + 300);
  const frames = [];
  const byName = {};
  const place = async function (list, firstRow) {
    for (let i = 0; i < list.length; i++) {
      step = 'building screen ' + list[i][0];
      quiet = QUIET.test(list[i][0]);
      const s = finish(await list[i][1]());
      quiet = false;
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
