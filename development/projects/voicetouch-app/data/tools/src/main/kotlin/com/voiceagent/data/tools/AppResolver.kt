package com.voiceagent.data.tools

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.voiceagent.domain.model.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.math.min

public class AppResolver
@Inject
constructor(
    @ApplicationContext private val ctx: Context,
) {
    private data class Entry(
        val label: String,
        val packageName: String,
        val words: List<String>,
    )

    private var lastLoadedAtMs: Long = 0L
    private var cache: List<Entry> = emptyList()

    public fun resolveByName(
        query: String,
        language: AppLanguage,
    ): String? {
        language.hashCode() // Keep parameter meaningful for future language-specific ranking.
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return null
        resolveKnownApp(normalized)?.let { return it }
        val entries = ensureCache()

        entries.firstOrNull { it.label == normalized }?.let { return it.packageName }
        entries.firstOrNull { it.label.contains(normalized) }?.let { return it.packageName }

        return entries
            .firstOrNull { entry ->
                entry.words.any { word -> levenshteinDistance(word, normalized) <= 2 }
            }?.packageName
    }

    public fun openPackage(pkg: String): Boolean {
        val launchIntent = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        runCatching { launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        return runCatching {
            ctx.startActivity(launchIntent)
            true
        }.getOrElse { false }
    }

    private fun resolveKnownApp(normalized: String): String? {
        val candidates = when (normalized) {
            "clock",
            "часы",
            -> listOf("com.google.android.deskclock", "com.android.deskclock")

            "calendar",
            "календарь",
            "cal",
            -> listOf(
                "com.google.android.calendar",
                "com.samsung.android.calendar",
                "com.android.calendar",
                "com.coloros.calendar",
            )

            else -> return null
        }
        return candidates.firstOrNull { packageName ->
            ctx.packageManager.getLaunchIntentForPackage(packageName) != null
        }
    }

    private fun ensureCache(): List<Entry> {
        val now = System.currentTimeMillis()
        if (now - lastLoadedAtMs <= 60_000 && cache.isNotEmpty()) return cache

        val pm = ctx.packageManager
        val entries =
            pm
                .getInstalledApplications(PackageManager.GET_META_DATA)
                .mapNotNull { appInfo -> appInfo.toEntry(pm) }
        cache = entries
        lastLoadedAtMs = now
        return entries
    }

    private fun ApplicationInfo.toEntry(pm: PackageManager): Entry? {
        val labelText =
            pm
                .getApplicationLabel(this)
                ?.toString()
                ?.trim()
                ?.lowercase() ?: return null
        if (labelText.isEmpty()) return null
        return Entry(
            label = labelText,
            packageName = packageName,
            words = labelText.split(Regex("\\s+")).filter { it.isNotBlank() },
        )
    }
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
