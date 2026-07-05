package com.voiceagent.data.accessibility

import android.view.accessibility.AccessibilityNodeInfo
import com.voiceagent.domain.model.ElementAction
import com.voiceagent.domain.model.ElementState
import com.voiceagent.domain.model.ElementType
import com.voiceagent.domain.model.Rect
import com.voiceagent.domain.model.ScreenElement
import com.voiceagent.domain.model.ScreenSnapshot
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import android.graphics.Rect as AndroidRect

internal class ScreenSerializer(
    private val maxElements: Int = 40,
    private val labelMaxLen: Int = 80,
) {
    private data class NodeRef(
        val node: AccessibilityNodeInfo,
        val parent: NodeRef?,
        val depth: Int,
    )

    internal data class SerializedSnapshot(
        val snapshot: ScreenSnapshot,
        val nodeMap: Map<Int, AccessibilityNodeInfo>,
    )

    fun snapshot(
        root: AccessibilityNodeInfo,
        appPackage: String,
        activityName: String?,
        windowGeneration: Long,
    ): SerializedSnapshot {
        val allNodes = traverse(root)
        val filtered = allNodes.filter { shouldKeep(it) }
        val deduped = dedupe(filtered)
        val sorted = deduped.sortedWith(compareBy<NodeRef> { it.bounds().top }.thenBy { it.bounds().left })
        val truncated = sorted.size > maxElements
        val kept = sorted.take(maxElements)

        val elementPairs = kept.mapIndexed { index, ref ->
            val id = index + 1
            val element = ScreenElement(
                id = id,
                type = resolveType(ref.node),
                label = extractLabel(ref).take(labelMaxLen),
                actions = computeActions(ref.node, resolveType(ref.node)),
                state = ElementState(
                    focused = ref.node.isFocused,
                    checked = ref.node.isCheckable.takeIf { it }?.let { ref.node.isChecked },
                    empty = ref.node.isEditable.takeIf { it }?.let { ref.node.text.isNullOrBlank() },
                    enabled = ref.node.isEnabled,
                ),
                bounds = ref.bounds().toDomain(),
            )
            id to (element to ref.node)
        }

        val elements = elementPairs.map { it.second.first }
        val nodeMap = elementPairs.associate { it.first to it.second.second }
        return SerializedSnapshot(
            snapshot = ScreenSnapshot(
                screenId = UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                windowGeneration = windowGeneration,
                appPackage = appPackage,
                activityName = activityName,
                elements = elements,
                truncated = truncated,
                totalVisible = filtered.size,
            ),
            nodeMap = nodeMap,
        )
    }

    private fun traverse(root: AccessibilityNodeInfo): List<NodeRef> {
        val out = mutableListOf<NodeRef>()
        val queue = ArrayDeque<NodeRef>()
        queue += NodeRef(root, parent = null, depth = 0)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current.depth > 50) continue
            out += current
            repeat(current.node.childCount) { i ->
                current.node.getChild(i)?.let { queue += NodeRef(it, parent = current, depth = current.depth + 1) }
            }
        }
        return out
    }

    private fun shouldKeep(ref: NodeRef): Boolean {
        if (!ref.node.isVisibleToUser) return false
        val bounds = ref.bounds()
        if (bounds.width() <= 0 || bounds.height() <= 0) return false
        val actionable = ref.node.isClickable || ref.node.isLongClickable || ref.node.isEditable || ref.node.isScrollable
        if (actionable) return true
        val hasLabel = !ref.node.text.isNullOrBlank() || !ref.node.contentDescription.isNullOrBlank()
        if (!hasLabel) return false
        var parent = ref.parent
        var levels = 0
        while (parent != null && levels < 2) {
            if (parent.node.isClickable) return true
            parent = parent.parent
            levels++
        }
        return false
    }

    private fun resolveType(node: AccessibilityNodeInfo): ElementType {
        val className = node.className?.toString().orEmpty()
        return when {
            className.contains("Button", ignoreCase = true) -> ElementType.BUTTON
            className.contains("EditText", ignoreCase = true) || className.contains("TextInputEditText", ignoreCase = true) -> ElementType.EDIT_TEXT
            className.contains("ImageView", ignoreCase = true) && node.isClickable -> ElementType.IMAGE
            className.contains("CheckBox", ignoreCase = true) -> ElementType.CHECK_BOX
            className.contains("Switch", ignoreCase = true) -> ElementType.SWITCH
            className.contains("RadioButton", ignoreCase = true) -> ElementType.RADIO_BUTTON
            className.contains("Spinner", ignoreCase = true) || className.contains("AutoCompleteTextView", ignoreCase = true) -> ElementType.DROPDOWN
            className.contains("RecyclerView", ignoreCase = true) ||
                className.contains("ListView", ignoreCase = true) ||
                className.contains("ScrollView", ignoreCase = true) ||
                className.contains("NestedScrollView", ignoreCase = true) -> ElementType.SCROLLABLE
            className.contains("TextView", ignoreCase = true) && !node.isClickable && !node.text.isNullOrBlank() -> ElementType.TEXT
            node.isClickable -> ElementType.VIEW
            else -> ElementType.VIEW
        }
    }

    private fun extractLabel(ref: NodeRef): String {
        val node = ref.node
        val text = node.text?.toString()?.trim().orEmpty()
        if (text.isNotBlank()) return text
        val contentDescription = node.contentDescription?.toString()?.trim().orEmpty()
        if (contentDescription.isNotBlank()) return contentDescription
        val childText = descendantText(node, 2)
        if (!childText.isNullOrBlank()) return childText
        val resource = node.viewIdResourceName?.substringAfter('/')?.replace('_', ' ').orEmpty()
        if (resource.isNotBlank()) return resource
        return resolveType(node).name.lowercase(Locale.ROOT)
    }

    private fun descendantText(node: AccessibilityNodeInfo, maxDepth: Int): String? {
        val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        queue += node to 0
        while (queue.isNotEmpty()) {
            val (current, depth) = queue.removeFirst()
            if (depth > maxDepth) continue
            val className = current.className?.toString().orEmpty()
            if (className.contains("TextView", ignoreCase = true)) {
                val text = current.text?.toString()?.trim()
                if (!text.isNullOrBlank()) return text
            }
            repeat(current.childCount) { i -> current.getChild(i)?.let { queue += it to depth + 1 } }
        }
        return null
    }

    private fun computeActions(node: AccessibilityNodeInfo, type: ElementType): Set<ElementAction> = buildSet {
        if (node.isClickable) add(ElementAction.TAP)
        if (node.isLongClickable) add(ElementAction.LONG_PRESS)
        if (node.isEditable) add(ElementAction.INPUT)
        if (node.isScrollable) add(ElementAction.SCROLL)
        if (type == ElementType.DROPDOWN) add(ElementAction.SELECT)
    }

    private fun dedupe(nodes: List<NodeRef>): List<NodeRef> {
        val kept = mutableListOf<NodeRef>()
        for (candidate in nodes) {
            val candidateBounds = candidate.bounds()
            val candidateLabel = extractLabel(candidate).trim().lowercase(Locale.ROOT)
            val existingIdx = kept.indexOfFirst { existing ->
                val existingLabel = extractLabel(existing).trim().lowercase(Locale.ROOT)
                candidateLabel == existingLabel && overlapRatio(candidateBounds, existing.bounds()) > 0.8f
            }
            if (existingIdx < 0) {
                kept += candidate
            } else {
                val existing = kept[existingIdx]
                val candidateScore = computeActions(candidate.node, resolveType(candidate.node)).size
                val existingScore = computeActions(existing.node, resolveType(existing.node)).size
                val replace = candidateScore > existingScore || (candidateScore == existingScore && isAncestor(candidate, existing))
                if (replace) kept[existingIdx] = candidate
            }
        }
        return kept
    }

    private fun isAncestor(a: NodeRef, b: NodeRef): Boolean {
        var current = b.parent
        while (current != null) {
            if (current.node == a.node) return true
            current = current.parent
        }
        return false
    }

    private fun overlapRatio(a: AndroidRect, b: AndroidRect): Float {
        val interLeft = max(a.left, b.left)
        val interTop = max(a.top, b.top)
        val interRight = min(a.right, b.right)
        val interBottom = min(a.bottom, b.bottom)
        val interW = max(0, interRight - interLeft)
        val interH = max(0, interBottom - interTop)
        val interArea = interW * interH
        val minArea = min(a.width() * a.height(), b.width() * b.height()).coerceAtLeast(1)
        return interArea.toFloat() / minArea.toFloat()
    }

    private fun NodeRef.bounds(): AndroidRect = AndroidRect().also { node.getBoundsInScreen(it) }

    private fun AndroidRect.toDomain(): Rect = Rect(
        x = left,
        y = top,
        width = width(),
        height = height(),
    )
}
