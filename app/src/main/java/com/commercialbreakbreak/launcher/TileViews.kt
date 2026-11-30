package com.commercialbreakbreak.launcher

import android.animation.ValueAnimator
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Draws the launcher's tiles, the same on every screen: a focusable frame that grows and gets an
 * outline when focused, opens its menu when Select is held (or on Menu), and opens what it stands
 * for on Select.
 */
class TileViews(private val activity: Activity) {

    /** The favorite being moved (see HomeActivity): its outline is drawn in [MOVING]. */
    var moving: String? = null

    private var menuShown = false // Select is held on a tile and its menu opened (see frame)

    /** A tile: the app's banner, or its icon and name on a card when it has no banner. */
    fun card(tile: Tile, width: Int, menu: (() -> Unit)?, focused: ((Boolean) -> Unit)?): View {
        val onClick = { launch(tile.intent, tile.label) }
        val banner = tile.banner ?: return iconCard(tile.icon, tile.label, tile.key, width, width * 9 / 16, menu, focused, onClick = onClick)
        val face = ImageView(activity).apply {
            setImageDrawable(banner)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        return frame(face, tile.key, width, width * 9 / 16, menu, focused, onClick)
    }

    /**
     * A card with an icon and a name under it. [iconSize] (px) is the icon's size: by default 40 dp
     * on small cards and 48 on larger ones (the home screen's phone-app squares ask for 48).
     */
    fun iconCard(
        icon: Drawable, name: String, tag: String, width: Int, height: Int,
        menu: (() -> Unit)?, focused: ((Boolean) -> Unit)?,
        iconSize: Int = if (height < dp(100)) dp(40) else dp(48),
        onClick: () -> Unit,
    ): View {
        val face = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(ImageView(context).apply { setImageDrawable(icon) }, LinearLayout.LayoutParams(iconSize, iconSize))
            addView(label(name).apply { if (height < dp(100)) { textSize = 11f; maxLines = 1 } })
        }
        return frame(face, tag, width, height, menu, focused, onClick)
    }

