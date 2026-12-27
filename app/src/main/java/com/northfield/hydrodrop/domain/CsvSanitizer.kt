package com.northfield.hydrodrop.domain

object CsvSanitizer {
    private val dangerousPrefixes = charArrayOf('=', '+', '-', '@', '\t', '\r')

    /**
     * Neutralizes spreadsheet formula injection (CWE-1236) and wraps cells containing
     * commas, quotes, or newlines in RFC-4180 quotes.
     */
    fun sanitizeCell(raw: String): String {
        val trimmed = raw.replace("\n", " ").replace("\r", " ")
        val neutralized = if (trimmed.isNotEmpty() && trimmed[0] in dangerousPrefixes) {
            "'$trimmed"
        } else {
            trimmed
        }
        val escaped = neutralized.replace("\"", "\"\"")
        return if (escaped.contains(',') || escaped.contains('"') || escaped.startsWith("'")) {
            "\"$escaped\""
        } else {
            escaped
        }
    }
}
