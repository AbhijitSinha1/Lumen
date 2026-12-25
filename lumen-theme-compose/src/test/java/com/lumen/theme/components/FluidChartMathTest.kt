package com.lumen.theme.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FluidChartMathTest {
    @Test
    fun resamplesShortSeriesTo24NormalizedVertices() {
        val out = resampleSeries(listOf(10f, 20f))
        assertEquals(FLUID_CHART_VERTICES, out.size)
        assertEquals(0f, out.first(), 1e-4f)
        assertEquals(1f, out.last(), 1e-4f)
        assertEquals(0.5f, out[FLUID_CHART_VERTICES / 2], 0.05f)
    }

    @Test
    fun handlesFlatSeriesWithoutNaN() {
        val out = resampleSeries(listOf(42f, 42f, 42f))
        assertEquals(FLUID_CHART_VERTICES, out.size)
        assertTrue(out.all { !it.isNaN() && it == 0f })
    }

    @Test
    fun returnsEmptyForSinglePoint() {
        assertTrue(resampleSeries(listOf(5f)).isEmpty())
    }
}
