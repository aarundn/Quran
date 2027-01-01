package com.example.quran.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.quran.common.components.mushaf.AutoScrollBar
import com.example.quran.common.components.mushaf.AutoScrollSpeed
import com.example.quran.common.components.mushaf.MushafPage
import com.example.quran.common.components.mushaf.MushafToolbar
import com.example.quran.common.components.mushaf.SpeedSheet
import com.example.quran.common.components.quran.AyahCard
import com.example.quran.common.components.quran.BookmarkCard
import com.example.quran.common.components.quran.LastReadCard
import com.example.quran.common.components.quran.MiniPlayer
import com.example.quran.common.components.quran.MushafEntryCard
import com.example.quran.common.components.quran.Basmala
import com.example.quran.common.components.quran.CurrentAyah
import com.example.quran.common.components.quran.LinkGroup
import com.example.quran.common.components.quran.LinkRow
import com.example.quran.common.components.quran.ListeningTools
import com.example.quran.common.components.quran.NowPlaying
import com.example.quran.common.components.quran.NumberStyleCard
import com.example.quran.common.components.quran.OptionRow
import com.example.quran.common.components.quran.PlayerControls
import com.example.quran.common.components.quran.PlayerCover
import com.example.quran.common.components.quran.PlayerTimeline
import com.example.quran.common.components.quran.ThemeCard
import com.example.quran.core.settings.AppTheme
import com.example.quran.common.components.quran.QuranMenuItem
import com.example.quran.common.components.quran.ReciterRow
import com.example.quran.common.components.quran.RiwayaCard
import com.example.quran.common.components.quran.SurahBanner
import com.example.quran.common.components.quran.SurahRow
import com.example.quran.common.components.quran.TextSizeSheet
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranFont
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.core.ui.theme.QuranTheme
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.MushafLine
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.MushafWord
import com.example.quran.domain.model.SurahInfo

private const val AYAH_1 = "تَبَارَكَ الَّذِي بِيَدِهِ الۡمُلۡكُ وَهُوَ عَلَىٰ كُلِّ شَيۡءٍ قَدِيرٌ"
private const val AYAH_2 = "الَّذِي خَلَقَ الۡمَوۡتَ وَالۡحَيَاةَ لِيَبۡلُوَكُمۡ أَيُّكُمۡ أَحۡسَنُ عَمَلًا ۚ وَهُوَ الۡعَزِيزُ الۡغَفُورُ"
private const val AYAH_SHARH = "إِنَّ مَعَ الۡعُسۡرِ يُسۡرًا"

@Preview(name = "Basics", widthDp = 390, locale = "ar")
@Composable
fun BasicsPreview() = Sample {
    var tab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    QuranTopBar({ AppName(32.dp) }, {}, navigationIcon = QuranIcons.Menu) { TopBarAction(QuranIcons.Search, "بحث") {} }
    QuranTopBar("سورة الملك", {}) {
        TopBarAction(QuranIcons.TextSize, "حجم الخط") {}
        TopBarAction(QuranIcons.Search, "بحث") {}
    }
    QuranTabs(listOf("السور", "الأجزاء", "الصفحات"), tab, { tab = it })
    Padded {
        QuranSearchField(query, { query = it }, "ابحث باسم السورة")
        QuranSearchField("الملك", {}, "ابحث باسم السورة")
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            QuranButton("حفظ", {})
            QuranButton("إلغاء", {}, type = QuranButtonType.Secondary)
            QuranButton("المزيد", {}, type = QuranButtonType.Tertiary)
            QuranButton("مسح", {}, type = QuranButtonType.Text)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm)) {
            QuranButton("تشغيل السورة", {}, size = QuranButtonSize.Medium, leadingIcon = QuranIcons.Play)
            QuranButton("حفظ", {}, size = QuranButtonSize.Medium, enabled = false)
        }
        QuranProgressBar({ 0.4f })
        SectionHeader("السور", note = "١١٤ سورة")
        SurahRowSkeleton()
        EmptyState(QuranIcons.Offline, "لا يوجد اتصال بالإنترنت", "تحقق من اتصالك بالشبكة ثم حاول مرة أخرى", "إعادة المحاولة", {})
    }
}

@Preview(name = "Surah", widthDp = 390, locale = "ar")
@Composable
fun SurahPreview() = Sample {
    Padded {
        LastReadCard(67, "سورة الملك", "الآية ٣ من ٣٠", 0.1f, {})
        MushafEntryCard("المصحف الكامل", "٦٠٤ صفحات • ٣٠ جزءًا", "تابع من صفحة ٥٦٢", {})
        Column {
            SurahRow(1, "سورة الفاتحة", "مكية • ٧ آيات", {})
            SurahRow(114, "سورة الناس", "مكية • ٦ آيات", {})
        }
        SurahBanner(67, "سورة الملك", "مكية • ٣٠ آية • الجزء ٢٩", {})
        Basmala()
        AyahCard(1, AYAH_1, {}, {}, {})
        AyahCard(2, AYAH_2, {}, {}, {}, playing = true, bookmarked = true, repeating = true, textSize = AyahTextSize.ExtraSmall)
        BookmarkCard("سورة الشرح • الآية ٦", AYAH_SHARH, {}, {})
    }
}

