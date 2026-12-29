package my.projector.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.widget.Toast

const val PREFS = "launcher"
const val KEY_APPS = "apps"

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

fun Context.message(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()

private fun Context.box(fill: String, stroke: Int): GradientDrawable {
    val d = GradientDrawable()
    d.setColor(Color.parseColor(fill))
    d.cornerRadius = dp(10).toFloat()
    if (stroke != 0) d.setStroke(dp(4), stroke)
    return d
}

/** White border and lighter fill on the item the remote is pointing at. */
fun Context.focusBackground(): StateListDrawable {
    val s = StateListDrawable()
    s.addState(intArrayOf(android.R.attr.state_focused), box("#2F6690", Color.WHITE))
    s.addState(intArrayOf(android.R.attr.state_pressed), box("#2F6690", Color.WHITE))
    s.addState(intArrayOf(), box("#1E2A38", 0))
    return s
}

/** Starts an intent; shows a message instead of crashing if it cannot open. */
fun Context.open(intent: Intent?, missing: String) {
    if (intent == null) {
        message(missing)
        return
    }
    try {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        message(missing)
    }
}

fun PackageManager.launchIntent(pkg: String): Intent? =
    (if (android.os.Build.VERSION.SDK_INT >= 21) getLeanbackLaunchIntentForPackage(pkg) else null)
        ?: getLaunchIntentForPackage(pkg)
