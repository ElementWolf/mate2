package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary

private const val SET_OPEN_SENTINEL = '\uE001'
private const val SET_CLOSE_SENTINEL = '\uE002'

internal sealed class MathToken {
    data class PlainMath(val text: String) : MathToken()
    data class TextRun(val text: String) : MathToken()
    data class Fraction(val num: String, val den: String) : MathToken()
    data class Sqrt(val inner: String) : MathToken()
    data class Superscript(val inner: String) : MathToken()
    data class Subscript(val inner: String) : MathToken()
    data class LimitOp(val sub: String) : MathToken()
    data class ArrowOver(val label: String) : MathToken()
    data class Frozen(val inner: String) : MathToken()
}

private fun preprocessEscapes(raw: String): String {
    return raw
        .replace("\\{", SET_OPEN_SENTINEL.toString())
        .replace("\\}", SET_CLOSE_SENTINEL.toString())
        .replace("\\mathbb{R}", "ℝ")
        .replace("\\mathbb{N}", "ℕ")
        .replace("\\mathbb{Z}", "ℤ")
        .replace("\\mathbb{Q}", "ℚ")
        .replace("\\notin", "∉")
        .replace("\\in", "∈")
        .replace("\\left(", "(")
        .replace("\\right)", ")")
        .replace("\\left|", "|")
        .replace("\\right|", "|")
        .replace("\\left[", "[")
        .replace("\\right]", "]")
        .replace("\\ge", "≥")
        .replace("\\le", "≤")
        .replace("\\neq", "≠")
        .replace("\\longrightarrow", "⟶")
        .replace("\\to", "→")
        .replace("\\infty", "∞")
        .replace("\\nexists", "∄")
        .replace("\\exists", "∃")
        .replace("\\implies", "⇒")
        .replace("\\iff", "⇔")
        .replace("\\land", "∧")
        .replace("\\lor", "∨")
        .replace("\\cdot", "·")
        .replace("\\approx", "≈")
        .replace("\\partial", "∂")
        .replace("\\Delta", "Δ")
        .replace("\\ln", "ln")
        .replace("\\log", "log")
        .replace("\\pm", "±")
        .replace("\\mp", "∓")
        .replace("\\pi", "π")
        .replace("\\theta", "θ")
        .replace("\\alpha", "α")
        .replace("\\beta", "β")
        .replace("\\forall", "∀")
        .replace("\\subseteq", "⊆")
        .replace("\\subset", "⊂")
        .replace("\\cup", "∪")
        .replace("\\cap", "∩")
        .replace("\\setminus", "∖")
        .replace("\\quad", "   ")
        .replace("\\;", " ")
        .replace("\\,", " ")
}

private fun restoreSetBraces(text: String): String {
    return text
        .replace(SET_OPEN_SENTINEL, '{')
        .replace(SET_CLOSE_SENTINEL, '}')
}

private fun readBracedGroup(src: String, openBraceIdx: Int): Pair<String, Int> {
    if (openBraceIdx >= src.length || src[openBraceIdx] != '{') {
        return "" to openBraceIdx
    }
    var depth = 0
    var i = openBraceIdx
    val sb = StringBuilder()
    while (i < src.length) {
        val ch = src[i]
        if (ch == '{') {
            if (depth > 0) sb.append(ch)
            depth++
        } else if (ch == '}') {
            depth--
            if (depth == 0) {
                return sb.toString() to (i + 1)
            }
            sb.append(ch)
        } else {
            sb.append(ch)
        }
        i++
    }
    return sb.toString() to src.length
}

