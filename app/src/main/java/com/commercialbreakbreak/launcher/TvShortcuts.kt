package com.commercialbreakbreak.launcher

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * The home screen's last row, "TV shortcuts" (home-screen spec 5.7): squares that open the TV's
 * own settings screens. A shortcut shows only where its screen exists on that TV (its intent
 * resolves), so a box without Bluetooth settings simply has no Bluetooth square. No menus.
 *
 * Inputs is left out: it needs a TV set with HDMI inputs to build and test on (spec 5.6).
 */
class TvShortcuts(private val activity: Activity) : HomeRow {

    override val title = "TV shortcuts"

    override var changed: (() -> Unit)? = null

    private class Shortcut(val tag: String, val name: String, val icon: Int, val action: String)

    override fun cards(views: TileViews, named: (String) -> (Boolean) -> Unit): List<View> {
        val pm = activity.packageManager
        return SHORTCUTS.mapNotNull { shortcut ->
            val intent = Intent(shortcut.action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (pm.resolveActivity(intent, 0) == null) return@mapNotNull null
            SquareTile(activity, views, shortcut.tag, shortcut.icon, shortcut.name, named) {
                views.launch(intent, shortcut.name)
            }.view
        }
    }

    private companion object {
        val SHORTCUTS = listOf(
            // A launcher can't put the TV to sleep by itself without a system permission. Until
            // the accessibility service (backlog: "Home button on Google TV and Fire TV") can do
            // it in one press, this opens the TV's Settings panel, the same as holding Back: on
            // the Shield its first item is "Sleep now", so it's Select, Select.
            Shortcut("shortcut|sleep", "Sleep now", R.drawable.ic_sleep, Settings.ACTION_SETTINGS),
            Shortcut("shortcut|wifi", "Wi-Fi", R.drawable.ic_wifi, Settings.ACTION_WIFI_SETTINGS),
            Shortcut("shortcut|bluetooth", "Bluetooth", R.drawable.ic_bluetooth, Settings.ACTION_BLUETOOTH_SETTINGS),
            Shortcut("shortcut|picture", "Picture", R.drawable.ic_picture, Settings.ACTION_DISPLAY_SETTINGS),
            Shortcut("shortcut|sound", "Sound", R.drawable.ic_sound, Settings.ACTION_SOUND_SETTINGS),
            Shortcut("shortcut|settings", "All TV settings", R.drawable.ic_settings, Settings.ACTION_SETTINGS),
        )
    }
}

/**
 * A 92 × 92 square with a 32 dp icon and an 11 sp label under it (up to two lines), as the TV
 * shortcuts and Now playing's buttons are drawn (spec section 3). No menu. Its icon and name can
 * change while it shows ([set]), so Now playing's Pause can turn into Play at once, without
 * rebuilding the home screen; the name under the row follows if the square has the focus.
 */
class SquareTile(
    context: Context, views: TileViews, tag: String, icon: Int, name: String,
    private val named: (String) -> (Boolean) -> Unit, onClick: () -> Unit,
) {
    private val image = ImageView(context)
    private val label: TextView = views.label(name).apply {
        textSize = 11f
        maxLines = 2
        setPadding(views.dp(4), views.dp(4), views.dp(4), 0)
    }
    private var name = name

    val view: View

    init {
        image.setImageResource(icon)
        val face = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(image, LinearLayout.LayoutParams(views.dp(32), views.dp(32)))
            addView(label)
        }
        view = views.frame(face, tag, views.dp(SIZE), views.dp(SIZE), null, { hasFocus -> named(this.name)(hasFocus) }, onClick)
    }

    /** Shows another [icon] and [name]; the name under the row changes too while it's focused. */
    fun set(icon: Int, name: String) {
        if (name == this.name) return
        image.setImageResource(icon)
        label.text = name
        if (view.hasFocus()) {
            named(this.name)(false)
            named(name)(true)
        }
        this.name = name
    }

    companion object {
        const val SIZE = 92
    }
}
