package my.projector.launcher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

class BootRedirectService : AccessibilityService() {

    override fun onServiceConnected() = goHome()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.className?.toString() == "com.htc.luminaos.activity.MainActivity") goHome()
    }

    override fun onInterrupt() {}

    private fun goHome() {
        if (SystemClock.elapsedRealtime() > 120_000) return
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
