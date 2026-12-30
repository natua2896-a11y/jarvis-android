package com.jarvis.app.blocker

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.jarvis.app.MainActivity

class JarvisBlockerService : AccessibilityService() {

    private val blockedPackages = setOf(
        "com.zhiliaoapp.musically", // TikTok
        "com.roblox.client",          // Roblox
        "com.supercell.clashofclans"  // Games example
    )

    var isLaxenaNwActive: Boolean = true

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isLaxenaNwActive || event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString() ?: return
        if (pkg in blockedPackages) {
            Toast.makeText(this, "ላክሰና ነው — ይህ መተግበሪያ አሁን ተዘግቷል", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intent)
        }
    }

    override fun onInterrupt() {}
}
