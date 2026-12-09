package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserTelemetry
import com.example.math.BootcampCurriculum
import com.example.math.BootcampRoute
import com.example.math.SubSkill
import com.example.math.TopicModule
import com.example.ui.components.CreditsCard
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    telemetry: UserTelemetry,
    onStartBootcamp: (BootcampRoute) -> Unit,
    onStartAdaptive: () -> Unit,
    onStartModule: (TopicModule) -> Unit,
    onStartExam: () -> Unit,
    onOpenClassicBank: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val weakestSkill = telemetry.masteryBySkill.minByOrNull { it.value }?.key

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Top Telemetry Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusChip(
                            icon = Icons.Default.LocalFireDepartment,
                            text = "${telemetry.currentStreak} • ${telemetry.multiplierLabel}",
                            accent = if (telemetry.currentStreak >= 3) NeonAmber else TextSecondary
                        )
                        StatusChip(
                            icon = Icons.Default.Psychology,
                            text = "${telemetry.totalXp} XP",
                            accent = NeonCyan
                        )
                    }

                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CyberSurface)
                            .border(1.dp, CyberBorder, CircleShape)
                            .testTag("mute_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (telemetry.isMuted) {
                                Icons.AutoMirrored.Filled.VolumeOff
                            } else {
                                Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = if (telemetry.isMuted) "Activar sonido" else "Silenciar sonido",
                            tint = if (telemetry.isMuted) NeonCoral else NeonCyan
                        )
                    }
                }
            }

            // 1B. Bootcamp desde Cero (Empieza aquí) — 3 Rutas Interactivas
            item {
                BootcampSectionCard(
                    completedBootcamps = telemetry.completedBootcamps,
                    onStartBootcamp = onStartBootcamp
                )
            }

            // 2. Hero Banner "Misión Mañana" + Adaptive Infinite CTA
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(CyberSurface)
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.65f), NeonPurple.copy(alpha = 0.65f))),
                            shape = RoundedCornerShape(22.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_cyber_math_1796842859652),
                        contentDescription = "Superficie matemática 3D cyberpunk",
                        contentScale = ContentScale.Crop,
                        alpha = 0.28f,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        CyberBg.copy(alpha = 0.45f),
                                        CyberBg.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "MISIÓN MAÑANA • MATEMÁTICA II",
                                    color = NeonCyan,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Cálculo Multivariable",
                                    color = TextPrimary,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${telemetry.overallMastery}%",
                                    color = NeonCyan,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Maestría global",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        val animatedGlobal by animateFloatAsState(
                            targetValue = telemetry.overallMastery / 100f,
                            animationSpec = tween(500),
                            label = "global_mastery"
                        )
                        LinearProgressIndicator(
                            progress = { animatedGlobal },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = NeonCyan,
                            trackColor = CyberSurfaceElevated
                        )

                        weakestSkill?.let { weak ->
                            Text(
                                text = "Punto débil detectado: ${weak.label} (${telemetry.masteryBySkill[weak]}%)",
                                color = NeonAmber,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Button(
                            onClick = onStartAdaptive,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("adaptive_infinite_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = CyberBg
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.AllInclusive,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Entrenamiento Infinito Adaptativo",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. Direct Module Selector
            item {
                Text(
                    text = "ENTRENAR POR TEMA",
                    color = TextSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModuleCard(
                        title = "1. Dominio en ℝ² (Plano xy)",
                        subtitle = "Raíces ≥ 0, logaritmos > 0 y gráfico en vivo",
                        badge = "Dom(f)",
                        accent = NeonCyan,
                        icon = Icons.Default.AutoGraph,
                        testTag = "module_domain_card",
                        onClick = { onStartModule(TopicModule.DOMAIN) }
                    )
                    ModuleCard(
                        title = "2. Límites y Continuidad en (0,0)",
                        subtitle = "Indeterminación 0/0, rectas y=mx, parábola y=mx²",
                        badge = "lim (0,0)",
                        accent = NeonPurple,
                        icon = Icons.Default.Functions,
                        testTag = "module_limits_card",
                        onClick = { onStartModule(TopicModule.LIMITS) }
                    )
                    ModuleCard(
                        title = "3. Parciales y Marginales Económicas",
                        subtitle = "fx, fy, regla de Schwarz fxy=fyx y costos",
                        badge = "∂f/∂x",
                        accent = NeonAmber,
                        icon = Icons.Default.TrendingUp,
                        testTag = "module_partials_card",
                        onClick = { onStartModule(TopicModule.PARTIALS) }
                    )
                }
            }

            // 4. Exam Simulator & 12 Classic Exercises
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionTile(
                        title = "Simulacro Examen",
                        subtitle = "5 retos • 5:00 min",
                        icon = Icons.Default.Timer,
                        accent = NeonCoral,
                        testTag = "exam_simulator_button",
                        modifier = Modifier.weight(1f),
                        onClick = onStartExam
                    )
                    ActionTile(
                        title = "12 Clásicos Parcial",
                        subtitle = "${telemetry.completedClassics.size}/12 resueltos",
                        icon = Icons.Default.BookmarkAdded,
                        accent = NeonPurple,
                        testTag = "classic_bank_button",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenClassicBank
                    )
                }
            }

            // 5. Mastery Telemetry Panel
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CyberSurface)
                        .border(1.dp, CyberBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TELEMETRÍA DE MAESTRÍA",
                            color = TextSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${telemetry.solvedCount} ejercicios • Mejor racha: ${telemetry.bestStreak}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    SubSkill.entries.forEach { skill ->
                        val pct = telemetry.masteryBySkill[skill] ?: 0
                        val barColor = when {
                            pct >= 75 -> NeonCyan
                            pct >= 45 -> NeonAmber
                            else -> NeonCoral
                        }
                        SkillProgressRow(
                            label = skill.label,
                            percent = pct,
                            color = barColor
                        )
                    }
                }
            }

            // 6. Developer Credits
            item {
                CreditsCard()
            }
        }
    }
}

