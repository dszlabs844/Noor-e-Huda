package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.IslamicContent
import com.example.data.content.LearningStep
import com.example.data.content.ProphetStory
import com.example.data.local.KidsCompletedItemEntity
import com.example.ui.components.NoorSegmentedTabs
import com.example.ui.theme.arabicDisplayTextStyle
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBright
import com.example.ui.theme.KidsAmber
import com.example.ui.theme.KidsCoral
import com.example.ui.theme.KidsGoldTint
import com.example.ui.theme.KidsLavender
import com.example.ui.theme.KidsMint
import com.example.ui.theme.KidsPeach
import com.example.ui.theme.KidsSky
import com.example.ui.theme.KidsTeal
import com.example.ui.theme.SourceCodeProFamily
import kotlinx.coroutines.launch

@Composable
fun KidsModeScreen(
    stars: Int,
    completedItems: List<KidsCompletedItemEntity>,
    playingAudioKey: String?,
    onExitKidsMode: () -> Unit,
    onOpenQuran: () -> Unit,
    onCompleteItem: (String, String, Int) -> Unit,
    onPlayAudio: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExitKidsMode)

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var namazTab by rememberSaveable { mutableIntStateOf(0) } // 0=Wudu, 1=Namaz
    var activeStory by remember { mutableStateOf<ProphetStory?>(null) }

    val completedIds = remember(completedItems) { completedItems.map { it.itemId }.toSet() }
    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_kids_twilight_banner_1798180727034)
    } else null
    val storyPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_story_art_1798180727653)
    } else null

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar: Normal Mode button + Stars Counter
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onExitKidsMode,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.testTag("kids_normal_mode_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Normal Mode",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = KidsGoldTint,
                    border = BorderStroke(1.5.dp, KidsAmber),
                    modifier = Modifier.testTag("kids_stars_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Stars",
                            tint = KidsAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$stars Stars",
                            fontFamily = SourceCodeProFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF4F3800)
                        )
                    }
                }
            }
        }

        // Illustrated Twilight Hero Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_kids_twilight_banner_1798180727034,
                        contentDescription = "Peaceful Islamic courtyard at twilight",
                        placeholder = heroPreview,
                        error = heroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, KidsSky.copy(alpha = 0.85f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Noor Kids Corner",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Learn Duas, Wudu, Namaz & Prophet Stories to earn shiny stars!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // 4 Module Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KidsModuleCard(
                    title = "Quran",
                    subtitle = "Short Surahs",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    bg = KidsMint,
                    iconTint = KidsTeal,
                    onClick = onOpenQuran,
                    testTag = "kids_module_quran",
                    modifier = Modifier.weight(1f)
                )
                KidsModuleCard(
                    title = "Kids Duas",
                    subtitle = "4 Easy Duas",
                    icon = Icons.Filled.Favorite,
                    bg = KidsPeach,
                    iconTint = KidsCoral,
                    onClick = { scope.launch { listState.animateScrollToItem(3) } },
                    testTag = "kids_module_duas",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KidsModuleCard(
                    title = "Learn Namaz",
                    subtitle = "Wudu & Prayer",
                    icon = Icons.Filled.SelfImprovement,
                    bg = KidsLavender,
                    iconTint = KidsSky,
                    onClick = { scope.launch { listState.animateScrollToItem(5) } },
                    testTag = "kids_module_namaz",
                    modifier = Modifier.weight(1f)
                )
                KidsModuleCard(
                    title = "Quran Stories",
                    subtitle = "Prophet Tales",
                    icon = Icons.Filled.AutoStories,
                    bg = KidsGoldTint,
                    iconTint = Color(0xFFB57C0A),
                    onClick = { scope.launch { listState.animateScrollToItem(8) } },
                    testTag = "kids_module_stories",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section: Daily Duas for Kids (index 3)
        item {
            Text(
                text = "Daily Duas for Kids",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                IslamicContent.kidsDuas.forEach { dua ->
                    val completed = completedIds.contains(dua.id)
                    val audioKey = "kids_${dua.id}"
                    val isPlaying = playingAudioKey == audioKey
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, if (completed) KidsAmber else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = dua.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (completed) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Earned",
                                        tint = KidsAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = dua.arabic,
                                style = arabicDisplayTextStyle(
                                    fontSizeSp = 23f,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.End,
                                    lineHeightMultiplier = 1.88f
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = dua.english,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onPlayAudio(audioKey, dua.arabic, dua.english)
                                    onCompleteItem(dua.id, "kids_dua", 5)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (completed) KidsTeal else MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("kids_dua_play_${dua.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (completed) "Listen Again" else "Listen & Earn +5 Stars")
                            }
                        }
                    }
                }
            }
        }

        // Section: Learn Namaz (Wudu / Namaz tabs) (index 5)
        item {
            Text(
                text = "Learn Wudu & Namaz",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        item {
            NoorSegmentedTabs(
                options = listOf("Wudu (8 Steps)", "Namaz (8 Steps)"),
                selectedIndex = namazTab,
                onSelected = { namazTab = it },
                testTagPrefix = "kids_namaz_tab"
            )
        }

        item {
            val steps = if (namazTab == 0) IslamicContent.wuduSteps else IslamicContent.namazSteps
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                steps.forEach { step ->
                    LearningStepCard(
                        step = step,
                        completed = completedIds.contains(step.id),
                        onTapComplete = {
                            onCompleteItem(step.id, if (namazTab == 0) "wudu" else "namaz", 5)
                        }
                    )
                }
            }
        }

        // Section: Quran Stories (index 8)
        item {
            Text(
                text = "Quran Stories",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                IslamicContent.quranStories.forEach { story ->
                    val completed = completedIds.contains(story.id)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kids_story_${story.id}")
                            .clickable { activeStory = story },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, if (completed) KidsAmber else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = R.drawable.img_story_art_1798180727653,
                                contentDescription = story.title,
                                placeholder = storyPreview,
                                error = storyPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = story.prophetName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Gold
                                )
                                Text(
                                    text = story.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${story.readTime} • ${if (completed) "Completed" else "Tap to read & earn +10 Stars"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (completed) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Story completed",
                                    tint = KidsAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Story Reader Modal
    activeStory?.let { story ->
        AlertDialog(
            onDismissRequest = { activeStory = null },
            title = {
                Column {
                    Text(
                        text = story.prophetName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Gold
                    )
                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    story.paragraphs.forEach { para ->
                        Text(
                            text = para,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = KidsGoldTint,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Lesson: ${story.moral}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF4F3800),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { activeStory = null }) {
                    Text("Close")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCompleteItem(story.id, "story", 10)
                        activeStory = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("story_finish_button")
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp), tint = GoldBright)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (completedIds.contains(story.id)) "Done" else "Finish (+10 Stars)")
                }
            }
        )
    }
}

@Composable
private fun KidsModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = bg,
        modifier = modifier.testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = KidsSky
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = KidsSky.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun LearningStepCard(
    step: LearningStep,
    completed: Boolean,
    onTapComplete: () -> Unit
) {
    Surface(
        onClick = onTapComplete,
        shape = RoundedCornerShape(16.dp),
        color = if (completed) KidsMint.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, if (completed) KidsTeal else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kids_step_${step.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (completed) KidsTeal else MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = step.number.toString(),
                    fontFamily = SourceCodeProFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (completed) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = step.arabic,
                    style = arabicDisplayTextStyle(
                        fontSizeSp = 18f,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.End,
                        lineHeightMultiplier = 1.78f
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = step.instruction,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (completed) "Completed (+5 Stars)" else "Tap to mark done • +5 Stars",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (completed) KidsTeal else Gold
                )
            }
            Icon(
                imageVector = if (completed) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (completed) "Completed" else "Mark complete",
                tint = if (completed) KidsTeal else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
