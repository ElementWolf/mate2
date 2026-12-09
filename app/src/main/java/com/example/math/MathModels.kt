package com.example.math

import kotlin.math.abs

enum class TopicModule(
    val title: String,
    val shortTitle: String,
    val badge: String
) {
    DOMAIN("Dominio en R²", "Dominio", "Dom(f)"),
    LIMITS("Límites y Continuidad en (0,0)", "Límites (0,0)", "lim (0,0)"),
    PARTIALS("Parciales y Marginales", "Derivadas", "∂f/∂x")
}

enum class SubSkill(
    val label: String,
    val module: TopicModule
) {
    DOMAIN_RADICAL_LOG("Raíces y Logaritmos", TopicModule.DOMAIN),
    DOMAIN_RATIONAL_ABS("Fracciones y Valor Abs.", TopicModule.DOMAIN),
    LIMITS_LINEAR_PATH("Caminos y=0, y=mx", TopicModule.LIMITS),
    LIMITS_PARABOLIC_PATH("Camino y=mx² y Sandwich", TopicModule.LIMITS),
    PARTIALS_MIXED_SCHWARZ("Parciales y Schwarz", TopicModule.PARTIALS),
    ECONOMIC_MARGINALS("Marginales Económicas", TopicModule.PARTIALS)
}

sealed class ConstraintPredicate {
    abstract val label: String
    abstract val isSolidBoundary: Boolean

    abstract fun isSatisfied(x: Double, y: Double): Boolean

    data class ParabolaAbove(
        val a: Double,
        val c: Double, // y >= a*x^2 - c  <=>  y - a*x^2 + c >= 0
        val inclusive: Boolean,
        override val label: String
    ) : ConstraintPredicate() {
        override val isSolidBoundary: Boolean = inclusive
        override fun isSatisfied(x: Double, y: Double): Boolean {
            val v = y - a * x * x + c
            return if (inclusive) v >= -1e-6 else v > 1e-6
        }
    }

    data class CircleRegion(
        val rSquared: Double,
        val inside: Boolean,
        val inclusive: Boolean,
        val excludeBoundaryOnly: Boolean = false,
        override val label: String
    ) : ConstraintPredicate() {
        override val isSolidBoundary: Boolean = inclusive && !excludeBoundaryOnly
        override fun isSatisfied(x: Double, y: Double): Boolean {
            val d2 = x * x + y * y
            if (excludeBoundaryOnly) {
                return abs(d2 - rSquared) > 0.08
            }
            return if (inside) {
                if (inclusive) d2 <= rSquared + 1e-6 else d2 < rSquared - 1e-6
            } else {
                if (inclusive) d2 >= rSquared - 1e-6 else d2 > rSquared + 1e-6
            }
        }
    }

    data class HalfPlaneAbove(
        val m: Double,
        val c: Double, // y - m*x + c > 0  <=>  y > m*x - c
        val inclusive: Boolean,
        override val label: String
    ) : ConstraintPredicate() {
        override val isSolidBoundary: Boolean = inclusive
        override fun isSatisfied(x: Double, y: Double): Boolean {
            val v = y - m * x + c
            return if (inclusive) v >= -1e-6 else v > 1e-6
        }
    }

    data class AbsVRegion(
        val c: Double, // |x| - y + c > 0  <=>  y < |x| + c
        val inclusive: Boolean,
        val excludeBoundaryOnly: Boolean = false,
        override val label: String
    ) : ConstraintPredicate() {
        override val isSolidBoundary: Boolean = inclusive && !excludeBoundaryOnly
        override fun isSatisfied(x: Double, y: Double): Boolean {
            val v = abs(x) - y + c
            if (excludeBoundaryOnly) {
                return abs(v) > 0.08
            }
            return if (inclusive) v >= -1e-6 else v > 1e-6
        }
    }

    data class RationalCircleAxes(
        val rSquared: Double, // (x^2 + y^2 - r^2) / (x*y) > 0
        override val label: String
    ) : ConstraintPredicate() {
        override val isSolidBoundary: Boolean = false
        override fun isSatisfied(x: Double, y: Double): Boolean {
            if (abs(x) < 0.05 || abs(y) < 0.05) return false
            val num = x * x + y * y - rSquared
            val den = x * y
            return (num * den) > 0.0
        }
    }
}

data class DomainGraphSpec(
    val constraints: List<ConstraintPredicate>,
    val range: Float = 5f
)

data class MathOption(
    val text: String,
    val bugExplanation: String = ""
)

data class ExerciseStep(
    val prompt: String,
    val hint: String,
    val options: List<MathOption>,
    val correctIndex: Int,
    val highlightConstraintIdx: Int? = null
)

data class MathExercise(
    val id: String,
    val isClassic: Boolean,
    val classicNumber: Int? = null,
    val title: String,
    val module: TopicModule,
    val subSkill: SubSkill,
    val mainExpression: String,
    val subtitle: String,
    val steps: List<ExerciseStep>,
    val graphSpec: DomainGraphSpec? = null
)

enum class TrainingMode {
    ADAPTIVE_INFINITE,
    MODULE_FOCUS,
    EXAM_SIMULATOR,
    CLASSIC_BANK
}
