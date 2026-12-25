package com.mishkat.quran.feature.mushaf

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mishkat.quran.R
import com.mishkat.quran.core.components.IntegrityStatusDialog
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatEmptyState
import com.mishkat.quran.core.components.WarmSkeletonCardGroup
import com.mishkat.quran.core.format.toEasternArabicDigits
import com.mishkat.quran.core.integrity.QuranIntegrityValidator
import com.mishkat.quran.core.tajweed.TajweedHighlighter
import com.mishkat.quran.core.tajweed.TajweedRule
import com.mishkat.quran.core.theme.MishkatColors
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.core.theme.QuranVerseTextStyle
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.model.MishkatThemeMode
import com.mishkat.quran.domain.model.ReadingMode
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.model.UserPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private val SAJDAH_AYAH_KEYS = setOf(
    "7:206", "13:15", "16:50", "17:109", "19:58", "22:18", "22:77",
    "25:60", "27:26", "32:15", "38:24", "41:38", "53:62", "84:21", "96:19"
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MushafScreen(
    preferences: UserPreferences,
    viewModel: MushafViewModel,
    integrityReport: QuranIntegrityValidator.IntegrityReport,
    onSelectTheme: (MishkatThemeMode) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onChangeReadingMode: (ReadingMode) -> Unit,
    onToggleCircadian: (Boolean) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onOpenTajweedGuide: () -> Unit,
    onChangeQiyamSpeed: (Float) -> Unit,
    onPersistLastRead: (surahId: Int, surahName: String, ayahNumber: Int, pageNumber: Int) -> Unit,
    activeAudioSurahId: Int?,
    activeAudioAyahNumber: Int?,
    onListenFromAyah: (surahId: Int, ayahNumber: Int) -> Unit,
    onImmersiveChange: (Boolean) -> Unit,
    onBackHome: () -> Unit
) {
    val allSurahs by viewModel.allSurahs.collectAsStateWithLifecycle()
    val pageCache by viewModel.pageCache.collectAsStateWithLifecycle()
    val surahAyahsCache by viewModel.surahAyahsCache.collectAsStateWithLifecycle()
    val selectedAyahState by viewModel.selectedAyahState.collectAsStateWithLifecycle()
    val khatmahMarker by viewModel.khatmahMarker.collectAsStateWithLifecycle()

    val surahById = remember(allSurahs) { allSurahs.associateBy { it.id } }
    val spacing = MishkatThemeTokens.spacing
    val scope = rememberCoroutineScope()
    val isTwoPageSpread = LocalConfiguration.current.screenWidthDp >= 840
    val isDark = preferences.themeMode.isDark

    var isImmersive by rememberSaveable { mutableStateOf(false) }
    var isQiyamMode by rememberSaveable { mutableStateOf(false) }
    var isAutoScrolling by rememberSaveable { mutableStateOf(false) }
    var showIndexSheet by rememberSaveable { mutableStateOf(false) }
    var showDisplaySheet by rememberSaveable { mutableStateOf(false) }
    var showIntegrityDialog by rememberSaveable { mutableStateOf(false) }

    val pagerState = rememberPagerState(
        initialPage = (preferences.lastReadPage - 1).coerceIn(0, 603),
        pageCount = { 604 }
    )
    val flowListState = rememberLazyListState()

    val view = LocalView.current
    DisposableEffect(isQiyamMode) {
        val window = (view.context as? Activity)?.window
        if (isQiyamMode) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(isImmersive, isQiyamMode) {
        onImmersiveChange(isImmersive || isQiyamMode)
    }
    DisposableEffect(Unit) {
        onDispose { onImmersiveChange(false) }
    }

    LaunchedEffect(pagerState, preferences.readingMode) {
        if (preferences.readingMode == ReadingMode.PAGES) {
            snapshotFlow { pagerState.settledPage + 1 }
                .distinctUntilChanged()
                .collect { pageNum ->
                    viewModel.loadPageIfNeeded(pageNum)
                    viewModel.loadPageIfNeeded(pageNum + 1)
                    viewModel.loadPageIfNeeded(pageNum - 1)
                    val firstAyah = pageCache[pageNum]?.firstOrNull()
                    if (firstAyah != null) {
                        val sName = surahById[firstAyah.surahId]?.arabicName
                            ?: preferences.lastReadSurahNameArabic
                        onPersistLastRead(firstAyah.surahId, sName, firstAyah.ayahNumber, pageNum)
                    }
                }
        }
    }

    LaunchedEffect(preferences.lastReadSurahId, preferences.readingMode) {
        if (preferences.readingMode == ReadingMode.FLOW) {
            viewModel.loadSurahAyahsIfNeeded(preferences.lastReadSurahId)
        }
    }

    LaunchedEffect(isQiyamMode, isAutoScrolling, preferences.qiyamAutoScrollSpeed, preferences.readingMode) {
        while (isQiyamMode && isAutoScrolling) {
            if (preferences.readingMode == ReadingMode.FLOW) {
                flowListState.scrollBy(preferences.qiyamAutoScrollSpeed * 1.4f)
            }
            delay(32L)
        }
    }

    val activeBgColor = if (isQiyamMode) MishkatColors.AmoledBackground else MaterialTheme.colorScheme.background
    val activeTextColor = if (isQiyamMode) MishkatColors.AmoledText else MaterialTheme.colorScheme.onBackground
    val effectiveIsDark = isQiyamMode || isDark
    val currentPageNumber = pagerState.currentPage + 1
    val currentPageAyahs = pageCache[currentPageNumber].orEmpty()
    val currentJuz = currentPageAyahs.firstOrNull()?.juzNumber ?: 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(activeBgColor)
    ) {
        if (allSurahs.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.Center
            ) {
                MishkatEmptyState(
                    title = stringResource(R.string.mushaf_empty_title),
                    description = stringResource(R.string.mushaf_empty_desc),
                    primaryActionLabel = stringResource(R.string.mushaf_action_verify),
                    onPrimaryAction = { showIntegrityDialog = true },
                    secondaryActionLabel = stringResource(R.string.mushaf_action_back_home),
                    onSecondaryAction = onBackHome
                )
            }
        } else if (preferences.readingMode == ReadingMode.PAGES) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val pageNum = pageIndex + 1
                LaunchedEffect(pageNum) { viewModel.loadPageIfNeeded(pageNum) }
                if (isTwoPageSpread && pageNum < 604) {
                    val nextNum = pageNum + 1
                    LaunchedEffect(nextNum) { viewModel.loadPageIfNeeded(nextNum) }
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            PrintedMushafPage(
                                pageNumber = pageNum,
                                ayahs = pageCache[pageNum],
                                surahById = surahById,
                                fontSizeSp = preferences.quranFontSizeSp,
                                textColor = activeTextColor,
                                isDark = effectiveIsDark,
                                isQiyamMode = isQiyamMode,
                                tajweedEnabled = preferences.tajweedColorsEnabled,
                                khatmahMarkerSurahId = khatmahMarker?.surahId,
                                khatmahMarkerAyahNumber = khatmahMarker?.ayahNumber,
                                activeAudioSurahId = activeAudioSurahId,
                                activeAudioAyahNumber = activeAudioAyahNumber,
                                onTapBackground = {
                                    if (isQiyamMode) isAutoScrolling = !isAutoScrolling
                                    else isImmersive = !isImmersive
                                },
                                onAyahSelected = { ayah, surahName -> viewModel.openAyahSheet(ayah, surahName) }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            PrintedMushafPage(
                                pageNumber = nextNum,
                                ayahs = pageCache[nextNum],
                                surahById = surahById,
                                fontSizeSp = preferences.quranFontSizeSp,
                                textColor = activeTextColor,
                                isDark = effectiveIsDark,
                                isQiyamMode = isQiyamMode,
                                tajweedEnabled = preferences.tajweedColorsEnabled,
                                khatmahMarkerSurahId = khatmahMarker?.surahId,
                                khatmahMarkerAyahNumber = khatmahMarker?.ayahNumber,
                                activeAudioSurahId = activeAudioSurahId,
                                activeAudioAyahNumber = activeAudioAyahNumber,
                                onTapBackground = {
                                    if (isQiyamMode) isAutoScrolling = !isAutoScrolling
                                    else isImmersive = !isImmersive
                                },
                                onAyahSelected = { ayah, surahName -> viewModel.openAyahSheet(ayah, surahName) }
                            )
                        }
                    }
                } else {
                    PrintedMushafPage(
                        pageNumber = pageNum,
                        ayahs = pageCache[pageNum],
                        surahById = surahById,
                        fontSizeSp = preferences.quranFontSizeSp,
                        textColor = activeTextColor,
                        isDark = effectiveIsDark,
                        isQiyamMode = isQiyamMode,
                        tajweedEnabled = preferences.tajweedColorsEnabled,
                        khatmahMarkerSurahId = khatmahMarker?.surahId,
                        khatmahMarkerAyahNumber = khatmahMarker?.ayahNumber,
                        activeAudioSurahId = activeAudioSurahId,
                        activeAudioAyahNumber = activeAudioAyahNumber,
                        onTapBackground = {
                            if (isQiyamMode) isAutoScrolling = !isAutoScrolling
                            else isImmersive = !isImmersive
                        },
                        onAyahSelected = { ayah, surahName -> viewModel.openAyahSheet(ayah, surahName) }
                    )
                }
            }
        } else {
            // وضع القراءة المتدفق (خيار ثانوي قابل للتبديل)
            val activeSurahId = preferences.lastReadSurahId
            val activeSurah = surahById[activeSurahId]
            val ayahs = surahAyahsCache[activeSurahId].orEmpty()

            LazyColumn(
                state = flowListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = if (isImmersive || isQiyamMode) 28.dp else if (preferences.tajweedColorsEnabled) 118.dp else 72.dp,
                    bottom = if (isQiyamMode) 110.dp else 32.dp,
                    start = spacing.screenHorizontal,
                    end = spacing.screenHorizontal
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                if (activeSurah != null) {
                    item(key = "ribbon_${activeSurah.id}") {
                        MishkatSurahBanner(
                            surah = activeSurah,
                            textColor = activeTextColor,
                            isQiyamMode = isQiyamMode
                        )
                    }
                }
                if (ayahs.isEmpty()) {
                    item(key = "skeleton_flow") {
                        MishkatCard(modifier = Modifier.fillMaxWidth()) {
                            WarmSkeletonCardGroup()
                        }
                    }
                } else {
                    items(ayahs, key = { it.id }) { ayah ->
                        val isKhatmah = khatmahMarker?.surahId == ayah.surahId &&
                            khatmahMarker?.ayahNumber == ayah.ayahNumber
                        val isAudioActive = activeAudioSurahId == ayah.surahId && activeAudioAyahNumber == ayah.ayahNumber
                        AyahSelectableBlock(
                            ayah = ayah,
                            fontSizeSp = preferences.quranFontSizeSp,
                            textColor = activeTextColor,
                            isDark = effectiveIsDark,
                            tajweedEnabled = preferences.tajweedColorsEnabled,
                            isKhatmahMarked = isKhatmah,
                            isAudioHighlighted = isAudioActive,
                            onTap = {
                                if (isQiyamMode) {
                                    isAutoScrolling = !isAutoScrolling
                                } else {
                                    val sName = surahById[ayah.surahId]?.arabicName
                                        ?: preferences.lastReadSurahNameArabic
                                    viewModel.openAyahSheet(ayah, sName)
                                }
                            },
                            onLongPress = {
                                val sName = surahById[ayah.surahId]?.arabicName
                                    ?: preferences.lastReadSurahNameArabic
                                viewModel.openAyahSheet(ayah, sName)
                            }
                        )
                    }
                }
            }
        }

        // الشريط العلوي + شريط دليل ألوان التجويد المختصر عند التفعيل
        AnimatedVisibility(
            visible = !isImmersive && !isQiyamMode && allSurahs.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.95f),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.xs, vertical = spacing.xxs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { showIndexSheet = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.FormatListBulleted,
                                    contentDescription = stringResource(R.string.mushaf_index_cd)
                                )
                            }
                            Text(
                                text = stringResource(
                                    R.string.mushaf_page_header_format,
                                    currentPageNumber,
                                    currentJuz
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { isQiyamMode = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.NightlightRound,
                                    contentDescription = stringResource(R.string.mushaf_qiyam_cd),
                                    tint = MishkatColors.GoldAccent
                                )
                            }
                            IconButton(onClick = { showDisplaySheet = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = stringResource(R.string.mushaf_display_cd)
                                )
                            }
                        }
                    }
                }
                if (preferences.tajweedColorsEnabled) {
                    TajweedLegendStrip(
                        isDark = effectiveIsDark,
                        onOpenGuide = onOpenTajweedGuide
                    )
                }
            }
        }

        // شريط التحكم الهادئ في وضع القيام الليلي
        AnimatedVisibility(
            visible = isQiyamMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(spacing.md)
        ) {
            Surface(
                color = MishkatColors.AmoledSurface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.mushaf_qiyam_bar_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = MishkatColors.GoldAccent
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (preferences.readingMode != ReadingMode.FLOW) {
                                        onChangeReadingMode(ReadingMode.FLOW)
                                    }
                                    isAutoScrolling = !isAutoScrolling
                                }
                            ) {
                                Icon(
                                    imageVector = if (isAutoScrolling) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(
                                        if (isAutoScrolling) R.string.mushaf_qiyam_pause
                                        else R.string.mushaf_qiyam_play
                                    ),
                                    tint = MishkatColors.AmoledText
                                )
                            }
                            TextButton(
                                onClick = {
                                    isAutoScrolling = false
                                    isQiyamMode = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = MishkatColors.AmoledText
                                )
                                Text(
                                    text = stringResource(R.string.mushaf_qiyam_exit),
                                    color = MishkatColors.AmoledText
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        Text(
                            text = stringResource(R.string.mushaf_qiyam_speed_format, preferences.qiyamAutoScrollSpeed),
                            style = MaterialTheme.typography.labelSmall,
                            color = MishkatColors.AmoledTextMuted
                        )
                        Slider(
                            value = preferences.qiyamAutoScrollSpeed,
                            onValueChange = onChangeQiyamSpeed,
                            valueRange = UserPreferences.MIN_QIYAM_SCROLL_SPEED..UserPreferences.MAX_QIYAM_SCROLL_SPEED,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    selectedAyahState?.let { state ->
        AyahContextualBottomSheet(
            state = state,
            khatmahMarker = khatmahMarker,
            onDismiss = viewModel::dismissAyahSheet,
            onListen = { ayah -> onListenFromAyah(ayah.surahId, ayah.ayahNumber) },
            onHifzRepeat = { ayah -> viewModel.logHifzReviewTarget(ayah) },
            onSaveBookmarkColor = { ayah, colorTag -> viewModel.savePermanentBookmark(ayah, colorTag) },
            onRemoveBookmark = { bookmark -> viewModel.removePermanentBookmark(bookmark) },
            onToggleKhatmahMarker = { ayah, isMarked -> viewModel.toggleKhatmahMarker(ayah, isMarked) },
            onSaveTadabburNote = { ayah, text -> viewModel.saveTadabburNote(ayah, text) }
        )
    }

    if (showIndexSheet) {
        SurahIndexSheet(
            surahs = allSurahs,
            onDismiss = { showIndexSheet = false },
            onSelectSurah = { surah ->
                onPersistLastRead(surah.id, surah.arabicName, 1, surah.startPage)
                scope.launch {
                    pagerState.scrollToPage((surah.startPage - 1).coerceIn(0, 603))
                }
            },
            onSelectJuz = { juz ->
                scope.launch {
                    val targetPage = viewModel.getStartPageForJuz(juz) ?: 1
                    pagerState.scrollToPage((targetPage - 1).coerceIn(0, 603))
                }
            },
            onJumpToPage = { page ->
                scope.launch {
                    pagerState.scrollToPage((page - 1).coerceIn(0, 603))
                }
            }
        )
    }

    if (showDisplaySheet) {
        QuickDisplaySheet(
            preferences = preferences,
            isQiyamActive = isQiyamMode,
            onDismiss = { showDisplaySheet = false },
            onSelectTheme = onSelectTheme,
            onChangeFontSize = onChangeFontSize,
            onChangeReadingMode = onChangeReadingMode,
            onToggleCircadian = onToggleCircadian,
            onToggleTajweed = onToggleTajweed,
            onOpenTajweedGuide = onOpenTajweedGuide,
            onToggleQiyam = { active ->
                isQiyamMode = active
                if (!active) isAutoScrolling = false
            }
        )
    }

    if (showIntegrityDialog) {
        IntegrityStatusDialog(
            report = integrityReport,
            onDismiss = { showIntegrityDialog = false }
        )
    }
}

@Composable
private fun TajweedLegendStrip(
    isDark: Boolean,
    onOpenGuide: () -> Unit
) {
    val items = listOf(
        TajweedRule.IZHAR to R.string.tajweed_rule_izhar,
        TajweedRule.IDGHAM_GHUNNAH to R.string.tajweed_rule_idgham_ghunnah,
        TajweedRule.IQLAB to R.string.tajweed_rule_iqlab,
        TajweedRule.IKHFA to R.string.tajweed_rule_ikhfa,
        TajweedRule.GHUNNAH to R.string.tajweed_rule_ghunnah,
        TajweedRule.QALQALAH to R.string.tajweed_rule_qalqalah,
        TajweedRule.MADD to R.string.tajweed_rule_madd
    )
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items.forEach { (rule, labelRes) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(rule.colorFor(isDark))
                    )
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            TextButton(onClick = onOpenGuide) {
                Text(
                    text = stringResource(R.string.tajweed_guide_short_btn),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun PrintedMushafPage(
    pageNumber: Int,
    ayahs: List<Ayah>?,
    surahById: Map<Int, Surah>,
    fontSizeSp: Float,
    textColor: Color,
    isDark: Boolean,
    isQiyamMode: Boolean,
    tajweedEnabled: Boolean,
    khatmahMarkerSurahId: Int?,
    khatmahMarkerAyahNumber: Int?,
    activeAudioSurahId: Int?,
    activeAudioAyahNumber: Int?,
    onTapBackground: () -> Unit,
    onAyahSelected: (Ayah, String) -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val outerBorderColor = if (isQiyamMode) MishkatColors.GoldAccent.copy(alpha = 0.5f) else extended.goldAccent.copy(alpha = 0.72f)
    val innerBorderColor = if (isQiyamMode) MishkatColors.GoldAccent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)

    val firstAyah = ayahs?.firstOrNull()
    val pageSurahName = firstAyah?.let { surahById[it.surahId]?.arabicName }.orEmpty()
    val pageJuz = firstAyah?.juzNumber ?: 1

    // تجميع الآيات في مقاطع متصلة تفصل بينها بدايات السور
    val segments = remember(ayahs) {
        if (ayahs.isNullOrEmpty()) emptyList()
        else {
            val result = mutableListOf<Pair<Surah?, List<Ayah>>>()
            var current = mutableListOf<Ayah>()
            var pendingHeader: Surah? = null
            ayahs.forEach { ayah ->
                if (ayah.ayahNumber == 1) {
                    if (current.isNotEmpty()) {
                        result.add(pendingHeader to current)
                        current = mutableListOf()
                    }
                    pendingHeader = surahById[ayah.surahId]
                }
                current.add(ayah)
            }
            if (current.isNotEmpty()) {
                result.add(pendingHeader to current)
            }
            result
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onTapBackground() })
            }
            .padding(
                top = if (tajweedEnabled) 108.dp else 64.dp,
                bottom = 24.dp,
                start = 12.dp,
                end = 12.dp
            )
    ) {
        // إطار المصحف المطبوع المزدوج الهادئ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.5.dp, color = outerBorderColor, shape = RoundedCornerShape(12.dp))
                .padding(5.dp)
                .border(width = 0.8.dp, color = innerBorderColor, shape = RoundedCornerShape(8.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                if (ayahs == null) {
                    MishkatCard(modifier = Modifier.fillMaxWidth()) {
                        WarmSkeletonCardGroup()
                    }
                } else {
                    // ترويسة الصفحة: اسم السورة يمينًا ورقم الجزء يسارًا
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.mushaf_printed_surah_label, pageSurahName),
                            style = MaterialTheme.typography.labelLarge,
                            color = outerBorderColor
                        )
                        Text(
                            text = stringResource(R.string.mushaf_printed_juz_label, pageJuz.toEasternArabicDigits()),
                            style = MaterialTheme.typography.labelLarge,
                            color = outerBorderColor
                        )
                    }

                    segments.forEach { (headerSurah, blockAyahs) ->
                        if (headerSurah != null) {
                            MishkatSurahBanner(
                                surah = headerSurah,
                                textColor = textColor,
                                isQiyamMode = isQiyamMode
                            )
                        }
                        ConnectedMushafAyahParagraph(
                            ayahs = blockAyahs,
                            surahById = surahById,
                            fontSizeSp = fontSizeSp,
                            textColor = textColor,
                            isDark = isDark,
                            tajweedEnabled = tajweedEnabled,
                            khatmahMarkerSurahId = khatmahMarkerSurahId,
                            khatmahMarkerAyahNumber = khatmahMarkerAyahNumber,
                            activeAudioSurahId = activeAudioSurahId,
                            activeAudioAyahNumber = activeAudioAyahNumber,
                            onAyahSelected = onAyahSelected
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = pageNumber.toEasternArabicDigits(),
                        style = MaterialTheme.typography.titleMedium,
                        color = outerBorderColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectedMushafAyahParagraph(
    ayahs: List<Ayah>,
    surahById: Map<Int, Surah>,
    fontSizeSp: Float,
    textColor: Color,
    isDark: Boolean,
    tajweedEnabled: Boolean,
    khatmahMarkerSurahId: Int?,
    khatmahMarkerAyahNumber: Int?,
    activeAudioSurahId: Int?,
    activeAudioAyahNumber: Int?,
    onAyahSelected: (Ayah, String) -> Unit
) {
    val lineHeightSp = (fontSizeSp * 2.0f).sp
    val goldColor = MishkatColors.GoldAccent
    val activeBg = MishkatColors.GoldAccent.copy(alpha = 0.24f)

    val (annotated, ranges) = remember(
        ayahs, isDark, tajweedEnabled, khatmahMarkerSurahId,
        khatmahMarkerAyahNumber, activeAudioSurahId, activeAudioAyahNumber
    ) {
        val hitRanges = mutableListOf<Triple<Int, Int, Ayah>>()
        var prevHizbQuarter = -1
        val text = buildAnnotatedString {
            ayahs.forEachIndexed { idx, ayah ->
                val start = length
                val isAudio = activeAudioSurahId == ayah.surahId && activeAudioAyahNumber == ayah.ayahNumber
                val isKhatmah = khatmahMarkerSurahId == ayah.surahId && khatmahMarkerAyahNumber == ayah.ayahNumber
                val isSajdah = "${ayah.surahId}:${ayah.ayahNumber}" in SAJDAH_AYAH_KEYS
                val showRubMarker = prevHizbQuarter != -1 && ayah.hizbQuarter != prevHizbQuarter
                prevHizbQuarter = ayah.hizbQuarter

                if (showRubMarker) {
                    pushStyle(SpanStyle(color = goldColor))
                    append("۞ ")
                    pop()
                }
                if (isAudio) {
                    pushStyle(SpanStyle(background = activeBg))
                }
                if (tajweedEnabled) {
                    append(TajweedHighlighter.annotate(ayah.textUthmani, isDark))
                } else {
                    append(ayah.textUthmani)
                }
                if (isSajdah) {
                    pushStyle(SpanStyle(color = goldColor))
                    append(" ۩")
                    pop()
                }
                pushStyle(SpanStyle(color = if (isKhatmah) Color(0xFF0F4C3A) else goldColor))
                append(" ﴿${ayah.ayahNumber.toEasternArabicDigits()}﴾")
                pop()
                if (isAudio) {
                    pop()
                }
                val end = length
                hitRanges.add(Triple(start, end, ayah))
                if (idx != ayahs.lastIndex) {
                    append(" ")
                }
            }
        }
        text to hitRanges
    }

    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = annotated,
        style = QuranVerseTextStyle.copy(
            fontSize = fontSizeSp.sp,
            lineHeight = lineHeightSp
        ),
        color = textColor,
        textAlign = TextAlign.Justify,
        onTextLayout = { textLayout = it },
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(ranges) {
                detectTapGestures { offset ->
                    val layout = textLayout ?: return@detectTapGestures
                    val charIndex = layout.getOffsetForPosition(offset)
                    val hit = ranges.firstOrNull { charIndex in it.first..it.second }?.third
                    if (hit != null) {
                        val sName = surahById[hit.surahId]?.arabicName.orEmpty()
                        onAyahSelected(hit, sName)
                    }
                }
            }
    )
}

@Composable
private fun MishkatSurahBanner(
    surah: Surah,
    textColor: Color,
    isQiyamMode: Boolean
) {
    var expanded by rememberSaveable(surah.id) { mutableStateOf(false) }
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val goldColor = extended.goldAccent
    val bannerBg = if (isQiyamMode) MishkatColors.AmoledSurface else extended.goldContainer.copy(alpha = 0.35f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(bannerBg)
                .combinedClickable(onClick = { expanded = !expanded })
        ) {
            // زخرفة قوس المشكاة الهندسية الهادئة
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = goldColor.copy(alpha = 0.65f),
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                val leftArch = Path().apply {
                    moveTo(28f, h / 2f)
                    lineTo(44f, 10f)
                    lineTo(60f, h / 2f)
                    lineTo(44f, h - 10f)
                    close()
                }
                val rightArch = Path().apply {
                    moveTo(w - 28f, h / 2f)
                    lineTo(w - 44f, 10f)
                    lineTo(w - 60f, h / 2f)
                    lineTo(w - 44f, h - 10f)
                    close()
                }
                drawPath(leftArch, color = goldColor.copy(alpha = 0.5f), style = Stroke(width = 1.2.dp.toPx()))
                drawPath(rightArch, color = goldColor.copy(alpha = 0.5f), style = Stroke(width = 1.2.dp.toPx()))
                drawLine(
                    color = goldColor.copy(alpha = 0.28f),
                    start = Offset(72f, 8f),
                    end = Offset(w - 72f, 8f),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = goldColor.copy(alpha = 0.28f),
                    start = Offset(72f, h - 8f),
                    end = Offset(w - 72f, h - 8f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.mushaf_surah_ribbon_title, surah.arabicName),
                    style = QuranVerseTextStyle.copy(fontSize = 20.sp, lineHeight = 30.sp),
                    color = textColor
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = goldColor
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Text(
                text = surah.themeRibbonArabic.ifBlank {
                    stringResource(R.string.mushaf_surah_ribbon_empty)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = textColor.copy(alpha = 0.85f),
                maxLines = 3,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.sm)
            )
        }

        // لا تُعرض البسملة قبل سورة الفاتحة (لأنها آية ١) ولا قبل سورة التوبة (9)
        if (surah.id != 1 && surah.id != 9) {
            Text(
                text = stringResource(R.string.mushaf_bismillah),
                style = QuranVerseTextStyle.copy(fontSize = 22.sp, lineHeight = 40.sp),
                color = textColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AyahSelectableBlock(
    ayah: Ayah,
    fontSizeSp: Float,
    textColor: Color,
    isDark: Boolean,
    tajweedEnabled: Boolean,
    isKhatmahMarked: Boolean,
    isAudioHighlighted: Boolean = false,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    val lineHeightSp = (fontSizeSp * 1.95f).sp
    val highlightColor by animateColorAsState(
        targetValue = if (isAudioHighlighted) MishkatColors.GoldAccent.copy(alpha = 0.22f) else Color.Transparent,
        animationSpec = tween(durationMillis = 250),
        label = "ayah_audio_highlight"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(highlightColor, shape = RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onTap, onLongClick = onLongPress)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isKhatmahMarked) {
            Icon(
                imageVector = Icons.Rounded.Bookmark,
                contentDescription = stringResource(R.string.ayah_khatmah_marker_title),
                tint = MishkatColors.GoldAccent,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        val rendered = remember(ayah.textUthmani, tajweedEnabled, isDark) {
            buildAnnotatedString {
                if (tajweedEnabled) {
                    append(TajweedHighlighter.annotate(ayah.textUthmani, isDark))
                } else {
                    append(ayah.textUthmani)
                }
                pushStyle(SpanStyle(color = MishkatColors.GoldAccent))
                append(" ﴿${ayah.ayahNumber.toEasternArabicDigits()}﴾")
                pop()
            }
        }
        Text(
            text = rendered,
            style = QuranVerseTextStyle.copy(
                fontSize = fontSizeSp.sp,
                lineHeight = lineHeightSp
            ),
            color = textColor,
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
    }
}
