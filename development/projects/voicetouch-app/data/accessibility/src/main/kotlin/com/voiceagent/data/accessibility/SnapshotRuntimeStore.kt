package com.voiceagent.data.accessibility

import android.view.accessibility.AccessibilityNodeInfo
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
public class SnapshotRuntimeStore @Inject constructor() {
    private data class Entry(
        val windowGeneration: Long,
        val nodeMap: Map<Int, AccessibilityNodeInfo>,
    )

    private val entries: ConcurrentHashMap<String, Entry> = ConcurrentHashMap()

    fun put(snapshotId: String, windowGeneration: Long, nodeMap: Map<Int, AccessibilityNodeInfo>) {
        entries[snapshotId] = Entry(windowGeneration = windowGeneration, nodeMap = nodeMap)
    }

    fun getNode(snapshotId: String, id: Int): AccessibilityNodeInfo? = entries[snapshotId]?.nodeMap?.get(id)

    fun getWindowGeneration(snapshotId: String): Long? = entries[snapshotId]?.windowGeneration
}
