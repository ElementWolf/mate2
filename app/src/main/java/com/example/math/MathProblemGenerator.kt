package com.example.math

import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

object MathProblemGenerator {

    private fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0) 1 else x
    }

    private fun formatFrac(num: Int, den: Int): String {
        if (den == 0) return "\\infty"
        val sign = if (num * den < 0) "-" else ""
        val n = abs(num)
        val d = abs(den)
        val g = gcd(n, d)
        val sn = n / g
        val sd = d / g
        return if (sd == 1) "$sign$sn" else "$sign\\frac{$sn}{$sd}"
    }

    private fun signedInt(v: Int): String = if (v >= 0) "+ $v" else "- ${abs(v)}"

    private fun coeffTerm(coeff: Int, variable: String, isFirst: Boolean = false): String {
        if (coeff == 0) return ""
        val absC = abs(coeff)
        val numPart = if (absC == 1 && variable.isNotEmpty()) "" else "$absC"
        return if (isFirst) {
            if (coeff < 0) "-$numPart$variable" else "$numPart$variable"
        } else {
            if (coeff < 0) " - $numPart$variable" else " + $numPart$variable"
        }
    }

    private fun buildStep(
        prompt: String,
        hint: String,
        correct: MathOption,
        distractors: List<MathOption>,
        highlightConstraintIdx: Int? = null,
        rng: Random
    ): ExerciseStep {
        val all = (listOf(correct) + distractors.take(3)).shuffled(rng)
        val correctIdx = all.indexOf(correct)
        return ExerciseStep(
            prompt = prompt,
            hint = hint,
            options = all,
            correctIndex = correctIdx,
            highlightConstraintIdx = highlightConstraintIdx
        )
    }

    fun generateForSubSkill(
        subSkill: SubSkill,
        rng: Random = Random.Default
    ): MathExercise {
        return when (subSkill) {
            SubSkill.DOMAIN_RADICAL_LOG -> {
                if (rng.nextBoolean()) generateDomainParabolaLogRatio(rng)
                else generateDomainCircleHalfPlane(rng)
            }
            SubSkill.DOMAIN_RATIONAL_ABS -> {
                if (rng.nextBoolean()) generateDomainAbsAndDenominatorRoot(rng)
                else generateDomainParabolaOverCircle(rng)
            }
            SubSkill.LIMITS_LINEAR_PATH -> {
                when (rng.nextInt(3)) {
                    0 -> generateLimitLinearDependent(rng)
                    1 -> generateLimitAxisMismatch(rng)
                    else -> generateLimitPoleFactorized(rng)
                }
            }
            SubSkill.LIMITS_PARABOLIC_PATH -> {
                if (rng.nextInt(3) != 2) generateLimitParabolicTrap(rng)
                else generateLimitSqueezeZero(rng)
            }
            SubSkill.PARTIALS_MIXED_SCHWARZ -> {
                when (rng.nextInt(3)) {
                    0 -> generatePartialsPolynomialSchwarz(rng)
                    1 -> generatePartialsExponentialRatio(rng)
                    else -> generatePartialsLogQuadratic(rng)
                }
            }
            SubSkill.ECONOMIC_MARGINALS -> {
                if (rng.nextBoolean()) generateEconomicProductionMarginal(rng)
                else generateEconomicSqrtMarginal(rng)
            }
        }
    }

    fun generateForModule(module: TopicModule, rng: Random = Random.Default): MathExercise {
        val skills = SubSkill.entries.filter { it.module == module }
        return generateForSubSkill(skills.random(rng), rng)
    }

    // -------------------------------------------------------------------------
    // 1. DOMINIO: Raíz con Parábola + Logaritmo Racional
    // -------------------------------------------------------------------------
    private fun generateDomainParabolaLogRatio(rng: Random): MathExercise {
        val a = listOf(1, 2, 3, 4).random(rng)
        val r = listOf(1, 2, 3).random(rng)
        val r2 = r * r
        val expr = "f(x,y) = \\sqrt{y - x^{2} + $a} + \\ln\\left(\\frac{x^{2} + y^{2} - $r2}{xy}\\right)"

        val c1 = ConstraintPredicate.ParabolaAbove(
            a = 1.0,
            c = a.toDouble(),
            inclusive = true,
            label = "y ≥ x² - $a"
        )
        val c2 = ConstraintPredicate.RationalCircleAxes(
            rSquared = r2.toDouble(),
            label = "(x²+y²-$r2)/(xy) > 0"
        )

        val step1 = buildStep(
            prompt = "Paso 1: Identifica el sistema completo de restricciones del dominio.",
            hint = "Recuerda: índice par exige `≥ 0`, argumento de logaritmo exige `> 0` y denominador `≠ 0`.",
            correct = MathOption("`y - x^{2} + $a \\ge 0 \\;\\land\\; \\frac{x^{2}+y^{2}-$r2}{xy} > 0 \\;\\land\\; xy \\neq 0`"),
            distractors = listOf(
                MathOption(
                    "`y - x^{2} + $a > 0 \\;\\land\\; \\frac{x^{2}+y^{2}-$r2}{xy} \\ge 0`",
                    "Bug: Invertiste los símbolos. La raíz en el numerador admite `0` (`≥ 0`), pero el `\\ln` jamás admite `0` (`> 0`)."
                ),
                MathOption(
                    "`y - x^{2} + $a \\ge 0 \\;\\land\\; x^{2}+y^{2}-$r2 > 0`",
                    "Bug: Olvidaste que el denominador `xy` afecta el signo de la fracción (negativo entre negativo da positivo)."
                ),
                MathOption(
                    "`y - x^{2} + $a \\ge 0 \\;\\land\\; xy \\neq 0`",
                    "Bug: No basta con `xy ≠ 0`; toda la fracción dentro del `\\ln` debe ser estrictamente positiva."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Analiza la región de la raíz `y - x^{2} + $a \\ge 0` en el plano.",
            hint = "Despeja `y` para hallar el vértice de la parábola y verifica si el borde es continuo o punteado.",
            correct = MathOption("`y \\ge x^{2} - $a` (encima, parábola sólida, vértice `(0, -$a)`)"),
            distractors = listOf(
                MathOption(
                    "`y > x^{2} - $a` (parábola punteada, vértice `(0, -$a)`)",
                    "Bug: Como la desigualdad es `≥ 0`, la frontera pertenece al dominio y se traza con línea sólida."
                ),
                MathOption(
                    "`y \\ge x^{2} + $a` (vértice en `(0, $a)`)",
                    "Bug: Al pasar `+$a` al otro lado de la desigualdad debe cambiar de signo a `-$a`."
                ),
                MathOption(
                    "`y \\le x^{2} - $a` (región debajo de la parábola)",
                    "Bug: Al despejar `y` queda `y ≥ x^{2} - $a`, por lo que los puntos válidos están por encima (prueba `(0,0)`: `$a ≥ 0`)."
                )
            ),
            highlightConstraintIdx = 0,
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: ¿Cuándo es positiva la fracción `\\frac{x^{2}+y^{2}-$r2}{xy} > 0`?",
            hint = "Una división es `> 0` cuando numerador y denominador tienen el mismo signo.",
            correct = MathOption("`x^{2}+y^{2} > $r2` en Q1 y Q3, o `x^{2}+y^{2} < $r2` en Q2 y Q4 (bordes punteados)"),
            distractors = listOf(
                MathOption(
                    "`x^{2}+y^{2} > $r2` en todos los cuadrantes con `x \\neq 0, y \\neq 0`",
                    "Bug: En los cuadrantes Q2 y Q4 el producto `xy` es negativo, así que necesitas numerador `< 0` (interior del círculo)."
                ),
                MathOption(
                    "`x^{2}+y^{2} \\ge $r2` en Q1 y Q3 con ejes incluidos",
                    "Bug: En el `\\ln` la desigualdad es estricta (`> 0`), así que ni la circunferencia ni los ejes `x=0`, `y=0` se incluyen."
                ),
                MathOption(
                    "`x^{2}+y^{2} < $r2` en Q1 y Q3, o `x^{2}+y^{2} > $r2` en Q2 y Q4",
                    "Bug: Signos cruzados: en Q1 y Q3 `xy > 0`, por lo que `x^{2}+y^{2}-$r2` también debe ser `> 0` (exterior del círculo)."
                )
            ),
            highlightConstraintIdx = 1,
            rng = rng
        )

        return MathExercise(
            id = "gen_dom_para_log_${UUID.randomUUID()}",
            isClassic = false,
            title = "Dominio Combinado: Parábola y Logaritmo",
            module = TopicModule.DOMAIN,
            subSkill = SubSkill.DOMAIN_RADICAL_LOG,
            mainExpression = expr,
            subtitle = "Determina las condiciones de existencia y visualiza la región válida en `\\mathbb{R}^{2}`.",
            steps = listOf(step1, step2, step3),
            graphSpec = DomainGraphSpec(constraints = listOf(c1, c2), range = (r + 2).toFloat().coerceAtLeast(4f))
        )
    }

    // -------------------------------------------------------------------------
    // 2. DOMINIO: Disco Cerrado + Semiplano Logaritmo
    // -------------------------------------------------------------------------
    private fun generateDomainCircleHalfPlane(rng: Random): MathExercise {
        val r = listOf(2, 3, 4).random(rng)
        val r2 = r * r
        val m = listOf(-2, -1, 1, 2).random(rng)
        val c = listOf(-1, 0, 1, 2).random(rng)
        val mTerm = when (m) {
            1 -> "- x"
            -1 -> "+ x"
            else -> if (m > 0) "- ${m}x" else "+ ${abs(m)}x"
        }
        val cTerm = if (c == 0) "" else " ${signedInt(c)}"
        val expr = "f(x,y) = \\sqrt{$r2 - x^{2} - y^{2}} + \\ln(y $mTerm$cTerm)"

        val lineLabel = "y > ${if (m == 1) "x" else if (m == -1) "-x" else "${m}x"}${if (c == 0) "" else if (c > 0) " - $c" else " + ${abs(c)}"}"
        val c1 = ConstraintPredicate.CircleRegion(
            rSquared = r2.toDouble(),
            inside = true,
            inclusive = true,
            label = "x² + y² ≤ $r2"
        )
        val c2 = ConstraintPredicate.HalfPlaneAbove(
            m = m.toDouble(),
            c = c.toDouble(),
            inclusive = false,
            label = lineLabel
        )

        val step1 = buildStep(
            prompt = "Paso 1: Plantea las dos condiciones simultáneas de existencia.",
            hint = "Observa dónde está la raíz (numerador) y el argumento del logaritmo natural.",
            correct = MathOption("`$r2 - x^{2} - y^{2} \\ge 0 \\;\\land\\; y $mTerm$cTerm > 0`"),
            distractors = listOf(
                MathOption(
                    "`$r2 - x^{2} - y^{2} > 0 \\;\\land\\; y $mTerm$cTerm \\ge 0`",
                    "Bug: El radicando en numerador puede ser `0` (`≥ 0`), mientras que el `\\ln` exige estrictamente `> 0`."
                ),
                MathOption(
                    "`$r2 - x^{2} - y^{2} \\ge 0 \\;\\land\\; y $mTerm$cTerm \\neq 0`",
                    "Bug: El logaritmo no acepta números negativos; exigir `≠ 0` es insuficiente, debe ser `> 0`."
                ),
                MathOption(
                    "`x^{2} + y^{2} \\ge $r2 \\;\\land\\; y $mTerm$cTerm > 0`",
                    "Bug: Al despejar `$r2 - x^{2} - y^{2} ≥ 0`, queda `x^{2} + y^{2} ≤ $r2` (interior, no exterior)."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Describe geométricamente la condición `$r2 - x^{2} - y^{2} \\ge 0`.",
            hint = "Reescribe como `x^{2} + y^{2} ≤ $r2` e identifica el radio `r`.",
            correct = MathOption("Disco cerrado `x^{2}+y^{2} \\le $r2` (radio `r = $r`, borde sólido)"),
            distractors = listOf(
                MathOption(
                    "Disco cerrado de radio `r = $r2` (borde sólido)",
                    "Bug: La ecuación es `x^{2} + y^{2} = r^{2}`, por lo que el radio es `\\sqrt{$r2} = $r`, no `$r2`."
                ),
                MathOption(
                    "Exterior de circunferencia `x^{2}+y^{2} \\ge $r2`",
                    "Bug: Con signo negativo en `-x^{2} - y^{2}`, al pasar al otro lado se invierte a `x^{2} + y^{2} ≤ $r2`."
                ),
                MathOption(
                    "Disco abierto `x^{2}+y^{2} < $r2` (borde punteado)",
                    "Bug: Al tener `≥ 0`, el borde `x^{2} + y^{2} = $r2` sí produce `\\sqrt{0} = 0` y se dibuja sólido."
                )
            ),
            highlightConstraintIdx = 0,
            rng = rng
        )

        val shiftedLine = when {
            c == 0 -> "${if (m == 1) "x" else if (m == -1) "-x" else "${m}x"}"
            c > 0 -> "${if (m == 1) "x" else if (m == -1) "-x" else "${m}x"} - $c"
            else -> "${if (m == 1) "x" else if (m == -1) "-x" else "${m}x"} + ${abs(c)}"
        }
        val wrongShiftedLine = when {
            c == 0 -> "${if (m == 1) "-x" else if (m == -1) "x" else "${-m}x"}"
            c > 0 -> "${if (m == 1) "x" else if (m == -1) "-x" else "${m}x"} + $c"
            else -> "${if (m == 1) "x" else if (m == -1) "-x" else "${m}x"} - ${abs(c)}"
        }

        val step3 = buildStep(
            prompt = "Paso 3: Despeja la restricción lineal del logaritmo y determina su frontera.",
            hint = "Pasa los términos de `x` y la constante al lado derecho y recuerda que `\\ln` exige `> 0`.",
            correct = MathOption("`y > $shiftedLine` (región superior, recta punteada)"),
            distractors = listOf(
                MathOption(
                    "`y \\ge $shiftedLine` (región superior, recta sólida)",
                    "Bug: Dentro de `\\ln(...)` no puede haber `0`; la recta frontera debe ir punteada (`>`)."
                ),
                MathOption(
                    "`y < $shiftedLine` (región inferior, recta punteada)",
                    "Bug: El signo de `y` es positivo en `y $mTerm$cTerm > 0`, así que al despejar se mantiene `y > ...`"
                ),
                MathOption(
                    "`y > $wrongShiftedLine` (error de signo al despejar)",
                    "Bug: Cuidado al mover los términos al otro lado de la desigualdad: revisa los signos."
                )
            ),
            highlightConstraintIdx = 1,
            rng = rng
        )

        return MathExercise(
            id = "gen_dom_circle_line_${UUID.randomUUID()}",
            isClassic = false,
            title = "Dominio: Disco y Semiplano Logarítmico",
            module = TopicModule.DOMAIN,
            subSkill = SubSkill.DOMAIN_RADICAL_LOG,
            mainExpression = expr,
            subtitle = "Intersecta un círculo cerrado con la región abierta de un logaritmo lineal.",
            steps = listOf(step1, step2, step3),
            graphSpec = DomainGraphSpec(constraints = listOf(c1, c2), range = (r + 1.5f))
        )
    }

    // -------------------------------------------------------------------------
    // 3. DOMINIO: Valor Absoluto + Raíz en Denominador
    // -------------------------------------------------------------------------
    private fun generateDomainAbsAndDenominatorRoot(rng: Random): MathExercise {
        val a = listOf(0, 1, 2).random(rng)
        val r = listOf(2, 3, 4).random(rng)
        val r2 = r * r
        val aPart = if (a == 0) "" else " + $a"
        val expr = "f(x,y) = \\ln(|x| - y$aPart) + \\frac{1}{\\sqrt{$r2 - x^{2} - y^{2}}}"

        val c1 = ConstraintPredicate.AbsVRegion(
            c = a.toDouble(),
            inclusive = false,
            label = "y < |x|${if (a == 0) "" else " + $a"}"
        )
        val c2 = ConstraintPredicate.CircleRegion(
            rSquared = r2.toDouble(),
            inside = true,
            inclusive = false,
            label = "x² + y² < $r2"
        )

        val step1 = buildStep(
            prompt = "Paso 1: ¡Atención a la raíz en el denominador! ¿Cuáles son las desigualdades?",
            hint = "Una raíz en el denominador no puede valer cero.",
            correct = MathOption("`|x| - y$aPart > 0 \\;\\land\\; $r2 - x^{2} - y^{2} > 0`"),
            distractors = listOf(
                MathOption(
                    "`|x| - y$aPart > 0 \\;\\land\\; $r2 - x^{2} - y^{2} \\ge 0`",
                    "Bug: Como `\\sqrt{$r2-x^{2}-y^{2}}` está en el denominador, si vale `0` dividirías entre cero. Debe ser `> 0`."
                ),
                MathOption(
                    "`|x| - y$aPart \\ge 0 \\;\\land\\; $r2 - x^{2} - y^{2} > 0`",
                    "Bug: El logaritmo `\\ln(...)` exige argumento estrictamente positivo (`> 0`), nunca `0`."
                ),
                MathOption(
                    "`|x| - y$aPart > 0 \\;\\land\\; $r2 - x^{2} - y^{2} \\neq 0`",
                    "Bug: Además de `≠ 0`, lo que está dentro de una raíz par real no puede ser negativo."
                )
            ),
            rng = rng
        )

        val yBound = "|x|${if (a == 0) "" else " + $a"}"
        val step2 = buildStep(
            prompt = "Paso 2: Despeja `y` en la desigualdad del logaritmo `|x| - y$aPart > 0`.",
            hint = "Al pasar `-y` al otro lado (o multiplicar por `-1`), el sentido de la desigualdad cambia.",
            correct = MathOption("`y < $yBound` (debajo de la V, trazo punteado)"),
            distractors = listOf(
                MathOption(
                    "`y > $yBound` (encima de la V, trazo punteado)",
                    "Bug: Tenías `-y > -|x|-$a`; al multiplicar por `-1` debiste invertir `>` por `<`."
                ),
                MathOption(
                    "`y \\le $yBound` (debajo de la V, trazo sólido)",
                    "Bug: El `\\ln` exige estrictamente `>`; la frontera `y = $yBound` no pertenece al dominio."
                ),
                MathOption(
                    "`y < x${if (a == 0) "" else " + $a"}` (sin valor absoluto)",
                    "Bug: El valor absoluto `|x|` genera una forma de 'V' simétrica respecto al eje `y`, no una sola recta."
                )
            ),
            highlightConstraintIdx = 0,
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Concluye la intersección gráfica del dominio.",
            hint = "Combina el interior abierto del círculo con la región debajo de la 'V'.",
            correct = MathOption("Interior del disco `x^{2}+y^{2}<$r2` debajo de `y=$yBound` (todo punteado)"),
            distractors = listOf(
                MathOption(
                    "Interior del disco `x^{2}+y^{2}\\le $r2` con circunferencia sólida",
                    "Bug: Ninguna de las dos fronteras se incluye porque ambas provienen de `> 0` estricto."
                ),
                MathOption(
                    "Exterior de `x^{2}+y^{2}>$r2` debajo de `y=$yBound`",
                    "Bug: Para que `$r2 - x^{2} - y^{2} > 0` se necesita estar dentro del círculo de radio `$r`."
                ),
                MathOption(
                    "Disco `x^{2}+y^{2}<$r2` encima de `y=$yBound`",
                    "Bug: La región del logaritmo está por debajo de `y = $yBound`, no por encima."
                )
            ),
            highlightConstraintIdx = 1,
            rng = rng
        )

        return MathExercise(
            id = "gen_dom_abs_den_${UUID.randomUUID()}",
            isClassic = false,
            title = "Dominio: Valor Absoluto y Raíz en Denominador",
            module = TopicModule.DOMAIN,
            subSkill = SubSkill.DOMAIN_RATIONAL_ABS,
            mainExpression = expr,
            subtitle = "Detecta fronteras excluidas cuando la raíz está dividiendo.",
            steps = listOf(step1, step2, step3),
            graphSpec = DomainGraphSpec(constraints = listOf(c1, c2), range = (r + 1.5f))
        )
    }

    // -------------------------------------------------------------------------
    // 4. DOMINIO: Parábola numerador / Circunferencia denominador
    // -------------------------------------------------------------------------
    private fun generateDomainParabolaOverCircle(rng: Random): MathExercise {
        val a = listOf(1, 2).random(rng)
        val b = listOf(1, 2, 3, 4).random(rng)
        val r = listOf(1, 2, 3).random(rng)
        val r2 = r * r
        val aStr = if (a == 1) "" else "$a"
        val expr = "f(x,y) = \\frac{\\sqrt{y - ${aStr}x^{2} + $b}}{x^{2} + y^{2} - $r2}"

        val c1 = ConstraintPredicate.ParabolaAbove(
            a = a.toDouble(),
            c = b.toDouble(),
            inclusive = true,
            label = "y ≥ ${aStr}x² - $b"
        )
        val c2 = ConstraintPredicate.CircleRegion(
            rSquared = r2.toDouble(),
            inside = false,
            inclusive = false,
            excludeBoundaryOnly = true,
            label = "x² + y² ≠ $r2"
        )

        val step1 = buildStep(
            prompt = "Paso 1: Identifica las restricciones de esta función racional con raíz.",
            hint = "El denominador no lleva raíz ni logaritmo, solo es un polinomio.",
            correct = MathOption("`y - ${aStr}x^{2} + $b \\ge 0 \\;\\land\\; x^{2} + y^{2} - $r2 \\neq 0`"),
            distractors = listOf(
                MathOption(
                    "`y - ${aStr}x^{2} + $b \\ge 0 \\;\\land\\; x^{2} + y^{2} - $r2 > 0`",
                    "Bug: El denominador puede ser negativo (no hay raíz ni `\\ln` ahí); solo debe ser `≠ 0`."
                ),
                MathOption(
                    "`y - ${aStr}x^{2} + $b > 0 \\;\\land\\; x^{2} + y^{2} - $r2 \\neq 0`",
                    "Bug: La raíz está en el numerador, por lo que sí puede valer `0` (`≥ 0`)."
                ),
                MathOption(
                    "`\\frac{y - ${aStr}x^{2} + $b}{x^{2} + y^{2} - $r2} \\ge 0`",
                    "Bug: El denominador está fuera de la raíz, así que su signo no restringe la raíz."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Grafica la región de la raíz en el numerador.",
            hint = "Despeja `y` en `y - ${aStr}x^{2} + $b ≥ 0`.",
            correct = MathOption("`y \\ge ${aStr}x^{2} - $b` (encima de parábola sólida, vértice `(0, -$b)`)"),
            distractors = listOf(
                MathOption(
                    "`y \\ge ${aStr}x^{2} + $b` (vértice en `(0, $b)`)",
                    "Bug: Al despejar `+$b` pasa restando como `-$b`."
                ),
                MathOption(
                    "`y \\le ${aStr}x^{2} - $b` (región inferior)",
                    "Bug: El signo de `y` es positivo, por lo tanto queda `y ≥ ${aStr}x^{2} - $b` (hacia arriba)."
                ),
                MathOption(
                    "`y > ${aStr}x^{2} - $b` (parábola punteada)",
                    "Bug: El numerador admite `0`; la parábola frontera se incluye (sólida)."
                )
            ),
            highlightConstraintIdx = 0,
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: ¿Qué efecto tiene `x^{2} + y^{2} \\neq $r2` sobre la región sombreada?",
            hint = "Solo se quita la curva frontera de la circunferencia de radio `$r`.",
            correct = MathOption("Se excluye únicamente la circunferencia punteada de radio `r = $r`"),
            distractors = listOf(
                MathOption(
                    "Se excluye todo el interior del círculo `x^{2}+y^{2} < $r2`",
                    "Bug: `x^{2}+y^{2}-$r2 ≠ 0` permite tanto el interior como el exterior; solo prohíbe el borde exacto."
                ),
                MathOption(
                    "Se excluye únicamente el origen `(0, 0)`",
                    "Bug: `(0,0)` da `-$r2 ≠ 0` (es válido); los que anulan son los puntos con `x^{2}+y^{2} = $r2`."
                ),
                MathOption(
                    "Se excluye la circunferencia de radio `r = $r2`",
                    "Bug: El radio es la raíz cuadrada: `\\sqrt{$r2} = $r`."
                )
            ),
            highlightConstraintIdx = 1,
            rng = rng
        )

        return MathExercise(
            id = "gen_dom_para_circ_${UUID.randomUUID()}",
            isClassic = false,
            title = "Dominio: Parábola sobre Circunferencia",
            module = TopicModule.DOMAIN,
            subSkill = SubSkill.DOMAIN_RATIONAL_ABS,
            mainExpression = expr,
            subtitle = "Distingue entre excluir un borde (`≠ 0`) y restringir un signo (`> 0`).",
            steps = listOf(step1, step2, step3),
            graphSpec = DomainGraphSpec(constraints = listOf(c1, c2), range = maxOf(b, r) + 2f)
        )
    }

    // -------------------------------------------------------------------------
    // 5. LÍMITES: Dependiente de trayectoria y = mx
    // -------------------------------------------------------------------------
    private fun generateLimitLinearDependent(rng: Random): MathExercise {
        val a = listOf(2, 3, 4).random(rng)
        val b = listOf(1, 2, 3, 4).random(rng)
        val c = listOf(1, 2, 3).random(rng)
        val aStr = if (a == 1) "" else "$a"
        val bStr = if (b == 1) "" else "$b"
        val cStr = if (c == 1) "" else "$c"
        val expr = "L = \\lim_{(x,y)\\to(0,0)} \\frac{x(${aStr}x - ${bStr}y)}{x^{2} + ${cStr}y^{2}}"

        val step1 = buildStep(
            prompt = "Paso 1: Evalúa directamente en `(x, y) = (0, 0)`.",
            hint = "Sustituye `x = 0` e `y = 0` en numerador y denominador.",
            correct = MathOption("`\\frac{0}{0}` (Indeterminación, probar trayectorias)"),
            distractors = listOf(
                MathOption(
                    "`0` (porque el numerador tiene factor `x`)",
                    "Bug: El denominador también tiende a `0`; `0/0` no es `0`, es una indeterminación."
                ),
                MathOption(
                    "`\\infty` (por división entre cero)",
                    "Bug: Solo es `∞` si el numerador es `≠ 0`; aquí es `0/0` (indeterminado)."
                ),
                MathOption(
                    "`$a` (cancelando `x^{2}`)",
                    "Bug: No puedes cancelar `x^{2}` sin factorizar todos los términos del denominador."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Calcula el límite por la trayectoria horizontal `y = 0`.",
            hint = "Reemplaza `y = 0` y simplifica `x^{2}` antes de tomar el límite.",
            correct = MathOption("`\\lim_{x\\to 0} \\frac{${aStr}x^{2}}{x^{2}} = $a`"),
            distractors = listOf(
                MathOption(
                    "`\\lim_{x\\to 0} \\frac{${aStr}x^{2}}{x^{2}} = 0`",
                    "Bug: Al simplificar `x^{2}/x^{2}` queda `1`, así que el resultado es `$a`, no `0`."
                ),
                MathOption(
                    "`\\lim_{x\\to 0} \\frac{-${bStr}x}{x^{2}} = \\infty`",
                    "Bug: Si `y = 0`, el término `-${bStr}y` desaparece y queda `x(${aStr}x) = ${aStr}x^{2}`."
                ),
                MathOption(
                    "`1`",
                    "Bug: No olvides el coeficiente `$a` que multiplica a `x^{2}` en el numerador."
                )
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Evalúa la familia de rectas `y = mx` (`x \\to 0`).",
            hint = "Sustituye `y = mx`, saca `x^{2}` de factor común y simplifica.",
            correct = MathOption("`\\frac{$a - ${bStr}m}{1 + ${cStr}m^{2}}` (depende de la pendiente `m`)"),
            distractors = listOf(
                MathOption(
                    "`\\frac{$a - ${bStr}m}{1 + ${cStr}m}` (olvidaste elevar `m` al cuadrado)",
                    "Bug: Como `y^{2} = (mx)^{2} = m^{2}x^{2}`, la pendiente `m` debe quedar elevada al cuadrado en el denominador."
                ),
                MathOption(
                    "`0` (independiente de `m`)",
                    "Bug: Numerador y denominador son homogéneos de grado 2; las `x^{2}` se cancelan y queda función de `m`."
                ),
                MathOption(
                    "`\\frac{$a + ${bStr}m}{1 + ${cStr}m^{2}}` (error de signo)",
                    "Bug: El signo en el numerador original es resta (`- ${bStr}y`), así que queda `$a - ${bStr}m`."
                )
            ),
            rng = rng
        )

        val step4 = buildStep(
            prompt = "Paso 4: ¿Cuál es la conclusión sobre la existencia del límite?",
            hint = "Si dos trayectorias arrojan límites distintos (p. ej. `m=0` da `$a` y `m=1` da otro valor), ¿qué ocurre?",
            correct = MathOption("`\\nexists` el límite en `(0, 0)` (discontinuidad esencial)"),
            distractors = listOf(
                MathOption(
                    "El límite es `$a` (el valor de `y = 0`)",
                    "Bug: Que exista por `y=0` no garantiza el límite total; debe dar lo mismo por todas las trayectorias."
                ),
                MathOption(
                    "El límite existe y vale `\\frac{$a - $b}{1 + $c}`",
                    "Bug: Ese es solo el valor para la recta particular `y = x` (`m=1`), no el límite general."
                ),
                MathOption(
                    "Es discontinuidad evitable",
                    "Bug: Es evitable solo cuando el límite sí existe pero no coincide con `f(0,0)`; aquí no existe."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_lim_linear_${UUID.randomUUID()}",
            isClassic = false,
            title = "Límite en (0,0): Haz de Rectas y = mx",
            module = TopicModule.LIMITS,
            subSkill = SubSkill.LIMITS_LINEAR_PATH,
            mainExpression = expr,
            subtitle = "Comprueba si la familia de trayectorias rectas revela dependencia de `m`.",
            steps = listOf(step1, step2, step3, step4)
        )
    }

    // -------------------------------------------------------------------------
    // 6. LÍMITES: Choque directo de ejes y=0 vs x=0
    // -------------------------------------------------------------------------
    private fun generateLimitAxisMismatch(rng: Random): MathExercise {
        val a = listOf(2, 3, 4, 5).random(rng)
        val b = listOf(1, 3, 5).random(rng)
        val c = listOf(2, 4).random(rng)
        val cStr = if (c == 1) "" else "$c"
        val expr = "L = \\lim_{(x,y)\\to(0,0)} \\frac{${a}x^{2} - ${if (b==1) "" else "$b"}y^{2}}{x^{2} + ${cStr}y^{2}}"

        val axisYLimit = formatFrac(-b, c)
        val step1 = buildStep(
            prompt = "Paso 1: Verifica la forma indeterminada al evaluar en `(0, 0)`.",
            hint = "Tanto numerador como denominador se anulan en el origen.",
            correct = MathOption("`\\frac{0}{0}` (indeterminado, probar ejes coordenados)"),
            distractors = listOf(
                MathOption("`$a`", "Bug: No evalúes solo los coeficientes de `x^{2}` sin considerar `y`."),
                MathOption("`0`", "Bug: `0/0` nunca se asume igual a `0` sin análisis de trayectorias."),
                MathOption("`1`", "Bug: Los coeficientes no son iguales y en `(0,0)` ambos términos dan `0`.")
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Evalúa por el eje X (`y = 0`) y luego por el eje Y (`x = 0`).",
            hint = "Si `y=0` queda `\\frac{${a}x^{2}}{x^{2}}`; si `x=0` queda `\\frac{-${if (b==1) "" else "$b"}y^{2}}{${cStr}y^{2}}`.",
            correct = MathOption("`y=0 \\implies $a \\quad ; \\quad x=0 \\implies $axisYLimit`"),
            distractors = listOf(
                MathOption(
                    "`y=0 \\implies $a \\quad ; \\quad x=0 \\implies ${formatFrac(b, c)}`",
                    "Bug: Te comiste el signo negativo delante de `y^{2}` en el numerador."
                ),
                MathOption(
                    "`y=0 \\implies 0 \\quad ; \\quad x=0 \\implies $axisYLimit`",
                    "Bug: Al hacer `y=0` el término `${a}x^{2}` sobrevive y se simplifica con `x^{2}` dando `$a`."
                ),
                MathOption(
                    "`y=0 \\implies $a \\quad ; \\quad x=0 \\implies -$b`",
                    "Bug: Olvidaste dividir entre el coeficiente `$c` de `y^{2}` en el denominador."
                )
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Concluye usando el criterio de unicidad del límite.",
            hint = "¿Coinciden `$a` y `$axisYLimit`?",
            correct = MathOption("Como `$a \\neq $axisYLimit`, `\\nexists \\lim_{(x,y)\\to(0,0)} f(x,y)`"),
            distractors = listOf(
                MathOption(
                    "El límite es el promedio `\\frac{$a + ($axisYLimit)}{2}`",
                    "Bug: El límite debe ser único, nunca se promedian resultados de trayectorias."
                ),
                MathOption(
                    "Debemos probar `y=mx^{2}` para poder decidir",
                    "Bug: Ya encontraste dos trayectorias con límites distintos; eso basta para demostrar que no existe."
                ),
                MathOption(
                    "El límite existe y vale `$a`",
                    "Bug: Al acercarse por el eje Y el valor es `$axisYLimit \\neq $a`."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_lim_axes_${UUID.randomUUID()}",
            isClassic = false,
            title = "Límite en (0,0): Contradicción en Ejes",
            module = TopicModule.LIMITS,
            subSkill = SubSkill.LIMITS_LINEAR_PATH,
            mainExpression = expr,
            subtitle = "Detecta rápidamente la no existencia probando los ejes `x=0` e `y=0`.",
            steps = listOf(step1, step2, step3)
        )
    }

    // -------------------------------------------------------------------------
    // 7. LÍMITES: Polo / Factorizada tipo examen
    // -------------------------------------------------------------------------
    private fun generateLimitPoleFactorized(rng: Random): MathExercise {
        val a = listOf(1, 4, 9, 16).random(rng)
        val expr = "L = \\lim_{(x,y)\\to(0,0)} \\frac{x(x^{2} + y^{2} - $a)}{x^{2} - y^{2}}"

        val step1 = buildStep(
            prompt = "Paso 1: Evalúa en `(0, 0)` para clasificar la indeterminación.",
            hint = "El numerador es `0 \\cdot (-$a) = 0` y el denominador es `0 - 0 = 0`.",
            correct = MathOption("`\\frac{0}{0}` (indeterminado)"),
            distractors = listOf(
                MathOption("`-$a` (porque `x^{2}+y^{2}-$a = -$a`)", "Bug: Ese factor multiplica a `x=0`, por lo que el numerador vale `0`."),
                MathOption("`\\frac{-$a}{0} = \\infty`", "Bug: El numerador tiene a `x` multiplicando delante, así que es `0/0`."),
                MathOption("`0`", "Bug: Nunca asumas que `0/0` vale `0` sin estudiar trayectorias.")
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Prueba la trayectoria del eje Y (`x = 0, y \\neq 0`).",
            hint = "Sustituye `x = 0` en toda la expresión antes de hacer `y \\to 0`.",
            correct = MathOption("`\\lim_{y\\to 0} \\frac{0 \\cdot (y^{2} - $a)}{-y^{2}} = 0`"),
            distractors = listOf(
                MathOption(
                    "`\\lim_{y\\to 0} \\frac{y^{2} - $a}{-y^{2}} = \\infty`",
                    "Bug: El factor `x=0` anula todo el numerador mientras `y ≠ 0`, así que vale `0`."
                ),
                MathOption(
                    "`-1`",
                    "Bug: Al hacer `x=0` el numerador completo se vuelve `0` antes de tomar el límite."
                ),
                MathOption(
                    "Indefinido en todo `y`",
                    "Bug: Para `y ≠ 0` el denominador `-y^{2}` es distinto de `0`, así que el cociente es exactamente `0`."
                )
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Ahora evalúa por el eje X (`y = 0, x \\to 0`).",
            hint = "Reemplaza `y = 0`, simplifica una `x` con `x^{2}` y observa qué pasa cuando `x \\to 0`.",
            correct = MathOption("`\\lim_{x\\to 0} \\frac{x^{2} - $a}{x} = \\pm\\infty` (diverge)"),
            distractors = listOf(
                MathOption(
                    "`\\lim_{x\\to 0} \\frac{x^{2} - $a}{x} = 0`",
                    "Bug: Al dividir `-$a` entre `x` cuando `x \\to 0`, el cociente explota a `\\pm\\infty`, no a `0`."
                ),
                MathOption(
                    "`-$a`",
                    "Bug: Queda un factor `x` en el denominador tras simplificar `\\frac{x}{x^{2}} = \\frac{1}{x}`."
                ),
                MathOption(
                    "`1`",
                    "Bug: `\\frac{x^{2}}{x} = x \\to 0`, pero el término `-\\frac{$a}{x}` diverge a infinito."
                )
            ),
            rng = rng
        )

        val step4 = buildStep(
            prompt = "Paso 4: Concluye sobre la continuidad en `(0, 0)`.",
            hint = "Por `x=0` dio `0`, pero por `y=0` diverge a `\\pm\\infty` (además `x^{2}-y^{2}=0` en rectas `y=\\pm x`).",
            correct = MathOption("`\\nexists` el límite en `(0, 0)` `\\implies` Discontinuidad esencial"),
            distractors = listOf(
                MathOption(
                    "El límite es `0` porque `x=0` dio `0`",
                    "Bug: Basta que una trayectoria diverja a `\\pm\\infty` para que el límite no exista."
                ),
                MathOption(
                    "Discontinuidad evitable si definimos `f(0,0)=0`",
                    "Bug: No es evitable porque el límite ni siquiera existe."
                ),
                MathOption(
                    "El límite es `\\infty`",
                    "Bug: Por `x=0` vale `0` y por `y=0` cambia de signo `\\pm\\infty` según la dirección; el límite no existe."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_lim_pole_${UUID.randomUUID()}",
            isClassic = false,
            title = "Límite Tipo Parcial: Divergencia por Ejes",
            module = TopicModule.LIMITS,
            subSkill = SubSkill.LIMITS_LINEAR_PATH,
            mainExpression = expr,
            subtitle = "Un camino da `0` y el otro diverge a `\\pm\\infty`: detecta la discontinuidad.",
            steps = listOf(step1, step2, step3, step4)
        )
    }

    // -------------------------------------------------------------------------
    // 8. LÍMITES: Trampa Parabólica y = mx^2
    // -------------------------------------------------------------------------
    private fun generateLimitParabolicTrap(rng: Random): MathExercise {
        val a = listOf(1, 2, 3, 4).random(rng)
        val b = listOf(1, 2).random(rng)
        val c = listOf(1, 2).random(rng)
        val aStr = if (a == 1) "" else "$a"
        val bStr = if (b == 1) "" else "$b"
        val cStr = if (c == 1) "" else "$c"
        val expr = "L = \\lim_{(x,y)\\to(0,0)} \\frac{${aStr}x^{2}y}{${bStr}x^{4} + ${cStr}y^{2}}"

        val step1 = buildStep(
            prompt = "Paso 1: Prueba todas las rectas `y = mx` (con `x \\to 0`).",
            hint = "Al sustituir `y=mx`, el grado del numerador es 3 y el menor grado del denominador es 2.",
            correct = MathOption("`\\lim_{x\\to 0} \\frac{${aStr}m x}{${bStr}x^{2} + ${cStr}m^{2}} = 0` (para todo `m`)"),
            distractors = listOf(
                MathOption(
                    "`\\frac{${aStr}m}{$b + ${cStr}m^{2}}` (con rectas ya depende de `m`)",
                    "Bug: Con `y=mx` el numerador es `x^{3}` y el denominador tiene `x^{2}`; tras simplificar queda `x` arriba y da `0`."
                ),
                MathOption(
                    "Como todas las rectas dan `0`, el límite es `0`",
                    "Bug: ¡Trampa clásica! Que todas las rectas den `0` no prueba que el límite exista."
                ),
                MathOption(
                    "`\\infty`",
                    "Bug: Cuando `m \\neq 0`, el denominador tiende a `${cStr}m^{2} \\neq 0` mientras el numerador tiende a `0`."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: ¿Qué trayectoria debes elegir para igualar los grados de `x^{4}` y `y^{2}`?",
            hint = "Necesitas que `y^{2}` sea proporcional a `x^{4}`.",
            correct = MathOption("`y = m x^{2}`"),
            distractors = listOf(
                MathOption("`y = m x^{3}`", "Bug: Con `y=mx^{3}` el denominador queda grado 4 y numerador grado 5 (volvería a dar `0`)."),
                MathOption("`y = m x`", "Bug: Ya probamos todas las rectas `y=mx` y todas daban `0`."),
                MathOption("`x = m y^{2}`", "Bug: Con `x=my^{2}` quedaría `y^{5}/(y^{8} + y^{2})`, que también tiende a `0`.")
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Sustituye `y = mx^{2}` y simplifica `x^{4}` (`x \\to 0`).",
            hint = "Numerador: `${aStr}x^{2}(mx^{2}) = ${aStr}mx^{4}`. Denominador: `${bStr}x^{4} + ${cStr}m^{2}x^{4}`.",
            correct = MathOption("`\\frac{${aStr}m}{$b + ${cStr}m^{2}}` (depende de `m`)"),
            distractors = listOf(
                MathOption(
                    "`\\frac{${aStr}m}{$b + ${cStr}m}` (sin elevar `m` al cuadrado)",
                    "Bug: Al sustituir `y = mx^{2}` dentro de `y^{2}` queda `(mx^{2})^{2} = m^{2}x^{4}`."
                ),
                MathOption(
                    "`0`",
                    "Bug: Los grados del numerador y denominador coinciden en `x^{4}`; al cancelar `x^{4}` no queda cero."
                ),
                MathOption(
                    "`\\frac{$a}{$b + $c}`",
                    "Bug: No asumas `m=1`; deja `m` libre para comprobar si el resultado cambia con `m`."
                )
            ),
            rng = rng
        )

        val step4 = buildStep(
            prompt = "Paso 4: ¿Conclusión final sobre el límite en `(0, 0)`?",
            hint = "Para `m=0` da `0`, pero para `m=1` da `${formatFrac(a, b + c)}`.",
            correct = MathOption("`\\nexists` el límite en `(0, 0)` (falla en parábolas `y=mx^{2}`)"),
            distractors = listOf(
                MathOption(
                    "El límite es `0`",
                    "Bug: Aunque todas las rectas dieron `0`, la parábola `y=x^{2}` da `${formatFrac(a, b + c)} \\neq 0`."
                ),
                MathOption(
                    "El límite es `${formatFrac(a, b + c)}`",
                    "Bug: Ese valor corresponde solo a `m=1`; para `m=-1` da negativo."
                ),
                MathOption(
                    "Es continua en `(0, 0)`",
                    "Bug: Ni siquiera está definida en `(0,0)` y su límite no existe."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_lim_parab_${UUID.randomUUID()}",
            isClassic = false,
            title = "Trampa de Examen: Trayectoria y = mx²",
            module = TopicModule.LIMITS,
            subSkill = SubSkill.LIMITS_PARABOLIC_PATH,
            mainExpression = expr,
            subtitle = "Todas las rectas dan `0`, pero iguala exponentes con una parábola.",
            steps = listOf(step1, step2, step3, step4)
        )
    }

    // -------------------------------------------------------------------------
    // 9. LÍMITES: Límite existente = 0 por acotación (Teorema del Sandwich)
    // -------------------------------------------------------------------------
    private fun generateLimitSqueezeZero(rng: Random): MathExercise {
        val a = listOf(2, 3, 4, 5).random(rng)
        val expr = "L = \\lim_{(x,y)\\to(0,0)} \\frac{${a}x^{2}y}{x^{2} + y^{2}}"

        val step1 = buildStep(
            prompt = "Paso 1: Evalúa por rectas `y=mx` y por parábolas `y=mx^{2}`.",
            hint = "El grado del numerador es 3 y el del denominador es 2 (`3 > 2`).",
            correct = MathOption("Ambas familias dan `0` (candidato a límite `L = 0`)"),
            distractors = listOf(
                MathOption(
                    "`y=mx^{2}` da `\\frac{${a}m}{1+m^{2}}`",
                    "Bug: Aquí el denominador es `x^{2} + y^{2}`, no `x^{4} + y^{2}`. Al probar `y=mx^{2}` queda `x^{4}/x^{2} \\to 0`."
                ),
                MathOption(
                    "`y=mx` depende de `m`",
                    "Bug: El numerador tiene grado 3 y el denominador grado 2; sobra una `x` que tiende a `0`."
                ),
                MathOption(
                    "Esto ya demuestra rigurosamente que `L = 0`",
                    "Bug: Probar trayectorias no demuestra existencia; hace falta acotar (Sandwich o polares)."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Aplica la desigualdad clásica de acotación para `|f(x,y) - 0|`.",
            hint = "Como `y^{2} ≥ 0`, se cumple `0 \\le \\frac{x^{2}}{x^{2} + y^{2}} \\le 1`.",
            correct = MathOption("`\\left|\\frac{${a}x^{2}y}{x^{2}+y^{2}}\\right| = $a|y| \\cdot \\frac{x^{2}}{x^{2}+y^{2}} \\le $a|y|`"),
            distractors = listOf(
                MathOption(
                    "`\\frac{${a}x^{2}|y|}{x^{2}+y^{2}} \\ge $a|y|`",
                    "Bug: Al quitar `y^{2}` del denominador el denominador se achica, así que la fracción crece (`≤`, no `≥`)."
                ),
                MathOption(
                    "`\\left|\\frac{${a}x^{2}y}{x^{2}+y^{2}}\\right| \\le $a`",
                    "Bug: Si acotas solo por una constante `≠ 0` no demuestras que tienda a `0`; debe quedar un factor `|y|`."
                ),
                MathOption(
                    "`\\frac{x^{2}}{x^{2}+y^{2}} \\le x^{2}`",
                    "Bug: La cota correcta de `\\frac{x^{2}}{x^{2}+y^{2}}` es `1` (ya que `x^{2} ≤ x^{2}+y^{2}`), no `x^{2}`."
                )
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Concluye aplicando el Teorema del Sandwich cuando `(x, y) \\to (0, 0)`.",
            hint = "Cuando `(x, y) \\to (0, 0)`, sabemos que `$a|y| \\to 0`.",
            correct = MathOption("`0 \\le |f(x,y)| \\le $a|y| \\to 0 \\implies \\exists L = 0`"),
            distractors = listOf(
                MathOption(
                    "`\\nexists` el límite porque depende de `y`",
                    "Bug: La cota `$a|y|` tiende a `0` independientemente de la trayectoria seguida."
                ),
                MathOption(
                    "`L = $a`",
                    "Bug: Cuando `y \\to 0` el producto `$a|y|` se anula y vale `0`, no `$a`."
                ),
                MathOption(
                    "El límite existe solo si `x = y`",
                    "Bug: La desigualdad de Sandwich vale para todo `(x, y) ≠ (0, 0)` del plano."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_lim_squeeze_${UUID.randomUUID()}",
            isClassic = false,
            title = "Demostración Rigurosa: Teorema del Sandwich",
            module = TopicModule.LIMITS,
            subSkill = SubSkill.LIMITS_PARABOLIC_PATH,
            mainExpression = expr,
            subtitle = "Cuando todas las trayectorias dan `0`, acota para demostrar que el límite sí existe.",
            steps = listOf(step1, step2, step3)
        )
    }

    // -------------------------------------------------------------------------
    // 10. DERIVADAS PARCIALES: Polinomio + Regla de Schwarz
    // -------------------------------------------------------------------------
    private fun generatePartialsPolynomialSchwarz(rng: Random): MathExercise {
        val a = listOf(2, 3, 4).random(rng)
        val b = listOf(-3, -2, 2, 3).random(rng)
        val c = listOf(-5, -4, -2, 2, 4, 5).random(rng)
        val expr = "f(x,y) = ${a}x^{3}y^{2} ${coeffTerm(b, "x^{2}y^{3}")} ${coeffTerm(c, "xy")}"

        val fxStr = "${3 * a}x^{2}y^{2} ${coeffTerm(2 * b, "xy^{3}")} ${coeffTerm(c, "y")}"
        val fyStr = "${2 * a}x^{3}y ${coeffTerm(3 * b, "x^{2}y^{2}")} ${coeffTerm(c, "x")}"
        val fxyStr = "${6 * a}x^{2}y ${coeffTerm(6 * b, "xy^{2}")} ${signedInt(c)}"

        val step1 = buildStep(
            prompt = "Paso 1: Calcula `f_{x}(x, y)` congelando a `\\freeze{y}` como constante.",
            hint = "Deriva solo las potencias de `x`; `y^{2}`, `y^{3}` y `y` quedan multiplicando intactas.",
            correct = MathOption("`f_{x} = $fxStr`"),
            distractors = listOf(
                MathOption(
                    "`f_{x} = $fyStr`",
                    "Bug: Derivaste respecto a `y` en lugar de derivar respecto a `x`."
                ),
                MathOption(
                    "`f_{x} = ${3 * a}x^{2}y^{2} ${coeffTerm(2 * b, "xy^{3}")}`",
                    "Bug: La derivada de `${coeffTerm(c, "xy", true)}` respecto a `x` es `${coeffTerm(c, "y", true)}`, ¡no se vuelve `0`!"
                ),
                MathOption(
                    "`f_{x} = ${3 * a}x^{2}(2y) ${coeffTerm(2 * b, "x(3y^{2})")} ${signedInt(c)}`",
                    "Bug: No derives `y` al mismo tiempo que `x`; `y` actúa como constante multiplicativa."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Ahora calcula `f_{y}(x, y)` congelando a `\\freeze{x}` como constante.",
            hint = "Deriva las potencias de `y` en cada término.",
            correct = MathOption("`f_{y} = $fyStr`"),
            distractors = listOf(
                MathOption(
                    "`f_{y} = ${2 * a}x^{3}y ${coeffTerm(3 * b, "x^{2}y^{2}")} ${signedInt(c)}`",
                    "Bug: Al derivar `${coeffTerm(c, "xy", true)}` respecto a `y`, la constante `x` permanece multiplicando: `${coeffTerm(c, "x", true)}`."
                ),
                MathOption(
                    "`f_{y} = ${2 * a}x^{3}y ${coeffTerm(2 * b, "x^{2}y^{2}")} ${coeffTerm(c, "x")}`",
                    "Bug: El exponente de `y` en el segundo término es 3, por lo que su derivada baja un 3, no un 2."
                ),
                MathOption(
                    "`f_{y} = $fxStr`",
                    "Bug: Esa es `f_{x}`; ahora debes derivar respecto a `y`."
                )
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Calcula la derivada mixta `f_{xy} = \\frac{\\partial}{\\partial y}(f_{x})` y verifica Schwarz.",
            hint = "Deriva tu expresión de `f_{x}` respecto a `y`, y comprueba que coincide con derivar `f_{y}` respecto a `x`.",
            correct = MathOption("`f_{xy} = f_{yx} = $fxyStr`"),
            distractors = listOf(
                MathOption(
                    "`f_{xy} = ${6 * a}x^{2}y ${coeffTerm(6 * b, "xy^{2}")}`",
                    "Bug: La derivada de `${coeffTerm(c, "y", true)}` respecto a `y` es `$c`, no desaparece."
                ),
                MathOption(
                    "`f_{xy} = ${6 * a}xy ${coeffTerm(6 * b, "y^{2}")} ${signedInt(c)}`",
                    "Bug: Al derivar `f_{x}` respecto a `y`, las potencias de `x` (`x^{2}` y `x`) se mantienen intactas."
                ),
                MathOption(
                    "`f_{xy} \\neq f_{yx}` en polinomios",
                    "Bug: Por el Teorema de Schwarz, todo polinomio cumple `f_{xy} = f_{yx}` en todo `\\mathbb{R}^{2}`."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_part_poly_${UUID.randomUUID()}",
            isClassic = false,
            title = "Derivadas Parciales y Regla de Schwarz",
            module = TopicModule.PARTIALS,
            subSkill = SubSkill.PARTIALS_MIXED_SCHWARZ,
            mainExpression = expr,
            subtitle = "Calcula `f_{x}`, `f_{y}` y comprueba la igualdad de las derivadas mixtas.",
            steps = listOf(step1, step2, step3)
        )
    }

    // -------------------------------------------------------------------------
    // 11. DERIVADAS PARCIALES: Exponencial e^(ay/x)
    // -------------------------------------------------------------------------
    private fun generatePartialsExponentialRatio(rng: Random): MathExercise {
        val a = listOf(2, 3, 4, 5).random(rng)
        val expr = "f(x,y) = e^{\\frac{${a}y}{x}}"

        val step1 = buildStep(
            prompt = "Paso 1: Calcula `f_{x}(x, y)` usando la regla de la cadena.",
            hint = "Recuerda que `\\frac{\\partial}{\\partial x}(x^{-1}) = -x^{-2} = -\\frac{1}{x^{2}}`.",
            correct = MathOption("`f_{x} = -\\frac{${a}y}{x^{2}} e^{\\frac{${a}y}{x}}`"),
            distractors = listOf(
                MathOption(
                    "`f_{x} = \\frac{${a}y}{x^{2}} e^{\\frac{${a}y}{x}}`",
                    "Bug: Te faltó el signo menos al derivar `\\frac{1}{x} = x^{-1}`."
                ),
                MathOption(
                    "`f_{x} = \\frac{$a}{x} e^{\\frac{${a}y}{x}}`",
                    "Bug: Ese es el resultado de derivar respecto a `y`, no respecto a `x`."
                ),
                MathOption(
                    "`f_{x} = e^{\\frac{-${a}y}{x^{2}}}`",
                    "Bug: En la exponencial `e^{u}`, la derivada es `u' \\cdot e^{u}`: el exponente original `u` permanece intacto."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Calcula `f_{y}(x, y)` congelando a `\\freeze{x}` como constante.",
            hint = "El exponente es `\\frac{$a}{x} \\cdot y`, lineal en `y`.",
            correct = MathOption("`f_{y} = \\frac{$a}{x} e^{\\frac{${a}y}{x}}`"),
            distractors = listOf(
                MathOption(
                    "`f_{y} = ${a}x e^{\\frac{${a}y}{x}}`",
                    "Bug: La `x` está en el denominador (dividiendo), no multiplicando."
                ),
                MathOption(
                    "`f_{y} = -\\frac{$a}{x^{2}} e^{\\frac{${a}y}{x}}`",
                    "Bug: Al derivar respecto a `y`, `x` es constante y no se aplica regla de potencia sobre `x`."
                ),
                MathOption(
                    "`f_{y} = \\frac{${a}y}{x} e^{\\frac{${a}y}{x}}`",
                    "Bug: Al derivar `\\frac{${a}y}{x}` respecto a `y`, la `y` desaparece y queda solo `\\frac{$a}{x}`."
                )
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Evalúa la derivada mixta `f_{yx}(1, 0) = \\frac{\\partial}{\\partial x}(f_{y})` en `(1, 0)`.",
            hint = "Deriva `\\frac{$a}{x} \\cdot e^{\\frac{${a}y}{x}}` como producto en `x`, y luego sustituye `x=1`, `y=0` (`e^{0} = 1`).",
            correct = MathOption("`f_{yx}(1, 0) = -$a`"),
            distractors = listOf(
                MathOption(
                    "`f_{yx}(1, 0) = $a`",
                    "Bug: Al derivar `\\frac{$a}{x}` respecto a `x` aparece un signo menos: `-\\frac{$a}{x^{2}}`."
                ),
                MathOption(
                    "`f_{yx}(1, 0) = 0`",
                    "Bug: Aunque el segundo sumando del producto se anula con `y=0`, el primero (`-\\frac{$a}{x^{2}} e^{\\frac{${a}y}{x}}`) vale `-$a`."
                ),
                MathOption(
                    "`f_{yx}(1, 0) = ${a * a}`",
                    "Bug: El término `\\frac{${a * a}y}{x^{3}}` se hace cero al evaluar `y=0`."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_part_exp_${UUID.randomUUID()}",
            isClassic = false,
            title = "Derivadas Parciales con Exponencial Compuesta",
            module = TopicModule.PARTIALS,
            subSkill = SubSkill.PARTIALS_MIXED_SCHWARZ,
            mainExpression = expr,
            subtitle = "Domina la regla de la cadena y el producto en derivadas parciales.",
            steps = listOf(step1, step2, step3)
        )
    }

    // -------------------------------------------------------------------------
    // 12. DERIVADAS PARCIALES: Logaritmo cuadrático
    // -------------------------------------------------------------------------
    private fun generatePartialsLogQuadratic(rng: Random): MathExercise {
        val a = listOf(1, 2, 3).random(rng)
        val b = listOf(1, 2, 3).random(rng)
        val c = listOf(1, 2, 4).random(rng)
        val aStr = if (a == 1) "" else "$a"
        val bStr = if (b == 1) "" else "$b"
        val expr = "f(x,y) = \\ln(${aStr}x^{2} + ${bStr}y^{2} + $c)"

        val step1 = buildStep(
            prompt = "Paso 1: Calcula `f_{x}(x, y)` usando `\\frac{\\partial}{\\partial x}\\ln(u) = \\frac{u_{x}}{u}`.",
            hint = "Deriva `${aStr}x^{2} + ${bStr}y^{2} + $c` respecto a `x` y divide entre todo el argumento.",
            correct = MathOption("`f_{x} = \\frac{${2 * a}x}{${aStr}x^{2} + ${bStr}y^{2} + $c}`"),
            distractors = listOf(
                MathOption(
                    "`f_{x} = \\frac{1}{${aStr}x^{2} + ${bStr}y^{2} + $c}`",
                    "Bug: Olvidaste multiplicar por la derivada interna `u_{x} = ${2 * a}x` (regla de la cadena)."
                ),
                MathOption(
                    "`f_{x} = \\frac{${2 * a}x + ${2 * b}y}{${aStr}x^{2} + ${bStr}y^{2} + $c}`",
                    "Bug: Al derivar respecto a `x`, `${bStr}y^{2}` es constante y su derivada es `0`, no `${2 * b}y`."
                ),
                MathOption(
                    "`f_{x} = \\frac{${a}x}{${aStr}x^{2} + ${bStr}y^{2} + $c}`",
                    "Bug: Al derivar `x^{2}` baja el exponente `2` multiplicando a `$a`: resulta `${2 * a}x`."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Calcula la derivada mixta `f_{xy}(x, y) = \\frac{\\partial}{\\partial y}(f_{x})`.",
            hint = "El numerador `${2 * a}x` es constante respecto a `y`; deriva `u^{-1} = -\\frac{u_{y}}{u^{2}}`.",
            correct = MathOption("`f_{xy} = \\frac{-${4 * a * b}xy}{(${aStr}x^{2} + ${bStr}y^{2} + $c)^{2}}`"),
            distractors = listOf(
                MathOption(
                    "`f_{xy} = \\frac{${4 * a * b}xy}{(${aStr}x^{2} + ${bStr}y^{2} + $c)^{2}}`",
                    "Bug: Al derivar `u^{-1}` aparece un signo menos delante del cociente."
                ),
                MathOption(
                    "`f_{xy} = \\frac{-${2 * a}x}{(${aStr}x^{2} + ${bStr}y^{2} + $c)^{2}}`",
                    "Bug: Faltó multiplicar por la derivada interna `u_{y} = ${2 * b}y` en la regla del cociente."
                ),
                MathOption(
                    "`f_{xy} = \\frac{${2 * a}x}{${2 * b}y}`",
                    "Bug: La derivada de un cociente no es la derivada del numerador entre la del denominador."
                )
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Evalúa `f_{xy}(1, 1)` usando tu resultado anterior.",
            hint = "Sustituye `x = 1`, `y = 1` en el numerador y denominador.",
            correct = MathOption("`f_{xy}(1, 1) = ${formatFrac(-4 * a * b, (a + b + c) * (a + b + c))}`"),
            distractors = listOf(
                MathOption(
                    "`f_{xy}(1, 1) = ${formatFrac(4 * a * b, (a + b + c) * (a + b + c))}`",
                    "Bug: Revisa el signo negativo proveniente de la derivada de `1/u`."
                ),
                MathOption(
                    "`f_{xy}(1, 1) = ${formatFrac(-4 * a * b, a + b + c)}`",
                    "Bug: No olvides elevar al cuadrado el denominador `(${a + b + c})^{2} = ${(a + b + c) * (a + b + c)}`."
                ),
                MathOption(
                    "`f_{xy}(1, 1) = 0`",
                    "Bug: El numerador vale `-${4 * a * b}(1)(1) = -${4 * a * b} \\neq 0`."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_part_log_${UUID.randomUUID()}",
            isClassic = false,
            title = "Parciales Logarítmicas y Regla del Cociente",
            module = TopicModule.PARTIALS,
            subSkill = SubSkill.PARTIALS_MIXED_SCHWARZ,
            mainExpression = expr,
            subtitle = "Aplica la derivada de `\\ln(u)` y verifica derivadas de segundo orden.",
            steps = listOf(step1, step2, step3)
        )
    }

    // -------------------------------------------------------------------------
    // 13. APLICACIÓN ECONÓMICA: Productividad Marginal
    // -------------------------------------------------------------------------
    private fun generateEconomicProductionMarginal(rng: Random): MathExercise {
        val a = listOf(1, 2, 3, 4).random(rng)
        val b = listOf(2, 3, 4, 5).random(rng)
        val cChoices = listOf(1, 2, 3, 4).filter { it != a }
        var c = cChoices.random(rng)
        val x0 = listOf(2, 4, 6, 10).random(rng)
        val y0 = listOf(3, 5, 7, 9).random(rng)

        var pxVal = 2 * a * x0 + b * y0
        var pyVal = b * x0 + 2 * c * y0
        if (pxVal == pyVal) {
            c += 1
            pyVal = b * x0 + 2 * c * y0
        }

        val aStr = if (a == 1) "" else "$a"
        val cStr = if (c == 1) "" else "$c"
        val expr = "P(x,y) = ${aStr}x^{2} + ${b}xy + ${cStr}y^{2} \\quad|\\quad (x_{0}, y_{0}) = ($x0, $y0)"

        val step1 = buildStep(
            prompt = "Paso 1: Halla la función de Productividad Marginal respecto al capital `P_{x}(x, y)`.",
            hint = "Deriva `P(x, y)` respecto a `x` manteniendo `\\freeze{y}` constante.",
            correct = MathOption("`P_{x}(x, y) = ${2 * a}x + ${b}y`"),
            distractors = listOf(
                MathOption(
                    "`P_{x}(x, y) = ${b}x + ${2 * c}y`",
                    "Bug: Esa es `P_{y}` (respecto al trabajo `y`), no `P_{x}`."
                ),
                MathOption(
                    "`P_{x}(x, y) = ${2 * a}x + ${b}y + ${2 * c}y`",
                    "Bug: El término `${cStr}y^{2}` no depende de `x`, así que su derivada parcial respecto a `x` es `0`."
                ),
                MathOption(
                    "`P_{x}(x, y) = ${a}x + ${b}y`",
                    "Bug: Al derivar `${aStr}x^{2}` baja el exponente 2 multiplicando a `$a`: queda `${2 * a}x`."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Evalúa la productividad marginal del capital en `($x0, $y0)`.",
            hint = "Calcula `${2 * a}($x0) + $b($y0)`.",
            correct = MathOption("`P_{x}($x0, $y0) = $pxVal`"),
            distractors = listOf(
                MathOption(
                    "`P_{x}($x0, $y0) = $pyVal`",
                    "Bug: Evaluaste `P_{y}($x0, $y0)` en lugar de `P_{x}($x0, $y0)`."
                ),
                MathOption(
                    "`P_{x}($x0, $y0) = ${2 * a * y0 + b * x0}`",
                    "Bug: Intercambiaste `x_{0}=$x0` e `y_{0}=$y0` al sustituir."
                ),
                MathOption(
                    "`P_{x}($x0, $y0) = ${a * x0 * x0 + b * x0 * y0 + c * y0 * y0}`",
                    "Bug: Evaluaste la producción total `P($x0, $y0)` en vez de la marginal `P_{x}($x0, $y0)`."
                )
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Calcula ahora la productividad marginal del trabajo `P_{y}($x0, $y0)`.",
            hint = "Primero halla `P_{y}(x, y) = ${b}x + ${2 * c}y` y evalúa en `($x0, $y0)`.",
            correct = MathOption("`P_{y}($x0, $y0) = $pyVal`"),
            distractors = listOf(
                MathOption(
                    "`P_{y}($x0, $y0) = $pxVal`",
                    "Bug: Ese valor corresponde a `P_{x}($x0, $y0)`."
                ),
                MathOption(
                    "`P_{y}($x0, $y0) = ${b * x0 + c * y0}`",
                    "Bug: Al derivar `${cStr}y^{2}` debe aparecer el factor 2 (`${2 * c}y`)."
                ),
                MathOption(
                    "`P_{y}($x0, $y0) = ${2 * c * y0}`",
                    "Bug: No olvides incluir el término `${b}x` proveniente de derivar `${b}xy` respecto a `y`."
                )
            ),
            rng = rng
        )

        val step4 = buildStep(
            prompt = "Paso 4: ¿Cuál es la interpretación económica correcta de `P_{x}($x0, $y0) = $pxVal`?",
            hint = "La derivada parcial respecto a `x` mide la variación aproximada al subir `x` en 1 unidad con `y` fijo.",
            correct = MathOption("Si `x` sube de `$x0` a `${x0 + 1}` con `y = $y0` fijo, `P` sube `\\approx $pxVal`"),
            distractors = listOf(
                MathOption(
                    "Si `x` e `y` suben 1 unidad juntos, `P` sube `$pxVal`",
                    "Bug: En una derivada parcial la otra variable (`y = $y0`) debe permanecer constante."
                ),
                MathOption(
                    "Si `y` sube de `$y0` a `${y0 + 1}` con `x = $x0` fijo, `P` sube `$pxVal`",
                    "Bug: `P_{x}` mide cambios en `x`, no en `y` (para `y` usarías `P_{y} = $pyVal`)."
                ),
                MathOption(
                    "La producción total en `($x0, $y0)` es exactamente `$pxVal`",
                    "Bug: La marginal indica la tasa de cambio (incremento aproximado), no el nivel total."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_econ_prod_${UUID.randomUUID()}",
            isClassic = false,
            title = "Aplicación Económica: Productividad Marginal",
            module = TopicModule.PARTIALS,
            subSkill = SubSkill.ECONOMIC_MARGINALS,
            mainExpression = expr,
            subtitle = "Calcula e interpreta marginales de capital (`x`) y trabajo (`y`).",
            steps = listOf(step1, step2, step3, step4)
        )
    }

    // -------------------------------------------------------------------------
    // 14. APLICACIÓN ECONÓMICA: Costo / Utilidad con Raíz Cuadrada
    // -------------------------------------------------------------------------
    private fun generateEconomicSqrtMarginal(rng: Random): MathExercise {
        val rootX = listOf(2, 3, 4, 5).random(rng)
        val x0 = rootX * rootX
        val y0 = listOf(1, 2, 3, 4).random(rng)
        val a = listOf(4, 6, 8, 10, 12).random(rng)
        val b = listOf(2, 3, 4).random(rng)
        val c = listOf(1, 2, 3).random(rng)
        val cStr = if (c == 1) "" else "$c"

        val expr = "C(x,y) = $a\\sqrt{x} + ${b}xy + ${cStr}y^{2} \\quad|\\quad (x_{0}, y_{0}) = ($x0, $y0)"

        val term1Num = a
        val term1Den = 2 * rootX
        val g = gcd(term1Num, term1Den)
        val sn = term1Num / g
        val sd = term1Den / g
        val totalNum = sn + b * y0 * sd
        val exactCx = formatFrac(totalNum, sd)

        val step1 = buildStep(
            prompt = "Paso 1: Halla el Costo Marginal respecto a `x`: `C_{x}(x, y)`.",
            hint = "Recuerda que `\\frac{d}{dx}(\\sqrt{x}) = \\frac{1}{2\\sqrt{x}}`.",
            correct = MathOption("`C_{x}(x, y) = \\frac{${a / 2}}{\\sqrt{x}} + ${b}y`"),
            distractors = listOf(
                MathOption(
                    "`C_{x}(x, y) = \\frac{$a}{\\sqrt{x}} + ${b}y`",
                    "Bug: Te faltó dividir entre el factor `2` al derivar `\\sqrt{x} = x^{1/2}`."
                ),
                MathOption(
                    "`C_{x}(x, y) = ${a / 2}\\sqrt{x} + ${b}y`",
                    "Bug: Al derivar `x^{1/2}` el nuevo exponente es `-1/2`, así que `\\sqrt{x}` baja al denominador."
                ),
                MathOption(
                    "`C_{x}(x, y) = \\frac{${a / 2}}{\\sqrt{x}} + ${b}y + ${2 * c}y`",
                    "Bug: `${cStr}y^{2}` no contiene `x`, por lo que su derivada parcial respecto a `x` es `0`."
                )
            ),
            rng = rng
        )

        val step2 = buildStep(
            prompt = "Paso 2: Evalúa `C_{x}($x0, $y0)` sabiendo que `\\sqrt{$x0} = $rootX`.",
            hint = "Calcula `\\frac{${a / 2}}{$rootX} + ${b}($y0)`.",
            correct = MathOption("`C_{x}($x0, $y0) = $exactCx`"),
            distractors = listOf(
                MathOption(
                    "`C_{x}($x0, $y0) = ${formatFrac(a + b * y0 * rootX, rootX)}`",
                    "Bug: Olvidaste dividir entre `2` en la derivada de `\\sqrt{x}`."
                ),
                MathOption(
                    "`C_{x}($x0, $y0) = ${formatFrac(sn, sd)}`",
                    "Bug: Te faltó sumar el término `+ ${b}y` evaluado en `y = $y0`."
                ),
                MathOption(
                    "`C_{x}($x0, $y0) = ${b * x0 + 2 * c * y0}`",
                    "Bug: Ese es el costo marginal respecto a `y`, no respecto a `x`."
                )
            ),
            rng = rng
        )

        val step3 = buildStep(
            prompt = "Paso 3: Interpreta el costo marginal `C_{x}($x0, $y0) = $exactCx`.",
            hint = "Relaciona `\\Delta x = +1` unidad con `\\Delta C` manteniendo `y = $y0` constante.",
            correct = MathOption("Producir 1 unidad extra de `x` con `y = $y0` fijo cuesta `\\approx $exactCx`"),
            distractors = listOf(
                MathOption(
                    "El costo promedio por unidad de `x` es `$exactCx`",
                    "Bug: El costo marginal mide el costo de la siguiente unidad adicional, no el costo promedio."
                ),
                MathOption(
                    "El costo disminuye en `$exactCx` al aumentar `x`",
                    "Bug: Como `C_{x} > 0`, el costo aumenta aproximadamente en `$exactCx`."
                ),
                MathOption(
                    "Válido cuando `y` también aumenta en 1",
                    "Bug: La interpretación marginal asume que `y = $y0` permanece fijo (ceteris paribus)."
                )
            ),
            rng = rng
        )

        return MathExercise(
            id = "gen_econ_sqrt_${UUID.randomUUID()}",
            isClassic = false,
            title = "Aplicación Económica: Costo Marginal con Raíz",
            module = TopicModule.PARTIALS,
            subSkill = SubSkill.ECONOMIC_MARGINALS,
            mainExpression = expr,
            subtitle = "Calcula la variación marginal exacta con radicales.",
            steps = listOf(step1, step2, step3)
        )
    }
}
