package com.example.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SwipeDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppState
import com.example.data.DailyRecord
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    appState: AppState,
    records: List<DailyRecord>,
    onResetProgram: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Calculations
    val totalRecordsCount = records.size
    val totalExpectedDays = 60
    
    // Overall completion percentage based on the entire 60 days
    val completedDaysCount = records.count { it.isCompleted }
    val programProgressPercentage = if (totalExpectedDays > 0) {
        (completedDaysCount.toFloat() / totalExpectedDays) * 100
    } else 0F

    // Of the completed days divided by the days active
    val activeCommitmentRatio = if (totalRecordsCount > 0) {
        (completedDaysCount.toFloat() / totalRecordsCount) * 100
    } else 0F

    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        // Statistics Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Elegant Reset Button Left
            IconButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier
                    .background(Color(0x0CFFFFFF), CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset program",
                    tint = Color.Red.copy(alpha = 0.8F)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "تقارير الالتزام",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "متابعة تطور انضباطك الذاتي",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        if (records.isEmpty()) {
            EmptyStatsState()
        } else {
            // Main commitment level card
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0x0CFFFFFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "نسبة الالتزام الكلية بالبرنامج",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${programProgressPercentage.roundToInt()}%",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        color = EmeraldGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "أكملت بنجاح $completedDaysCount من أصل $totalExpectedDays يوماً كخطة منضبطة",
                        fontSize = 12.sp,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Dual Stats Information Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Best Streak Info
                MiniStatsCard(
                    title = "أفضل Streak للمتتالي",
                    value = "${appState.bestStreak} أيام",
                    icon = Icons.Default.LocalFireDepartment,
                    iconColor = GoldAccent,
                    modifier = Modifier.weight(1F)
                )

                // Commits Ratio Of Active Days Info
                MiniStatsCard(
                    title = "متوسط التزام الأيام الفعلية",
                    value = "${activeCommitmentRatio.roundToInt()}%",
                    icon = Icons.Default.Analytics,
                    iconColor = EmeraldGreen,
                    modifier = Modifier.weight(1F)
                )
            }

            // Beautiful progression graph
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0x0CFFFFFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "منحنى تقدمك اليومي كنسبة",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    // Progress Chart Drawing Canvas
                    ProgressChart(records = records)

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "محور الأيام المسجلة (المشاركات السابقة)",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Reset Confirmation dialog
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = {
                Text(
                    text = "تصفير وإعادة تعيين للأصل؟",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = "هل أنت متأكد أنك تريد مسح جميع إنجازاتك والمشاركة من اليوم الأول؟ هذا الخيار لا يمكن التراجع عنه.",
                    fontSize = 14.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgram()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                ) {
                    Text(text = "مسح وبدء من جديد", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(text = "إلغاء", color = TextSecondary)
                }
            },
            containerColor = SurfaceCard,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun ProgressChart(records: List<DailyRecord>) {
    // Show last 7 or 10 records for better resolution on small screens
    val displayRecords = records.takeLast(10)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(Color(0x04FFFFFF))
    ) {
        val width = size.width
        val height = size.height

        val pointCount = displayRecords.size
        if (pointCount < 1) return@Canvas

        val paddingOffset = 18.dp.toPx()
        val graphWidth = width - (paddingOffset * 2)
        val graphHeight = height - (paddingOffset * 2)

        val stepX = if (pointCount > 1) graphWidth / (pointCount - 1) else graphWidth

        val points = displayRecords.mapIndexed { index, record ->
            val ratio = record.completionRatio // value between 0.0 to 1.0
            val x = paddingOffset + (index * stepX)
            val y = paddingOffset + (graphHeight * (1F - ratio))
            Offset(x, y)
        }

        // Draw guideline grids
        val gridLines = 4
        for (i in 0..gridLines) {
            val gridY = paddingOffset + (graphHeight * i / gridLines)
            drawLine(
                color = Color.White.copy(alpha = 0.05F),
                start = Offset(paddingOffset, gridY),
                end = Offset(width - paddingOffset, gridY),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Draw spline lines connecting accomplishments
        if (pointCount > 1) {
            for (i in 0 until pointCount - 1) {
                drawLine(
                    color = EmeraldGreen,
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 3.dp.toPx()
                )

                // Area under the curve
                val fillBrush = Brush.verticalGradient(
                    colors = listOf(
                        EmeraldGreen.copy(alpha = 0.15F),
                        Color.Transparent
                    ),
                    startY = points[i].y,
                    endY = height
                )
            }
        }

        // Output circular dots for data indices
        points.forEachIndexed { i, pt ->
            // Draw data dot
            drawCircle(
                color = if (displayRecords[i].isCompleted) EmeraldGreen else GoldAccent,
                radius = 5.dp.toPx(),
                center = pt
            )
            // Ring surround
            drawCircle(
                color = ObsidianBg,
                radius = 3.dp.toPx(),
                center = pt
            )
        }
    }
}

@Composable
fun MiniStatsCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0x06FFFFFF)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                color = TextSecondary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun EmptyStatsState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircleOutline,
            contentDescription = null,
            tint = TextSecondary.copy(alpha = 0.4F),
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(id = R.string.stats_no_data),
            fontSize = 15.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}
