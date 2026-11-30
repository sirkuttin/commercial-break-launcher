package com.commercialbreakbreak.launcher

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * The home screen: the top bar ([TopBar]), then Favorites (any apps the user adds, Commercial
 * Break²'s services included; no row until there's one), then Commercial Break²'s services in a
 * row of their own, then Apps (every installed app that isn't hidden). The focused tile's name shows under its row. Rebuilt when apps are installed,
 * removed or updated, and after a change from a tile's menu.
 *
 * Where the focus lands: coming back from an app, on the tile that opened it (it never moved);
 * Home while the home screen is showing, and the first time it shows after the TV slept, on the
 * first Commercial Break² service. Holding Back opens the TV's Settings panel (on the Shield its
 * first item is "Sleep now").
 */
class HomeActivity : Activity() {

    private lateinit var views: TileViews
    private lateinit var menu: AppMenu
    private lateinit var topBar: TopBar
    private lateinit var rows: LinearLayout
    private lateinit var page: ScrollView
    private var shown: List<String> = emptyList() // the tiles on screen, to rebuild only on a change
    private var firstTile: View? = null // the first service, where Home returns to
    private var slept = false // the screen went off since the home screen last showed
    private var backHeld = false // Back is held and the Settings panel opened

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
        views = TileViews(this)
        menu = AppMenu(this, views) { focus -> refresh(force = true, focus = focus) }
        topBar = TopBar(this, views)
        rows = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(views.dp(32), views.dp(8), views.dp(32), views.dp(24))
        }
        // Scrolls far enough to show the focused row's tile grown and its name line under it.
        page = TileViews.Page(this, views.dp(48)).apply {
            isFillViewport = true
            addView(rows)
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Look.BACKGROUND)
            addView(topBar.view)
            addView(page, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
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
        topBar.start()
        if (slept) {
            slept = false
            focusFirst()
        }
    }

    /**
     * All apps and Settings may have changed favorites or hidden apps meanwhile. On resume, not
     * start: Settings is a panel over the home screen, which doesn't stop behind it.
     */
    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onStop() {
        unregisterReceiver(packagesChanged)
        topBar.stop()
        endMove()
        super.onStop()
    }

    /** Home while the home screen is showing: back to the first service. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (Intent.ACTION_MAIN == intent.action && hasWindowFocus()) {
            endMove()
            focusFirst()
        }
    }

    /**
     * Back: while a favorite is being moved, ends the move; held, opens the TV's Settings panel;
     * otherwise nothing (there is nothing behind the home screen). While moving, Left and Right
     * move the favorite and Select ends the move.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val moving = views.moving
        if (moving != null) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (event.action == KeyEvent.ACTION_DOWN) {
                        val by = if (event.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) -1 else 1
                        if (Apps.moveFavorite(this, moving, by)) refresh(force = true, focus = moving)
                    }
                    return true
                }
                KeyEvent.KEYCODE_BACK, in TileViews.SELECT_KEYS -> {
                    if (event.action == KeyEvent.ACTION_UP) endMove()
                    return true
                }
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN -> return true
            }
        }
        if (event.keyCode != KeyEvent.KEYCODE_BACK) return super.dispatchKeyEvent(event)
        when {
            event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0 && !event.isLongPress -> backHeld = false
            event.action == KeyEvent.ACTION_DOWN && !backHeld -> {
                backHeld = true
                views.launch(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), "TV settings")
            }
        }
        return true
    }

    private fun refresh(force: Boolean = false, focus: String? = null) {
        val services = Apps.services(this)
        val hidden = Apps.hidden(this)
        val apps = Apps.installed(this).filter { it.packageName !in hidden }
        val byKey = (services + apps).associateBy { it.key }
        val favorites = Apps.favorites(this).mapNotNull { byKey[it] }
        val key = favorites.map { "fav|" + it.key + "|" + it.label } + services.map { it.key + "|" + it.label } +
            apps.map { "app|" + it.key + "|" + it.label }
        if (key == shown && !force) return
        val focused = focus ?: currentFocus?.tag as? String
        shown = key

        rows.removeAllViews()
        val width = views.dp(TILE_WIDTH)

        // Favorites, only once there are some.
        if (favorites.isNotEmpty()) {
            val favoritesName = nameLine()
            rows.addView(heading("Favorites"))
            rows.addView(row(favorites.map { tile ->
                views.card(tile, width, { menu.show(tile, favorites) { startMove(tile) } }, named(favoritesName, tile.label))
            }))
            rows.addView(favoritesName)
        }

        // Commercial Break²'s services.
        val servicesName = nameLine()
        rows.addView(heading("Commercial Break²"))
        val serviceCards = if (services.isEmpty()) {
            listOf(views.textCard(listOf("Get Commercial Break²", Apps.CB2_RELEASES), GET_CB2, width,
                named(servicesName, "Commercial Break² isn't installed")) {
                Toast.makeText(this, "Install Commercial Break² from ${Apps.CB2_RELEASES}", Toast.LENGTH_LONG).show()
            })
        } else {
            services.map { tile -> views.card(tile, width, { menu.show(tile, services) }, named(servicesName, tile.label)) }
        }
        firstTile = serviceCards.first()
        rows.addView(row(serviceCards))
        rows.addView(servicesName)

        // Apps: TV apps as banners, apps with only a phone-style entry as their icon and name.
        if (apps.isNotEmpty()) {
            val appsName = nameLine()
            rows.addView(heading("Apps"))
            rows.addView(row(apps.map { tile -> views.card(tile, width, { menu.show(tile, apps) }, named(appsName, tile.label)) }))
            rows.addView(appsName)
        }

        // A favorite and a service can share a key: the first match (Favorites) gets the focus.
        val again = focused?.let { rows.findViewWithTag<View>(it) }
        if (again != null) again.requestFocus() else focusFirst()
        views.moving?.let { rows.findViewWithTag<View>(it) }?.let { views.outline(it, true) }
    }

    /** Starts moving a favorite: Left and Right move it, Select or Back ends the move. */
    private fun startMove(tile: Tile) {
        views.moving = tile.key
        refresh(force = true, focus = tile.key)
        Toast.makeText(this, "Moving ${tile.label}: Left and Right to move it, Select when it's in place", Toast.LENGTH_LONG).show()
    }

    private fun endMove() {
        val moving = views.moving ?: return
        views.moving = null
        rows.findViewWithTag<View>(moving)?.let { views.outline(it, it.hasFocus()) }
    }

    private fun focusFirst() {
        page.scrollTo(0, 0)
        (firstTile?.parent?.parent as? HorizontalScrollView)?.scrollTo(0, 0)
        firstTile?.requestFocus()
    }

    /** The line under a row that shows its focused tile's name. */
    private fun nameLine() = TextView(this).apply {
        setTextColor(Color.WHITE)
        textSize = 18f
        maxLines = 1
        setPadding(views.dp(16), 0, 0, views.dp(8))
        minHeight = views.dp(32)
    }

    /** A tile's focus listener that shows [name] under its row while it has the focus. */
    private fun named(line: TextView, name: String): (Boolean) -> Unit = { hasFocus ->
        if (hasFocus) line.text = name else if (line.text == name) line.text = ""
    }

    private fun heading(text: String) = TextView(this).apply {
        this.text = text
        setTextColor(Color.WHITE)
        textSize = 20f
        typeface = Typeface.DEFAULT_BOLD
        setPadding(views.dp(16), views.dp(12), 0, views.dp(4))
    }

    private fun row(cards: List<View>) = TileViews.Row(this, views.dp(32)).apply {
        isHorizontalScrollBarEnabled = false
        clipChildren = false
        clipToPadding = false
        // Room for the focused tile to grow without being cut off.
        setPadding(views.dp(16), views.dp(12), views.dp(16), views.dp(12))
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            clipChildren = false
            cards.forEach { addView(it) }
        })
    }

    private companion object {
        const val TILE_WIDTH = 164
        const val GET_CB2 = "get-cb2"
    }
}
