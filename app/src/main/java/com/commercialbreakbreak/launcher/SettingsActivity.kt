package com.commercialbreakbreak.launcher

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Settings, opened by the gear on the home screen: a panel down the right side over the dimmed
 * home screen (like the TV's own Settings panel), one place for every setting on the TV. The
 * launcher's own come first (Hidden apps, while there are any), then the ways into Commercial
 * Break²'s settings and the TV's.
 */
class SettingsActivity : Activity() {

    private lateinit var list: LinearLayout
    private lateinit var views: TileViews
    private lateinit var menu: AppMenu

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        views = TileViews(this)
        menu = AppMenu(this, views) { build() }
        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(32), dp(40), dp(32), dp(32))
        }
        // The window is see-through (its theme): the home screen shows, dimmed, beside the panel.
        setContentView(FrameLayout(this).apply {
            setBackgroundColor(Color.argb(0xa0, 0, 0, 0))
            addView(ScrollView(context).apply {
                setBackgroundColor(Look.PANEL)
                isFillViewport = true
                addView(list)
            }, FrameLayout.LayoutParams(dp(PANEL_WIDTH), FrameLayout.LayoutParams.MATCH_PARENT, Gravity.END))
        })
    }

    /** Built on every start: Commercial Break² may have been installed or removed meanwhile. */
    override fun onStart() {
        super.onStart()
        build()
    }

    private fun build() {
        list.removeAllViews()
        list.addView(TextView(this).apply {
            text = "Settings"
            setTextColor(Color.WHITE)
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(4), 0, 0, dp(24))
        })

        val hidden = Apps.hidden(this)
        val hiddenApps = Apps.installed(this).filter { it.packageName in hidden }
        if (hiddenApps.isNotEmpty()) {
            list.addView(item("Hidden apps", hiddenApps.joinToString(", ") { it.label }) { menu.showHidden(hiddenApps) })
        }

        val cb2 = Apps.cb2Settings(this)
        val cb2Item = when {
            cb2 != null -> item("Commercial Break² settings", "Its services, controller and updates") {
                launch(cb2, "Commercial Break² settings")
            }
            // Installed, but older than 0.9.1, which opened its settings to other apps.
            Apps.cb2Installed(this) -> item("Commercial Break² settings", "Needs Commercial Break² 0.9.1 or newer") {
                Toast.makeText(this, "Update Commercial Break² to 0.9.1 or newer to open its settings from here", Toast.LENGTH_LONG).show()
            }.apply { alpha = 0.5f }
            else -> item("Get Commercial Break²", Apps.CB2_RELEASES) {
                Toast.makeText(this, "Install Commercial Break² from ${Apps.CB2_RELEASES}", Toast.LENGTH_LONG).show()
            }
        }
        list.addView(cb2Item)
        list.addView(item("TV settings", "Network, display, sound, accounts and everything else") {
            launch(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), "TV settings")
        })

        list.addView(TextView(this).apply {
            text = "Commercial Break Launcher ${packageManager.getPackageInfo(packageName, 0).versionName}"
            setTextColor(Color.WHITE)
            alpha = 0.5f
            textSize = 14f
            setPadding(dp(4), dp(24), 0, 0)
        })
        (list.getChildAt(1) as? View)?.requestFocus()
    }

    /** A focusable line with a title and a smaller description under it. */
    private fun item(title: String, description: String, onClick: () -> Unit): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        isFocusable = true
        setPadding(dp(20), dp(14), dp(20), dp(14))
        background = GradientDrawable().apply { setColor(Look.CARD); cornerRadius = dp(8).toFloat() }
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            .apply { bottomMargin = dp(12) }
        addView(TextView(context).apply {
            text = title
            setTextColor(Color.WHITE)
            textSize = 18f
        })
        addView(TextView(context).apply {
            text = description
            setTextColor(Color.WHITE)
            alpha = 0.7f
            textSize = 14f
        })
        setOnClickListener { onClick() }
        setOnFocusChangeListener { view, hasFocus ->
            (view.background as GradientDrawable).setStroke(if (hasFocus) dp(3) else 0, Color.WHITE)
        }
    }

    private fun launch(intent: Intent, name: String) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "Can't open $name: $intent", e)
            Toast.makeText(this, "Can't open $name", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Log.w(TAG, "Not allowed to open $name: $intent", e)
            Toast.makeText(this, "Can't open $name", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val TAG = "Settings"
        const val PANEL_WIDTH = 380
    }
}
