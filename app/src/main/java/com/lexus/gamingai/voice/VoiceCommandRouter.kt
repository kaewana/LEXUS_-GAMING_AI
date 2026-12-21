package com.lexus.gamingai.voice

import android.content.Context
import android.content.Intent
import android.provider.Settings
import java.util.Locale

class VoiceCommandRouter(private val context: Context) {
    fun execute(rawCommand: String): String {
        val command = rawCommand.trim().lowercase(Locale.ROOT)
        return try {
            when {
                command == "open settings" || command == "phone settings" ->
                    open(Intent(Settings.ACTION_SETTINGS), "Opening settings.")
                command.contains("wifi settings") || command.contains("wi-fi settings") ->
                    open(Intent(Settings.ACTION_WIFI_SETTINGS), "Opening Wi-Fi settings.")
                command.contains("bluetooth settings") ->
                    open(Intent(Settings.ACTION_BLUETOOTH_SETTINGS), "Opening Bluetooth settings.")
                command.contains("internet settings") ->
                    open(Intent(Settings.ACTION_WIRELESS_SETTINGS), "Opening network settings.")
                command.contains("display settings") ->
                    open(Intent(Settings.ACTION_DISPLAY_SETTINGS), "Opening display settings.")
                command.contains("sound settings") ->
                    open(Intent(Settings.ACTION_SOUND_SETTINGS), "Opening sound settings.")
                command.contains("battery settings") ->
                    open(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS), "Opening battery settings.")
                command == "open camera" || command == "launch camera" ->
                    open(Intent("android.media.action.IMAGE_CAPTURE"), "Opening camera.")
                command == "open dialer" || command == "open phone" ->
                    open(Intent(Intent.ACTION_DIAL), "Opening phone dialer.")
                command == "open messages" || command == "open sms" ->
                    open(Intent(Intent.ACTION_MAIN).addCategory("android.intent.category.APP_MESSAGING"), "Opening messaging.")
                command == "open browser" || command == "open internet" ->
                    open(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com")), "Opening browser.")
                command.startsWith("open ") || command.startsWith("launch ") ->
                    openInstalledApp(command.removePrefix("open ").removePrefix("launch ").trim())
                command == "help" || command == "what can you do" ->
                    "Try: open YouTube, open settings, open camera, open browser, or open Wi-Fi settings."
                else -> "I don't know that command yet. Say help to hear examples."
            }
        } catch (_: Exception) {
            "Android couldn't open that function."
        }
    }

    private fun open(intent: Intent, message: String): String {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return message
    }

    private fun openInstalledApp(name: String): String {
        if (name.isBlank()) return "Tell me which app to open."
        val pm = context.packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activity = pm.queryIntentActivities(launcher, 0).firstOrNull {
            it.loadLabel(pm).toString().contains(name, ignoreCase = true)
        } ?: return "I couldn't find an installed app named $name."
        val launchIntent = pm.getLaunchIntentForPackage(activity.activityInfo.packageName)
            ?: return "That app cannot be launched."
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        return "Opening ${activity.loadLabel(pm)}."
    }
}
