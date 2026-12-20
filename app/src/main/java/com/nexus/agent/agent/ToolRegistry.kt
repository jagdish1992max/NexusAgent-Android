package com.nexus.agent.agent

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.nexus.agent.data.SettingsStore
import com.nexus.agent.service.AgentAccessibilityService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ToolSpec(
    val name: String,
    val category: String,
    val paramsSchema: String,
    val description: String
)

data class ToolExecutionResult(
    val output: String,
    val screenshotBase64: String? = null
)

class ToolRegistry(
    private val context: Context,
    private val settingsStore: SettingsStore
) {

    fun communicationApproval(toolName: String, args: JSONObject): Pair<String, String>? = when (toolName) {
        "make_call" -> {
            val target = args.optString("target").ifBlank { "unknown number" }
            "Place a phone call?" to "Jarvis wants to call: $target"
        }
        "send_sms_intent" -> {
            val number = args.optString("number").ifBlank { "unknown number" }
            val message = args.optString("message").ifBlank { "(empty message)" }
            "Open SMS draft?" to "To: $number\nMessage: $message"
        }
        "open_whatsapp_chat" -> {
            val phone = args.optString("phone").ifBlank { "unknown number" }
            val message = args.optString("message")
            "Open WhatsApp draft?" to buildString {
                append("To: ").append(phone)
                if (message.isNotBlank()) append("\nMessage: ").append(message)
                else append("\nNo message will be sent.")
            }
        }
        else -> null
    }

    val specs: List<ToolSpec> = listOf(
        // UI & Screen Control
        ToolSpec("get_screen_ui", "Screen & UI", "{}", "Read visible/clickable UI elements with [id] and coordinates."),
        ToolSpec("click_node", "Screen & UI", "{\"id\": 0}", "Click an element by its numeric [id] from get_screen_ui."),
        ToolSpec("click_text", "Screen & UI", "{\"text\": \"Search\"}", "Click an element whose text or description contains the given string."),
        ToolSpec("tap", "Screen & UI", "{\"x\": 540, \"y\": 1200}", "Tap exact screen pixel coordinates."),
        ToolSpec("type_text", "Screen & UI", "{\"text\": \"hello\", \"id\": 2}", "Type text into field [id] (or currently focused input if id omitted)."),
        ToolSpec("scroll", "Screen & UI", "{\"direction\": \"down|up|left|right\"}", "Scroll/swipe the current screen in a direction."),
        ToolSpec("swipe", "Screen & UI", "{\"x1\": 500, \"y1\": 1500, \"x2\": 500, \"y2\": 500}", "Perform a custom swipe gesture."),
        ToolSpec("press_back", "Screen & UI", "{}", "Press Android Back button."),
        ToolSpec("press_home", "Screen & UI", "{}", "Go to Android Home screen."),
        ToolSpec("open_notifications", "Screen & UI", "{}", "Pull down Android notification shade."),
        ToolSpec("wait_ms", "Screen & UI", "{\"ms\": 1200}", "Wait briefly (max 5000ms) for UI/app loading."),

        // Apps & Web
        ToolSpec("open_app", "Apps & Web", "{\"app_name\": \"YouTube\"}", "Launch an installed app by name."),
        ToolSpec("list_installed_apps", "Apps & Web", "{\"filter\": \"whats\"}", "List installed launchable apps (optional substring filter)."),
        ToolSpec("web_search", "Apps & Web", "{\"query\": \"weather delhi\"}", "Open Google search in browser."),
        ToolSpec("open_url", "Apps & Web", "{\"url\": \"https://example.com\"}", "Open a URL in default browser."),
        ToolSpec("play_youtube", "Apps & Web", "{\"query\": \"lofi beats\"}", "Open YouTube search/playback for query."),
        ToolSpec("navigate_maps", "Apps & Web", "{\"destination\": \"India Gate\"}", "Start Google Maps navigation to destination."),

        // Communication
        ToolSpec("find_contact", "Contacts & Calls", "{\"name\": \"Mom\"}", "Search phone contacts by name and return phone numbers."),
        ToolSpec("make_call", "Contacts & Calls", "{\"target\": \"Mom or +91...\"}", "Place a call after showing the user the target and getting approval."),
        ToolSpec("send_sms_intent", "Contacts & Calls", "{\"number\": \"Mom or +91...\", \"message\": \"Hi\"}", "Resolve a contact or number and open a prefilled SMS draft after approval; the user reviews and sends it in the SMS app."),
        ToolSpec("open_whatsapp_chat", "Contacts & Calls", "{\"phone\": \"Mom or 9198...\", \"message\": \"Hi\"}", "Resolve a contact or number and open a prefilled WhatsApp chat after approval; the user reviews and sends it in WhatsApp."),

        // Device Controls
        ToolSpec("set_flashlight", "Device", "{\"on\": true}", "Turn phone flashlight/torch on or off."),
        ToolSpec("get_battery_status", "Device", "{}", "Check battery percentage and charging state."),
        ToolSpec("set_volume", "Device", "{\"stream\": \"media|ring|alarm\", \"percent\": 60}", "Adjust device volume (0-100)."),
        ToolSpec("set_alarm", "Device", "{\"hour\": 7, \"minute\": 30, \"label\": \"Wake up\"}", "Create an alarm using system Clock app."),
        ToolSpec("get_clipboard", "Device", "{}", "Read current clipboard text."),
        ToolSpec("set_clipboard", "Device", "{\"text\": \"...\"}", "Copy text to clipboard."),
        ToolSpec("get_current_time", "Device", "{}", "Get current local date and time."),

        // Memory
        ToolSpec("save_memory", "Memory", "{\"key\": \"home_city\", \"value\": \"Delhi\"}", "Persist a user preference or fact for future chats."),
        ToolSpec("get_memories", "Memory", "{}", "Retrieve all saved memories.")
    )

    fun catalogForPrompt(): String = specs.joinToString("\n") {
        "- ${it.name} args=${it.paramsSchema} -> ${it.description}"
    }

    suspend fun execute(toolName: String, args: JSONObject): ToolExecutionResult {
        return try {
            when (toolName) {
                "get_screen_ui" -> handleGetScreenUi()
                "click_node" -> withAccessibility { it.clickNodeById(args.optInt("id", -1)) }
                "click_text" -> withAccessibility { it.clickByText(args.optString("text", "")) }
                "tap" -> withAccessibility {
                    val x = args.optDouble("x", -1.0).toFloat()
                    val y = args.optDouble("y", -1.0).toFloat()
                    if (it.tapAt(x, y)) "Tapped ($x, $y)." else "Tap failed at ($x, $y)."
                }
                "type_text" -> withAccessibility {
                    val id = if (args.has("id") && !args.isNull("id")) args.optInt("id") else null
                    it.typeText(id, args.optString("text", ""))
                }
                "scroll" -> withAccessibility { it.scroll(args.optString("direction", "down")) }
                "swipe" -> withAccessibility {
                    val x1 = args.optDouble("x1", 500.0).toFloat()
                    val y1 = args.optDouble("y1", 1500.0).toFloat()
                    val x2 = args.optDouble("x2", 500.0).toFloat()
                    val y2 = args.optDouble("y2", 500.0).toFloat()
                    if (it.swipe(x1, y1, x2, y2)) "Swiped." else "Swipe failed."
                }
                "press_back" -> withAccessibility { if (it.goBack()) "Pressed Back." else "Back failed." }
                "press_home" -> withAccessibility { if (it.goHome()) "Pressed Home." else "Home failed." }
                "open_notifications" -> withAccessibility {
                    if (it.openNotifications()) "Opened notifications." else "Failed to open notifications."
                }
                "wait_ms" -> {
                    val ms = args.optLong("ms", 1000L).coerceIn(100L, 5000L)
                    delay(ms)
                    ToolExecutionResult("Waited ${ms}ms.")
                }

                "open_app" -> ToolExecutionResult(openApp(args.optString("app_name", "")))
                "list_installed_apps" -> ToolExecutionResult(listInstalledApps(args.optString("filter", "")))
                "web_search" -> ToolExecutionResult(webSearch(args.optString("query", "")))
                "open_url" -> ToolExecutionResult(openUrl(args.optString("url", "")))
                "play_youtube" -> ToolExecutionResult(playYouTube(args.optString("query", "")))
                "navigate_maps" -> ToolExecutionResult(navigateMaps(args.optString("destination", "")))

                "find_contact" -> ToolExecutionResult(findContact(args.optString("name", "")))
                "make_call" -> ToolExecutionResult(makeCall(args.optString("target", "")))
                "send_sms_intent" -> ToolExecutionResult(
                    sendSmsIntent(args.optString("number", ""), args.optString("message", ""))
                )
                "open_whatsapp_chat" -> ToolExecutionResult(
                    openWhatsAppChat(args.optString("phone", ""), args.optString("message", ""))
                )

                "set_flashlight" -> ToolExecutionResult(setFlashlight(args.optBoolean("on", true)))
                "get_battery_status" -> ToolExecutionResult(getBatteryStatus())
                "set_volume" -> ToolExecutionResult(
                    setVolume(args.optString("stream", "media"), args.optInt("percent", 50))
                )
                "set_alarm" -> ToolExecutionResult(
                    setAlarm(
                        args.optInt("hour", 7),
                        args.optInt("minute", 0),
                        args.optString("label", "NexusAgent Alarm")
                    )
                )
                "get_clipboard" -> withContext(Dispatchers.Main) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val text = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                    ToolExecutionResult(if (text.isBlank()) "Clipboard is empty." else "Clipboard: $text")
                }
                "set_clipboard" -> withContext(Dispatchers.Main) {
                    val text = args.optString("text", "")
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("NexusAgent", text))
                    ToolExecutionResult("Copied to clipboard.")
                }
                "get_current_time" -> {
                    val fmt = SimpleDateFormat("EEEE, dd MMM yyyy HH:mm:ss", Locale.getDefault())
                    ToolExecutionResult("Current local time: ${fmt.format(Date())}")
                }

                "save_memory" -> {
                    val key = args.optString("key", "").trim()
                    val value = args.optString("value", "").trim()
                    if (key.isBlank() || value.isBlank()) {
                        ToolExecutionResult("save_memory requires non-empty 'key' and 'value'.")
                    } else {
                        settingsStore.saveMemory(key, value)
                        ToolExecutionResult("Saved memory [$key] = $value")
                    }
                }
                "get_memories" -> {
                    val memories = settingsStore.getMemories()
                    if (memories.isEmpty()) ToolExecutionResult("No memories saved yet.")
                    else ToolExecutionResult(memories.entries.joinToString("\n") { "${it.key}: ${it.value}" })
                }

                else -> ToolExecutionResult("Unknown tool '$toolName'. Pick a valid tool from AVAILABLE TOOLS.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ToolExecutionResult("Tool '$toolName' error: ${e.message}")
        }
    }

    private suspend fun handleGetScreenUi(): ToolExecutionResult {
        val svc = AgentAccessibilityService.instance.value
            ?: return ToolExecutionResult(
                "Accessibility Service is NOT enabled. Ask the user to enable NexusAgent Accessibility Service in Setup."
            )
        val uiText = svc.dumpScreenUi()
        val shot = svc.captureScreenshotBase64()
        return ToolExecutionResult(output = uiText, screenshotBase64 = shot)
    }

    private inline fun withAccessibility(block: (AgentAccessibilityService) -> String): ToolExecutionResult {
        val svc = AgentAccessibilityService.instance.value
            ?: return ToolExecutionResult(
                "Accessibility Service is NOT enabled. Ask the user to enable NexusAgent Accessibility Service in Setup."
            )
        return ToolExecutionResult(block(svc))
    }

    private fun getLaunchableApps(): List<Pair<String, String>> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(intent, 0)
        return resolved.map { info ->
            val label = info.loadLabel(pm).toString()
            val pkg = info.activityInfo.packageName
            label to pkg
        }.distinctBy { it.second }.sortedBy { it.first.lowercase() }
    }

    private fun openApp(appName: String): String {
        val q = appName.trim().lowercase()
        if (q.isBlank()) return "App name is empty."
        val apps = getLaunchableApps()
        val exact = apps.firstOrNull { it.first.lowercase() == q }
        val partial = exact ?: apps.firstOrNull { it.first.lowercase().contains(q) }
        if (partial == null) return "App '$appName' not found on device."

        val launch = context.packageManager.getLaunchIntentForPackage(partial.second)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ?: return "Could not create launch intent for ${partial.first}."
        context.startActivity(launch)
        return "Opened ${partial.first} (${partial.second})."
    }

    private fun listInstalledApps(filter: String): String {
        val q = filter.trim().lowercase()
        val apps = getLaunchableApps()
            .filter { q.isBlank() || it.first.lowercase().contains(q) || it.second.lowercase().contains(q) }
            .take(40)
        return if (apps.isEmpty()) "No matching apps found."
        else apps.joinToString("\n") { "${it.first} (${it.second})" }
    }

    private fun webSearch(query: String): String {
        val encoded = URLEncoder.encode(query, "UTF-8")
        return openUrl("https://www.google.com/search?q=$encoded")
    }

    private fun openUrl(url: String): String {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return "Opened URL: $normalized"
    }

    private fun playYouTube(query: String): String {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return "Opened YouTube search for '$query'."
    }

    private fun navigateMaps(destination: String): String {
        val encoded = URLEncoder.encode(destination, "UTF-8")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$encoded"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            "Started navigation to $destination."
        } catch (_: Exception) {
            openUrl("https://www.google.com/maps/search/?api=1&query=$encoded")
        }
    }

    private fun findContact(name: String): String {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return "READ_CONTACTS permission not granted."
        }
        val matches = lookupContacts(name)
        return if (matches.isEmpty()) "No contacts found matching '$name'."
        else matches.joinToString("\n") { "${it.first}: ${it.second}" }
    }

    private fun lookupContacts(name: String): List<Pair<String, String>> {
        val results = mutableListOf<Pair<String, String>>()
        val cursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
            arrayOf("%$name%"),
            null
        )
        cursor?.use {
            while (it.moveToNext() && results.size < 10) {
                val n = it.getString(0) ?: continue
                val p = it.getString(1) ?: continue
                results.add(n to p)
            }
        }
        return results
    }

    private fun makeCall(target: String): String {
        val trimmed = target.trim()
        val isPhone = trimmed.all { it.isDigit() || it in "+- ()" } && trimmed.any { it.isDigit() }
        val number = if (isPhone) {
            trimmed
        } else {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                return "READ_CONTACTS permission required to call by contact name."
            }
            lookupContacts(trimmed).firstOrNull()?.second
                ?: return "Contact '$trimmed' not found."
        }

        val hasCallPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED
        val action = if (hasCallPerm) Intent.ACTION_CALL else Intent.ACTION_DIAL
        val intent = Intent(action, Uri.parse("tel:${Uri.encode(number)}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return if (hasCallPerm) "Calling $number..." else "Opened dialer with $number (CALL_PHONE permission not granted)."
    }

    private fun sendSmsIntent(number: String, message: String): String {
        val resolved = resolvePhoneTarget(number)
        if (resolved.first == null) return resolved.second.orEmpty()
        val recipient = resolved.first.orEmpty()
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(recipient)}")).apply {
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return "Opened SMS composer for $recipient. Review the draft and press Send in your SMS app."
    }

    private fun openWhatsAppChat(phone: String, message: String): String {
        val resolved = resolvePhoneTarget(phone)
        if (resolved.first == null) return resolved.second.orEmpty()
        val digits = resolved.first.orEmpty().filter { it.isDigit() }
        val encodedMsg = URLEncoder.encode(message, "UTF-8")
        val url = if (message.isBlank()) "https://wa.me/$digits" else "https://wa.me/$digits?text=$encodedMsg"
        val result = openUrl(url)
        return "$result Review the chat and press Send in WhatsApp."
    }

    /** Resolve a phone number directly or a unique saved contact without sending anything. */
    private fun resolvePhoneTarget(target: String): Pair<String?, String?> {
        val value = target.trim()
        if (value.isBlank()) return null to "A recipient number or saved contact name is required."
        val looksLikeNumber = value.any(Char::isDigit) && value.all { it.isDigit() || it in "+- ()." }
        if (looksLikeNumber) return value to null
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return null to "Allow Contacts access in Setup to resolve '$value', or provide the full phone number."
        }
        val matches = lookupContacts(value).distinctBy { it.second.filter(Char::isDigit) }
        return when (matches.size) {
            0 -> null to "No saved contact found for '$value'. Provide the full phone number instead."
            1 -> matches.first().second to null
            else -> null to "More than one contact matches '$value': " +
                matches.take(5).joinToString { "${it.first} (${it.second})" } +
                ". Use the full phone number to choose the recipient."
        }
    }

    private fun setFlashlight(on: Boolean): String {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val id = cm.cameraIdList.firstOrNull() ?: return "No camera flash hardware found."
        cm.setTorchMode(id, on)
        return if (on) "Flashlight turned ON." else "Flashlight turned OFF."
    }

    private fun getBatteryStatus(): String {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else -1
        return if (pct >= 0) {
            "Battery: $pct% (${if (charging) "charging" else "on battery"})."
        } else {
            "Unable to read battery status."
        }
    }

    private fun setVolume(stream: String, percent: Int): String {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val streamType = when (stream.lowercase().trim()) {
            "ring" -> AudioManager.STREAM_RING
            "alarm" -> AudioManager.STREAM_ALARM
            else -> AudioManager.STREAM_MUSIC
        }
        val max = audio.getStreamMaxVolume(streamType)
        val clamped = percent.coerceIn(0, 100)
        val target = (max * clamped) / 100
        audio.setStreamVolume(streamType, target, AudioManager.FLAG_SHOW_UI)
        return "Set $stream volume to $clamped% ($target/$max)."
    }

    private fun setAlarm(hour: Int, minute: Int, label: String): String {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour.coerceIn(0, 23))
            putExtra(AlarmClock.EXTRA_MINUTES, minute.coerceIn(0, 59))
            putExtra(AlarmClock.EXTRA_MESSAGE, label.ifBlank { "NexusAgent Alarm" })
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return String.format(Locale.getDefault(), "Set alarm for %02d:%02d (%s).", hour, minute, label)
    }
}
