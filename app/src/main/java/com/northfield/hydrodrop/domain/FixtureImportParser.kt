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
            val isHeader = cleaned.equals("fixture", ignoreCase = true) ||
                cleaned.startsWith("fixture,", ignoreCase = true)
            val pair = if (isHeader) null else extractPair(cleaned)
            if (pair != null) {
                val (fixture, count) = pair
                val clamped = count.coerceIn(1, MAX_SINGLE_COUNT)
                result[fixture] = ((result[fixture] ?: 0) + clamped).coerceAtMost(MAX_SINGLE_COUNT)
                matched++
            }
        }

        return ParseOutcome(
            parsedCounts = result,
            matchedEntries = matched,
            truncated = truncated,
        )
    }

    private fun extractPair(segment: String): Pair<FixtureType, Int>? {
        return parseNameFirst(segment)
            ?: parseCountFirst(segment)
            ?: matchFixture(segment)?.let { it to 1 }
    }

    private fun parseNameFirst(segment: String): Pair<FixtureType, Int>? {
        return nameFirstRegex.find(segment)?.let { match ->
            val fixture = matchFixture(match.groupValues[1].trim())
            val count = match.groupValues[2].toIntOrNull()
            if (fixture != null && count != null) fixture to count else null
        }
    }

    private fun parseCountFirst(segment: String): Pair<FixtureType, Int>? {
        return countFirstRegex.find(segment)?.let { match ->
            val count = match.groupValues[1].toIntOrNull()
            val fixture = matchFixture(match.groupValues[2].trim())
            if (fixture != null && count != null) fixture to count else null
        }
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
