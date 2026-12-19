package com.duyundz.testlogic

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Random

data class TestCase(
    val name: String,
    val history: List<String>,
    val randomValue: Boolean
)

data class TestSummary(
    val passed: Int,
    val total: Int,
    val categories: Map<String, Int>,
    val randomTrue: Int,
    val randomFalse: Int,
    val failures: List<String>
) {
    val ok: Boolean get() = passed == total

    fun summaryText(): String {
        val base = buildString {
            append("RESULT $passed/$total passed\n")
            append("CATEGORIES $categories\n")
            append("RANDOM_BRANCHES {true_53=$randomTrue, false_47=$randomFalse}")
        }
        if (failures.isEmpty()) return base
        return base + "\n" + failures.take(10).joinToString("\n") { "FAIL $it" }
    }
}

object SelfTest {
    fun run(): TestSummary {
        val cases = buildCases()
        val categories = mutableMapOf<String, Int>()
        val failures = mutableListOf<String>()
        var passed = 0
        var randomTrue = 0
        var randomFalse = 0

        for (case in cases) {
            var calls = 0
            val actual = PredictionEngine.predict(case.history) {
                calls++
                case.randomValue
            }
            val (expected, expectedCalls) = oracle(case.history, case.randomValue)
            val category = category(case)
            categories[category] = (categories[category] ?: 0) + 1
            if (expectedCalls == 1) {
                if (case.randomValue) randomTrue++ else randomFalse++
            }

            if (actual == expected && calls == expectedCalls) {
                passed++
            } else {
                failures.add("${case.name}: actual=$actual expected=$expected calls=$calls expectedCalls=$expectedCalls")
            }
        }

        return TestSummary(
            passed = passed,
            total = cases.size,
            categories = categories.toSortedMap(),
            randomTrue = randomTrue,
            randomFalse = randomFalse,
            failures = failures
        )
    }

    private fun oracle(history: List<String>, randomValue: Boolean): Pair<Prediction?, Int> {
        val total = history.size
        if (total < PredictionEngine.MIN_SESSIONS) return null to 0

        val numerator = history.count { it == "L" } * 100
        val first = BigDecimal(numerator)
            .divide(BigDecimal(total), 0, RoundingMode.FLOOR)
            .toInt()
        val expectedCalls = if (first == 50) 1 else 0
        val adjusted = if (first == 50) {
            if (randomValue) 53 else 47
        } else {
            first
        }

        return Prediction(adjusted, 100 - adjusted) to expectedCalls
    }

    private fun category(case: TestCase): String {
        val total = case.history.size
        if (total < PredictionEngine.MIN_SESSIONS) return "short_input"

        val numerator = case.history.count { it == "L" } * 100
        val truncated = numerator / total
        if (truncated != 50) return "non_tie"
        return if (numerator == 50 * total) "exact_tie" else "floored_tie"
    }

    private fun buildCases(): List<TestCase> {
        val cases = mutableListOf<TestCase>()

        fun add(name: String, history: List<String>, randomValue: Boolean = false) {
            cases += TestCase(name, history, randomValue)
        }

        add("empty", emptyList())
        add("short_1", listOf("L"))
        add("short_9", List(9) { "L" })
        add("ten_all_L", List(10) { "L" })
        add("ten_all_H", List(10) { "H" }, true)
        add("ten_exact_tie_true", List(5) { "L" } + List(5) { "H" }, true)
        add("ten_exact_tie_false", List(5) { "L" } + List(5) { "H" }, false)
        add("eleven_near_tie", List(6) { "L" } + List(5) { "H" }, true)
        add("case_sensitive_lowercase_l", List(5) { "L" } + List(5) { "l" }, false)
        add("other_tokens", List(4) { "L" } + List(3) { "H" } + List(3) { "X" }, true)
        add("hundred_exact_tie", List(50) { "L" } + List(50) { "H" }, true)
        add("hundred_one_over", List(51) { "L" } + List(49) { "H" }, false)
        add("hundred_one_under", List(49) { "L" } + List(51) { "H" }, false)
        add("one_hundred_fifty_floor_tie_true", List(76) { "L" } + List(74) { "H" }, true)
        add("one_hundred_fifty_floor_tie_false", List(76) { "L" } + List(74) { "H" }, false)
        add("one_hundred_fifty_exact_tie", List(75) { "L" } + List(75) { "H" }, true)
        add("two_hundred_one_floor_tie", List(102) { "L" } + List(99) { "H" }, false)
        add("two_hundred_one_above_floor", List(103) { "L" } + List(98) { "H" }, true)

        val rng = Random(20260319)
        val lengths = listOf(
            0, 1, 5, 9, 10, 11, 12, 13, 17, 19, 20, 21, 25, 30, 31, 40, 49, 50, 51,
            75, 99, 100, 101, 125, 149, 150, 151, 175, 200, 201, 250
        )
        val otherTokens = listOf("h", "X", "")

        while (cases.size < 80) {
            val index = cases.size
            val total = lengths[rng.nextInt(lengths.size)]
            val mode = index % 6
            val lCount = when (mode) {
                0 -> total / 2
                1 -> maxOf(0, total / 2 - 1)
                2 -> minOf(total, total / 2 + 1)
                3 -> 0
                4 -> total
                else -> rng.nextInt(total + 1)
            }

            val history = MutableList(total) { "H" }
            for (position in 0 until lCount) {
                history[position] = "L"
            }
            for (position in lCount until total) {
                if (rng.nextDouble() < 0.25) {
                    history[position] = otherTokens[rng.nextInt(otherTokens.size)]
                }
            }
            for (position in history.lastIndex downTo 1) {
                val other = rng.nextInt(position + 1)
                val value = history[position]
                history[position] = history[other]
                history[other] = value
            }

            val suffix = index.toString().padStart(2, '0')
            add("generated_${suffix}_n${total}_L${lCount}", history, index % 2 == 1)
        }

        return cases
    }
}
