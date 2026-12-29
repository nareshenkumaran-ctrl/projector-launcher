package my.projector.launcher

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView

private class App(val pkg: String, val label: String)

class AppsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val chosen = HashSet<String>(prefs.getStringSet(KEY_APPS, null) ?: emptySet<String>())
        val apps = installedApps()

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.BLACK)
        root.setPadding(dp(40), dp(24), dp(40), dp(24))

        val title = TextView(this)
        title.text = "Add/remove apps  (OK to tick, Back when done)"
        title.textSize = 22f
        title.setTextColor(Color.WHITE)
        title.setPadding(0, 0, 0, dp(12))
        root.addView(title)

        val adapter = object : BaseAdapter() {
            override fun getCount() = apps.size
            override fun getItem(position: Int): Any = apps[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val app = apps[position]
                val row = LinearLayout(this@AppsActivity)
                row.gravity = Gravity.CENTER_VERTICAL
                row.setPadding(dp(12), dp(8), dp(12), dp(8))

                val box = CheckBox(this@AppsActivity)
                box.isChecked = app.pkg in chosen
                box.isFocusable = false
                box.isClickable = false
                row.addView(box)

                val image = ImageView(this@AppsActivity)
                try {
                    image.setImageDrawable(packageManager.getApplicationIcon(app.pkg))
                } catch (e: Exception) {
                    image.setImageResource(android.R.drawable.sym_def_app_icon)
                }
                val size = LinearLayout.LayoutParams(dp(40), dp(40))
                size.setMargins(dp(8), 0, dp(16), 0)
                row.addView(image, size)

                val name = TextView(this@AppsActivity)
                name.text = app.label
                name.textSize = 18f
                name.setTextColor(Color.WHITE)
                row.addView(name)
                return row
            }
        }

        val list = ListView(this)
        list.adapter = adapter
        list.selector = ColorDrawable(Color.parseColor("#2F6690"))
        list.setOnItemClickListener { _, _, position, _ ->
            val pkg = apps[position].pkg
            if (!chosen.remove(pkg)) chosen.add(pkg)
            prefs.edit().putStringSet(KEY_APPS, HashSet<String>(chosen)).apply()
            adapter.notifyDataSetChanged()
        }
        root.addView(list, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
        list.requestFocus()
    }

    private fun installedApps(): List<App> {
        val found = HashMap<String, App>()
        for (category in arrayOf(Intent.CATEGORY_LAUNCHER, Intent.CATEGORY_LEANBACK_LAUNCHER)) {
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            for (info in packageManager.queryIntentActivities(query, 0)) {
                val pkg = info.activityInfo.packageName
                if (pkg == packageName || pkg == "com.android.vending") continue
                found[pkg] = App(pkg, info.activityInfo.applicationInfo.loadLabel(packageManager).toString())
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }
}
