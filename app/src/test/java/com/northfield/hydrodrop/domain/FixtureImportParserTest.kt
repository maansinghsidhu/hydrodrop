package com.northfield.hydrodrop.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FixtureImportParserTest {

    @Test
    fun `parses mixed text notes and csv fixture rows accurately`() {
        val raw = """
            Fixture,Count
            Lavatory x3
            Water Closet: 2
            2x Shower
            Kitchen Sink = 1
            Hose Bibb,2
        """.trimIndent()
        val outcome = FixtureImportParser.parse(raw)
        assertEquals(3, outcome.parsedCounts[FixtureType.LAVATORY])
        assertEquals(2, outcome.parsedCounts[FixtureType.WC_TANK])
        assertEquals(2, outcome.parsedCounts[FixtureType.SHOWER])
        assertEquals(1, outcome.parsedCounts[FixtureType.KITCHEN_SINK])
        assertEquals(2, outcome.parsedCounts[FixtureType.HOSE_BIBB])
        assertFalse(outcome.truncated)
    }

    @Test
    fun `truncates oversized imports safely within bounds`() {
        val huge = "Lavatory x1\n".repeat(4000)
        val outcome = FixtureImportParser.parse(huge)
        assertTrue(outcome.truncated)
        assertTrue(outcome.matchedEntries <= FixtureImportParser.MAX_IMPORT_LINES)
    }
}
