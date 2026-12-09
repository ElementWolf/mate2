package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.math.TrainingMode
import com.example.ui.components.InteractiveDomainCanvas
import com.example.ui.components.MathExpressionView
import com.example.ui.components.MathText
import com.example.ui.components.ParticleBurstOverlay
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCoralDim
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanDim
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleDim
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.TrainerUiState
import kotlin.math.roundToInt

@Composable
fun TrainerScreen(
    uiState: TrainerUiState,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleHint: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val exercise = uiState.currentExercise ?: return
    val step = exercise.steps.getOrNull(uiState.currentStepIndex) ?: return

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(uiState.shakeTrigger) {
        if (uiState.shakeTrigger > 0) {
            val deltas = listOf(-14f, 14f, -10f, 10f, -5f, 0f)
            for (d in deltas) {
                shakeOffset.animateTo(d, animationSpec = tween(42))
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Top Trainer HUD
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CyberSurface)
                            .border(1.dp, CyberBorder, CircleShape)
                            .testTag("trainer_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver al inicio",
                            tint = TextPrimary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.mode == TrainingMode.EXAM_SIMULATOR) {
                            val mins = uiState.examSecondsRemaining / 60
                            val secs = uiState.examSecondsRemaining % 60
                            val urgent = uiState.examSecondsRemaining <= 45
                            val timerColor = if (urgent) NeonCoral else NeonAmber
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(timerColor.copy(alpha = 0.16f))
                                    .border(1.dp, timerColor, CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = "Temporizador",
                                    tint = timerColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "%d:%02d".format(mins, secs),
                                    color = timerColor,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CyberSurface)
                                .border(1.dp, NeonAmber.copy(alpha = 0.4f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Racha",
                                tint = NeonAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${uiState.telemetry.currentStreak} (${uiState.telemetry.multiplierLabel})",
                                color = TextPrimary,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CyberSurface)
                                .border(1.dp, CyberBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (uiState.telemetry.isMuted) {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = "Audio",
                                tint = if (uiState.telemetry.isMuted) NeonCoral else NeonCyan
                            )
                        }
                    }
                }
            }

            // 2. Step Progress & Mode Badge
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val headerMeta = when (uiState.mode) {
                            TrainingMode.EXAM_SIMULATOR ->
                                "SIMULACRO • Pregunta ${uiState.examIndex + 1}/${uiState.examQueue.size}"
                            TrainingMode.ADAPTIVE_INFINITE ->
                                "ADAPTATIVO • ${exercise.subSkill.label} (${uiState.adaptiveCleanCount}/3)"
                            TrainingMode.CLASSIC_BANK ->
                                "CLÁSICO #${exercise.classicNumber ?: 1} • ${exercise.module.shortTitle}"
                            TrainingMode.MODULE_FOCUS ->
                                "${exercise.module.title} • Modo Infinito"
                        }
                        Text(
                            text = headerMeta,
                            color = NeonCyan,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Paso ${uiState.currentStepIndex + 1}/${exercise.steps.size}",
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp
                        )
                    }

                    val stepProgress = (uiState.currentStepIndex + if (uiState.stepSolved) 1 else 0).toFloat() /
                        exercise.steps.size.toFloat()
                    LinearProgressIndicator(
                        progress = { stepProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = NeonCyan,
                        trackColor = CyberSurfaceElevated
                    )
                }
            }

            // 3. Problem Statement Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CyberSurface)
                        .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = exercise.title,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CyberBg)
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        MathExpressionView(
                            expression = exercise.mainExpression,
                            fontSize = 17.sp,
                            color = TextPrimary,
                            accentColor = NeonCyan,
                            scrollable = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    MathText(
                        text = exercise.subtitle,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        accentColor = NeonCyan
                    )
                }
            }

            // 4. Interactive Cartesian Plane (only for Domain exercises)
            exercise.graphSpec?.let { spec ->
                item {
                    InteractiveDomainCanvas(
                        graphSpec = spec,
                        highlightedConstraintIdx = step.highlightConstraintIdx
                    )
                }
            }

            // 5. Debugger Step Prompt + Hint Toggle
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CyberSurfaceElevated.copy(alpha = 0.7f))
                        .border(1.dp, CyberBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MathText(
                            text = step.prompt,
                            fontSize = 15.sp,
                            color = TextPrimary,
                            accentColor = NeonCyan,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onToggleHint,
                            modifier = Modifier.testTag("hint_toggle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "Ver pista",
                                tint = NeonPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Pista", color = NeonPurple, fontSize = 12.sp)
                        }
                    }

                    AnimatedVisibility(visible = uiState.showHint) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NeonPurpleDim)
                                .border(1.dp, NeonPurple.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            MathText(
                                text = step.hint,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                accentColor = NeonPurple
                            )
                        }
                    }
                }
            }

            // 6. Bug Detectado Alert (Immediate feedback on wrong tap)
            item {
                AnimatedVisibility(
                    visible = uiState.bugAlertText != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    uiState.bugAlertText?.let { bugText ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(NeonCoralDim)
                                .border(1.dp, NeonCoral, RoundedCornerShape(14.dp))
                                .padding(12.dp)
                                .testTag("bug_detected_banner"),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = "Bug detectado",
                                tint = NeonCoral,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "BUG DETECTADO",
                                    color = NeonCoral,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                MathText(
                                    text = bugText,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    accentColor = NeonCoral
                                )
                            }
                        }
                    }
                }
            }

            // 7. 4 Mathematical Option Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val letters = listOf("A", "B", "C", "D")
                    step.options.forEachIndexed { idx, option ->
                        val isSelected = uiState.selectedOptionIndex == idx
                        val isCorrectOption = idx == step.correctIndex
                        val cardBorder: Color
                        val cardBg: Color
                        val badgeColor: Color

                        when {
                            uiState.stepSolved && isCorrectOption -> {
                                cardBorder = NeonCyan
                                cardBg = NeonCyanDim
                                badgeColor = NeonCyan
                            }
                            isSelected && !isCorrectOption -> {
                                cardBorder = NeonCoral
                                cardBg = NeonCoralDim
                                badgeColor = NeonCoral
                            }
                            else -> {
                                cardBorder = CyberBorder
                                cardBg = CyberSurface
                                badgeColor = TextSecondary
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(cardBg)
                                .border(1.5.dp, cardBorder, RoundedCornerShape(14.dp))
                                .clickable(enabled = !uiState.stepSolved) { onSelectOption(idx) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("option_card_$idx"),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor.copy(alpha = 0.16f))
                                    .border(1.dp, badgeColor.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letters[idx],
                                    color = badgeColor,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            MathText(
                                text = option.text,
                                fontSize = 14.sp,
                                color = TextPrimary,
                                accentColor = if (uiState.stepSolved && isCorrectOption) NeonCyan else NeonPurple,
                                modifier = Modifier.weight(1f)
                            )

                            if (uiState.stepSolved && isCorrectOption) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Correcto",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 8. Advance CTA Button once current step is solved
            item {
                AnimatedVisibility(visible = uiState.stepSolved) {
                    val ctaLabel = when {
                        !uiState.exerciseCompleted -> "Siguiente Paso"
                        uiState.mode == TrainingMode.EXAM_SIMULATOR &&
                            uiState.examIndex + 1 >= uiState.examQueue.size -> "Ver Resultados del Simulacro"
                        uiState.mode == TrainingMode.EXAM_SIMULATOR -> "Siguiente Pregunta"
                        else -> "Siguiente Reto Infinito"
                    }
                    Button(
                        onClick = onAdvance,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("advance_step_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = CyberBg
                        )
                    ) {
                        Text(
                            text = ctaLabel,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null
                        )
                    }
                }
            }
        }

        // Particle celebration on completing an exercise
        ParticleBurstOverlay(burstTrigger = uiState.burstTrigger)
    }
}
