package my.projector.launcher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

class BootRedirectService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val retry = Runnable { goHome() }

    override fun onServiceConnected() = goHome()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.className?.toString() == "com.htc.luminaos.activity.MainActivity") goHome()
    }

    override fun onInterrupt() {}

    private fun goHome() {
        handler.removeCallbacks(retry)
        if (SystemClock.elapsedRealtime() > 120_000) return
        try {
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            handler.postDelayed(retry, 2000)
        }
    }
}
