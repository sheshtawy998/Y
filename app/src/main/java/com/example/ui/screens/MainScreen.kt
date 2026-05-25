package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel

enum class MainTab {
    Checklist,
    Stats
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val liveAppState by viewModel.appState.collectAsState()
    val recordsList by viewModel.allRecords.collectAsState()

    var activeTab by remember { mutableStateOf(MainTab.Checklist) }

    val appState = liveAppState ?: return // Loading / Initializing in SQL

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        containerColor = ObsidianBg,
        bottomBar = {
            // High-end obsidian container glassmorphic bottom bar
            NavigationBar(
                containerColor = SurfaceCard,
                contentColor = TextPrimary,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .navigationBarsPadding(),
                windowInsets = WindowInsets(0)
            ) {
                // Checklist Tab
                NavigationBarItem(
                    selected = activeTab == MainTab.Checklist,
                    onClick = { activeTab = MainTab.Checklist },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = stringResource(id = R.string.tab_checklist)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(id = R.string.tab_checklist),
                            fontSize = 12.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ObsidianBg,
                        selectedTextColor = EmeraldGreen,
                        indicatorColor = EmeraldGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )

                // Stats Tab
                NavigationBarItem(
                    selected = activeTab == MainTab.Stats,
                    onClick = { activeTab = MainTab.Stats },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = stringResource(id = R.string.tab_stats)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(id = R.string.tab_stats),
                            fontSize = 12.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ObsidianBg,
                        selectedTextColor = EmeraldGreen,
                        indicatorColor = EmeraldGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    ) { innerPadding ->
        // Beautiful crossfade animation between screens
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) with fadeOut(animationSpec = tween(220))
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { tab ->
            when (tab) {
                MainTab.Checklist -> {
                    ChecklistScreen(
                        appState = appState,
                        onToggleTask = { taskNum, checked ->
                            viewModel.toggleTask(taskNum, checked)
                        },
                        onEndDay = { onAllCompleted, onDayEnded ->
                            viewModel.endDay(onAllCompleted, onDayEnded)
                        }
                    )
                }
                MainTab.Stats -> {
                    StatsScreen(
                        appState = appState,
                        records = recordsList,
                        onResetProgram = {
                            viewModel.resetProgram()
                        }
                    )
                }
            }
        }
    }
}
