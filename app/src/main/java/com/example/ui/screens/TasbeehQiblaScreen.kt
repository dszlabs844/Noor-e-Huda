package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Display
import android.view.Surface as AndroidSurface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.QiblaCalculator
import com.example.data.content.IslamicContent
import com.example.data.content.OfflineCity
import com.example.data.local.TasbeehSessionEntity
import com.example.data.preferences.UserPreferences
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.NoorSegmentedTabs
import com.example.ui.theme.arabicDisplayTextStyle
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SourceCodeProFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TasbeehQiblaScreen(
    initialTab: Int, // 0 = Tasbeeh, 1 = Qibla
    onTabChange: (Int) -> Unit,
    prefs: UserPreferences,
    recentSessions: List<TasbeehSessionEntity>,
    qiblaBearing: Double,
    qiblaDistanceKm: Double,
    onSelectPreset: (Int) -> Unit,
    onSetTarget: (Int) -> Unit,
    onToggleUnlimited: () -> Unit,
    onIncrementTasbeeh: () -> Boolean,
    onResetTasbeeh: () -> Unit,
    onSaveSession: (Boolean) -> Unit,
    onDeleteSession: (Int) -> Unit,
    onSelectCity: (OfflineCity) -> Unit,
    onGpsLocation: (Location) -> Unit,
    onAfterGoalDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (initialTab == 0) "Digital Tasbeeh" else "Qibla Compass",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = if (initialTab == 0) "Keep your heart engaged in serene remembrance"
            else "Live sensor alignment toward the Holy Kaaba in Makkah",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        NoorSegmentedTabs(
            options = listOf("Tasbeeh", "Qibla Compass"),
            selectedIndex = initialTab,
            onSelected = onTabChange,
            testTagPrefix = "tq_tab"
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (initialTab == 0) {
            TasbeehTabContent(
                prefs = prefs,
                recentSessions = recentSessions,
                onSelectPreset = onSelectPreset,
                onSetTarget = onSetTarget,
                onToggleUnlimited = onToggleUnlimited,
                onIncrementTasbeeh = onIncrementTasbeeh,
                onResetTasbeeh = onResetTasbeeh,
                onSaveSession = onSaveSession,
                onDeleteSession = onDeleteSession,
                onAfterGoalDismiss = onAfterGoalDismiss
            )
        } else {
            QiblaTabContent(
                prefs = prefs,
                qiblaBearing = qiblaBearing,
                qiblaDistanceKm = qiblaDistanceKm,
                onSelectCity = onSelectCity,
                onGpsLocation = onGpsLocation
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TasbeehTabContent(
    prefs: UserPreferences,
    recentSessions: List<TasbeehSessionEntity>,
    onSelectPreset: (Int) -> Unit,
    onSetTarget: (Int) -> Unit,
    onToggleUnlimited: () -> Unit,
    onIncrementTasbeeh: () -> Boolean,
    onResetTasbeeh: () -> Unit,
    onSaveSession: (Boolean) -> Unit,
    onDeleteSession: (Int) -> Unit,
    onAfterGoalDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showCompleteDialog by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var customTargetInput by remember(prefs.tasbeehGoal) { mutableStateOf(prefs.tasbeehGoal.toString()) }
    var sessionToDelete by remember { mutableStateOf<TasbeehSessionEntity?>(null) }

    val activePreset = IslamicContent.dhikrPresets.getOrNull(prefs.tasbeehPresetIndex)
        ?: IslamicContent.dhikrPresets.first()
    val progressTarget = if (prefs.tasbeehUnlimited) {
        (prefs.tasbeehCount % 100) / 100f
    } else {
        (prefs.tasbeehCount.toFloat() / prefs.tasbeehGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 220f),
        label = "tasbeeh_arc"
    )
    val dateFmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 4 Dhikr Preset Pills
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(IslamicContent.dhikrPresets) { idx, preset ->
                    val selected = idx == prefs.tasbeehPresetIndex
                    Surface(
                        onClick = { onSelectPreset(idx) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.testTag("dhikr_preset_$idx")
                    ) {
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        // Arabic dhikr display + fixed targets & unlimited mode controls
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activePreset.arabic,
                        style = arabicDisplayTextStyle(
                            fontSizeSp = 30f,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            lineHeightMultiplier = 1.75f
                        )
                    )
                    Text(
                        text = activePreset.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // Quick fixed target row (33, 99, 100) + Custom
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(33, 99, 100).forEach { target ->
                            val isSelected = !prefs.tasbeehUnlimited && prefs.tasbeehGoal == target
                            Surface(
                                onClick = { onSetTarget(target) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) Gold else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("tasbeeh_target_$target")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = target.toString(),
                                        fontFamily = SourceCodeProFamily,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        val isCustom = !prefs.tasbeehUnlimited && prefs.tasbeehGoal !in listOf(33, 99, 100)
                        Surface(
                            onClick = {
                                customTargetInput = prefs.tasbeehGoal.toString()
                                showCustomTargetDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isCustom) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (isCustom) Gold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1.25f)
                                .heightIn(min = 48.dp)
                                .testTag("tasbeeh_target_custom")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "Custom target",
                                    modifier = Modifier.size(15.dp),
                                    tint = if (isCustom) MaterialTheme.colorScheme.onSecondaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isCustom) prefs.tasbeehGoal.toString() else "Custom",
                                    fontFamily = SourceCodeProFamily,
                                    fontSize = 11.sp,
                                    fontWeight = if (isCustom) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isCustom) MaterialTheme.colorScheme.onSecondaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    // Separate Play / Unlimited free mode button
                    Surface(
                        onClick = onToggleUnlimited,
                        shape = RoundedCornerShape(50),
                        color = if (prefs.tasbeehUnlimited) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            if (prefs.tasbeehUnlimited) GoldBright else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tasbeeh_unlimited_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (prefs.tasbeehUnlimited) Icons.Filled.AllInclusive
                                else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = if (prefs.tasbeehUnlimited) GoldBright
                                else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (prefs.tasbeehUnlimited) "Unlimited Mode Active"
                                else "Play / Unlimited Mode",
                                fontFamily = SourceCodeProFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (prefs.tasbeehUnlimited) Color.White
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Giant circular TAP button with progress arc
        item {
            val primaryColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            Box(
                modifier = Modifier
                    .size(236.dp)
                    .clip(CircleShape)
                    .testTag("tasbeeh_tap_button")
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (prefs.tasbeehHapticEnabled) triggerHaptic(context)
                        if (onIncrementTasbeeh()) {
                            showCompleteDialog = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    val diameter = size.minDimension - stroke
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    // Background ring
                    drawArc(
                        color = if (prefs.tasbeehUnlimited) GoldBright.copy(alpha = 0.25f) else trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    // Progress arc (cycles every 100 taps in unlimited mode)
                    drawArc(
                        color = GoldBright,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    // Inner tactile circle
                    drawCircle(
                        color = primaryColor,
                        radius = diameter / 2f - stroke * 0.9f
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = prefs.tasbeehCount.toString(),
                        fontFamily = SourceCodeProFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 54.sp,
                        color = Color.White
                    )
                    Text(
                        text = if (prefs.tasbeehUnlimited) "Unlimited • Free Mode" else "of ${prefs.tasbeehGoal}",
                        fontFamily = SourceCodeProFamily,
                        fontSize = if (prefs.tasbeehUnlimited) 11.sp else 14.sp,
                        color = GoldBright
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "TAP TO COUNT",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.4.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Reset + Save Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onResetTasbeeh,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("tasbeeh_reset_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset")
                }
                Button(
                    onClick = {
                        if (prefs.tasbeehCount > 0) {
                            onSaveSession(true)
                            showCompleteDialog = true
                        }
                    },
                    enabled = prefs.tasbeehCount > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("tasbeeh_save_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Log")
                }
            }
        }

        // Recent Saved Sessions (Long-press to delete)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Recent Saved Sessions",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (recentSessions.isNotEmpty()) {
                        Text(
                            text = "Long-press to delete",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (recentSessions.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No saved sessions yet. Complete your zikr and tap Save Log.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    recentSessions.forEach { session ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = { sessionToDelete = session }
                                )
                                .testTag("tasbeeh_session_${session.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.dhikrName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = dateFmt.format(Date(session.timestamp)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = if (session.goal <= 0) "${session.count} (Free)"
                                        else "${session.count} / ${session.goal}",
                                        fontFamily = SourceCodeProFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCompleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showCompleteDialog = false
                onAfterGoalDismiss()
            },
            title = { Text("MashaAllah!", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "Your ${activePreset.name} session has been saved to your local remembrance log. May Allah accept your dhikr."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCompleteDialog = false
                        onAfterGoalDismiss()
                    }
                ) {
                    Text("Alhamdulillah")
                }
            }
        )
    }

    if (showCustomTargetDialog) {
        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = { Text("Set Custom Target", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Choose a preset or enter any custom dhikr target count.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(200, 300, 500, 1000).forEach { preset ->
                            Surface(
                                onClick = {
                                    onSetTarget(preset)
                                    showCustomTargetDialog = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("tasbeeh_custom_preset_$preset")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = preset.toString(),
                                        fontFamily = SourceCodeProFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = customTargetInput,
                        onValueChange = { value ->
                            customTargetInput = value.filter { it.isDigit() }.take(6)
                        },
                        label = { Text("Custom count") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasbeeh_custom_input")
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTargetDialog = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = customTargetInput.toIntOrNull()
                        if (parsed != null && parsed > 0) {
                            onSetTarget(parsed)
                            showCustomTargetDialog = false
                        }
                    },
                    enabled = (customTargetInput.toIntOrNull() ?: 0) > 0
                ) {
                    Text("Apply")
                }
            }
        )
    }

    sessionToDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { sessionToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Delete Session?") },
            text = {
                val countLabel = if (session.goal <= 0) "${session.count} (Free)" else "${session.count} / ${session.goal}"
                Text("Remove your saved \"${session.dhikrName}\" record ($countLabel) from history? This cannot be undone.")
            },
            dismissButton = {
                TextButton(onClick = { sessionToDelete = null }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSession(session.id)
                        sessionToDelete = null
                    },
                    modifier = Modifier.testTag("tasbeeh_confirm_delete_button")
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }
}

@Composable
private fun QiblaTabContent(
    prefs: UserPreferences,
    qiblaBearing: Double,
    qiblaDistanceKm: Double,
    onSelectCity: (OfflineCity) -> Unit,
    onGpsLocation: (Location) -> Unit
) {
    val context = LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }
    var locationNotice by remember { mutableStateOf<String?>(null) }

    val azimuth = rememberCompassAzimuth(context)
    val animatedAzimuth by animateFloatAsState(
        targetValue = azimuth,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 90f),
        label = "compass_azimuth"
    )

    val delta = abs(QiblaCalculator.normalizeAngleDelta(qiblaBearing, azimuth.toDouble()))
    val isFacingQibla = delta <= 6.0

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val loc = readLastKnownLocation(context)
            if (loc != null) {
                onGpsLocation(loc)
                locationNotice = "Updated Qibla and Prayer Times from GPS."
            } else {
                locationNotice = "No cached GPS fix yet. Please pick a nearby city or try outdoors."
            }
        } else {
            locationNotice = "Location permission denied. Using selected offline city."
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Alignment badge
        item {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isFacingQibla) DeepGreen else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, if (isFacingQibla) GoldBright else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (isFacingQibla) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isFacingQibla) "Facing Qibla" else String.format(Locale.US, "Turn %.0f° to align", delta),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isFacingQibla) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Compass Dial
        item {
            QiblaDialCanvas(
                azimuthDeg = animatedAzimuth,
                qiblaBearingDeg = qiblaBearing.toFloat(),
                isAligned = isFacingQibla,
                modifier = Modifier.size(270.dp)
            )
        }

        // Degree & Distance cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChipCard(
                    label = "Qibla Bearing",
                    value = String.format(Locale.US, "%.1f°", qiblaBearing),
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    label = "Distance to Kaaba",
                    value = String.format(Locale.US, "%,.0f km", qiblaDistanceKm),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Selected location + Pick City / Use GPS
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Current Location",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${prefs.cityName}, ${prefs.countryName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = String.format(Locale.US, "Lat %.4f, Lon %.4f", prefs.latitude, prefs.longitude),
                        fontFamily = SourceCodeProFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    locationNotice?.takeIf { it.isNotBlank() }?.let { notice ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodySmall,
                            color = Gold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCityPicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("qibla_city_picker_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("City Picker")
                        }
                        Button(
                            onClick = {
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasFine || hasCoarse) {
                                    val loc = readLastKnownLocation(context)
                                    if (loc != null) {
                                        onGpsLocation(loc)
                                        locationNotice = "Updated Qibla and Prayer Times from GPS."
                                    } else {
                                        locationNotice = "GPS fix unavailable right now. Please select a city."
                                    }
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("qibla_use_gps_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use GPS")
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = prefs.cityName,
            onSelect = {
                onSelectCity(it)
                locationNotice = null
            },
            onDismiss = { showCityPicker = false }
        )
    }
}

@Composable
private fun StatChipCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = SourceCodeProFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun QiblaDialCanvas(
    azimuthDeg: Float,
    qiblaBearingDeg: Float,
    isAligned: Boolean,
    modifier: Modifier = Modifier
) {
    val ringColor = if (isAligned) GoldBright else MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    val northColor = Color(0xFFD64545)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f - 10.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)

            // Base dial
            drawCircle(color = surfaceColor, radius = radius, center = center)
            drawCircle(
                color = ringColor,
                radius = radius,
                center = center,
                style = Stroke(width = if (isAligned) 5.dp.toPx() else 2.5.dp.toPx())
            )

            // Rotate dial opposite to device azimuth
            rotate(degrees = -azimuthDeg, pivot = center) {
                for (deg in 0 until 360 step 15) {
                    val isMajor = deg % 90 == 0
                    val rad = Math.toRadians(deg.toDouble() - 90.0)
                    val outer = radius - 6.dp.toPx()
                    val inner = outer - if (isMajor) 14.dp.toPx() else 7.dp.toPx()
                    drawLine(
                        color = if (deg == 0) northColor else tickColor,
                        start = Offset(
                            center.x + (inner * cos(rad)).toFloat(),
                            center.y + (inner * sin(rad)).toFloat()
                        ),
                        end = Offset(
                            center.x + (outer * cos(rad)).toFloat(),
                            center.y + (outer * sin(rad)).toFloat()
                        ),
                        strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Qibla golden arrow pointing to bearing
                rotate(degrees = qiblaBearingDeg, pivot = center) {
                    val arrowPath = Path().apply {
                        moveTo(center.x, center.y - radius + 24.dp.toPx())
                        lineTo(center.x - 14.dp.toPx(), center.y + 18.dp.toPx())
                        lineTo(center.x, center.y + 6.dp.toPx())
                        lineTo(center.x + 14.dp.toPx(), center.y + 18.dp.toPx())
                        close()
                    }
                    drawPath(arrowPath, color = if (isAligned) GoldBright else Gold)
                    // Small Kaaba square indicator at tip
                    drawRect(
                        color = Color(0xFF1A1A1A),
                        topLeft = Offset(center.x - 8.dp.toPx(), center.y - radius + 26.dp.toPx()),
                        size = Size(16.dp.toPx(), 16.dp.toPx())
                    )
                    drawRect(
                        color = GoldBright,
                        topLeft = Offset(center.x - 8.dp.toPx(), center.y - radius + 30.dp.toPx()),
                        size = Size(16.dp.toPx(), 2.5.dp.toPx())
                    )
                }
            }

            // Center pivot dot
            drawCircle(color = DeepGreen, radius = 9.dp.toPx(), center = center)
            drawCircle(color = GoldBright, radius = 4.dp.toPx(), center = center)
        }
    }
}

@Composable
private fun rememberCompassAzimuth(context: Context): Float {
    var azimuth by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rMat = FloatArray(9)
        val remappedR = FloatArray(9)
        val orientation = FloatArray(3)
        var hasAccel = false
        var hasMag = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val ok = when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rMat, event.values)
                        true
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasAccel = true
                        hasMag && SensorManager.getRotationMatrix(rMat, null, gravity, geomagnetic)
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                        hasAccel && SensorManager.getRotationMatrix(rMat, null, gravity, geomagnetic)
                    }
                    else -> false
                }
                if (!ok) return

                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: AndroidSurface.ROTATION_0
                val (axisX, axisY) = when (rotation) {
                    AndroidSurface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    AndroidSurface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    AndroidSurface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rMat, axisX, axisY, remappedR)
                SensorManager.getOrientation(remappedR, orientation)
                val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                azimuth = deg
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotSensor != null) {
            sensorManager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            if (accelSensor != null) sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            if (magSensor != null) sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    return azimuth
}

@SuppressLint("MissingPermission")
private fun readLastKnownLocation(context: Context): Location? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    return providers.mapNotNull { provider ->
        runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
    }.maxByOrNull { it.time }
}

private fun triggerHaptic(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(25L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(25L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v?.vibrate(25L)
            }
        }
    }
}