@Preview(name = "Reciters and player", widthDp = 390, locale = "ar")
@Composable
fun PlayerPreview() = Sample {
    var warsh by remember { mutableStateOf(false) }
    Padded {
        ReciterRow("مشاري راشد العفاسي", "مرتل", true, {}, onPreview = {})
        ReciterRow("محمود خليل الحصري", "مرتل", false, {})
        RiwayaCard(QuranFont.Hafs, "حفص عن عاصم", "مَٰلِكِ يَوۡمِ ٱلدِّينِ", "٦ قرّاء", !warsh, { warsh = false })
        RiwayaCard(QuranFont.WarshEastern, "ورش عن نافع", "مَلِكِ يَوْمِ اِ۬لدِّينِۖ", "٣ قرّاء", warsh, { warsh = true })
        QuranMenuItem(QuranIcons.Mushaf, "المصحف", {}, value = "٦٠٤ صفحات")
        QuranMenuItem(QuranIcons.Home, "الرئيسية", {})
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PlayerCover("الملك")
            NowPlaying("سورة الملك", "مشاري راشد العفاسي", {}, onBookmark = {})
            CurrentAyah("الآية ٢ من ٣٠", AYAH_2)
            PlayerTimeline(6_000, 15_000, {})
            PlayerControls(true, {}, {}, {})
            ListeningTools("1", false, false, {}, {}, {})
        }
    }
    MiniPlayer("سورة الملك • الآية ٢", "مشاري راشد العفاسي", true, { 0.4f }, {}, {}, {}, {})
}

@Preview(name = "Settings", widthDp = 390, locale = "ar")
@Composable
fun SettingsPreview() = Sample {
    var latin by remember { mutableStateOf(false) }
    var theme by remember { mutableStateOf(AppTheme.Light) }
    Padded {
        QuranLogo(96.dp)
        OptionRow("العربية", true, {})
        OptionRow("English", false, {})
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md)) {
            NumberStyleCard("١٢٣", "أرقام عربية", !latin, { latin = false }, Modifier.weight(1f))
            NumberStyleCard("123", "أرقام لاتينية", latin, { latin = true }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md)) {
            ThemeCard(AppTheme.Light, "فاتح", theme == AppTheme.Light, { theme = AppTheme.Light }, Modifier.weight(1f))
            ThemeCard(AppTheme.Dark, "داكن", theme == AppTheme.Dark, { theme = AppTheme.Dark }, Modifier.weight(1f))
            ThemeCard(AppTheme.System, "تلقائي", theme == AppTheme.System, { theme = AppTheme.System }, Modifier.weight(1f))
        }
        LinkGroup {
            LinkRow(QuranIcons.Mail, "تواصل معنا", {})
            LinkRow(QuranIcons.Privacy, "سياسة الخصوصية", {})
        }
    }
}

@Preview(name = "Mushaf", widthDp = 390, locale = "ar")
@Composable
fun MushafPreview() = Sample {
    var speed by remember { mutableStateOf(AutoScrollSpeed.X1) }
    var playing by remember { mutableStateOf(true) }
    MushafPage(samplePage.number, samplePage, "سورة الملك", bookmarked = true, recited = AyahRef(67, 2))
    MushafToolbar({}, {}, {}, {}, {}, bookmarked = true)
    AutoScrollBar(playing, speed, { playing = !playing }, { speed = it }, {}, {}, Modifier.padding(QuranSpacing.lg))
    AutoScrollBar(false, AutoScrollSpeed.X0_5, {}, {}, {}, {}, Modifier.padding(horizontal = QuranSpacing.lg))
}

@Preview(name = "Mushaf, large text", widthDp = 390, locale = "ar")
@Composable
fun MushafLargePreview() = Sample {
    MushafPage(samplePage.number, samplePage, "سورة الملك", textSize = AyahTextSize.Large, recited = AyahRef(67, 2))
}

@Preview(name = "Sheets", widthDp = 390, locale = "ar")
@Composable
fun SheetsPreview() = Sample {
    var size by remember { mutableStateOf(AyahTextSize.Medium) }
    var speed by remember { mutableStateOf(AutoScrollSpeed.X1_5) }
    TextSizeSheet(size, AYAH_SHARH, { size = it }, {}, { size = AyahTextSize.Medium })
    SpeedSheet(speed, { speed = it }, {})
}

@Preview(name = "Basics, dark", widthDp = 390, locale = "ar")
@Composable
private fun BasicsDark() = Dark { BasicsPreview() }

@Preview(name = "Surah, dark", widthDp = 390, locale = "ar")
@Composable
private fun SurahDark() = Dark { SurahPreview() }

