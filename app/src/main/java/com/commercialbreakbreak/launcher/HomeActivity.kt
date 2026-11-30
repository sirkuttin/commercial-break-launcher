package com.commercialbreakbreak.launcher

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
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
 * row of the installed apps. Rebuilt when apps are installed, removed or updated.
 */
class HomeActivity : Activity() {

    private lateinit var rows: LinearLayout
    private lateinit var page: ScrollView
    private var shown: List<String> = emptyList() // the tiles on screen, to rebuild only on a change
    private var firstTile: View? = null // the first service, where Home returns to

    private val packagesChanged = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        rows = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(32), dp(24), dp(32), dp(24))
        }
        page = ScrollView(this).apply {
            setBackgroundColor(BACKGROUND)
            isFillViewport = true
            addView(rows)
        }
        setContentView(page)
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
    }

    override fun onStop() {
        unregisterReceiver(packagesChanged)
        super.onStop()
    }

    /** Home while the home screen is showing: back to the first tile. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (Intent.ACTION_MAIN == intent.action && hasWindowFocus()) focusFirst()
    }

    /** Back on the home screen goes nowhere (there is nothing behind it). */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        if (event.keyCode == KeyEvent.KEYCODE_BACK) true else super.dispatchKeyEvent(event)

    private fun refresh() {
        val services = Apps.services(this)
        val apps = Apps.installed(this)
        val key = (services + apps).map { it.component.flattenToString() + "|" + it.label }
        if (key == shown) return
        val focused = currentFocus?.tag as? String
        shown = key

        rows.removeAllViews()
        rows.addView(heading("Commercial Break²"))
        val serviceCards = if (services.isEmpty()) listOf(getCb2Card()) else services.map(::card)
        firstTile = serviceCards.first()
        rows.addView(row(serviceCards))
        rows.addView(heading("Apps"))
        rows.addView(row(apps.map(::card)))

        val again = focused?.let { rows.findViewWithTag<View>(it) }
        if (again != null) again.requestFocus() else focusFirst()
    }

    private fun focusFirst() {
        page.scrollTo(0, 0)
        (firstTile?.parent?.parent as? HorizontalScrollView)?.scrollTo(0, 0)
        firstTile?.requestFocus()
    }

    private fun heading(text: String) = TextView(this).apply {
        this.text = text
        setTextColor(Color.WHITE)
        textSize = 20f
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(16), dp(16), 0, dp(4))
    }

    private fun row(cards: List<View>) = HorizontalScrollView(this).apply {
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

    /** A tile: the app's banner, or its icon and name on a card when it has no banner. */
    private fun card(tile: Tile): View {
        val face: View = tile.banner?.let { banner ->
            ImageView(this).apply {
                setImageDrawable(banner)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
        } ?: LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(ImageView(context).apply { setImageDrawable(tile.icon) }, LinearLayout.LayoutParams(dp(48), dp(48)))
            addView(label(tile.label))
        }
        return frame(face, tile.component.flattenToString()) { open(tile) }
    }

    /** In place of the services when Commercial Break² isn't installed: where to get it. */
    private fun getCb2Card(): View {
        val face = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(label("Get Commercial Break²"))
            addView(label(Apps.CB2_RELEASES).apply { textSize = 11f; alpha = 0.7f })
        }
        return frame(face, "get-cb2") {
            Toast.makeText(this, "Install Commercial Break² from ${Apps.CB2_RELEASES}", Toast.LENGTH_LONG).show()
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
    private fun frame(face: View, tag: String, onClick: () -> Unit): View = FrameLayout(this).apply {
        this.tag = tag
        isFocusable = true
        background = GradientDrawable().apply { setColor(CARD); cornerRadius = dp(8).toFloat() }
        foreground = GradientDrawable().apply { cornerRadius = dp(8).toFloat() }
        addView(face, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        layoutParams = LinearLayout.LayoutParams(dp(TILE_WIDTH), dp(TILE_WIDTH * 9 / 16)).apply { marginEnd = dp(16) }
        clipToOutline = true
        outlineProvider = ViewOutlineProvider.BACKGROUND
        setOnClickListener { onClick() }
        setOnFocusChangeListener { view, hasFocus ->
            val scale = if (hasFocus) 1.1f else 1f
            view.animate().scaleX(scale).scaleY(scale).setDuration(150).start()
            (view.foreground as GradientDrawable).setStroke(if (hasFocus) dp(3) else 0, Color.WHITE)
            view.elevation = if (hasFocus) dp(8).toFloat() else 0f
        }
    }

    private fun open(tile: Tile) {
        try {
            startActivity(tile.intent)
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "Can't open ${tile.component}", e)
            Toast.makeText(this, "Can't open ${tile.label}", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Log.w(TAG, "Not allowed to open ${tile.component}", e)
            Toast.makeText(this, "Can't open ${tile.label}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val TAG = "Home"
        const val TILE_WIDTH = 192
        val BACKGROUND = Color.rgb(0x12, 0x12, 0x14)
        val CARD = Color.rgb(0x2a, 0x2a, 0x30)
    }
}
