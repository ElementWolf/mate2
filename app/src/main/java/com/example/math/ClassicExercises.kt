package com.example.math

import kotlin.random.Random

object ClassicExercises {

    val all: List<MathExercise> by lazy {
        listOf(
            // --- DOMINIO (1..4) ---
            MathProblemGenerator.generateForSubSkill(SubSkill.DOMAIN_RADICAL_LOG, Random(101)).copy(
                id = "classic_01",
                isClassic = true,
                classicNumber = 1,
                title = "Parcial #1: Raíz Parabólica + Logaritmo Racional"
            ),
            MathProblemGenerator.generateForSubSkill(SubSkill.DOMAIN_RADICAL_LOG, Random(204)).copy(
                id = "classic_02",
                isClassic = true,
                classicNumber = 2,
                title = "Parcial #2: Disco Cerrado y Semiplano Abierto"
            ),
            MathProblemGenerator.generateForSubSkill(SubSkill.DOMAIN_RATIONAL_ABS, Random(303)).copy(
                id = "classic_03",
                isClassic = true,
                classicNumber = 3,
                title = "Parcial #3: Valor Absoluto + Raíz en Denominador"
            ),
            MathProblemGenerator.generateForSubSkill(SubSkill.DOMAIN_RATIONAL_ABS, Random(408)).copy(
                id = "classic_04",
                isClassic = true,
                classicNumber = 4,
                title = "Parcial #4: Parábola con Circunferencia Excluida"
            ),

            // --- LÍMITES Y CONTINUIDAD (5..8) ---
            MathProblemGenerator.generateForSubSkill(SubSkill.LIMITS_LINEAR_PATH, Random(501)).copy(
                id = "classic_05",
                isClassic = true,
                classicNumber = 5,
                title = "Parcial #5: Haz de Rectas y = mx en (0,0)"
            ),
            MathProblemGenerator.generateForSubSkill(SubSkill.LIMITS_LINEAR_PATH, Random(509)).copy(
                id = "classic_06",
                isClassic = true,
                classicNumber = 6,
                title = "Parcial #6: Choque de Ejes x=0 vs y=0"
            ),
            MathProblemGenerator.generateForSubSkill(SubSkill.LIMITS_LINEAR_PATH, Random(612)).copy(
                id = "classic_07",
                isClassic = true,
                classicNumber = 7,
                title = "Parcial #7: Polo Factorizado en (x² - y²)"
            ),
            MathProblemGenerator.generateForSubSkill(SubSkill.LIMITS_PARABOLIC_PATH, Random(701)).copy(
                id = "classic_08",
                isClassic = true,
                classicNumber = 8,
                title = "Parcial #8: Trampa de Parábola y = mx²"
            ),

            // --- DERIVADAS PARCIALES Y ECONOMÍA (9..12) ---
            MathProblemGenerator.generateForSubSkill(SubSkill.PARTIALS_MIXED_SCHWARZ, Random(801)).copy(
                id = "classic_09",
                isClassic = true,
                classicNumber = 9,
                title = "Parcial #9: Regla de Schwarz en Polinomios"
            ),
            MathProblemGenerator.generateForSubSkill(SubSkill.PARTIALS_MIXED_SCHWARZ, Random(815)).copy(
                id = "classic_10",
                isClassic = true,
                classicNumber = 10,
                title = "Parcial #10: Exponencial Compuesta e^(ay/x)"
            ),
            MathProblemGenerator.generateForSubSkill(SubSkill.ECONOMIC_MARGINALS, Random(902)).copy(
                id = "classic_11",
                isClassic = true,
                classicNumber = 11,
                title = "Parcial #11: Productividad Marginal Capital/Trabajo"
            ),
            MathProblemGenerator.generateForSubSkill(SubSkill.ECONOMIC_MARGINALS, Random(917)).copy(
                id = "classic_12",
                isClassic = true,
                classicNumber = 12,
                title = "Parcial #12: Costo Marginal con Radical"
            )
        )
    }
}
