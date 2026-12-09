package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ExamResultSummary

@Composable
fun ExamSummaryScreen(
    summary: ExamResultSummary,
    onTrainWeakSpots: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackHome)

    val mins = summary.elapsedSeconds / 60
    val secs = summary.elapsedSeconds % 60
    val scoreColor = when {
        summary.cleanFirstTryCount >= 4 -> NeonCyan
        summary.cleanFirstTryCount >= 2 -> NeonAmber
        else -> NeonCoral
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CyberSurface)
                .border(1.5.dp, scoreColor.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "Resultado del simulacro",
                tint = scoreColor,
                modifier = Modifier.size(52.dp)
            )

            Text(
                text = "Simulacro Completado",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${summary.cleanFirstTryCount} / ${summary.totalQuestions} sin errores",
                color = scoreColor,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBox(
                    label = "Tiempo",
                    value = "%d:%02d".format(mins, secs),
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Bugs detectados",
                    value = "${summary.totalMistakes}",
                    modifier = Modifier.weight(1f)
                )
            }

            if (summary.weakSkills.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CyberBg)
                        .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Temas a reforzar antes de mañana:",
                        color = NeonAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    summary.weakSkills.forEach { sk ->
                        Text(
                            text = "• ${sk.label}",
                            color = TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Button(
                onClick = onTrainWeakSpots,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("exam_reinforce_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = CyberBg
                )
            ) {
                Icon(imageVector = Icons.Default.AllInclusive, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Reforzar Puntos Débiles",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            OutlinedButton(
                onClick = onBackHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("exam_home_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = TextPrimary)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Volver a Misión Mañana", color = TextPrimary)
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CyberBg)
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = TextSecondary, fontSize = 11.sp)
        Text(
            text = value,
            color = TextPrimary,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