internal fun tokenizeMath(rawExpr: String): List<MathToken> {
    val expr = preprocessEscapes(rawExpr)
    val tokens = mutableListOf<MathToken>()
    val buf = StringBuilder()
    var i = 0

    fun flushBuf() {
        if (buf.isNotEmpty()) {
            tokens.add(MathToken.PlainMath(restoreSetBraces(buf.toString())))
            buf.clear()
        }
    }

    while (i < expr.length) {
        when {
            expr.startsWith("\\frac{", i) -> {
                flushBuf()
                val (num, afterNum) = readBracedGroup(expr, i + 5)
                val (den, afterDen) = if (afterNum < expr.length && expr[afterNum] == '{') {
                    readBracedGroup(expr, afterNum)
                } else "" to afterNum
                tokens.add(MathToken.Fraction(num, den))
                i = afterDen
            }
            expr.startsWith("\\sqrt{", i) -> {
                flushBuf()
                val (inner, afterInner) = readBracedGroup(expr, i + 5)
                tokens.add(MathToken.Sqrt(inner))
                i = afterInner
            }
            expr.startsWith("\\text{", i) -> {
                flushBuf()
                val (txt, afterTxt) = readBracedGroup(expr, i + 5)
                tokens.add(MathToken.TextRun(restoreSetBraces(txt)))
                i = afterTxt
            }
            expr.startsWith("\\freeze{", i) -> {
                flushBuf()
                val (inner, afterFrozen) = readBracedGroup(expr, i + 7)
                tokens.add(MathToken.Frozen(inner))
                i = afterFrozen
            }
            expr.startsWith("\\xrightarrow{", i) -> {
                flushBuf()
                val (label, afterLabel) = readBracedGroup(expr, i + 12)
                tokens.add(MathToken.ArrowOver(label))
                i = afterLabel
            }
            expr.startsWith("\\lim_{", i) -> {
                flushBuf()
                val (sub, afterSub) = readBracedGroup(expr, i + 5)
                tokens.add(MathToken.LimitOp(sub))
                i = afterSub
            }
            expr.startsWith("\\lim", i) -> {
                flushBuf()
                tokens.add(MathToken.PlainMath("lim"))
                i += 4
            }
            expr[i] == '^' && i + 1 < expr.length -> {
                flushBuf()
                if (expr[i + 1] == '{') {
                    val (inner, nextIdx) = readBracedGroup(expr, i + 1)
                    tokens.add(MathToken.Superscript(inner))
                    i = nextIdx
                } else {
                    tokens.add(MathToken.Superscript(expr[i + 1].toString()))
                    i += 2
                }
            }
            expr[i] == '_' && i + 1 < expr.length -> {
                flushBuf()
                if (expr[i + 1] == '{') {
                    val (inner, nextIdx) = readBracedGroup(expr, i + 1)
                    tokens.add(MathToken.Subscript(inner))
                    i = nextIdx
                } else {
                    tokens.add(MathToken.Subscript(expr[i + 1].toString()))
                    i += 2
                }
            }
            else -> {
                buf.append(expr[i])
                i++
            }
        }
    }
    flushBuf()
    return tokens
}

