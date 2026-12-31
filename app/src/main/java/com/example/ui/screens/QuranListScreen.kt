package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AyahBookmarkEntity
import com.example.data.local.SurahBookmarkEntity
import com.example.data.preferences.UserPreferences
import com.example.data.quran.ParaInfo
import com.example.data.quran.QuranSearchResult
import com.example.data.quran.Surah
import com.example.ui.QuranLoadState
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.NoorSegmentedTabs
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SourceCodeProFamily
import com.example.ui.theme.arabicDisplayTextStyle
import com.example.ui.theme.quranArabicTextStyle

@Composable
fun QuranListScreen(
    quranState: QuranLoadState,
    prefs: UserPreferences,
    surahBookmarks: List<SurahBookmarkEntity>,
    ayahBookmarks: List<AyahBookmarkEntity>,
    searchResults: List<QuranSearchResult>,
    onSearchQueryChange: (String) -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenPara: (Int, Int, Int) -> Unit,
    onToggleSurahBookmark: (Surah) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) } // 0=Surahs, 1=Paras
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSavedOnly by rememberSaveable { mutableStateOf(false) }

    val bookmarkedSurahIds = remember(surahBookmarks) {
        surahBookmarks.map { it.surahId }.toSet()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Header summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Al-Quran",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "114 Surahs • 30 Paras • 6,236 Ayat",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilterChip(
                selected = showSavedOnly,
                onClick = { showSavedOnly = !showSavedOnly },
                label = { Text("Saved") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedLeadingIconColor = Gold
                ),
                modifier = Modifier.testTag("quran_saved_filter")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (quranState) {
            is QuranLoadState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Opening Al-Quran offline bundle…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is QuranLoadState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = quranState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            is QuranLoadState.Ready -> {
                val lastSurah = remember(prefs.lastReadSurahId, quranState.surahs) {
                    quranState.surahs.firstOrNull { it.id == prefs.lastReadSurahId }
                }

                // Last Read Resume Card
                Surface(
                    onClick = {
                        if (prefs.lastReadMode == "para") {
                            onOpenPara(prefs.lastReadParaNumber, prefs.lastReadSurahId, prefs.lastReadAyahNumber)
                        } else {
                            onOpenSurah(prefs.lastReadSurahId, prefs.lastReadAyahNumber)
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("last_read_resume_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Gold.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LAST READ",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (prefs.lastReadMode == "para") {
                                    "Para ${prefs.lastReadParaNumber} • Ayah ${prefs.lastReadAyahNumber}"
                                } else {
                                    "${lastSurah?.nameEnglish ?: "Surah ${prefs.lastReadSurahId}"} • Ayah ${prefs.lastReadAyahNumber}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Resume reading",
                            tint = GoldBright
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        onSearchQueryChange(it)
                    },
                    placeholder = { Text("Search Surah, Para, or Ayah text…") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                onSearchQueryChange("")
                            }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (!showSavedOnly) {
                    NoorSegmentedTabs(
                        options = listOf("Surahs (114)", "Paras (30)"),
                        selectedIndex = selectedSegment,
                        onSelected = { selectedSegment = it },
                        testTagPrefix = "quran_segment"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                val q = searchQuery.trim().lowercase()
                val filteredSurahs = remember(quranState.surahs, q, showSavedOnly, bookmarkedSurahIds) {
                    quranState.surahs.filter { s ->
                        val matchesSaved = !showSavedOnly || bookmarkedSurahIds.contains(s.id)
                        val matchesQuery = q.isEmpty() ||
                            s.id.toString() == q ||
                            s.nameEnglish.lowercase().contains(q) ||
                            s.translationTitle.lowercase().contains(q) ||
                            s.nameArabic.contains(searchQuery.trim())
                        matchesSaved && matchesQuery
                    }
                }

                val filteredParas = remember(quranState.paras, q) {
                    quranState.paras.filter { p ->
                        q.isEmpty() ||
                            p.number.toString() == q ||
                            p.nameTransliteration.lowercase().contains(q) ||
                            p.nameArabic.contains(searchQuery.trim()) ||
                            p.firstSurahNameEn.lowercase().contains(q)
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Saved Ayah shortcuts when Saved filter is ON
                    if (showSavedOnly && ayahBookmarks.isNotEmpty()) {
                        item {
                            Text(
                                text = "Saved Ayat (${ayahBookmarks.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                            )
                        }
                        items(ayahBookmarks, key = { "ab_${it.surahId}_${it.ayahNumber}" }) { ab ->
                            Surface(
                                onClick = { onOpenSurah(ab.surahId, ab.ayahNumber) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, Gold.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmark,
                                        contentDescription = null,
                                        tint = Gold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${ab.surahNameEn} • Ayah ${ab.ayahNumber} (Para ${ab.paraNumber})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = ab.arabicSnippet,
                                            style = quranArabicTextStyle(
                                                fontSizeSp = 15f,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                                                lineHeightMultiplier = 1.65f
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Text(
                                text = "Saved Surahs (${filteredSurahs.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                            )
                        }
                    }

                    // Ayah text search matches (when typing 2+ chars)
                    if (q.length >= 2 && searchResults.isNotEmpty() && !showSavedOnly) {
                        item {
                            Text(
                                text = "Ayah Matches (${searchResults.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                            )
                        }
                        items(searchResults.take(12), key = { "sr_${it.surahId}_${it.ayahNumber}" }) { res ->
                            Surface(
                                onClick = { onOpenSurah(res.surahId, res.ayahNumber) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${res.surahNameEn} • ${res.surahId}:${res.ayahNumber} (Para ${res.paraNumber})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Gold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = res.english,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (showSavedOnly || selectedSegment == 0) {
                        if (filteredSurahs.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (showSavedOnly) "No saved Surahs yet. Tap the bookmark icon on any Surah."
                                        else "No matching Surahs found.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(filteredSurahs, key = { "s_${it.id}" }) { surah ->
                                SurahRowCard(
                                    surah = surah,
                                    isBookmarked = bookmarkedSurahIds.contains(surah.id),
                                    onClick = { onOpenSurah(surah.id, 1) },
                                    onToggleBookmark = { onToggleSurahBookmark(surah) }
                                )
                            }
                        }
                    } else {
                        items(filteredParas, key = { "p_${it.number}" }) { para ->
                            ParaRowCard(
                                para = para,
                                onClick = { onOpenPara(para.number, para.firstSurahId, para.firstAyahNumber) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: Surah,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_card_${surah.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surah.id.toString(),
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.nameEnglish,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${surah.revelationType} • ${surah.ayahCount} Ayat",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = surah.nameArabic.removePrefix("سُورَةُ "),
                style = arabicDisplayTextStyle(
                    fontSizeSp = 19f,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(end = 2.dp)
            )
            BookmarkIconButton(
                isBookmarked = isBookmarked,
                onClick = onToggleBookmark,
                testTag = "surah_bookmark_${surah.id}"
            )
        }
    }
}

@Composable
private fun ParaRowCard(
    para: ParaInfo,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("para_card_${para.number}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = para.number.toString(),
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Para ${para.number}: ${para.nameTransliteration}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Starts at ${para.firstSurahNameEn} (${para.firstAyahNumber}) • ${para.ayahCount} Ayat",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = para.nameArabic,
                style = arabicDisplayTextStyle(
                    fontSizeSp = 18f,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
