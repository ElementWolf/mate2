package com.example

import com.example.math.ClassicExercises
import com.example.math.ConstraintPredicate
import com.example.math.MathProblemGenerator
import com.example.math.SubSkill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MathEngineTest {

    @Test
    fun proceduralGeneratorProducesValidStepsAndDistinctOptionsForAllSkills() {
        val rng = Random(42)
        for (skill in SubSkill.entries) {
            repeat(15) {
                val ex = MathProblemGenerator.generateForSubSkill(skill, rng)
                assertTrue("Exercise ${ex.title} has steps", ex.steps.size >= 3)
                ex.steps.forEach { step ->
                    assertEquals(4, step.options.size)
                    assertTrue(step.correctIndex in 0..3)
                    val texts = step.options.map { it.text }.toSet()
                    assertEquals("Options must be distinct in ${ex.title}", 4, texts.size)
                    step.options.forEachIndexed { idx, opt ->
                        if (idx != step.correctIndex) {
                            assertTrue(
                                "Distractor $idx in ${ex.title} must explain the bug",
                                opt.bugExplanation.isNotBlank()
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun classicBankHasExactly12UniqueExercises() {
        val all = ClassicExercises.all
        assertEquals(12, all.size)
        assertEquals(12, all.map { it.id }.toSet().size)
        all.forEach { ex ->
            assertTrue(ex.isClassic)
            assertTrue(ex.steps.isNotEmpty())
        }
    }

    @Test
    fun domainPredicatesEvaluateRegionsCorrectly() {
        val circle = ConstraintPredicate.CircleRegion(
            rSquared = 4.0,
            inside = true,
            inclusive = true,
            label = "x²+y²<=4"
        )
        assertTrue(circle.isSatisfied(0.0, 0.0))
        assertTrue(circle.isSatisfied(2.0, 0.0))
        assertFalse(circle.isSatisfied(2.5, 0.0))

        val rational = ConstraintPredicate.RationalCircleAxes(
            rSquared = 4.0,
            label = "(x²+y²-4)/(xy) > 0"
        )
        // Q1 outside circle: (3,3) -> num>0, den>0 -> true
        assertTrue(rational.isSatisfied(3.0, 3.0))
        // Q1 inside circle: (1,1) -> num<0, den>0 -> false
        assertFalse(rational.isSatisfied(1.0, 1.0))
        // Q2 inside circle: (-1,1) -> num<0, den<0 -> true
        assertTrue(rational.isSatisfied(-1.0, 1.0))
        // On axes: (0,3) -> false
        assertFalse(rational.isSatisfied(0.0, 3.0))
    }

    @Test
    fun bootcampCurriculumHas3ValidInteractiveRoutes() {
        val routes = com.example.math.BootcampCurriculum.routes
        assertEquals(3, routes.size)
        routes.forEach { route ->
            assertTrue("Route ${route.id} should have 4-5 cards", route.cards.size in 4..5)
            route.cards.forEach { card ->
                assertTrue(card.options.size >= 2)
                assertTrue(card.correctIndex in card.options.indices)
                assertTrue(card.explanation.isNotBlank())
                assertTrue(card.formulaLatex.isNotBlank())
                card.options.forEach { opt ->
                    assertTrue(opt.feedback.isNotBlank())
                }
            }
        }
        val partialsRoute = routes[2]
        assertTrue(partialsRoute.cards.any { it.frozenVariableLabel != null && it.formulaLatex.contains("\\freeze{") })
    }

    @Test
    fun noRawLatexOrUnparsedTokensLeakInAnyTextOrFormula() {
        fun assertCleanMathExpr(context: String, expr: String) {
            val tokens = com.example.ui.components.tokenizeMath(expr)
            tokens.forEach { tok ->
                when (tok) {
                    is com.example.ui.components.MathToken.PlainMath -> {
                        assertFalse("$context leaked backslash in '${tok.text}'", tok.text.contains('\\'))
                        assertFalse("$context leaked raw ^ in '${tok.text}'", tok.text.contains('^'))
                        assertFalse("$context leaked raw _ in '${tok.text}'", tok.text.contains('_'))
                    }
                    is com.example.ui.components.MathToken.TextRun -> {
                        assertFalse("$context leaked backslash in TextRun '${tok.text}'", tok.text.contains('\\'))
                    }
                    is com.example.ui.components.MathToken.Fraction -> {
                        assertCleanMathExpr("$context/num", tok.num)
                        assertCleanMathExpr("$context/den", tok.den)
                    }
                    is com.example.ui.components.MathToken.Sqrt -> assertCleanMathExpr("$context/sqrt", tok.inner)
                    is com.example.ui.components.MathToken.Superscript -> assertCleanMathExpr("$context/sup", tok.inner)
                    is com.example.ui.components.MathToken.Subscript -> assertCleanMathExpr("$context/sub", tok.inner)
                    is com.example.ui.components.MathToken.LimitOp -> assertCleanMathExpr("$context/lim", tok.sub)
                    is com.example.ui.components.MathToken.ArrowOver -> assertCleanMathExpr("$context/arrow", tok.label)
                    is com.example.ui.components.MathToken.Frozen -> assertCleanMathExpr("$context/frozen", tok.inner)
                }
            }
        }

        fun assertCleanMixedText(context: String, text: String) {
            val backtickCount = text.count { it == '`' }
            assertEquals("$context must have paired backticks in: $text", 0, backtickCount % 2)
            assertFalse("$context must not use raw \\text{} in: $text", text.contains("\\text{"))
            val segments = com.example.ui.components.splitProseAndMath(text)
            segments.forEach { seg ->
                if (seg.isMath) {
                    assertCleanMathExpr(context, seg.content)
                } else {
                    assertFalse("$context prose leaked backslash in '${seg.content}'", seg.content.contains('\\'))
                    assertFalse("$context prose leaked raw ^ in '${seg.content}'", seg.content.contains('^'))
                    assertFalse("$context prose leaked raw { or } in '${seg.content}'", seg.content.contains('{') || seg.content.contains('}'))
                }
            }
        }

        val rng = Random(123)
        for (skill in SubSkill.entries) {
            repeat(10) { idx ->
                val ex = MathProblemGenerator.generateForSubSkill(skill, rng)
                assertCleanMathExpr("${skill.name}[$idx].main", ex.mainExpression)
                assertCleanMixedText("${skill.name}[$idx].sub", ex.subtitle)
                ex.steps.forEachIndexed { sIdx, step ->
                    assertCleanMixedText("${skill.name}[$idx].step[$sIdx].prompt", step.prompt)
                    assertCleanMixedText("${skill.name}[$idx].step[$sIdx].hint", step.hint)
                    step.options.forEachIndexed { oIdx, opt ->
                        assertCleanMixedText("${skill.name}[$idx].step[$sIdx].opt[$oIdx]", opt.text)
                        if (opt.bugExplanation.isNotBlank()) {
                            assertCleanMixedText("${skill.name}[$idx].step[$sIdx].bug[$oIdx]", opt.bugExplanation)
                        }
                    }
                }
            }
        }

        ClassicExercises.all.forEach { ex ->
            assertCleanMathExpr("${ex.id}.main", ex.mainExpression)
            assertCleanMixedText("${ex.id}.sub", ex.subtitle)
            ex.steps.forEachIndexed { sIdx, step ->
                assertCleanMixedText("${ex.id}.step[$sIdx].prompt", step.prompt)
                assertCleanMixedText("${ex.id}.step[$sIdx].hint", step.hint)
                step.options.forEachIndexed { oIdx, opt ->
                    assertCleanMixedText("${ex.id}.step[$sIdx].opt[$oIdx]", opt.text)
                }
            }
        }

        com.example.math.BootcampCurriculum.routes.forEach { route ->
            assertCleanMixedText("${route.id}.subtitle", route.subtitle)
            route.cards.forEach { card ->
                assertCleanMixedText("${card.id}.explanation", card.explanation)
                assertCleanMathExpr("${card.id}.formula", card.formulaLatex)
                assertCleanMixedText("${card.id}.prompt", card.challengePrompt)
                card.options.forEachIndexed { oIdx, opt ->
                    assertCleanMixedText("${card.id}.opt[$oIdx]", opt.text)
                    assertCleanMixedText("${card.id}.fb[$oIdx]", opt.feedback)
                }
            }
        }
    }
}
