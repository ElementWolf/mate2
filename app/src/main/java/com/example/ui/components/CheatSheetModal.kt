package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheatSheetModal(
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CyberSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = NeonAmber
                    )
                    Text(
                        text = "Chuleta Rápida de Examen",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_cheat_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar chuleta",
                        tint = TextSecondary
                    )
                }
            }

            RecipeCard(
                title = "1. Receta Dominio en R²",
                accent = NeonCyan,
                rules = listOf(
                    "`\\sqrt{A}` en numerador `\\implies A \\ge 0` (borde sólido)",
                    "`\\frac{1}{\\sqrt{A}}` en denominador `\\implies A > 0` (borde punteado)",
                    "`\\ln(A)` o `\\log(A)` `\\implies A > 0` (siempre punteado)",
                    "Fracción `\\frac{P}{Q}` `\\implies Q \\neq 0` (excluir curva `Q = 0`)",
                    "Signo `\\frac{A}{B} > 0` `\\implies (A>0 \\land B>0) \\lor (A<0 \\land B<0)`"
                )
            )

            RecipeCard(
                title = "2. Receta Límites en (0, 0)",
                accent = NeonPurple,
                rules = listOf(
                    "1° Evalúa en `(0, 0)`: si da `k/0` (`k \\neq 0`) ya diverge.",
                    "2° Si da `0/0`: prueba ejes `y = 0` y `x = 0`.",
                    "3° Prueba rectas `y = mx`: si depende de `m` `\\implies \\nexists L`.",
                    "4° ¡Trampa! Si todas las rectas dan `0`, iguala exponentes con `y = mx^{2}`.",
                    "5° Si todo da `0`: acota `|f(x,y)| \\le C|y|` (Teorema del Sandwich)."
                )
            )

            RecipeCard(
                title = "3. Derivadas Parciales y Marginales",
                accent = NeonAmber,
                rules = listOf(
                    "`f_{x}`: deriva respecto a `x`; congela `\\freeze{y}` como número fijo.",
                    "`f_{y}`: deriva respecto a `y`; congela `\\freeze{x}` como número fijo.",
                    "Schwarz (funciones `C^{2}`): siempre se cumple `f_{xy} = f_{yx}`.",
                    "Cadena clave: `\\frac{\\partial}{\\partial x}(e^{\\frac{ay}{x}}) = -\\frac{ay}{x^{2}} e^{\\frac{ay}{x}}`.",
                    "Economía: `P_{x}(x_{0}, y_{0})` mide el cambio aproximado al subir `x` en `+1` con `y = y_{0}` fijo."
                )
            )
        }
    }
}

@Composable
private fun RecipeCard(
    title: String,
    accent: Color,
    rules: List<String>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CyberBg)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            color = accent,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        rules.forEach { rule ->
            MathText(
                text = "• $rule",
                color = TextPrimary,
                fontSize = 13.sp,
                accentColor = accent
            )
        }
    }
}
