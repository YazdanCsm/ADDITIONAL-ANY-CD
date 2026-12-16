package com.additionalany.app.util

/** Steam returns the "minimum requirements" field as a raw HTML blob. This
 * does a best-effort strip down to plain text good enough to show in a
 * details sheet; it is not a full HTML parser. */
fun stripHtml(input: String): String =
    input
        .replace(Regex("<[^>]*>"), " ")
        .replace("&amp;", "&")
        .replace("&nbsp;", " ")
        .replace(Regex("\\s+"), " ")
        .trim()