/**
 * Splits a mixed Spanish prose + `` `math` `` string into alternating prose words and math segments,
 * then renders seamlessly using a single unified engine.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
    fontSize: TextUnit = 14.sp,
    accentColor: Color = NeonCyan
) {
    val segments = remember(text) { splitProseAndMath(text) }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        segments.forEach { seg ->
            if (seg.isMath) {
                MathTokensRow(
                    tokens = remember(seg.content) { tokenizeMath(seg.content) },
                    color = color,
                    fontSize = fontSize,
                    accentColor = accentColor,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .horizontalScroll(rememberScrollState())
                )
            } else {
                // Split by spaces into words so prose wraps gracefully next to inline math
                val words = remember(seg.content) {
                    seg.content.split(Regex("(?<= )")).filter { it.isNotEmpty() }
                }
                words.forEach { word ->
                    Text(
                        text = word,
                        color = color,
                        fontFamily = InterFontFamily,
                        fontSize = fontSize,
                        lineHeight = (fontSize.value * 1.38f).sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }
        }
    }
}

internal data class RichSegment(val content: String, val isMath: Boolean)

internal fun splitProseAndMath(input: String): List<RichSegment> {
    if (!input.contains('`')) {
        return listOf(RichSegment(input, isMath = false))
    }
    val result = mutableListOf<RichSegment>()
    val parts = input.split('`')
    parts.forEachIndexed { index, part ->
        if (part.isNotEmpty()) {
            result.add(RichSegment(part, isMath = (index % 2 == 1)))
        }
    }
    return result
}

/**
 * Pure mathematical expression renderer for standalone formulas and math options.
 * Supports optional horizontal scrolling for wide equations on small screens.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathExpressionView(
    expression: String,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
    fontSize: TextUnit = 16.sp,
    accentColor: Color = NeonCyan,
    scrollable: Boolean = false
) {
    val tokens = remember(expression) { tokenizeMath(expression) }

    if (scrollable) {
        Row(
            modifier = modifier.horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            MathTokensRow(
                tokens = tokens,
                color = color,
                fontSize = fontSize,
                accentColor = accentColor
            )
        }
    } else {
        FlowRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tokens.forEach { token ->
                RenderSingleMathToken(
                    token = token,
                    color = color,
                    fontSize = fontSize,
                    accentColor = accentColor,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }
}

@Composable
private fun MathTokensRow(
    tokens: List<MathToken>,
    color: Color,
    fontSize: TextUnit,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        tokens.forEach { token ->
            RenderSingleMathToken(
                token = token,
                color = color,
                fontSize = fontSize,
                accentColor = accentColor,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}

@Composable
private fun RenderSingleMathToken(
    token: MathToken,
    color: Color,
    fontSize: TextUnit,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    when (token) {
        is MathToken.PlainMath -> {
            Text(
                text = token.text,
                color = color,
                fontFamily = JetBrainsMonoFamily,
                fontSize = fontSize,
                fontWeight = FontWeight.Medium,
                modifier = modifier
            )
        }
        is MathToken.TextRun -> {
            Text(
                text = token.text,
                color = color,
                fontFamily = InterFontFamily,
                fontSize = (fontSize.value * 0.94f).sp,
                fontWeight = FontWeight.Normal,
                modifier = modifier
            )
        }
        is MathToken.Fraction -> {
            val fracSize = (fontSize.value * 0.84f).sp
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
                    .width(IntrinsicSize.Max)
                    .padding(horizontal = 3.dp)
            ) {
                MathExpressionView(
                    expression = token.num,
                    color = color,
                    fontSize = fracSize,
                    accentColor = accentColor
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .height(1.5.dp)
                        .background(accentColor.copy(alpha = 0.85f))
                )
                MathExpressionView(
                    expression = token.den,
                    color = color,
                    fontSize = fracSize,
                    accentColor = accentColor
                )
            }
        }
        is MathToken.Sqrt -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = modifier.padding(horizontal = 2.dp)
            ) {
                Text(
                    text = "√",
                    color = accentColor,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = (fontSize.value * 1.15f).sp,
                    fontWeight = FontWeight.Bold
                )
                Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(accentColor.copy(alpha = 0.85f))
                    )
                    MathExpressionView(
                        expression = token.inner,
                        color = color,
                        fontSize = fontSize,
                        accentColor = accentColor,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }
        }
        is MathToken.Superscript -> {
            val supSize = (fontSize.value * 0.72f).sp
            Box(
                modifier = modifier.padding(bottom = (fontSize.value * 0.36f).dp)
            ) {
                MathTokensRow(
                    tokens = remember(token.inner) { tokenizeMath(token.inner) },
                    color = color,
                    fontSize = supSize,
                    accentColor = accentColor
                )
            }
        }
        is MathToken.Subscript -> {
            val subSize = (fontSize.value * 0.72f).sp
            Box(
                modifier = modifier.padding(top = (fontSize.value * 0.34f).dp)
            ) {
                MathTokensRow(
                    tokens = remember(token.inner) { tokenizeMath(token.inner) },
                    color = color,
                    fontSize = subSize,
                    accentColor = accentColor
                )
            }
        }
        is MathToken.LimitOp -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier.padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "lim",
                    color = color,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold
                )
                MathTokensRow(
                    tokens = remember(token.sub) { tokenizeMath(token.sub) },
                    color = accentColor,
                    fontSize = (fontSize.value * 0.64f).sp,
                    accentColor = accentColor
                )
            }
        }
        is MathToken.ArrowOver -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier.padding(horizontal = 5.dp)
            ) {
                MathTokensRow(
                    tokens = remember(token.label) { tokenizeMath(token.label) },
                    color = accentColor,
                    fontSize = (fontSize.value * 0.68f).sp,
                    accentColor = accentColor
                )
                Text(
                    text = "───→",
                    color = accentColor,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = (fontSize.value * 0.85f).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        is MathToken.Frozen -> {
            Box(
                modifier = modifier
                    .background(NeonBlue.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp, vertical = 1.dp)
            ) {
                MathTokensRow(
                    tokens = remember(token.inner) { tokenizeMath(token.inner) },
                    color = NeonBlue,
                    fontSize = fontSize,
                    accentColor = NeonBlue
                )
            }
        }
    }
}
