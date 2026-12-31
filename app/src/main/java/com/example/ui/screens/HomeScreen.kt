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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import coil.compose.AsyncImage
import com.example.AppConfig
import com.example.R
import com.example.core.NextPrayerInfo
import com.example.core.PrayerSchedule
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.ui.platform.LocalContext
import com.example.core.PrayerTimesCalculator
import com.example.data.content.IslamicContent
import com.example.data.preferences.LiveContentState
import com.example.data.preferences.RemoteThemeConfig
import com.example.data.preferences.UserPreferences
import com.example.data.quran.Ayah
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenDark
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SourceCodeProFamily
import com.example.ui.theme.quranArabicTextStyle
import com.example.ui.theme.urduNastaliqTextStyle

@Composable
fun HomeScreen(
    prefs: UserPreferences,
    schedule: PrayerSchedule,
    nextPrayer: NextPrayerInfo,
    verseOfDay: Ayah?,
    qiblaBearing: Double,
    onOpenKidsMode: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenQuran: () -> Unit,
    onNextVerse: () -> Unit,
    onOpenVerseInReader: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    remoteTheme: RemoteThemeConfig = RemoteThemeConfig(),
    liveContent: LiveContentState = LiveContentState()
) {
    val context = LocalContext.current
    val greetingText = liveContent.stringsOverride["home_greeting"]
        ?.takeIf { it.isNotBlank() } ?: "Assalamu Alaikum,"
    val activeBanner = liveContent.banner
    val showBanner = (activeBanner.enabled && (activeBanner.title.isNotBlank() || activeBanner.subtitle.isNotBlank())) ||
        (remoteTheme.bannerEnabled && remoteTheme.bannerTitle.isNotBlank())
    val bannerTitle = activeBanner.title.ifBlank { remoteTheme.bannerTitle }
    val bannerSubtitle = activeBanner.subtitle
    val bannerActionUrl = activeBanner.actionUrl
    val activeDhikr = IslamicContent.dhikrPresets.getOrNull(prefs.tasbeehPresetIndex)?.name ?: "SubhanAllah"
    val tasbeehSubtitle = if (prefs.tasbeehUnlimited) {
        "${prefs.tasbeehCount} • Free Mode"
    } else {
        "${prefs.tasbeehCount}/${prefs.tasbeehGoal} $activeDhikr"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Salam header + Kids Mode pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greetingText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = prefs.userName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Gold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${prefs.cityName} • ${if (prefs.isHanafiAsr) "Hanafi" else "Shafi"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    onClick = onOpenKidsMode,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, Gold.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("home_kids_mode_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChildCare,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Kids Mode",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Optional live remote seasonal banner (hidden unless enabled in remote version.json)
        if (showBanner) {
            item {
                val clickMod = if (bannerActionUrl.startsWith("https://")) {
                    Modifier.clickable {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, bannerActionUrl.toUri()))
                        }
                    }
                } else Modifier
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .then(clickMod)
                        .testTag("home_remote_theme_banner"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (bannerTitle.isNotBlank()) {
                                Text(
                                    text = bannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (bannerSubtitle.isNotBlank()) {
                                Text(
                                    text = bannerSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional non-blocking maintenance notice from Channel A live config
        if (liveContent.maintenance.enabled && liveContent.maintenance.message.isNotBlank()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_maintenance_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = liveContent.maintenance.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Next Prayer Hero Card with generated atmospheric mosque artwork
        item {
            NextPrayerHeroCard(
                schedule = schedule,
                nextPrayer = nextPrayer
            )
        }

        // Verse of the Day Card (tap to cycle next verse)
        item {
            VerseOfDayCard(
                verse = verseOfDay,
                onTapCycle = onNextVerse,
                onReadSurah = {
                    if (verseOfDay != null) {
                        onOpenVerseInReader(verseOfDay.surahId, verseOfDay.numberInSurah)
                    } else {
                        onOpenQuran()
                    }
                }
            )
        }

        // Quick Access 2x2 Grid organized cleanly with uniform icon sizes & balanced spacing
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Quick Access",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Offline Ready",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "DAILY WORSHIP",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAccessCard(
                    title = "Qibla",
                    subtitle = String.format(Locale.US, "%.0f° to Makkah", qiblaBearing),
                    icon = Icons.Filled.Explore,
                    accent = DeepGreen,
                    onClick = onOpenQibla,
                    testTag = "quick_qibla",
                    modifier = Modifier.weight(1f)
                )
                QuickAccessCard(
                    title = "Tasbeeh",
                    subtitle = tasbeehSubtitle,
                    icon = Icons.Filled.TouchApp,
                    accent = Gold,
                    onClick = onOpenTasbeeh,
                    testTag = "quick_tasbeeh",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "LEARNING & DUAS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAccessCard(
                    title = "Daily Duas",
                    subtitle = "6 Categories • Offline",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accent = Color(0xFF1B7B7B),
                    onClick = onOpenDuas,
                    testTag = "quick_duas",
                    modifier = Modifier.weight(1f)
                )
                QuickAccessCard(
                    title = "Kids Mode",
                    subtitle = "${prefs.kidsStars} Stars earned",
                    icon = Icons.Filled.Star,
                    accent = Color(0xFFD98A1F),
                    onClick = onOpenKidsMode,
                    testTag = "quick_kids",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quiet Continue Reading pill banner
        item {
            Surface(
                onClick = onOpenQuran,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_continue_quran_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Al-Quran Offline",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "114 Surahs • 30 Paras • 6,236 Ayat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = "Read",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Subtle DSZ Studio footer badge
        item {
            Text(
                text = "${AppConfig.APP_NAME} v${AppConfig.APP_VERSION} • ${AppConfig.DEVELOPER_NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 6.dp)
            )
        }
    }
}

@Composable
private fun NextPrayerHeroCard(
    schedule: PrayerSchedule,
    nextPrayer: NextPrayerInfo
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_home_mosque_banner_1798180726975)
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("next_prayer_hero_card"),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = DeepGreenDark)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_home_mosque_banner_1798180726975,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DeepGreen.copy(alpha = 0.55f),
                                DeepGreenDark.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = if (nextPrayer.isTomorrow) "NEXT PRAYER (TOMORROW)" else "NEXT PRAYER",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = nextPrayer.name,
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        Text(
                            text = nextPrayer.targetTimeFormatted,
                            fontFamily = SourceCodeProFamily,
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "TIME LEFT",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright.copy(alpha = 0.9f),
                                fontSize = 10.sp
                            )
                            Text(
                                text = nextPrayer.countdownFormatted,
                                fontFamily = SourceCodeProFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.28f))
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    schedule.orderedFive().forEach { (name, mins) ->
                        val isNext = name == nextPrayer.name
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isNext) Gold.copy(alpha = 0.2f) else Color.Transparent
                                )
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isNext) GoldBright else Color.White.copy(alpha = 0.72f),
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = PrayerTimesCalculator.formatMinutes12h(mins).replace(" ", "\n"),
                                fontFamily = SourceCodeProFamily,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                textAlign = TextAlign.Center,
                                color = if (isNext) Color.White else Color.White.copy(alpha = 0.85f),
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerseOfDayCard(
    verse: Ayah?,
    onTapCycle: () -> Unit,
    onReadSurah: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("verse_of_day_card")
            .clickable(onClick = onTapCycle),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.38f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Gold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VERSE OF THE DAY",
                        style = MaterialTheme.typography.labelSmall,
                        color = Gold,
                        letterSpacing = 1.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Next verse",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tap for next",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (verse != null) {
                Text(
                    text = verse.arabic,
                    style = quranArabicTextStyle(
                        fontSizeSp = 23f,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        lineHeightMultiplier = 1.95f
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = verse.urdu,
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
                    text = verse.english,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Surah ${verse.surahNameEn} • Ayah ${verse.numberInSurah}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        onClick = onReadSurah,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Open Surah",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            } else {
                Text(
                    text = "Loading sacred verses from offline bundle…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickAccessCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
