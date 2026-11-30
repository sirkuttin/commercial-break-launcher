package com.commercialbreakbreak.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * The home screen: a row of Commercial Break²'s services (the launcher's reason to exist) above a
 * row of the installed apps, ending with Hidden apps when there are any. A gear in the top right
 * corner opens [SettingsActivity] (the launcher's, Commercial Break²'s and the TV's settings).
 * Rebuilt when apps are installed, removed, updated, hidden or shown again.
 *
 * Where the focus lands: coming back from an app, on the tile that opened it (it never moved);
 * Home while the home screen is showing, and the first time it shows after the TV slept, on the
 * first service.
 */
class HomeActivity : Activity() {

    private lateinit var rows: LinearLayout
    private lateinit var page: ScrollView
    private var shown: List<String> = emptyList() // the tiles on screen, to rebuild only on a change
    private var firstTile: View? = null // the first service, where Home returns to
    private var focusNext: String? = null // the tile to focus after the next rebuild (see hide)
    private var slept = false // the screen went off since the home screen last showed
    private var menuShown = false // Select is held on a tile and its menu opened (see frame)

    private val packagesChanged = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refresh()
    }

    private val screenOff = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            slept = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        rows = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(32), dp(24), dp(32), dp(24))
        }
        page = ScrollView(this).apply {
            isFillViewport = true
            addView(rows)
        }
        setContentView(FrameLayout(this).apply {
            setBackgroundColor(Look.BACKGROUND)
            addView(page)
            addView(gear(), FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP or Gravity.END).apply {
                setMargins(0, dp(28), dp(48), 0)
            })
        })
        // Registered for the activity's whole life: the screen goes off while another app shows.
        registerReceiver(screenOff, IntentFilter(Intent.ACTION_SCREEN_OFF))
    }

    override fun onDestroy() {
        unregisterReceiver(screenOff)
        super.onDestroy()
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        registerReceiver(packagesChanged, filter)
        refresh()
        if (slept) {
            slept = false
            focusFirst()
        }
    }

    override fun onStop() {
        unregisterReceiver(packagesChanged)
        super.onStop()
    }

    /** Home while the home screen is showing: back to the first service. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (Intent.ACTION_MAIN == intent.action && hasWindowFocus()) focusFirst()
    }

    /** Back on the home screen goes nowhere (there is nothing behind it). */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        if (event.keyCode == KeyEvent.KEYCODE_BACK) true else super.dispatchKeyEvent(event)

    private fun refresh() {
        val services = Apps.services(this)
        val hidden = Apps.hidden(this)
        val (hiddenApps, apps) = Apps.installed(this).partition { it.packageName in hidden }
        val key = (services + apps).map { it.component.flattenToString() + "|" + it.label } +
            hiddenApps.map { "hidden|" + it.packageName }
        if (key == shown) return
        val focused = focusNext ?: currentFocus?.tag as? String
        focusNext = null
        shown = key

        rows.removeAllViews()
        rows.addView(heading("Commercial Break²"))
        val serviceCards = if (services.isEmpty()) listOf(getCb2Card()) else services.map { card(it) }
        firstTile = serviceCards.first()
        rows.addView(row(serviceCards))

        rows.addView(heading("Apps"))
        val appCards = apps.map { tile -> card(tile) { appMenu(tile, apps) } } +
            listOfNotNull(hiddenApps.takeIf { it.isNotEmpty() }?.let { hiddenCard(it) })
        rows.addView(row(appCards))

        val again = focused?.let { rows.findViewWithTag<View>(it) }
        if (again != null) again.requestFocus() else focusFirst()
    }

    private fun focusFirst() {
        page.scrollTo(0, 0)
        (firstTile?.parent?.parent as? HorizontalScrollView)?.scrollTo(0, 0)
        firstTile?.requestFocus()
    }

    /** The gear in the top right corner: opens Settings. Up from the services row reaches it. */
    private fun gear() = FrameLayout(this).apply {
        isFocusable = true
        contentDescription = "Settings"
        background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Look.CARD) }
        addView(ImageView(context).apply { setImageResource(R.drawable.ic_settings) },
            FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER))
        setOnClickListener { startActivity(Intent(context, SettingsActivity::class.java)) }
        setOnFocusChangeListener { view, hasFocus ->
            val scale = if (hasFocus) 1.15f else 1f
            view.animate().scaleX(scale).scaleY(scale).setDuration(150).start()
            (view.background as GradientDrawable).setStroke(if (hasFocus) dp(3) else 0, Color.WHITE)
        }
    }

    private fun heading(text: String) = TextView(this).apply {
        this.text = text
        setTextColor(Color.WHITE)
        textSize = 20f
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(16), dp(16), 0, dp(4))
    }

    private fun row(cards: List<View>) = Row(this, dp(32)).apply {
        isHorizontalScrollBarEnabled = false
        clipChildren = false
        clipToPadding = false
        // Room for the focused tile to grow without being cut off.
        setPadding(dp(16), dp(12), dp(16), dp(12))
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            clipChildren = false
            cards.forEach { addView(it) }
        })
    }

    /**
     * A tile: the app's banner, or its icon and name on a card when it has no banner. [menu], if
     * given, opens when Select is held or on the Menu key.
     */
    private fun card(tile: Tile, menu: (() -> Unit)? = null): View {
        val tag = tile.component.flattenToString()
        val onClick = { launch(tile.intent, tile.label) }
        val banner = tile.banner ?: return iconCard(tile.icon, tile.label, tag, menu, onClick)
        val face = ImageView(this).apply {
            setImageDrawable(banner)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        return frame(face, tag, menu, onClick)
    }

    /** A card with an icon and a name under it. */
    private fun iconCard(icon: Drawable, name: String, tag: String, menu: (() -> Unit)? = null, onClick: () -> Unit): View {
        val face = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(ImageView(context).apply { setImageDrawable(icon) }, LinearLayout.LayoutParams(dp(48), dp(48)))
            addView(label(name))
        }
        return frame(face, tag, menu, onClick)
    }

    /** In place of the services when Commercial Break² isn't installed: where to get it. */
    private fun getCb2Card(): View {
        val face = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(label("Get Commercial Break²"))
            addView(label(Apps.CB2_RELEASES).apply { textSize = 11f; alpha = 0.7f })
        }
        return frame(face, "get-cb2", null) {
            Toast.makeText(this, "Install Commercial Break² from ${Apps.CB2_RELEASES}", Toast.LENGTH_LONG).show()
        }
    }

    /** At the end of the Apps row while any app is hidden: lists them to open or show again. */
    private fun hiddenCard(hiddenApps: List<Tile>): View {
        val face = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(label("Hidden apps").apply { textSize = 16f })
            addView(label("${hiddenApps.size}").apply { alpha = 0.7f })
        }
        return frame(face, HIDDEN, null) {
            dialog().setTitle("Hidden apps")
                .setItems(hiddenApps.map { it.label }.toTypedArray()) { _, which -> hiddenMenu(hiddenApps[which]) }
                .show()
        }
    }

    private fun label(text: String) = TextView(this).apply {
        this.text = text
        setTextColor(Color.WHITE)
        textSize = 14f
        gravity = Gravity.CENTER
        maxLines = 2
        setPadding(dp(8), dp(6), dp(8), 0)
    }

    /** The focusable frame every tile sits in: grows and gets a white outline when focused. */
    private fun frame(face: View, tag: String, menu: (() -> Unit)?, onClick: () -> Unit): View = FrameLayout(this).apply {
        this.tag = tag
        isFocusable = true
        background = GradientDrawable().apply { setColor(Look.CARD); cornerRadius = dp(8).toFloat() }
        foreground = GradientDrawable().apply { cornerRadius = dp(8).toFloat() }
        addView(face, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        layoutParams = LinearLayout.LayoutParams(dp(TILE_WIDTH), dp(TILE_WIDTH * 9 / 16)).apply { marginEnd = dp(16) }
        clipToOutline = true
        outlineProvider = ViewOutlineProvider.BACKGROUND
        setOnClickListener { onClick() }
        if (menu != null) {
            // Held Select is told by the remote's key repeats (or adb's long-press flag), not by
            // View's long-click timer, which adb's quick long press never reaches. Its release
            // then must not also open the app.
            setOnKeyListener { _, keyCode, event ->
                when {
                    keyCode == KeyEvent.KEYCODE_MENU -> {
                        if (event.action == KeyEvent.ACTION_UP) menu()
                        true
                    }
                    keyCode !in SELECT_KEYS -> false
                    // A new press (the menu's dialog usually gets the last one's release).
                    event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0 && !event.isLongPress -> {
                        menuShown = false
                        false
                    }
                    event.action == KeyEvent.ACTION_DOWN && (event.repeatCount > 0 || event.isLongPress) -> {
                        if (!menuShown) {
                            menuShown = true
                            menu()
                        }
                        true
                    }
                    event.action == KeyEvent.ACTION_UP && menuShown -> {
                        menuShown = false
                        true
                    }
                    else -> false
                }
            }
        }
        setOnFocusChangeListener { view, hasFocus ->
            val scale = if (hasFocus) 1.1f else 1f
            view.animate().scaleX(scale).scaleY(scale).setDuration(150).start()
            (view.foreground as GradientDrawable).setStroke(if (hasFocus) dp(3) else 0, Color.WHITE)
            view.elevation = if (hasFocus) dp(8).toFloat() else 0f
        }
    }

    /** An app's menu: Open, App info, Uninstall (apps that aren't part of the system), Hide. */
    private fun appMenu(tile: Tile, apps: List<Tile>) {
        val actions = listOfNotNull(
            "Open" to { launch(tile.intent, tile.label) },
            "App info" to { launch(appInfo(tile.packageName), "App info") },
            ("Uninstall" to { uninstall(tile) }).takeIf { tile.removable },
            "Hide" to { hide(tile, apps) },
        )
        dialog().setTitle(tile.label)
            .setItems(actions.map { it.first }.toTypedArray()) { _, which -> actions[which].second() }
            .show()
    }

    /** A hidden app, picked from Hidden apps: open it, or put it back in the Apps row. */
    private fun hiddenMenu(tile: Tile) {
        dialog().setTitle(tile.label)
            .setItems(arrayOf("Open", "Show in Apps")) { _, which ->
                if (which == 0) {
                    launch(tile.intent, tile.label)
                } else {
                    Apps.setHidden(this, tile.packageName, false)
                    focusNext = tile.component.flattenToString()
                    refresh()
                }
            }
            .show()
    }

    /** Hides an app; the focus moves to the tile after it (or before it, at the row's end). */
    private fun hide(tile: Tile, apps: List<Tile>) {
        val at = apps.indexOf(tile)
        val neighbour = apps.getOrNull(at + 1) ?: apps.getOrNull(at - 1)
        focusNext = neighbour?.component?.flattenToString() ?: HIDDEN
        Apps.setHidden(this, tile.packageName, true)
        refresh()
        Toast.makeText(this, "${tile.label} hidden. It's under Hidden apps at the end of the row.", Toast.LENGTH_LONG).show()
    }

    /** Android's own uninstall prompt; the row updates when the app is gone (packagesChanged). */
    private fun uninstall(tile: Tile) {
        launch(Intent(Intent.ACTION_DELETE, Uri.fromParts("package", tile.packageName, null)), "Uninstall")
    }

    private fun appInfo(packageName: String) =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private fun dialog() = AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)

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

    /**
     * A row of tiles that scrolls a little further than Android would, so the focused tile, grown
     * and outlined, stays clear of the row's ends instead of being cut off there.
     */
    private class Row(context: Context, private val margin: Int) : HorizontalScrollView(context) {
        override fun computeScrollDeltaToGetChildRectOnScreen(rect: Rect): Int =
            super.computeScrollDeltaToGetChildRectOnScreen(Rect(rect).apply { inset(-margin, 0) })
    }

    private companion object {
        const val TAG = "Home"
        const val TILE_WIDTH = 192
        val SELECT_KEYS = setOf(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER)
        const val HIDDEN = "hidden"
    }
}
