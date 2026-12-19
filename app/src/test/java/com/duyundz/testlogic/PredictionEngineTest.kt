package com.duyundz.testlogic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PredictionEngineTest {
    @Test
    fun `eighty cases match the independent oracle`() {
        val summary = SelfTest.run()

        assertEquals(80, summary.total)
        assertEquals(80, summary.passed)
        assertTrue(summary.failures.joinToString("\n"), summary.ok)
    }

    @Test
    fun `short history returns null`() {
        assertNull(PredictionEngine.predict(List(9) { "L" }) { true })
    }

    @Test
    fun `exact tie uses both random branches`() {
        val history = List(5) { "L" } + List(5) { "H" }

        assertEquals(Prediction(53, 47), PredictionEngine.predict(history) { true })
        assertEquals(Prediction(47, 53), PredictionEngine.predict(history) { false })
    }

    @Test
    fun `floored tie also uses random branch`() {
        val history = List(76) { "L" } + List(74) { "H" }

        assertEquals(Prediction(53, 47), PredictionEngine.predict(history) { true })
        assertEquals(Prediction(47, 53), PredictionEngine.predict(history) { false })
    }
}
