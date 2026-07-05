package com.voiceagent.data.tools

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.google.common.truth.Truth.assertThat
import com.voiceagent.domain.model.AppLanguage
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AppResolverTest {
    private val context: Context = mockk(relaxed = true)
    private val packageManager: PackageManager = mockk(relaxed = true)
    private lateinit var resolver: AppResolver

    @BeforeEach
    fun setUp() {
        every { context.packageManager } returns packageManager
        resolver = AppResolver(context)
    }

    @Test
    fun `resolveByName exact label match`() {
        prepareApps(mapOf("Google Maps" to "com.maps.app", "Camera" to "com.camera"))

        val resolved = resolver.resolveByName("google maps", AppLanguage.En)

        assertThat(resolved).isEqualTo("com.maps.app")
    }

    @Test
    fun `resolveByName contains match`() {
        prepareApps(mapOf("Samsung Gallery" to "com.gallery"))

        val resolved = resolver.resolveByName("gallery", AppLanguage.En)

        assertThat(resolved).isEqualTo("com.gallery")
    }

    @Test
    fun `resolveByName levenshtein match`() {
        prepareApps(mapOf("Calculator" to "com.calc"))

        val resolved = resolver.resolveByName("calclator", AppLanguage.En)

        assertThat(resolved).isEqualTo("com.calc")
    }

    @Test
    fun `openPackage launches new task intent`() {
        val launchIntent = Intent("android.intent.action.MAIN")
        every { packageManager.getLaunchIntentForPackage("com.maps.app") } returns launchIntent
        every { context.startActivity(any()) } just runs

        val opened = resolver.openPackage("com.maps.app")

        assertThat(opened).isTrue()
        verify(exactly = 1) { context.startActivity(launchIntent) }
    }

    private fun prepareApps(labelToPackage: Map<String, String>) {
        val apps =
            labelToPackage.entries.map { (label, pkg) ->
                ApplicationInfo().apply { packageName = pkg } to label
            }
        every { packageManager.getInstalledApplications(any<Int>()) } returns apps.map { it.first }
        apps.forEach { (appInfo, label) ->
            every { packageManager.getApplicationLabel(appInfo) } returns label
        }
    }
}
