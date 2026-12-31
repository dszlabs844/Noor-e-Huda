package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.IslamicContent
import com.example.data.local.DuaBookmarkEntity
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.PlayAudioIconButton
import com.example.ui.theme.Gold
import com.example.ui.theme.arabicDisplayTextStyle
import com.example.ui.theme.urduNastaliqTextStyle

@Composable
fun DuasScreen(
    duaBookmarks: List<DuaBookmarkEntity>,
    playingAudioKey: String?,
    onBack: () -> Unit,
    onToggleBookmark: (String, String, String) -> Unit,
    onPlayAudio: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val categories = remember { listOf("All") + IslamicContent.duaCategories }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    val bookmarkedIds = remember(duaBookmarks) { duaBookmarks.map { it.duaId }.toSet() }

    val filteredDuas = remember(selectedCategory) {
        if (selectedCategory == "All") IslamicContent.dailyDuas
        else IslamicContent.dailyDuas.filter { it.category == selectedCategory }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorScreenHeader(
            title = "Daily Duas",
            subtitle = "${IslamicContent.duaCategories.size} Categories • Authentic Offline Supplications",
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("dua_chip_${category.lowercase().replace(" ", "_")}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredDuas, key = { it.id }) { dua ->
                val audioKey = "dua_${dua.id}"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = dua.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = dua.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            BookmarkIconButton(
                                isBookmarked = bookmarkedIds.contains(dua.id),
                                onClick = { onToggleBookmark(dua.id, dua.title, dua.category) },
                                testTag = "dua_bookmark_${dua.id}"
                            )
                            PlayAudioIconButton(
                                isPlaying = playingAudioKey == audioKey,
                                onClick = { onPlayAudio(audioKey, dua.arabic, dua.english) },
                                testTag = "dua_play_${dua.id}"
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = dua.arabic,
                            style = arabicDisplayTextStyle(
                                fontSizeSp = 23f,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.End,
                                lineHeightMultiplier = 1.92f
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dua.urdu,
                            style = urduNastaliqTextStyle(
                                fontSizeSp = 15.5f,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                lineHeightMultiplier = 2.12f
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dua.english,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Reference: ${dua.reference}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Gold
                        )
                    }
                }
            }
        }
    }
}
