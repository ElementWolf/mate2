package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.example.math.TopicModule
import com.example.ui.components.MathExpressionView
import com.example.ui.components.MathText
import com.example.ui.components.ParticleBurstOverlay
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCoralDim
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanDim
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.TrainerUiState
import kotlin.math.roundToInt

@Composable
fun BootcampScreen(
    uiState: TrainerUiState,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextCard: () -> Unit,
    onPreviousCard: () -> Unit,
    onPracticeTopic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val route = uiState.activeBootcampRoute ?: return
    val card = route.cards.getOrNull(uiState.bootcampCardIndex) ?: return

    val accent = when (route.targetModule) {
        TopicModule.DOMAIN -> NeonCyan
        TopicModule.LIMITS -> NeonPurple
        TopicModule.PARTIALS -> NeonBlue
    }

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(uiState.shakeTrigger) {
        if (uiState.shakeTrigger > 0) {
            val deltas = listOf(-12f, 12f, -8f, 8f, -4f, 0f)
            for (d in deltas) {
                shakeOffset.animateTo(d, animationSpec = tween(40))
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
                .widthIn(max = 720.dp)
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Bar with Back, Skip & Mute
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
                            .testTag("bootcamp_back_button")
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
                        TextButton(
                            onClick = onPracticeTopic,
                            modifier = Modifier.testTag("bootcamp_skip_to_practice_button")
                        ) {
                            Text(
                                text = "Saltar a práctica",
                                color = accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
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

            // 2. Route Header & Micro-card Segmented Progress
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "BOOTCAMP RUTA ${route.number} • ${route.title}",
                                color = accent,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${uiState.bootcampCardIndex + 1}/${route.cards.size}",
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        route.cards.indices.forEach { idx ->
                            val filled = idx < uiState.bootcampCardIndex ||
                                (idx == uiState.bootcampCardIndex && uiState.bootcampCardSolved)
                            val active = idx == uiState.bootcampCardIndex
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            filled -> NeonCyan
                                            active -> accent.copy(alpha = 0.7f)
                                            else -> CyberSurfaceElevated
                                        }
                                    )
                            )
                        }
                    }
                }
            }

            // 3. Animated Micro-Card Content
            item {
                AnimatedContent(
                    targetState = card,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "bootcamp_card_transition"
                ) { activeCard ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(CyberSurface)
                            .border(1.5.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = activeCard.title,
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        MathText(
                            text = activeCard.explanation,
                            color = TextSecondary,
                            fontSize = 14.sp,
                            accentColor = accent
                        )

                        activeCard.frozenVariableLabel?.let { frozenLabel ->
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(NeonBlue.copy(alpha = 0.16f))
                                    .border(1.dp, NeonBlue.copy(alpha = 0.65f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AcUnit,
                                    contentDescription = "Variable congelada",
                                    tint = NeonBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = frozenLabel,
                                    color = NeonBlue,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CyberBg)
                                .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            MathExpressionView(
                                expression = activeCard.formulaLatex,
                                fontSize = 16.sp,
                                color = TextPrimary,
                                accentColor = accent,
                                scrollable = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // 4. Mini-Reto de 1 Clic
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CyberSurfaceElevated.copy(alpha = 0.7f))
                        .border(1.dp, CyberBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MathText(
                        text = card.challengePrompt,
                        color = NeonAmber,
                        fontSize = 13.sp,
                        accentColor = accent
                    )

                    card.options.forEachIndexed { idx, opt ->
                        val isSelected = uiState.bootcampSelectedOption == idx
                        val isCorrect = idx == card.correctIndex

                        val borderCol: Color
                        val bgCol: Color
                        val badgeCol: Color

                        when {
                            uiState.bootcampCardSolved && isCorrect -> {
                                borderCol = NeonCyan
                                bgCol = NeonCyanDim
                                badgeCol = NeonCyan
                            }
                            isSelected && !isCorrect -> {
                                borderCol = NeonCoral
                                bgCol = NeonCoralDim
                                badgeCol = NeonCoral
                            }
                            else -> {
                                borderCol = CyberBorder
                                bgCol = CyberSurface
                                badgeCol = accent
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bgCol)
                                .border(1.5.dp, borderCol, RoundedCornerShape(12.dp))
                                .clickable(enabled = !uiState.bootcampCardSolved) { onSelectOption(idx) }
                                .padding(horizontal = 12.dp, vertical = 11.dp)
                                .testTag("bootcamp_option_$idx"),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(badgeCol.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    color = badgeCol,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            MathText(
                                text = opt.text,
                                fontSize = 14.sp,
                                color = TextPrimary,
                                accentColor = accent,
                                modifier = Modifier.weight(1f)
                            )

                            if (uiState.bootcampCardSolved && isCorrect) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Correcto",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = uiState.bootcampFeedback != null) {
                        uiState.bootcampFeedback?.let { fb ->
                            val fbColor = if (uiState.bootcampIsError) NeonCoral else NeonCyan
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(fbColor.copy(alpha = 0.14f))
                                    .border(1.dp, fbColor.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                                    .testTag("bootcamp_feedback_banner")
                            ) {
                                MathText(
                                    text = fb,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    accentColor = fbColor
                                )
                            }
                        }
                    }
                }
            }

            // 5. Navigation / Completion Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (uiState.bootcampRouteFinished) {
                        Button(
                            onClick = onPracticeTopic,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("bootcamp_practice_now_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = CyberBg
                            )
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Practicar ${route.targetModule.shortTitle} ahora",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("bootcamp_finish_home_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Volver al Inicio", color = TextPrimary)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.bootcampCardIndex > 0) {
                                OutlinedButton(
                                    onClick = onPreviousCard,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("bootcamp_prev_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Anterior", color = TextPrimary)
                                }
                            }

                            AnimatedVisibility(
                                visible = uiState.bootcampCardSolved,
                                modifier = Modifier.weight(1.6f)
                            ) {
                                Button(
                                    onClick = onNextCard,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("bootcamp_next_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonCyan,
                                        contentColor = CyberBg
                                    )
                                ) {
                                    Text(
                                        text = "Siguiente tarjeta",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        ParticleBurstOverlay(burstTrigger = uiState.burstTrigger)
    }
}
