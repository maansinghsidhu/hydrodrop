package com.northfield.hydrodrop.domain

object FixtureImportParser {

    const val MAX_IMPORT_CHARS = 32_768
    const val MAX_IMPORT_LINES = 250
    private const val MAX_SINGLE_COUNT = 500

    private val countFirstRegex = Regex("""(\d+)\s*[xX*]?\s+([A-Za-z][A-Za-z\s/_-]+)""")
    private val nameFirstRegex = Regex("""([A-Za-z][A-Za-z\s/_-]+?)\s*[:=,xX*]\s*(\d+)""")

    data class ParseOutcome(
        val parsedCounts: Map<FixtureType, Int>,
        val matchedEntries: Int,
        val truncated: Boolean,
    )

    fun parse(rawText: String): ParseOutcome {
        val truncated = rawText.length > MAX_IMPORT_CHARS
        val boundedText = if (truncated) rawText.take(MAX_IMPORT_CHARS) else rawText
        val segments = boundedText
            .split('\n', ';')
            .flatMap { line ->
                // Split CSV rows only when a row isn't a single "Fixture,Count" pair
                val commas = line.count { it == ',' }
                if (commas > 1) line.split(',') else listOf(line)
            }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(MAX_IMPORT_LINES)

        val result = mutableMapOf<FixtureType, Int>()
        var matched = 0

        for (segment in segments) {
            val cleaned = segment.trimStart('\'', '"').trimEnd('"').trim()
            if (cleaned.equals("fixture", ignoreCase = true) || cleaned.startsWith("fixture,", ignoreCase = true)) {
                continue
            }
            val match = extractPair(cleaned) ?: continue
            val (fixture, count) = match
            val clamped = count.coerceIn(1, MAX_SINGLE_COUNT)
            result[fixture] = ((result[fixture] ?: 0) + clamped).coerceAtMost(MAX_SINGLE_COUNT)
            matched++
        }

        return ParseOutcome(
            parsedCounts = result,
            matchedEntries = matched,
            truncated = truncated,
        )
    }

    private fun extractPair(segment: String): Pair<FixtureType, Int>? {
        val nameFirst = nameFirstRegex.find(segment)
        if (nameFirst != null) {
            val namePart = nameFirst.groupValues[1].trim()
            val count = nameFirst.groupValues[2].toIntOrNull()
            val fixture = matchFixture(namePart)
            if (fixture != null && count != null) {
                return fixture to count
            }
        }
        val countFirst = countFirstRegex.find(segment)
        if (countFirst != null) {
            val count = countFirst.groupValues[1].toIntOrNull()
            val namePart = countFirst.groupValues[2].trim()
            val fixture = matchFixture(namePart)
            if (fixture != null && count != null) {
                return fixture to count
            }
        }
        val exactOnly = matchFixture(segment)
        return exactOnly?.let { it to 1 }
    }

    private fun matchFixture(rawName: String): FixtureType? {
        val normalized = rawName.lowercase()
            .replace('_', ' ')
            .replace('-', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
        FixtureType.entries.forEach { type ->
            if (type.name.lowercase().replace('_', ' ') == normalized) return type
        }
        return FixtureType.entries.firstOrNull { type ->
            type.importAliases.any { alias -> normalized.contains(alias) }
        }
    }
}
