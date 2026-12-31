package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.AppConfig
import com.example.data.local.AyahBookmarkEntity
import com.example.data.preferences.UserPreferences
import com.example.data.quran.Ayah
import com.example.data.quran.Surah
import com.example.ui.components.AyahNumberBadge
import com.example.ui.components.BismillahBanner
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.PlayAudioIconButton
import com.example.ui.theme.Gold
import com.example.ui.theme.SourceCodeProFamily
import com.example.ui.theme.arabicDisplayTextStyle
import com.example.ui.theme.quranArabicTextStyle
import com.example.ui.theme.urduNastaliqTextStyle

@Composable
fun SurahReaderScreen(
    surah: Surah,
    initialAyah: Int,
    prefs: UserPreferences,
    isSurahBookmarked: Boolean,
    ayahBookmarks: List<AyahBookmarkEntity>,
    playingAudioKey: String?,
    onBack: () -> Unit,
    onToggleSurahBookmark: () -> Unit,
    onToggleAyahBookmark: (Ayah) -> Unit,
    onMarkLastRead: (Int, Int, Int) -> Unit,
    onAdjustFont: (Int) -> Unit,
    onToggleUrdu: () -> Unit,
    onToggleEnglish: () -> Unit,
    onToggleContinuousPlay: () -> Unit,
    onToggleAutoScroll: () -> Unit,
    onPlayAudio: (String, String, String, (() -> Unit)?) -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val listState = rememberLazyListState()
    val bookmarkedKeys = remember(ayahBookmarks) {
        ayahBookmarks.map { "${it.surahId}_${it.ayahNumber}" }.toSet()
    }
    val showBismillah = surah.id != 1 && surah.id != 9
    val isAnyAyahPlaying = playingAudioKey?.startsWith("ayah_${surah.id}_") == true
    val latestContinuousPlay by rememberUpdatedState(prefs.quranContinuousPlay)

    fun startFromIndex(index: Int) {
        val ayah = surah.ayahs.getOrNull(index) ?: return
        val key = "ayah_${ayah.surahId}_${ayah.numberInSurah}"
        val nextAction: (() -> Unit)? = if (index + 1 < surah.ayahs.size) {
            {
                if (latestContinuousPlay) {
                    startFromIndex(index + 1)
                }
            }
        } else {
            null
        }
        onPlayAudio(key, ayah.arabic, ayah.english, nextAction)
    }

    LaunchedEffect(surah.id, initialAyah) {
        if (initialAyah > 1) {
            val idx = (initialAyah - 1 + if (showBismillah) 1 else 0).coerceIn(0, surah.ayahs.size)
            listState.scrollToItem(idx)
        }
        onMarkLastRead(
            surah.id,
            surah.ayahs.firstOrNull { it.numberInSurah == initialAyah }?.juz ?: surah.startJuz,
            initialAyah
        )
    }

    // Auto-scroll to active ayah when playback advances
    LaunchedEffect(playingAudioKey, prefs.quranAutoScroll) {
        if (!prefs.quranAutoScroll || playingAudioKey == null) return@LaunchedEffect
        val prefix = "ayah_${surah.id}_"
        if (!playingAudioKey.startsWith(prefix)) return@LaunchedEffect
        val ayahNum = playingAudioKey.removePrefix(prefix).toIntOrNull() ?: return@LaunchedEffect
        val targetIndex = (ayahNum - 1) + if (showBismillah) 1 else 0
        if (targetIndex in 0..(surah.ayahs.size)) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorScreenHeader(
            title = surah.nameEnglish,
            subtitle = "${surah.translationTitle} • ${surah.revelationType} • ${surah.ayahCount} Ayat",
            onBack = onBack,
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (isAnyAyahPlaying) {
                                onStopAudio()
                            } else {
                                startFromIndex(0)
                            }
                        },
                        modifier = Modifier.testTag("reader_play_all_button")
                    ) {
                        Icon(
                            imageVector = if (isAnyAyahPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = if (isAnyAyahPlaying) "Stop recitation" else "Play Surah",
                            tint = if (isAnyAyahPlaying) Gold else MaterialTheme.colorScheme.primary
                        )
                    }
                    BookmarkIconButton(
                        isBookmarked = isSurahBookmarked,
                        onClick = onToggleSurahBookmark,
                        testTag = "reader_surah_bookmark"
                    )
                }
            }
        )

        ReaderControlsBar(
            fontSp = prefs.quranArabicFontSp,
            showUrdu = prefs.showUrduTranslation,
            showEnglish = prefs.showEnglishTranslation,
            continuousPlay = prefs.quranContinuousPlay,
            autoScroll = prefs.quranAutoScroll,
            onDecreaseFont = { onAdjustFont(-2) },
            onIncreaseFont = { onAdjustFont(2) },
            onToggleUrdu = onToggleUrdu,
            onToggleEnglish = onToggleEnglish,
            onToggleContinuousPlay = onToggleContinuousPlay,
            onToggleAutoScroll = onToggleAutoScroll
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showBismillah) {
                item(key = "bismillah") {
                    BismillahBanner(showTranslation = prefs.showEnglishTranslation)
                }
            }

            itemsIndexed(surah.ayahs, key = { _, a -> "${a.surahId}_${a.numberInSurah}" }) { index, ayah ->
                val isLastRead = prefs.lastReadSurahId == ayah.surahId &&
                    prefs.lastReadAyahNumber == ayah.numberInSurah
                val audioKey = "ayah_${ayah.surahId}_${ayah.numberInSurah}"
                val isPlaying = playingAudioKey == audioKey
                AyahCard(
                    ayah = ayah,
                    arabicFontSp = prefs.quranArabicFontSp,
                    showUrdu = prefs.showUrduTranslation,
                    showEnglish = prefs.showEnglishTranslation,
                    isBookmarked = bookmarkedKeys.contains("${ayah.surahId}_${ayah.numberInSurah}"),
                    isLastRead = isLastRead,
                    isPlaying = isPlaying,
                    onMarkLastRead = { onMarkLastRead(ayah.surahId, ayah.juz, ayah.numberInSurah) },
                    onToggleBookmark = { onToggleAyahBookmark(ayah) },
                    onShare = { shareAyah(context, ayah) },
                    onTogglePlay = {
                        if (isPlaying) {
                            onStopAudio()
                        } else {
                            startFromIndex(index)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ParaReaderScreen(
    paraNumber: Int,
    paraTitle: String,
    ayahs: List<Ayah>,
    initialSurahId: Int,
    initialAyahNumber: Int,
    prefs: UserPreferences,
    ayahBookmarks: List<AyahBookmarkEntity>,
    playingAudioKey: String?,
    onBack: () -> Unit,
    onToggleAyahBookmark: (Ayah) -> Unit,
    onMarkLastRead: (Int, Int, Int) -> Unit,
    onAdjustFont: (Int) -> Unit,
    onToggleUrdu: () -> Unit,
    onToggleEnglish: () -> Unit,
    onToggleContinuousPlay: () -> Unit,
    onToggleAutoScroll: () -> Unit,
    onPlayAudio: (String, String, String, (() -> Unit)?) -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val listState = rememberLazyListState()
    val bookmarkedKeys = remember(ayahBookmarks) {
        ayahBookmarks.map { "${it.surahId}_${it.ayahNumber}" }.toSet()
    }
    val isAnyParaPlaying = playingAudioKey?.startsWith("para_${paraNumber}_") == true
    val latestContinuousPlay by rememberUpdatedState(prefs.quranContinuousPlay)

    fun startFromIndex(index: Int) {
        val ayah = ayahs.getOrNull(index) ?: return
        val key = "para_${paraNumber}_${ayah.surahId}_${ayah.numberInSurah}"
        val nextAction: (() -> Unit)? = if (index + 1 < ayahs.size) {
            {
                if (latestContinuousPlay) {
                    startFromIndex(index + 1)
                }
            }
        } else {
            null
        }
        onPlayAudio(key, ayah.arabic, ayah.english, nextAction)
    }

    LaunchedEffect(paraNumber, initialSurahId, initialAyahNumber) {
        if (initialSurahId > 0) {
            val idx = ayahs.indexOfFirst {
                it.surahId == initialSurahId && it.numberInSurah == initialAyahNumber
            }
            if (idx >= 0) listState.scrollToItem(idx)
        }
    }

    // Auto-scroll to active ayah during Para recitation
    LaunchedEffect(playingAudioKey, prefs.quranAutoScroll) {
        if (!prefs.quranAutoScroll || playingAudioKey == null) return@LaunchedEffect
        val prefix = "para_${paraNumber}_"
        if (!playingAudioKey.startsWith(prefix)) return@LaunchedEffect
        val rest = playingAudioKey.removePrefix(prefix).split("_")
        val sId = rest.getOrNull(0)?.toIntOrNull() ?: return@LaunchedEffect
        val aNum = rest.getOrNull(1)?.toIntOrNull() ?: return@LaunchedEffect
        val targetIndex = ayahs.indexOfFirst { it.surahId == sId && it.numberInSurah == aNum }
        if (targetIndex >= 0) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorScreenHeader(
            title = "Para $paraNumber",
            subtitle = "$paraTitle • ${ayahs.size} Ayat",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = {
                        if (isAnyParaPlaying) onStopAudio() else startFromIndex(0)
                    },
                    modifier = Modifier.testTag("para_play_all_button")
                ) {
                    Icon(
                        imageVector = if (isAnyParaPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = if (isAnyParaPlaying) "Stop recitation" else "Play Para",
                        tint = if (isAnyParaPlaying) Gold else MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        ReaderControlsBar(
            fontSp = prefs.quranArabicFontSp,
            showUrdu = prefs.showUrduTranslation,
            showEnglish = prefs.showEnglishTranslation,
            continuousPlay = prefs.quranContinuousPlay,
            autoScroll = prefs.quranAutoScroll,
            onDecreaseFont = { onAdjustFont(-2) },
            onIncreaseFont = { onAdjustFont(2) },
            onToggleUrdu = onToggleUrdu,
            onToggleEnglish = onToggleEnglish,
            onToggleContinuousPlay = onToggleContinuousPlay,
            onToggleAutoScroll = onToggleAutoScroll
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(ayahs, key = { _, a -> "p_${a.surahId}_${a.numberInSurah}" }) { index, ayah ->
                val isNewSurahStart = ayah.numberInSurah == 1
                if (isNewSurahStart || index == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Surah ${ayah.surahId}: ${ayah.surahNameEn}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = ayah.surahNameAr,
                                    style = arabicDisplayTextStyle(
                                        fontSizeSp = 18f,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                        if (ayah.numberInSurah == 1 && ayah.surahId != 1 && ayah.surahId != 9) {
                            BismillahBanner(showTranslation = false)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                val isLastRead = prefs.lastReadSurahId == ayah.surahId &&
                    prefs.lastReadAyahNumber == ayah.numberInSurah
                val audioKey = "para_${paraNumber}_${ayah.surahId}_${ayah.numberInSurah}"
                val isPlaying = playingAudioKey == audioKey
                AyahCard(
                    ayah = ayah,
                    arabicFontSp = prefs.quranArabicFontSp,
                    showUrdu = prefs.showUrduTranslation,
                    showEnglish = prefs.showEnglishTranslation,
                    isBookmarked = bookmarkedKeys.contains("${ayah.surahId}_${ayah.numberInSurah}"),
                    isLastRead = isLastRead,
                    isPlaying = isPlaying,
                    onMarkLastRead = { onMarkLastRead(ayah.surahId, paraNumber, ayah.numberInSurah) },
                    onToggleBookmark = { onToggleAyahBookmark(ayah) },
                    onShare = { shareAyah(context, ayah) },
                    onTogglePlay = {
                        if (isPlaying) {
                            onStopAudio()
                        } else {
                            startFromIndex(index)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ReaderControlsBar(
    fontSp: Int,
    showUrdu: Boolean,
    showEnglish: Boolean,
    continuousPlay: Boolean,
    autoScroll: Boolean,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onToggleUrdu: () -> Unit,
    onToggleEnglish: () -> Unit,
    onToggleContinuousPlay: () -> Unit,
    onToggleAutoScroll: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = onDecreaseFont,
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("reader_font_minus")
            ) {
                Text(
                    text = "A-",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
            Text(
                text = "${fontSp}sp",
                fontFamily = SourceCodeProFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Surface(
                onClick = onIncreaseFont,
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("reader_font_plus")
            ) {
                Text(
                    text = "A+",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            FilterChip(
                selected = showUrdu,
                onClick = onToggleUrdu,
                label = { Text("Urdu") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("reader_toggle_urdu")
            )
            FilterChip(
                selected = showEnglish,
                onClick = onToggleEnglish,
                label = { Text("EN") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("reader_toggle_en")
            )
            FilterChip(
                selected = continuousPlay,
                onClick = onToggleContinuousPlay,
                label = { Text("Auto-play") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier.testTag("reader_toggle_autoplay")
            )
            FilterChip(
                selected = autoScroll,
                onClick = onToggleAutoScroll,
                label = { Text("Follow") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier.testTag("reader_toggle_autoscroll")
            )
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun AyahCard(
    ayah: Ayah,
    arabicFontSp: Int,
    showUrdu: Boolean,
    showEnglish: Boolean,
    isBookmarked: Boolean,
    isLastRead: Boolean,
    isPlaying: Boolean,
    onMarkLastRead: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    onTogglePlay: () -> Unit
) {
    val borderColor = when {
        isPlaying -> Gold
        isLastRead -> Gold.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val containerColor = when {
        isPlaying -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
        isLastRead -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(width = if (isPlaying || isLastRead) 1.6.dp else 1.dp, color = borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AyahNumberBadge(number = ayah.numberInSurah)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Para ${ayah.juz} • Page ${ayah.page}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isPlaying) {
                        Text(
                            text = "Reciting now",
                            style = MaterialTheme.typography.labelSmall,
                            color = Gold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(
                    onClick = onMarkLastRead,
                    modifier = Modifier.testTag("mark_last_read_${ayah.surahId}_${ayah.numberInSurah}")
                ) {
                    Icon(
                        imageVector = if (isLastRead) Icons.Filled.BookmarkAdded else Icons.Outlined.History,
                        contentDescription = "Mark as last read",
                        tint = if (isLastRead) Gold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                BookmarkIconButton(
                    isBookmarked = isBookmarked,
                    onClick = onToggleBookmark,
                    testTag = "bookmark_ayah_${ayah.surahId}_${ayah.numberInSurah}"
                )
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("share_ayah_${ayah.surahId}_${ayah.numberInSurah}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share ayah",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                PlayAudioIconButton(
                    isPlaying = isPlaying,
                    onClick = onTogglePlay,
                    testTag = "play_ayah_${ayah.surahId}_${ayah.numberInSurah}"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = ayah.arabic,
                style = quranArabicTextStyle(
                    fontSizeSp = arabicFontSp.toFloat(),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    lineHeightMultiplier = 1.98f
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (showUrdu) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ayah.urdu,
                    style = urduNastaliqTextStyle(
                        fontSizeSp = 16.5f,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        lineHeightMultiplier = 2.15f
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (showEnglish) {
                Spacer(modifier = Modifier.height(8.dp))
                if (!showUrdu) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = ayah.english,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

private fun shareAyah(context: android.content.Context, ayah: Ayah) {
    val shareText = buildString {
        appendLine(ayah.arabic)
        appendLine()
        appendLine(ayah.urdu)
        appendLine()
        appendLine(ayah.english)
        appendLine()
        append("— Surah ${ayah.surahNameEn} (${ayah.surahId}:${ayah.numberInSurah}) | ${AppConfig.APP_NAME} by ${AppConfig.DEVELOPER_NAME}")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share Ayah"))
    }
}