@Preview(name = "Reciters and player, dark", widthDp = 390, locale = "ar")
@Composable
private fun PlayerDark() = Dark { PlayerPreview() }

@Preview(name = "Settings, dark", widthDp = 390, locale = "ar")
@Composable
private fun SettingsDark() = Dark { SettingsPreview() }

@Preview(name = "Mushaf, dark", widthDp = 390, locale = "ar")
@Composable
private fun MushafDark() = Dark { MushafPreview() }

private val alMulk = SurahInfo(67, "المُلك", "Al-Mulk", 30, medinan = false)

private val samplePage = MushafPage(
    number = 562,
    surah = alMulk,
    firstAyah = 1,
    juz = 29,
    lines = listOf(MushafLine.SurahTitle(alMulk), MushafLine.Basmala) + listOf(
        "تَبَـٰرَكَ ٱلَّذِى بِيَدِهِ ٱلۡمُلۡكُ وَهُوَ عَلَىٰ كُلِّ شَىۡءٍۢ قَدِيرٌ ۝١ ٱلَّذِى خَلَقَ",
        "ٱلۡمَوۡتَ وَٱلۡحَيَوٰةَ لِيَبۡلُوَكُمۡ أَيُّكُمۡ أَحۡسَنُ عَمَلًۭاۚ وَهُوَ ٱلۡعَزِيزُ ٱلۡغَفُورُ ۝٢",
        "ٱلَّذِى خَلَقَ سَبۡعَ سَمَـٰوَٰتٍۢ طِبَاقًۭاۖ مَّا تَرَىٰ فِى خَلۡقِ ٱلرَّحۡمَـٰنِ مِن",
        "تَفَـٰوُتٍۢۖ فَٱرۡجِعِ ٱلۡبَصَرَ هَلۡ تَرَىٰ مِن فُطُورٍۢ ۝٣ ثُمَّ ٱرۡجِعِ ٱلۡبَصَرَ كَرَّتَيۡنِ",
        "يَنقَلِبۡ إِلَيۡكَ ٱلۡبَصَرُ خَاسِئًۭا وَهُوَ حَسِيرٌۭ ۝٤ وَلَقَدۡ زَيَّنَّا ٱلسَّمَآءَ",
        "ٱلدُّنۡيَا بِمَصَـٰبِيحَ وَجَعَلۡنَـٰهَا رُجُومًۭا لِّلشَّيَـٰطِينِۖ وَأَعۡتَدۡنَا لَهُمۡ عَذَابَ",
        "ٱلسَّعِيرِ ۝٥ وَلِلَّذِينَ كَفَرُوا۟ بِرَبِّهِمۡ عَذَابُ جَهَنَّمَۖ وَبِئۡسَ ٱلۡمَصِيرُ",
        "۝٦ إِذَآ أُلۡقُوا۟ فِيهَا سَمِعُوا۟ لَهَا شَهِيقًۭا وَهِىَ تَفُورُ ۝٧ تَكَادُ تَمَيَّزُ",
        "مِنَ ٱلۡغَيۡظِۖ كُلَّمَآ أُلۡقِىَ فِيهَا فَوۡجٌۭ سَأَلَهُمۡ خَزَنَتُهَآ أَلَمۡ يَأۡتِكُمۡ نَذِيرٌۭ ۝٨",
        "قَالُوا۟ بَلَىٰ قَدۡ جَآءَنَا نَذِيرٌۭ فَكَذَّبۡنَا وَقُلۡنَا مَا نَزَّلَ ٱللَّهُ مِن شَىۡءٍ إِنۡ أَنتُمۡ",
        "إِلَّا فِى ضَلَـٰلٍۢ كَبِيرٍۢ ۝٩ وَقَالُوا۟ لَوۡ كُنَّا نَسۡمَعُ أَوۡ نَعۡقِلُ مَا كُنَّا فِىٓ أَصۡحَـٰبِ",
        "ٱلسَّعِيرِ ۝١٠ فَٱعۡتَرَفُوا۟ بِذَنۢبِهِمۡ فَسُحۡقًۭا لِّأَصۡحَـٰبِ ٱلسَّعِيرِ ۝١١",
        "إِنَّ ٱلَّذِينَ يَخۡشَوۡنَ رَبَّهُم بِٱلۡغَيۡبِ لَهُم مَّغۡفِرَةٌۭ وَأَجۡرٌۭ كَبِيرٌۭ ۝١٢",
    ).map { line -> MushafLine.Words(line.split(" ").map { MushafWord(it.removePrefix("۝"), 67, 1) }, centered = false) },
)

val LocalPreviewDark = androidx.compose.runtime.staticCompositionLocalOf { false }

@Composable
fun Dark(content: @Composable () -> Unit) = CompositionLocalProvider(LocalPreviewDark provides true, content = content)

@Composable
private fun Sample(content: @Composable ColumnScope.() -> Unit) {
    QuranTheme(darkTheme = LocalPreviewDark.current) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface), content = content)
        }
    }
}

@Composable
private fun Padded(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg), content = content)
}
