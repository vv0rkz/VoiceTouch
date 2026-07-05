package com.voiceagent.data.accessibility

import com.voiceagent.domain.model.ScreenState
import com.voiceagent.domain.model.ScreenSnapshot
import com.voiceagent.domain.port.ScreenStateProvider
import kotlinx.coroutines.delay
import timber.log.Timber
import javax.inject.Inject

public class AccessibilityScreenStateProvider
@Inject
constructor(
    private val snapshotStore: SnapshotRuntimeStore,
) : ScreenStateProvider {
    private val serializer: ScreenSerializer = ScreenSerializer()
    private var lastNonEmptySnapshot: ScreenSnapshot? = null

    override suspend fun currentSnapshot(): ScreenSnapshot {
        val service = VoiceAgentAccessibilityService.instance ?: return fallbackSnapshot("service_unavailable")
        var root = service.currentRootNode()
        repeat(5) {
            if (root != null) return@repeat
            delay(80)
            root = service.currentRootNode()
        }
        val activeRoot = root ?: return fallbackSnapshot("root_unavailable")

        val serialized = serializer.snapshot(
            root = activeRoot,
            appPackage = activeRoot.packageName?.toString().orEmpty(),
            activityName = activeRoot.className?.toString(),
            windowGeneration = service.currentWindowGeneration(),
        )
        snapshotStore.put(
            snapshotId = serialized.snapshot.screenId,
            windowGeneration = serialized.snapshot.windowGeneration,
            nodeMap = serialized.nodeMap,
        )
        if (serialized.snapshot.elements.isNotEmpty()) {
            lastNonEmptySnapshot = serialized.snapshot
        } else {
            Timber.tag(TAG).w(
                "Snapshot is empty package=%s activity=%s windowGen=%d",
                serialized.snapshot.appPackage,
                serialized.snapshot.activityName ?: "unknown",
                serialized.snapshot.windowGeneration,
            )
        }
        return serialized.snapshot
    }

    @Deprecated("Use currentSnapshot()")
    override suspend fun currentState(): ScreenState = VoiceAgentAccessibilityService.instance?.latestScreenState()
        ?: ScreenState("", null, emptyList(), null)

    private fun fallbackSnapshot(reason: String): ScreenSnapshot {
        lastNonEmptySnapshot?.let {
            Timber.tag(TAG).w("Using cached snapshot fallback reason=%s screenId=%s", reason, it.screenId)
            return it
        }
        Timber.tag(TAG).w("Returning unavailable snapshot reason=%s", reason)
        return ScreenSnapshot(
            screenId = "unavailable",
            timestamp = System.currentTimeMillis(),
            windowGeneration = 0L,
            appPackage = "",
            activityName = null,
            elements = emptyList(),
            truncated = false,
            totalVisible = 0,
        )
    }

    private companion object {
        const val TAG = "ScreenStateProvider"
    }
}