    /** A card of text lines, the first larger (e.g. "Get Commercial Break²" and where from). */
    fun textCard(lines: List<String>, tag: String, width: Int, focused: ((Boolean) -> Unit)?, onClick: () -> Unit): View {
        val face = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            lines.forEachIndexed { i, line ->
                addView(label(line).apply { if (i == 0) textSize = 16f else { textSize = 11f; alpha = 0.7f } })
            }
        }
        return frame(face, tag, width, width * 9 / 16, null, focused, onClick)
    }

    fun label(text: String) = TextView(activity).apply {
        this.text = text
        setTextColor(Color.WHITE)
        textSize = 14f
        gravity = Gravity.CENTER
        maxLines = 2
        setPadding(dp(8), dp(6), dp(8), 0)
    }

    /** The focusable frame every tile sits in. [focused] hears when it gains or loses the focus. */
    fun frame(
        face: View, tag: String, width: Int, height: Int,
        menu: (() -> Unit)?, focused: ((Boolean) -> Unit)?, onClick: () -> Unit,
    ): View = FrameLayout(activity).apply {
        this.tag = tag
        isFocusable = true
        background = GradientDrawable().apply { setColor(Look.CARD); cornerRadius = dp(8).toFloat() }
        foreground = GradientDrawable().apply { cornerRadius = dp(8).toFloat() }
        addView(face, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        layoutParams = LinearLayout.LayoutParams(width, height).apply { marginEnd = dp(16) }
        clipToOutline = true
        outlineProvider = ViewOutlineProvider.BACKGROUND
        setOnClickListener { onClick() }
        if (menu != null) {
            // Held Select is told by the key's repeats (or adb's long-press flag), not by View's
            // long-click timer, which adb's quick long press never reaches. Its release then must
            // not also open the app.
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
            outline(view, hasFocus)
            view.elevation = if (hasFocus) dp(8).toFloat() else 0f
            focused?.invoke(hasFocus)
        }
    }

    /** Draws [view]'s outline: white when focused, [MOVING] while it's the favorite being moved. */
    fun outline(view: View, hasFocus: Boolean) {
        val moving = view.tag == moving
        (view.foreground as GradientDrawable).setStroke(if (hasFocus || moving) dp(3) else 0, if (moving) MOVING else Color.WHITE)
    }

    fun launch(intent: Intent, name: String) {
        try {
            activity.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "Can't open $name: $intent", e)
            Toast.makeText(activity, "Can't open $name", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Log.w(TAG, "Not allowed to open $name: $intent", e)
            Toast.makeText(activity, "Can't open $name", Toast.LENGTH_SHORT).show()
        }
    }

    fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()

    /**
     * A home-screen row of tiles that slides sideways only when told to ([reveal]), never by
     * itself: Android's own scrolling (on focus, on a layout change) is switched off. So the row
     * moves only as far as needed for the focused tile to show whole between the screen's
     * [margin]s (home-screen spec, section 4), and the focused tile's name can be placed where the
     * tile will end up before the slide has finished.
     */
    class Row(context: Context, private val margin: Int) : HorizontalScrollView(context) {
        /** Where the row is sliding to, or sits. */
        var target = 0
            private set
        private var slide: ValueAnimator? = null
        private var placed = false // laid out once, so scrolling means something

        init {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        override fun computeScrollDeltaToGetChildRectOnScreen(rect: Rect): Int = 0

        /**
         * Where a rebuilt row starts (the old row's place, so a rebuild doesn't make it jump back
         * to its start). Before its first layout a scroll would be lost, so it's applied then.
         */
        fun startAt(x: Int) {
            target = x
            if (placed) scrollTo(x, 0)
        }

        override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
            super.onLayout(changed, l, t, r, b)
            if (!placed) {
                placed = true
                scrollTo(target, 0)
                target = scrollX // as far as the row really goes
            }
        }

        /** Where the row's scroll must be for [tile] (one of its tiles) to show whole. */
        fun scrollFor(tile: View): Int {
            val content = getChildAt(0) ?: return 0
            val left = content.left + tile.left
            val right = left + tile.width
            val most = (content.width + paddingLeft + paddingRight - width).coerceAtLeast(0)
            val least = right - (width - margin)
            return target.coerceIn(least, (left - margin).coerceAtLeast(least)).coerceIn(0, most)
        }

        /** Where [tile] is on screen once the row has slid to it: its left and right, in px. */
        fun placeOf(tile: View): Pair<Int, Int> {
            val content = getChildAt(0) ?: return 0 to 0
            val left = content.left + tile.left - scrollFor(tile)
            return left to left + tile.width
        }

        /** Slides (or, with [animate] false, jumps) so [tile] shows whole. */
        fun reveal(tile: View, animate: Boolean) = slideTo(scrollFor(tile), animate)

        fun slideTo(x: Int, animate: Boolean) {
            slide?.cancel()
            target = x
            if (!animate || scrollX == x) {
                scrollTo(x, 0)
                return
            }
            slide = ValueAnimator.ofInt(scrollX, x).apply {
                duration = SLIDE_MS
                interpolator = DecelerateInterpolator()
                addUpdateListener { scrollTo(it.animatedValue as Int, 0) }
                start()
            }
        }
    }

    /**
     * A page scrolling up and down (All apps) a little further than Android would, so the focused
     * tile, grown and outlined, stays clear of the page's ends instead of being cut off there.
     */
    class Page(context: Context, private val margin: Int) : ScrollView(context) {
        override fun computeScrollDeltaToGetChildRectOnScreen(rect: Rect): Int =
            super.computeScrollDeltaToGetChildRectOnScreen(Rect(rect).apply { inset(0, -margin) })
    }

    companion object {
        private const val TAG = "Tiles"
        val SELECT_KEYS = setOf(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER)
        val MOVING = Color.rgb(0xff, 0xd4, 0x00)

        /** How long the home screen's rows and page take to slide (spec section 4: about 200 ms). */
        const val SLIDE_MS = 200L
    }
}