@Composable
private fun StatusChip(
    icon: ImageVector,
    text: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(CyberSurface)
            .border(1.dp, accent.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            color = TextPrimary,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ModuleCard(
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CyberSurface)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = badge,
                color = accent,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Entrar al módulo",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CyberSurface)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            color = accent,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SkillProgressRow(
    label: String,
    percent: Int,
    color: Color
) {
    val animatedPct by animateFloatAsState(
        targetValue = percent / 100f,
        animationSpec = tween(450),
        label = label
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$percent%",
                color = color,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { animatedPct },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = color,
            trackColor = CyberBg
        )
    }
}

@Composable
private fun BootcampSectionCard(
    completedBootcamps: Set<String>,
    onStartBootcamp: (BootcampRoute) -> Unit
) {
    val routes = BootcampCurriculum.routes
    val doneCount = routes.count { it.id in completedBootcamps }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CyberSurface)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(NeonBlue.copy(alpha = 0.65f), NeonCyan.copy(alpha = 0.55f))
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(16.dp)
            .testTag("bootcamp_section_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = NeonBlue,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Bootcamp desde Cero (Empieza aquí)",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Micro-tarjetas de 1 minuto antes de practicar",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
            Text(
                text = "$doneCount/3",
                color = if (doneCount == 3) NeonCyan else NeonAmber,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        routes.forEach { route ->
            val isCompleted = route.id in completedBootcamps
            val routeAccent = when (route.targetModule) {
                TopicModule.DOMAIN -> NeonCyan
                TopicModule.LIMITS -> NeonPurple
                TopicModule.PARTIALS -> NeonBlue
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CyberBg)
                    .border(
                        width = 1.dp,
                        color = if (isCompleted) NeonCyan.copy(alpha = 0.55f) else CyberBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onStartBootcamp(route) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("bootcamp_route_${route.id}"),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(routeAccent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completada",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = "${route.number}",
                            color = routeAccent,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = route.title,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${route.cards.size} micro-tarjetas • ${route.subtitle}",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isCompleted) NeonCyan.copy(alpha = 0.16f) else NeonAmber.copy(alpha = 0.16f)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isCompleted) "Completada" else "Pendiente",
                        color = if (isCompleted) NeonCyan else NeonAmber,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
