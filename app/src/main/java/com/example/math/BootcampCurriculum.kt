package com.example.math

data class BootcampOption(
    val text: String,
    val feedback: String
)

data class BootcampCard(
    val id: String,
    val title: String,
    val explanation: String,
    val formulaLatex: String,
    val frozenVariableLabel: String? = null,
    val challengePrompt: String,
    val options: List<BootcampOption>,
    val correctIndex: Int
)

data class BootcampRoute(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val targetModule: TopicModule,
    val cards: List<BootcampCard>
)

object BootcampCurriculum {

    val routes: List<BootcampRoute> = listOf(
        // =====================================================================
        // RUTA 1 — Dominio desde cero (3 filtros)
        // =====================================================================
        BootcampRoute(
            id = "bootcamp_domain",
            number = 1,
            title = "Dominio desde cero (3 filtros)",
            subtitle = "Raíz par, logaritmo y denominador sin memorizar de más.",
            targetModule = TopicModule.DOMAIN,
            cards = listOf(
                BootcampCard(
                    id = "dom_1",
                    title = "¿Qué es el dominio en R²?",
                    explanation = "Son todos los pares `(x, y)` donde la fórmula da un número real válido sin romperse.",
                    formulaLatex = "Dom(f) = \\{(x, y) \\in \\mathbb{R}^{2} : f(x, y) \\in \\mathbb{R}\\}",
                    challengePrompt = "Mini-reto: ¿Qué buscamos al calcular el dominio?",
                    options = listOf(
                        BootcampOption(
                            "Los puntos `(x, y)` válidos donde no hay error matemático",
                            "¡Exacto! Solo excluimos lo que rompe raíces, logaritmos o divisiones."
                        ),
                        BootcampOption(
                            "La pendiente de la superficie en el origen",
                            "Eso corresponde a derivadas parciales, no al dominio."
                        )
                    ),
                    correctIndex = 0
                ),
                BootcampCard(
                    id = "dom_2",
                    title = "Filtro 1: Raíz cuadrada (arriba vs abajo)",
                    explanation = "Dentro de la raíz no puede haber negativos: exige `≥ 0` arriba (sólido) y `> 0` abajo (punteado).",
                    formulaLatex = "\\sqrt{A} \\implies A \\ge 0 \\quad|\\quad \\frac{1}{\\sqrt{A}} \\implies A > 0",
                    challengePrompt = "Mini-reto: En `f(x, y) = \\frac{1}{\\sqrt{9 - x^{2} - y^{2}}}`, la condición es:",
                    options = listOf(
                        BootcampOption(
                            "`9 - x^{2} - y^{2} \\ge 0`",
                            "Cuidado: la raíz está dividiendo, así que no puede valer `0`."
                        ),
                        BootcampOption(
                            "`9 - x^{2} - y^{2} > 0`",
                            "¡Perfecto! Al ir en el denominador es estrictamente `> 0` (borde punteado)."
                        )
                    ),
                    correctIndex = 1
                ),
                BootcampCard(
                    id = "dom_3",
                    title = "Filtro 2: Logaritmos (siempre > 0)",
                    explanation = "El argumento de `\\ln(...)` jamás acepta `0` ni negativos: su frontera siempre va punteada.",
                    formulaLatex = "\\ln(A) \\implies A > 0",
                    challengePrompt = "Mini-reto: Para `\\ln(y - x + 2)`, la recta frontera `y = x - 2` se dibuja:",
                    options = listOf(
                        BootcampOption(
                            "Punteada (no pertenece al dominio)",
                            "¡Correcto! Porque `\\ln(0)` no existe."
                        ),
                        BootcampOption(
                            "Sólida (sí pertenece al dominio)",
                            "Falso: si `y = x - 2` te queda `\\ln(0)`, que es indefinido."
                        )
                    ),
                    correctIndex = 0
                ),
                BootcampCard(
                    id = "dom_4",
                    title = "Filtro 3: Denominadores (≠ 0)",
                    explanation = "Dividir entre cero rompe cualquier fracción: exige siempre que el denominador sea `≠ 0`.",
                    formulaLatex = "\\frac{P(x, y)}{Q(x, y)} \\implies Q(x, y) \\neq 0",
                    challengePrompt = "Mini-reto: En `f(x, y) = \\frac{x + y}{x^{2} + y^{2} - 4}`, ¿qué ocurre en `x^{2} + y^{2} = 4`?",
                    options = listOf(
                        BootcampOption(
                            "Debe ser positivo: `x^{2} + y^{2} > 4`",
                            "No hay raíz ni logaritmo abajo: los negativos sí valen, solo quitamos el `0`."
                        ),
                        BootcampOption(
                            "Solo se excluye la circunferencia `x^{2} + y^{2} = 4`",
                            "¡Así es! Exigir `Q \\neq 0` solo quita la curva donde vale cero."
                        )
                    ),
                    correctIndex = 1
                ),
                BootcampCard(
                    id = "dom_5",
                    title = "Reto final: Combina los filtros",
                    explanation = "Aplica la raíz en el numerador y el logaritmo al mismo tiempo.",
                    formulaLatex = "f(x, y) = \\sqrt{y - x^{2}} + \\ln(x + 1)",
                    challengePrompt = "Elige el sistema correcto de restricciones para esta función:",
                    options = listOf(
                        BootcampOption(
                            "`y - x^{2} \\ge 0 \\;\\land\\; x + 1 > 0`",
                            "¡Dominado! Raíz arriba `≥ 0` y logaritmo estricto `> 0`."
                        ),
                        BootcampOption(
                            "`y - x^{2} > 0 \\;\\land\\; x + 1 \\ge 0`",
                            "Invertiste los signos: la raíz admite `0` y el `\\ln` no."
                        ),
                        BootcampOption(
                            "`y - x^{2} \\ge 0 \\;\\land\\; x + 1 \\neq 0`",
                            "El logaritmo no admite negativos; exige `> 0`, no solo `≠ 0`."
                        )
                    ),
                    correctIndex = 0
                )
            )
        ),

        // =====================================================================
        // RUTA 2 — Límites y continuidad en (0,0) desde cero
        // =====================================================================
        BootcampRoute(
            id = "bootcamp_limits",
            number = 2,
            title = "Límites y continuidad en (0,0)",
            subtitle = "Cómo atacar 0/0 paso a paso sin caer en trampas.",
            targetModule = TopicModule.LIMITS,
            cards = listOf(
                BootcampCard(
                    id = "lim_1",
                    title = "Paso 1: Evaluar directo en (0,0)",
                    explanation = "Sustituye `x = 0` e `y = 0`; si aparece `0/0` es indeterminado y toca probar caminos.",
                    formulaLatex = "\\lim_{(x,y)\\to(0,0)} \\frac{x^{2} - y^{2}}{x^{2} + y^{2}} \\longrightarrow \\frac{0}{0}",
                    challengePrompt = "Mini-reto: Si al evaluar en `(0, 0)` te da `0/0`, ¿qué significa?",
                    options = listOf(
                        BootcampOption(
                            "El límite vale `0` automáticamente",
                            "Error clásico: `0/0` puede valer cualquier número o no existir."
                        ),
                        BootcampOption(
                            "Indeterminado: toca probar trayectorias",
                            "¡Exacto! `0/0` es la señal de salida para probar caminos."
                        )
                    ),
                    correctIndex = 1
                ),
                BootcampCard(
                    id = "lim_2",
                    title = "Paso 2: Probar los ejes y = 0 y x = 0",
                    explanation = "Evalúa primero `y = 0` y luego `x = 0`. Si dan números distintos, el límite no existe.",
                    formulaLatex = "y = 0 \\implies 1 \\quad|\\quad x = 0 \\implies -1 \\implies \\nexists L",
                    challengePrompt = "Mini-reto: Si por `y = 0` da `3` y por `x = 0` da `-2`, ¿cuál es la conclusión?",
                    options = listOf(
                        BootcampOption(
                            "`\\nexists` el límite en `(0, 0)`",
                            "¡Correcto! Basta con dos caminos distintos para probar que no existe."
                        ),
                        BootcampOption(
                            "El límite es el promedio `1/2`",
                            "Nunca se promedian caminos; el límite debe ser único."
                        )
                    ),
                    correctIndex = 0
                ),
                BootcampCard(
                    id = "lim_3",
                    title = "Paso 3: Familia de rectas y = mx",
                    explanation = "Si los ejes coinciden, sustituye `y = mx`. Si el resultado depende de `m`, no existe.",
                    formulaLatex = "\\frac{x(x - 2y)}{x^{2} + y^{2}} \\xrightarrow{y = mx} \\frac{1 - 2m}{1 + m^{2}}",
                    challengePrompt = "Mini-reto: Si con `y = mx` obtienes `\\frac{2m}{1 + m^{2}}`, entonces:",
                    options = listOf(
                        BootcampOption(
                            "El límite existe y vale `2`",
                            "Si cambia según la pendiente `m`, no hay un único valor."
                        ),
                        BootcampOption(
                            "`\\nexists` el límite porque depende de `m`",
                            "¡Bien visto! Al cambiar `m` cambia el resultado."
                        )
                    ),
                    correctIndex = 1
                ),
                BootcampCard(
                    id = "lim_4",
                    title = "Paso 4: Trampa parabólica y = mx²",
                    explanation = "Si todas las rectas `y = mx` dan `0`, iguala potencias del denominador con `y = mx^{2}`.",
                    formulaLatex = "\\frac{x^{2}y}{x^{4} + y^{2}} \\xrightarrow{y = mx^{2}} \\frac{m}{1 + m^{2}} \\implies \\nexists L",
                    challengePrompt = "Mini-reto: Todas las rectas `y = mx` dieron `0` en `\\frac{x^{2}y}{x^{4} + y^{2}}`. ¿Qué haces?",
                    options = listOf(
                        BootcampOption(
                            "Probar la parábola `y = mx^{2}`",
                            "¡Clave de examen! Igualar `x^{4}` con `y^{2} = (mx^{2})^{2}` destapa la trampa."
                        ),
                        BootcampOption(
                            "Concluir directo que `L = 0`",
                            "¡Trampa! Las rectas nunca garantizan que una curva dé lo mismo."
                        )
                    ),
                    correctIndex = 0
                ),
                BootcampCard(
                    id = "lim_5",
                    title = "Continuidad y decisión rápida",
                    explanation = "Si dos caminos chocan, el límite no existe y la función es discontinua en `(0, 0)`.",
                    formulaLatex = "\\lim_{(x,y)\\to(0,0)} \\frac{x(x - 3y)}{x^{2} + y^{2}} \\longrightarrow \\frac{0}{0}",
                    challengePrompt = "Ante esta indeterminación `0/0`, ¿cuál es el siguiente paso óptimo?",
                    options = listOf(
                        BootcampOption(
                            "Probar `y = 0` y la familia `y = mx`",
                            "¡Perfecto! El grado es 2 arriba y abajo, así que `y = mx` lo resuelve al instante."
                        ),
                        BootcampOption(
                            "Simplificar `x^{2}` arriba y abajo directamente",
                            "Prohibido cancelar sumandos de `x^{2} + y^{2}` sin factorizar."
                        ),
                        BootcampOption(
                            "Concluir que es continua en `(0, 0)`",
                            "Ni siquiera está definida en `(0, 0)` y primero hay que hallar el límite."
                        )
                    ),
                    correctIndex = 0
                )
            )
        ),

        // =====================================================================
        // RUTA 3 — Derivadas parciales desde cero ("congelar variables")
        // =====================================================================
        BootcampRoute(
            id = "bootcamp_partials",
            number = 3,
            title = "Derivadas parciales: Congelar",
            subtitle = "Deriva una variable tratando la otra como un número fijo.",
            targetModule = TopicModule.PARTIALS,
            cards = listOf(
                BootcampCard(
                    id = "part_1",
                    title = "La regla de oro: Congelar",
                    explanation = "Al calcular `f_{x}`, la variable `\\freeze{y}` se congela en azul hielo como una constante.",
                    formulaLatex = "f(x, \\freeze{y}) = x^{3} \\cdot \\freeze{y}^{2} \\implies f_{x} = 3x^{2} \\cdot \\freeze{y}^{2}",
                    frozenVariableLabel = "CONGELADA: y = constante",
                    challengePrompt = "Mini-reto: Si te piden `f_{y}`, ¿qué variable congelas como constante?",
                    options = listOf(
                        BootcampOption(
                            "Congelas `\\freeze{x}` y derivas solo `y`",
                            "¡Exacto! La variable que no está en el subíndice se congela."
                        ),
                        BootcampOption(
                            "Congelas `\\freeze{y}` y derivas `x`",
                            "Al revés: el subíndice indica la variable activa que sí derivas."
                        )
                    ),
                    correctIndex = 0
                ),
                BootcampCard(
                    id = "part_2",
                    title = "Potencias y constantes solas",
                    explanation = "Baja el exponente de la variable activa; un término hecho solo de `\\freeze{y}` da `0`.",
                    formulaLatex = "f(x, \\freeze{y}) = 4x^{3} + 5\\freeze{y}^{2} \\implies f_{x} = 12x^{2} + 0",
                    frozenVariableLabel = "CONGELADA: y = constante",
                    challengePrompt = "Mini-reto: En `f(x, y) = 2x^{3} + 7y^{4}`, ¿cuánto vale `f_{x}`?",
                    options = listOf(
                        BootcampOption(
                            "`6x^{2} + 28\\freeze{y}^{3}`",
                            "`7y^{4}` no tiene ninguna `x`: al congelar `\\freeze{y}`, su derivada vale `0`."
                        ),
                        BootcampOption(
                            "`6x^{2}`",
                            "¡Perfecto! `2 \\cdot 3x^{2} = 6x^{2}` y la constante `7\\freeze{y}^{4}` desaparece."
                        )
                    ),
                    correctIndex = 1
                ),
                BootcampCard(
                    id = "part_3",
                    title = "Exponencial y logaritmo",
                    explanation = "En `e^{u}` repites `e^{u}` por `u_{x}`; en `\\ln(u)` divides `u_{x}` entre `u`.",
                    formulaLatex = "(e^{u})_{x} = u_{x} \\cdot e^{u} \\quad|\\quad (\\ln u)_{x} = \\frac{u_{x}}{u}",
                    frozenVariableLabel = "CONGELADA: y = constante",
                    challengePrompt = "Mini-reto: Si `f(x, y) = e^{3x\\freeze{y}}`, ¿cuál es `f_{x}`?",
                    options = listOf(
                        BootcampOption(
                            "`3\\freeze{y} \\cdot e^{3x\\freeze{y}}`",
                            "¡Impecable! La derivada de `3\\freeze{y} \\cdot x` respecto a `x` es `3\\freeze{y}`."
                        ),
                        BootcampOption(
                            "`3x \\cdot e^{3x\\freeze{y}}`",
                            "Cuidado: al derivar `3x\\freeze{y}` respecto a `x`, la `x` desaparece y queda `3\\freeze{y}`."
                        )
                    ),
                    correctIndex = 0
                ),
                BootcampCard(
                    id = "part_4",
                    title = "Producto y Regla de Schwarz",
                    explanation = "Si `x` está en dos factores, usa `(A \\cdot B)' = A'B + AB'`. Además `f_{xy} = f_{yx}`.",
                    formulaLatex = "f(x, \\freeze{y}) = x \\cdot e^{2x + \\freeze{y}} \\implies f_{x} = e^{2x + \\freeze{y}} + 2x \\cdot e^{2x + \\freeze{y}}",
                    frozenVariableLabel = "SCHWARZ: fₓᵧ = fᵧₓ",
                    challengePrompt = "Mini-reto: En funciones derivables suaves, las mixtas cumplen:",
                    options = listOf(
                        BootcampOption(
                            "`f_{xy} = -f_{yx}`",
                            "No cambia de signo; el orden de derivación no altera el resultado."
                        ),
                        BootcampOption(
                            "`f_{xy} = f_{yx}`",
                            "¡Exacto! Puedes derivar en el orden más cómodo y debe dar igual."
                        )
                    ),
                    correctIndex = 1
                ),
                BootcampCard(
                    id = "part_5",
                    title = "Reto final: Congela y deriva",
                    explanation = "Congela la `\\freeze{y}` en azul hielo y deriva respecto a `x`.",
                    formulaLatex = "f(x, \\freeze{y}) = 3x^{2}\\freeze{y} + \\ln(x + \\freeze{y}^{2})",
                    frozenVariableLabel = "CONGELADA: y = constante",
                    challengePrompt = "¿Cuál es la derivada parcial `f_{x}(x, y)`?",
                    options = listOf(
                        BootcampOption(
                            "`6x\\freeze{y} + \\frac{1}{x + \\freeze{y}^{2}}`",
                            "¡Maestro de las parciales! Congelaste `\\freeze{y}` en `3x^{2}\\freeze{y}` y en `\\ln(x + \\freeze{y}^{2})`."
                        ),
                        BootcampOption(
                            "`6x\\freeze{y} + \\frac{2\\freeze{y}}{x + \\freeze{y}^{2}}`",
                            "La derivada interna de `(x + \\freeze{y}^{2})` respecto a `x` es `1`, no `2\\freeze{y}`."
                        ),
                        BootcampOption(
                            "`3x^{2} + \\frac{1}{x + \\freeze{y}^{2}}`",
                            "En el primer término derivaste respecto a `y` en vez de `x`."
                        )
                    ),
                    correctIndex = 0
                )
            )
        )
    )
}
