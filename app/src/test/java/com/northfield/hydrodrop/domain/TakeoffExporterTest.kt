package com.northfield.hydrodrop.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TakeoffExporterTest {

    @Test
    fun `csv sanitizer neutralizes formula injection prefixes`() {
        assertEqualsQuotedPrefix("=cmd|'/C calc'!A0")
        assertEqualsQuotedPrefix("+SUM(A1:A2)")
        assertEqualsQuotedPrefix("-1+1")
        assertEqualsQuotedPrefix("@HYPERLINK(\"http://evil\")")
    }

    @Test
    fun `csv export escapes dangerous job names`() {
        val job = HydraulicJobInput(
            name = "=1+1",
            fixtureCounts = mapOf(FixtureType.LAVATORY to 2),
        )
        val result = HydraulicSolver.solve(job)
        val csv = TakeoffExporter.buildCsv(job, result, emptyMap())
        assertTrue(csv.contains("\"'=1+1\""))
        assertFalse(csv.contains(",=1+1,"))
    }

    private fun assertEqualsQuotedPrefix(payload: String) {
        val sanitized = CsvSanitizer.sanitizeCell(payload)
        assertTrue("Expected sanitized cell to start with quote-apostrophe: $sanitized", sanitized.startsWith("\"'"))
    }
}
