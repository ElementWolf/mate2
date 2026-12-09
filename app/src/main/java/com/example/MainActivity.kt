package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CheatSheetModal
import com.example.ui.screens.BootcampScreen
import com.example.ui.screens.ClassicBankScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamSummaryScreen
import com.example.ui.screens.TrainerScreen
import com.example.ui.theme.CalculoProTheme
import com.example.ui.theme.CyberBg
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CalculoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            CalculoProTheme {
                CalculoProApp()
            }
        }
    }
}

@Composable
fun CalculoProApp(
    viewModel: CalculoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBg),
        containerColor = CyberBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::openCheatSheet,
                containerColor = NeonPurple,
                contentColor = TextPrimary,
                modifier = Modifier.testTag("cheat_sheet_fab"),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Abrir Chuleta Rápida"
                    )
                },
                text = {
                    Text(
                        text = "Chuleta Rápida",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = uiState.screen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    AppScreen.DASHBOARD -> {
                        DashboardScreen(
                            telemetry = uiState.telemetry,
                            onStartBootcamp = viewModel::startBootcamp,
                            onStartAdaptive = viewModel::startAdaptiveInfinite,
                            onStartModule = viewModel::startModuleTraining,
                            onStartExam = viewModel::startExamSimulator,
                            onOpenClassicBank = viewModel::openClassicBank,
                            onToggleMute = viewModel::toggleMute
                        )
                    }
                    AppScreen.BOOTCAMP -> {
                        BootcampScreen(
                            uiState = uiState,
                            onBack = viewModel::navigateHome,
                            onToggleMute = viewModel::toggleMute,
                            onSelectOption = viewModel::selectBootcampOption,
                            onNextCard = viewModel::nextBootcampCard,
                            onPreviousCard = viewModel::previousBootcampCard,
                            onPracticeTopic = viewModel::practiceFromBootcamp
                        )
                    }
                    AppScreen.TRAINER -> {
                        TrainerScreen(
                            uiState = uiState,
                            onBack = viewModel::navigateHome,
                            onToggleMute = viewModel::toggleMute,
                            onToggleHint = viewModel::toggleHint,
                            onSelectOption = viewModel::selectOption,
                            onAdvance = viewModel::advanceStepOrExercise
                        )
                    }
                    AppScreen.CLASSIC_BANK -> {
                        ClassicBankScreen(
                            completedIds = uiState.telemetry.completedClassics,
                            onBack = viewModel::navigateHome,
                            onSelectExercise = viewModel::startClassicExercise
                        )
                    }
                    AppScreen.EXAM_SUMMARY -> {
                        uiState.examSummary?.let { summary ->
                            ExamSummaryScreen(
                                summary = summary,
                                onTrainWeakSpots = viewModel::startAdaptiveInfinite,
                                onBackHome = viewModel::navigateHome
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showCheatSheet) {
        CheatSheetModal(onDismiss = viewModel::closeCheatSheet)
    }
}
