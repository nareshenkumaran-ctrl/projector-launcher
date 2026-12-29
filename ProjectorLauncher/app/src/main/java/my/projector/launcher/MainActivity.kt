package my.projector.launcher

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextClock
import android.widget.TextView

private const val COLUMNS = 5
private const val CLEANER = "com.htc.clearmemory"

private class Tile(val id: String, val label: String, val icon: Drawable?, val action: () -> Unit)

class MainActivity : Activity() {

    private lateinit var grid: LinearLayout
    private var lastFocused = "settings"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(40), dp(24), dp(40), dp(24))

        val top = LinearLayout(this)
        top.gravity = Gravity.CENTER_VERTICAL
        val clock = TextClock(this)
        clock.textSize = 40f
        clock.setTextColor(Color.WHITE)
        top.addView(clock, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        val clear = TextView(this)
        clear.text = "\u267B Clear RAM"
        clear.textSize = 16f
        clear.setTextColor(Color.WHITE)
        clear.setPadding(dp(14), dp(8), dp(14), dp(8))
        clear.isFocusable = true
        clear.isClickable = true
        clear.background = focusBackground()
        clear.setOnClickListener { open(cleanerIntent(), "RAM cleaner not found or cannot be opened") }
        top.addView(clear)
        root.addView(top)

        grid = LinearLayout(this)
        grid.orientation = LinearLayout.VERTICAL
        grid.setPadding(0, dp(16), 0, 0)
        val scroll = ScrollView(this)
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        showTiles()
    }

    // A home screen has nowhere to go back to.
    override fun onBackPressed() {}

    private fun cleanerIntent(): Intent? {
        packageManager.launchIntent(CLEANER)?.let { return it }
        // Factory tools often have no app-drawer entry, so look for an openable screen.
        return try {
            val info = packageManager.getPackageInfo(CLEANER, PackageManager.GET_ACTIVITIES)
            val screen = info.activities?.firstOrNull { it.exported && it.enabled && it.permission == null }
            if (screen == null) null else Intent().setComponent(ComponentName(CLEANER, screen.name))
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    private fun showTiles() {
        val pm = packageManager
        val tiles = ArrayList<Tile>()
        tiles.add(Tile("settings", "Settings", getDrawable(android.R.drawable.ic_menu_preferences)) {
            try {                 startActivity(Intent().setClassName("com.htc.luminaos", "com.htc.luminaos.activity.settings.MainSettingActivity"))             } catch (e: Exception) {                 open(Intent(Settings.ACTION_SETTINGS), "Settings screen not available")             }
        })
                tiles.add(Tile("screencast", "Screencast", icon("com.htc.samescreen")) {
            open(Intent().setClassName("com.htc.samescreen", "com.htc.samescreen.MainActivity"), "Screencast is not available")
        })
        tiles.add(Tile("store", "Play Store", icon("com.android.vending")) {
            open(pm.launchIntent("com.android.vending"), "Play Store is not installed")
        })

        val chosen = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_APPS, null) ?: emptySet<String>()
        val apps = ArrayList<Tile>()
        for (pkg in chosen) {
            if (pkg == "com.android.vending") continue
            val intent = pm.launchIntent(pkg) ?: continue
            val label = try {
                pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString()
            } catch (e: PackageManager.NameNotFoundException) {
                continue
            }
            apps.add(Tile(pkg, label, icon(pkg)) { open(intent, "Cannot open $label") })
        }
        tiles.addAll(apps.sortedBy { it.label.lowercase() })
        tiles.add(Tile("edit", "Add/remove apps", getDrawable(android.R.drawable.ic_menu_add)) {
            startActivity(Intent(this, AppsActivity::class.java))
        })

        grid.removeAllViews()
        var row = LinearLayout(this)
        var focus: View? = null
        for ((index, tile) in tiles.withIndex()) {
            if (index % COLUMNS == 0) {
                row = LinearLayout(this)
                row.weightSum = COLUMNS.toFloat()
                grid.addView(row)
            }
            val view = tileView(tile)
            val params = LinearLayout.LayoutParams(0, dp(120), 1f)
            params.setMargins(dp(8), dp(8), dp(8), dp(8))
            row.addView(view, params)
            if (tile.id == lastFocused || focus == null) focus = view
        }
        focus?.requestFocus()
    }

    private fun icon(pkg: String): Drawable? = try {
        packageManager.getApplicationIcon(pkg)
    } catch (e: PackageManager.NameNotFoundException) {
        getDrawable(android.R.drawable.sym_def_app_icon)
    }

    private fun tileView(tile: Tile): View {
        val view = LinearLayout(this)
        view.orientation = LinearLayout.VERTICAL
        view.gravity = Gravity.CENTER
        view.isFocusable = true
        view.isClickable = true
        view.background = focusBackground()
        view.setOnClickListener { tile.action() }
        view.setOnFocusChangeListener { _, has -> if (has) lastFocused = tile.id }

        val image = ImageView(this)
        image.setImageDrawable(tile.icon)
        view.addView(image, LinearLayout.LayoutParams(dp(56), dp(56)))

        val name = TextView(this)
        name.text = tile.label
        name.textSize = 16f
        name.setTextColor(Color.WHITE)
        name.gravity = Gravity.CENTER
        name.setSingleLine(true)
        name.ellipsize = TextUtils.TruncateAt.END
        name.setPadding(dp(6), dp(8), dp(6), 0)
        view.addView(name)
        return view
    }
}
