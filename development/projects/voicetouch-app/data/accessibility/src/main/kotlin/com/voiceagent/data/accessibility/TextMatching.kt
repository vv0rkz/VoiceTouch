package com.voiceagent.data.accessibility

import kotlin.math.min

public fun matchesText(
    candidate: String,
    query: String,
    exact: Boolean,
): Boolean {
    val normalizedCandidate = candidate.trim().lowercase()
    val normalizedQuery = query.trim().lowercase()
    if (normalizedCandidate.isEmpty() || normalizedQuery.isEmpty()) return false
    if (exact) return normalizedCandidate == normalizedQuery
    if (normalizedCandidate.contains(normalizedQuery)) return true
    return levenshteinDistance(normalizedCandidate, normalizedQuery) <= 2
}

private fun levenshteinDistance(
    first: String,
    second: String,
): Int {
    if (first == second) return 0
    if (first.isEmpty()) return second.length
    if (second.isEmpty()) return first.length

    val previous = IntArray(second.length + 1) { it }
    val current = IntArray(second.length + 1)

    for (i in 1..first.length) {
        current[0] = i
        for (j in 1..second.length) {
            val cost = if (first[i - 1] == second[j - 1]) 0 else 1
            current[j] =
                min(
                    min(current[j - 1] + 1, previous[j] + 1),
                    previous[j - 1] + cost,
                )
        }
        current.copyInto(previous)
    }
    return previous[second.length]
}
