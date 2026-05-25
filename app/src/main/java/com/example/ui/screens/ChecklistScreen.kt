package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppState
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun ChecklistScreen(
    appState: AppState,
    onToggleTask: (Int, Boolean) -> Unit,
    onEndDay: (onAllCompleted: () -> Unit, onDayEnded: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // 7 tasks checklist setup
    val tasks = listOf(
        Pair(1, stringResource(id = R.string.task_quiet_time)),
        Pair(2, stringResource(id = R.string.task_speech_speed)),
        Pair(3, stringResource(id = R.string.task_pause_before_response)),
        Pair(4, stringResource(id = R.string.task_no_self_explanation)),
        Pair(5, stringResource(id = R.string.task_listen_more)),
        Pair(6, stringResource(id = R.string.task_exercise)),
        Pair(7, stringResource(id = R.string.task_dont_please_everyone))
    )

    val checkedStates = listOf(
        appState.task1Checked,
        appState.task2Checked,
        appState.task3Checked,
        appState.task4Checked,
        appState.task5Checked,
        appState.task6Checked,
        appState.task7Checked
    )

    val checkedCount = checkedStates.count { it }
    val progressRatio = if (tasks.isNotEmpty()) checkedCount.toFloat() / tasks.size else 0F

    // Celebration state
    var showCelebration by remember { mutableStateOf(false) }

    // Alert completion when all are checked
    LaunchedEffect(checkedCount) {
        if (checkedCount == 7) {
            showCelebration = true
        }
    }

    // Top statistical percentage bouncy animation
    val progressAnimation by animateFloatAsState(
        targetValue = progressRatio,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ProgressSpringIndicator"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // Dashboard Header Title
            Text(
                text = "نظامك اليومي للوعي الذاتي",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            )

            Text(
                text = "ابدأ ببناء قوالب تفاعلية هادئة في سلوكك اليومي",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            )

            // Luxury KPI Badges Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Current Day Metric
                CustomKpiCard(
                    title = "اليوم الحالي",
                    value = "${appState.currentDayNumber}/60",
                    icon = Icons.Default.EventNote,
                    iconTint = EmeraldGreen,
                    modifier = Modifier.weight(1F)
                )

                // Completed Days Metric
                CustomKpiCard(
                    title = "أيام مكتملة",
                    value = "${appState.completedDaysCount}",
                    icon = Icons.Default.Verified,
                    iconTint = SmoothGreenActive(),
                    modifier = Modifier.weight(1F)
                )

                // Streak Metric
                CustomKpiCard(
                    title = "تتالي السلسلة",
                    value = "${appState.streakCount}",
                    icon = Icons.Default.ElectricBolt,
                    iconTint = GoldAccent,
                    modifier = Modifier.weight(1F)
                )
            }

            // Glassmorphic Progress Section (Elegant Dark emerald-500/10 tint)
            Card(
                colors = CardDefaults.cardColors(containerColor = EmeraldGreen.copy(alpha = 0.10F)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.20F)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${(progressRatio * 100).toInt()}%",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                        Text(
                            text = "إنجاز اليوم",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { progressAnimation },
                        color = EmeraldGreen,
                        trackColor = Color.White.copy(alpha = 0.05F),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Text(
                        text = "المتبقي اليوم: ${7 - checkedCount} مهام للوصول للانضباط التام",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Checklist Entries Section
            Text(
                text = "قائمة المراقبة اليومية",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(11.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                tasks.forEach { (num, text) ->
                    val isChecked = when (num) {
                        1 -> appState.task1Checked
                        2 -> appState.task2Checked
                        3 -> appState.task3Checked
                        4 -> appState.task4Checked
                        5 -> appState.task5Checked
                        6 -> appState.task6Checked
                        7 -> appState.task7Checked
                        else -> false
                    }

                    ChecklistItemRow(
                        index = num,
                        taskText = text,
                        isChecked = isChecked,
                        onCheckedChange = { onToggleTask(num, it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // End Day Button
            Button(
                onClick = {
                    onEndDay(
                        { showCelebration = true },
                        { /* Callback handled state-wise */ }
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("end_day_button")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.end_day_button),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(50.dp))
        }

        // Celebration Animation Pop-up
        CelebrationPopup(
            isVisible = showCelebration,
            onDismiss = { showCelebration = false }
        )
    }
}

@Composable
fun ChecklistItemRow(
    index: Int,
    taskText: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    // Beautiful dynamic background interpolation
    val cardBg by animateColorAsState(
        targetValue = if (isChecked) EmeraldDark.copy(alpha = 0.35F) else SurfaceCard,
        animationSpec = tween(durationMillis = 350),
        label = "ItemCardBg"
    )

    val borderStrokeColor by animateColorAsState(
        targetValue = if (isChecked) EmeraldGreen.copy(alpha = 0.4F) else Color(0x0CFFFFFF),
        animationSpec = tween(durationMillis = 350),
        label = "ItemCardBorder"
    )

    val textColor by animateColorAsState(
        targetValue = if (isChecked) EmeraldGreen else TextPrimary,
        animationSpec = tween(durationMillis = 350),
        label = "ItemCardTextColor"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, borderStrokeColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
            .testTag("task_item_${index}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Uncheck / Check mark indicator left
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (isChecked) EmeraldGreen else Color(0xFF222228)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isChecked) {
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Completed",
                        tint = ObsidianBg,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Task content right aligned
            Text(
                text = taskText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = textColor,
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .weight(1F)
                    .padding(end = 12.dp)
            )
        }
    }
}

@Composable
fun CustomKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0x08FFFFFF)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CelebrationPopup(
    isVisible: Boolean,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + scaleIn(initialScale = 0.85F),
        exit = fadeOut() + scaleOut(targetScale = 0.85F)
    ) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.85F)
                    .clip(RoundedCornerShape(24.dp))
                    .background(ObsidianBg),
                color = SurfaceCard,
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.3F))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Star Glowing Core
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(EmeraldDark.copy(alpha = 0.3F), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = stringResource(id = R.string.congratulations_title),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreen,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(id = R.string.congratulations_message),
                        fontSize = 15.sp,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = ObsidianBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = "الحمد لله، استمر",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// Simple color helper
@Composable
fun SmoothGreenActive(): Color = Color(0xFF0D9488)
