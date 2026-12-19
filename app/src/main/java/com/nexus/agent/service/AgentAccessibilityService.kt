package com.nexus.agent.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import kotlin.coroutines.resume

data class IndexedUiElement(
    val id: Int,
    val label: String,
    val className: String,
    val viewId: String,
    val clickable: Boolean,
    val editable: Boolean,
    val scrollable: Boolean,
    val centerX: Int,
    val centerY: Int
)

class AgentAccessibilityService : AccessibilityService() {

    companion object {
        private val _instance = MutableStateFlow<AgentAccessibilityService?>(null)
        val instance = _instance.asStateFlow()
    }

    private val screenshotExecutor = Executors.newSingleThreadExecutor()
    private val lastSnapshot = mutableMapOf<Int, IndexedUiElement>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        _instance.value = this
    }

    override fun onUnbind(intent: Intent?): Boolean {
        _instance.value = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        _instance.value = null
        screenshotExecutor.shutdownNow()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // On-demand screen inspection is triggered by the agent loop.
    }

    override fun onInterrupt() {}

    fun dumpScreenUi(maxElements: Int = 90): String {
        val root = rootInActiveWindow ?: return "Screen root unavailable (no active window)."
        lastSnapshot.clear()

        val pkg = root.packageName?.toString().orEmpty()
        val elements = mutableListOf<IndexedUiElement>()
        collectNodes(root, elements, maxElements)

        val sb = StringBuilder()
        sb.appendLine("Current App Package: $pkg")
        if (elements.isEmpty()) {
            sb.appendLine("No readable UI elements found on screen.")
        } else {
            sb.appendLine("Interactive/Visible UI Elements (${elements.size}):")
            for (el in elements) {
                lastSnapshot[el.id] = el
                val flags = buildList {
                    if (el.clickable) add("clickable")
                    if (el.editable) add("editable")
                    if (el.scrollable) add("scrollable")
                }.joinToString(",")
                val flagPart = if (flags.isNotEmpty()) " [$flags]" else ""
                val idPart = if (el.viewId.isNotBlank()) " (${el.viewId})" else ""
                sb.appendLine("[${el.id}]$flagPart \"${el.label}\"$idPart @(${el.centerX},${el.centerY})")
            }
        }
        return sb.toString().trim()
    }

    fun clickNodeById(id: Int): String {
        val el = lastSnapshot[id] ?: return "Element [$id] not found in latest screen snapshot. Call get_screen_ui first."
        val root = rootInActiveWindow
        if (root != null) {
            val matched = findMatchingNode(root, el)
            if (matched != null) {
                val clickableTarget = findClickableAncestor(matched) ?: matched
                if (clickableTarget.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    return "Clicked [${el.id}] \"${el.label}\"."
                }
            }
        }
        val tapped = tapAt(el.centerX.toFloat(), el.centerY.toFloat())
        return if (tapped) {
            "Tapped [${el.id}] \"${el.label}\" at (${el.centerX}, ${el.centerY})."
        } else {
            "Failed to click [${el.id}] \"${el.label}\"."
        }
    }

    fun clickByText(query: String): String {
        val root = rootInActiveWindow ?: return "Screen root unavailable."
        val node = findNodeByText(root, query) ?: return "No UI element matching \"$query\" found."
        val rect = Rect()
        node.getBoundsInScreen(rect)
        val clickable = findClickableAncestor(node) ?: node
        if (clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            return "Clicked element matching \"$query\"."
        }
        val cx = rect.centerX().toFloat()
        val cy = rect.centerY().toFloat()
        return if (cx > 0f && cy > 0f && tapAt(cx, cy)) {
            "Tapped element matching \"$query\" at (${cx.toInt()}, ${cy.toInt()})."
        } else {
            "Found \"$query\" but click failed."
        }
    }

    fun typeText(nodeId: Int?, text: String): String {
        val root = rootInActiveWindow ?: return "Screen root unavailable."
        var target: AccessibilityNodeInfo? = null

        if (nodeId != null) {
            val el = lastSnapshot[nodeId]
            if (el != null) {
                target = findMatchingNode(root, el)
                if (target != null) {
                    val rect = Rect()
                    target.getBoundsInScreen(rect)
                    target.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
                    target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    if (!target.isEditable && rect.centerX() > 0 && rect.centerY() > 0) {
                        tapAt(rect.centerX().toFloat(), rect.centerY().toFloat())
                    }
                }
            }
        }

        if (target == null) {
            target = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: findFirstEditable(root)
        }

        if (target == null) {
            return "No editable text field found on screen."
        }

        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        val ok = target.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        return if (ok) {
            "Typed \"$text\" into text field."
        } else {
            "Failed to set text on target field."
        }
    }

    fun tapAt(x: Float, y: Float, durationMs: Long = 80L): Boolean {
        if (x < 0f || y < 0f) return false
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long = 350L): Boolean {
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    fun scroll(direction: String): String {
        val dir = direction.lowercase().trim()
        val dm = resources.displayMetrics
        val cx = dm.widthPixels / 2f
        val cy = dm.heightPixels / 2f
        val ok = when (dir) {
            "down" -> swipe(cx, dm.heightPixels * 0.72f, cx, dm.heightPixels * 0.28f)
            "up" -> swipe(cx, dm.heightPixels * 0.28f, cx, dm.heightPixels * 0.72f)
            "left" -> swipe(dm.widthPixels * 0.8f, cy, dm.widthPixels * 0.2f, cy)
            "right" -> swipe(dm.widthPixels * 0.2f, cy, dm.widthPixels * 0.8f, cy)
            else -> {
                val root = rootInActiveWindow
                findScrollable(root)?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) == true
            }
        }
        return if (ok) "Scrolled $dir." else "Scroll $dir failed."
    }

    fun goBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)
    fun goHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)
    fun openRecents(): Boolean = performGlobalAction(GLOBAL_ACTION_RECENTS)
    fun openNotifications(): Boolean = performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
    fun openQuickSettings(): Boolean = performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS)

    suspend fun captureScreenshotBase64(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return suspendCancellableCoroutine { cont ->
            takeScreenshot(
                Display.DEFAULT_DISPLAY,
                screenshotExecutor,
                object : TakeScreenshotCallback {
                    override fun onSuccess(screenshot: ScreenshotResult) {
                        try {
                            val hwBitmap = Bitmap.wrapHardwareBuffer(
                                screenshot.hardwareBuffer,
                                screenshot.colorSpace
                            )
                            screenshot.hardwareBuffer.close()
                            if (hwBitmap == null) {
                                cont.resume(null)
                                return
                            }
                            val softBitmap = hwBitmap.copy(Bitmap.Config.ARGB_8888, false)
                            hwBitmap.recycle()

                            val maxWidth = 720
                            val scaled = if (softBitmap.width > maxWidth) {
                                val ratio = maxWidth.toFloat() / softBitmap.width
                                Bitmap.createScaledBitmap(
                                    softBitmap,
                                    maxWidth,
                                    (softBitmap.height * ratio).toInt().coerceAtLeast(1),
                                    true
                                ).also { softBitmap.recycle() }
                            } else {
                                softBitmap
                            }

                            val out = ByteArrayOutputStream()
                            scaled.compress(Bitmap.CompressFormat.JPEG, 65, out)
                            scaled.recycle()
                            cont.resume(Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP))
                        } catch (_: Exception) {
                            cont.resume(null)
                        }
                    }

                    override fun onFailure(errorCode: Int) {
                        cont.resume(null)
                    }
                }
            )
        }
    }

    private fun collectNodes(
        node: AccessibilityNodeInfo,
        out: MutableList<IndexedUiElement>,
        maxElements: Int
    ) {
        if (out.size >= maxElements) return
        val rect = Rect()
        node.getBoundsInScreen(rect)

        val text = node.text?.toString()?.trim().orEmpty()
        val desc = node.contentDescription?.toString()?.trim().orEmpty()
        val label = when {
            text.isNotEmpty() -> text
            desc.isNotEmpty() -> desc
            else -> ""
        }

        val isMeaningful = node.isVisibleToUser &&
            rect.width() > 0 &&
            rect.height() > 0 &&
            (label.isNotEmpty() || node.isClickable || node.isEditable)

        if (isMeaningful) {
            val viewId = node.viewIdResourceName?.substringAfter(":id/")?.trim().orEmpty()
            val cls = node.className?.toString()?.substringAfterLast('.')?.trim().orEmpty()
            val displayLabel = if (label.isNotEmpty()) label.take(90) else "[$cls]"
            out.add(
                IndexedUiElement(
                    id = out.size,
                    label = displayLabel,
                    className = cls,
                    viewId = viewId,
                    clickable = node.isClickable || hasClickableAncestor(node),
                    editable = node.isEditable,
                    scrollable = node.isScrollable,
                    centerX = rect.centerX(),
                    centerY = rect.centerY()
                )
            )
        }

        for (i in 0 until node.childCount) {
            if (out.size >= maxElements) break
            val child = node.getChild(i) ?: continue
            collectNodes(child, out, maxElements)
        }
    }

    private fun hasClickableAncestor(node: AccessibilityNodeInfo): Boolean {
        var cur = node.parent
        var hops = 0
        while (cur != null && hops < 4) {
            if (cur.isClickable) return true
            cur = cur.parent
            hops++
        }
        return false
    }

    private fun findClickableAncestor(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isClickable) return node
        var cur = node.parent
        var hops = 0
        while (cur != null && hops < 4) {
            if (cur.isClickable) return cur
            cur = cur.parent
            hops++
        }
        return null
    }

    private fun findMatchingNode(
        node: AccessibilityNodeInfo,
        target: IndexedUiElement
    ): AccessibilityNodeInfo? {
        val rect = Rect()
        node.getBoundsInScreen(rect)
        if (rect.centerX() == target.centerX && rect.centerY() == target.centerY) {
            val label = node.text?.toString()?.trim()
                ?: node.contentDescription?.toString()?.trim().orEmpty()
            if (label.isEmpty() || target.label.startsWith("[") || label.startsWith(target.label.take(20))) {
                return node
            }
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val hit = findMatchingNode(child, target)
            if (hit != null) return hit
        }
        return null
    }

    private fun findNodeByText(node: AccessibilityNodeInfo, query: String): AccessibilityNodeInfo? {
        val t = node.text?.toString().orEmpty()
        val d = node.contentDescription?.toString().orEmpty()
        if ((t.contains(query, ignoreCase = true) || d.contains(query, ignoreCase = true)) &&
            node.isVisibleToUser
        ) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val hit = findNodeByText(child, query)
            if (hit != null) return hit
        }
        return null
    }

    private fun findFirstEditable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isEditable && node.isVisibleToUser) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val hit = findFirstEditable(child)
            if (hit != null) return hit
        }
        return null
    }

    private fun findScrollable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isScrollable) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val hit = findScrollable(child)
            if (hit != null) return hit
        }
        return null
    }
}
