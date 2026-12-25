package com.mishkat.quran.feature.mushaf

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mishkat.quran.R
import com.mishkat.quran.core.components.IntegrityStatusDialog
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatEmptyState
import com.mishkat.quran.core.components.WarmSkeletonCardGroup
import com.mishkat.quran.core.integrity.QuranIntegrityValidator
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

    // مزامنة رقم الصفحة مع DataStore عند الاستقرار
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

    // التمرير التلقائي الهادئ في وضع القيام الليلي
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
                LaunchedEffect(pageNum) {
                    viewModel.loadPageIfNeeded(pageNum)
                }
                if (isTwoPageSpread && pageNum < 604) {
                    val nextNum = pageNum + 1
                    LaunchedEffect(nextNum) { viewModel.loadPageIfNeeded(nextNum) }
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            MushafPageContent(
                                pageNumber = pageNum,
                                ayahs = pageCache[pageNum],
                                surahById = surahById,
                                fontSizeSp = preferences.quranFontSizeSp,
                                textColor = activeTextColor,
                                isQiyamMode = isQiyamMode,
                                khatmahMarkerSurahId = khatmahMarker?.surahId,
                                khatmahMarkerAyahNumber = khatmahMarker?.ayahNumber,
                                activeAudioSurahId = activeAudioSurahId,
                                activeAudioAyahNumber = activeAudioAyahNumber,
                                onTapBackground = { if (isQiyamMode) isAutoScrolling = !isAutoScrolling else isImmersive = !isImmersive },
                                onAyahSelected = { ayah, surahName -> viewModel.openAyahSheet(ayah, surahName) }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            MushafPageContent(
                                pageNumber = nextNum,
                                ayahs = pageCache[nextNum],
                                surahById = surahById,
                                fontSizeSp = preferences.quranFontSizeSp,
                                textColor = activeTextColor,
                                isQiyamMode = isQiyamMode,
                                khatmahMarkerSurahId = khatmahMarker?.surahId,
                                khatmahMarkerAyahNumber = khatmahMarker?.ayahNumber,
                                activeAudioSurahId = activeAudioSurahId,
                                activeAudioAyahNumber = activeAudioAyahNumber,
                                onTapBackground = { if (isQiyamMode) isAutoScrolling = !isAutoScrolling else isImmersive = !isImmersive },
                                onAyahSelected = { ayah, surahName -> viewModel.openAyahSheet(ayah, surahName) }
                            )
                        }
                    }
                } else {
                val ayahs = pageCache[pageNum]
                MushafPageContent(
                    pageNumber = pageNum,
                    ayahs = ayahs,
                    surahById = surahById,
                    fontSizeSp = preferences.quranFontSizeSp,
                    textColor = activeTextColor,
                    isQiyamMode = isQiyamMode,
                    khatmahMarkerSurahId = khatmahMarker?.surahId,
                    khatmahMarkerAyahNumber = khatmahMarker?.ayahNumber,
                    activeAudioSurahId = activeAudioSurahId,
                    activeAudioAyahNumber = activeAudioAyahNumber,
                    onTapBackground = {
                        if (isQiyamMode) {
                            isAutoScrolling = !isAutoScrolling
                        } else {
                            isImmersive = !isImmersive
                        }
                    },
                    onAyahSelected = { ayah, surahName ->
                        viewModel.openAyahSheet(ayah, surahName)
                    }
                )
                }
            }
        } else {
            val activeSurahId = preferences.lastReadSurahId
            val activeSurah = surahById[activeSurahId]
            val ayahs = surahAyahsCache[activeSurahId].orEmpty()

            LazyColumn(
                state = flowListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = if (isImmersive || isQiyamMode) 28.dp else 72.dp,
                    bottom = if (isQiyamMode) 110.dp else 32.dp,
                    start = spacing.screenHorizontal,
                    end = spacing.screenHorizontal
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                if (activeSurah != null) {
                    item(key = "ribbon_${activeSurah.id}") {
                        SurahHeaderAndRibbon(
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

        // الشريط العلوي الشفاف (يختفي في الوضع الغامر ووضع القيام)
        AnimatedVisibility(
            visible = !isImmersive && !isQiyamMode && allSurahs.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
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
                            text = stringResource(R.string.mushaf_page_header_format, currentPageNumber, currentJuz),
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MushafPageContent(
    pageNumber: Int,
    ayahs: List<Ayah>?,
    surahById: Map<Int, Surah>,
    fontSizeSp: Float,
    textColor: Color,
    isQiyamMode: Boolean,
    khatmahMarkerSurahId: Int?,
    khatmahMarkerAyahNumber: Int?,
    activeAudioSurahId: Int?,
    activeAudioAyahNumber: Int?,
    onTapBackground: () -> Unit,
    onAyahSelected: (Ayah, String) -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .combinedClickable(onClick = onTapBackground)
            .padding(
                top = 64.dp,
                bottom = 32.dp,
                start = spacing.screenHorizontal,
                end = spacing.screenHorizontal
            ),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        if (ayahs == null) {
            MishkatCard(modifier = Modifier.fillMaxWidth()) {
                WarmSkeletonCardGroup()
            }
        } else {
            ayahs.forEach { ayah ->
                val surah = surahById[ayah.surahId]
                if (ayah.ayahNumber == 1 && surah != null) {
                    SurahHeaderAndRibbon(
                        surah = surah,
                        textColor = textColor,
                        isQiyamMode = isQiyamMode
                    )
                }
                val isKhatmah = khatmahMarkerSurahId == ayah.surahId &&
                    khatmahMarkerAyahNumber == ayah.ayahNumber
                val isAudioActive = activeAudioSurahId == ayah.surahId && activeAudioAyahNumber == ayah.ayahNumber
                AyahSelectableBlock(
                    ayah = ayah,
                    fontSizeSp = fontSizeSp,
                    textColor = textColor,
                    isKhatmahMarked = isKhatmah,
                    isAudioHighlighted = isAudioActive,
                    onTap = { onAyahSelected(ayah, surah?.arabicName.orEmpty()) },
                    onLongPress = { onAyahSelected(ayah, surah?.arabicName.orEmpty()) }
                )
            }
            Spacer(modifier = Modifier.height(spacing.md))
            Text(
                text = pageNumber.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = textColor.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SurahHeaderAndRibbon(
    surah: Surah,
    textColor: Color,
    isQiyamMode: Boolean
) {
    var expanded by rememberSaveable(surah.id) { mutableStateOf(false) }
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MishkatCard(
            onClick = { expanded = !expanded },
            containerColor = if (isQiyamMode) MishkatColors.AmoledSurface else extended.goldContainer.copy(alpha = 0.45f),
            borderColor = extended.goldAccent.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.mushaf_surah_ribbon_title, surah.arabicName),
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = extended.goldAccent
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = surah.themeRibbonArabic.ifBlank {
                        stringResource(R.string.mushaf_surah_ribbon_empty)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor.copy(alpha = 0.85f),
                    maxLines = 3,
                    modifier = Modifier.padding(top = spacing.xs)
                )
            }
        }

        if (surah.id != 1 && surah.id != 9) {
            Text(
                text = stringResource(R.string.mushaf_bismillah),
                style = QuranVerseTextStyle.copy(fontSize = 22.sp, lineHeight = 38.sp),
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
    isKhatmahMarked: Boolean,
    isAudioHighlighted: Boolean = false,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    val lineHeightSp = (fontSizeSp * 1.9f).sp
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
        Text(
            text = "${ayah.textUthmani} ﴿${ayah.ayahNumber}﴾",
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
