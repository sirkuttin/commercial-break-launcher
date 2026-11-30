package com.commercialbreakbreak.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.provider.Settings

/** Something the launcher shows as a tile: a Commercial Break² service or an installed app. */
class Tile(
    val component: ComponentName,
    val label: String,
    /** The 16:9 TV banner, if the activity or its app has one. */
    val banner: Drawable?,
    val icon: Drawable,
    /** How it's opened: a service's activity directly, an app through its launcher entry. */
    val intent: Intent,
    /** Not part of the system image, so it can be uninstalled. */
    val removable: Boolean,
    /** Has a TV launcher entry (LEANBACK_LAUNCHER); false for apps with only a phone one. */
    val tv: Boolean = true,
    /** Says it's a game (All apps shows games apart). */
    val game: Boolean = false,
    /** One of Commercial Break²'s services. */
    val service: Boolean = false,
) {
    val packageName: String get() = component.packageName

    /** What favorites and focus remember a tile by. */
    val key: String get() = component.flattenToString()

    /** Came with the TV (part of the system image, updated or not): All apps' "Came with the TV". */
    val system: Boolean get() = !removable
}

/**
 * Finds the tiles (Commercial Break²'s services and the apps installed on the TV) and remembers
 * what the user chose: favorites, in their order, and hidden apps.
 */
object Apps {
    const val CB2 = "com.commercialbreakbreak.app"
    const val CB2_RELEASES = "github.com/sirkuttin/commercial-break-break/releases"
    private const val CB2_SETTINGS = "com.commercialbreakbreak.app.action.SETTINGS"

    /**
     * Commercial Break²'s TV services, in its own order (Tubi, YouTube, Pluto TV, Paramount+): its
     * exported activities marked with a "service" meta-data (one per service, see CB²'s
     * AndroidManifest.xml) that have a TV banner. The phone-only ones (SoundCloud, X, ...) are
     * marked the same way but have no banner. A TV service CB² adds later shows up here without a
     * launcher update. Empty if CB² isn't installed.
     */
    fun services(context: Context): List<Tile> {
        val pm = context.packageManager
        val info = try {
            pm.getPackageInfo(CB2, PackageManager.GET_ACTIVITIES or PackageManager.GET_META_DATA)
        } catch (e: PackageManager.NameNotFoundException) {
            return emptyList()
        }
        return info.activities.orEmpty()
            .filter { it.exported && it.enabled && it.banner != 0 && it.metaData?.getString("service") != null }
            .map { activity ->
                val component = ComponentName(activity.packageName, activity.name)
                tile(pm, activity, Intent().setComponent(component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), tv = true, service = true)
            }
    }

    /**
     * Every app with a launcher entry, by name, one tile per app. An app's TV-style entry
     * (LEANBACK_LAUNCHER) is used if it has one; apps with only a phone-style one (LAUNCHER, as
     * many have on Fire TV) are included too, marked as such. Left out: this launcher, Commercial
     * Break² (its services have their own row; its settings are reached from Settings, see
     * [cb2Settings]) and the TV's Settings app (Settings links to it).
     */
    fun installed(context: Context): List<Tile> {
        val pm = context.packageManager
        val tiles = LinkedHashMap<String, Tile>()
        val settings = pm.resolveActivity(Intent(Settings.ACTION_SETTINGS), 0)?.activityInfo?.packageName
        val leftOut = setOfNotNull(context.packageName, CB2, settings)
        for (category in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            for (resolved in pm.queryIntentActivities(query, 0)) {
                val activity = resolved.activityInfo
                if (activity.packageName in leftOut || activity.packageName in tiles) continue
                val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
                    .setComponent(ComponentName(activity.packageName, activity.name))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                tiles[activity.packageName] = tile(pm, activity, intent, tv = category == Intent.CATEGORY_LEANBACK_LAUNCHER)
            }
        }
        return tiles.values.sortedBy { it.label.lowercase() }
    }

    /**
     * Commercial Break²'s public settings screen (CB² 0.9.1 and later), for Settings' "Commercial
     * Break² settings": its settings list, or straight to one [service]'s settings (on TV: tubi,
     * youtube, pluto, paramount or controller; CB² ignores any other id). Always aimed at CB² by
     * package, since a "CB² test" build may answer the same action. Not a new task: Back from it
     * returns here, not to whatever CB² screen was last open. Null if CB² is missing or older.
     */
    fun cb2Settings(context: Context, service: String? = null): Intent? {
        val intent = Intent(CB2_SETTINGS).setPackage(CB2)
        if (service != null) intent.putExtra("service", service)
        return intent.takeIf { context.packageManager.resolveActivity(it, 0) != null }
    }

    /** Commercial Break² is installed (any version). */
    fun cb2Installed(context: Context): Boolean = try {
        context.packageManager.getPackageInfo(CB2, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    /** The packages hidden from the launcher (see the app menu's Hide). */
    fun hidden(context: Context): Set<String> =
        prefs(context).getStringSet(HIDDEN, null).orEmpty()

    fun setHidden(context: Context, packageName: String, hide: Boolean) {
        val now = hidden(context).toMutableSet().apply { if (hide) add(packageName) else remove(packageName) }
        prefs(context).edit().putStringSet(HIDDEN, now).apply()
    }

    /**
     * The Apps row's order (home-screen spec 5.5): TV apps the user installed, then TV apps that
     * came with the TV, then games, then phone apps; A to Z within each.
     */
    fun appsRowOrder(apps: List<Tile>): List<Tile> =
        apps.sortedWith(compareBy<Tile>({ group(it) }, { it.label.lowercase() }))

    private fun group(tile: Tile) = when {
        !tile.tv -> 3
        tile.game -> 2
        tile.system -> 1
        else -> 0
    }

    /**
     * Adds Commercial Break²'s services the launcher hasn't seen before to favorites (home-screen
     * spec 5.3): the first time, all of them at the front in CB²'s order (before any existing
     * favorites); a service CB² adds later, at the end. A service once seen is never added again
     * by itself, so one the user removed stays removed (Settings can add it back, see
     * [servicesNotInFavorites]). Returns whether favorites changed.
     */
    fun addNewServices(context: Context, services: List<Tile>): Boolean {
        val seen = prefs(context).getStringSet(SEEN_SERVICES, null).orEmpty()
        val fresh = services.map { it.key }.filter { it !in seen }
        if (fresh.isEmpty()) return false
        val favorites = favorites(context)
        val adding = fresh.filter { it !in favorites }
        saveFavorites(context, if (seen.isEmpty()) adding + favorites else favorites + adding)
        prefs(context).edit().putStringSet(SEEN_SERVICES, seen + fresh).apply()
        return adding.isNotEmpty()
    }

    /** Commercial Break²'s services that aren't favorites (Settings offers to add them back). */
    fun servicesNotInFavorites(context: Context, services: List<Tile>): List<Tile> {
        val favorites = favorites(context)
        return services.filter { it.key !in favorites }
    }

    /** The favorites' keys ([Tile.key]), in the user's order. */
    fun favorites(context: Context): List<String> =
        prefs(context).getString(FAVORITES, null)?.split('\n')?.filter { it.isNotEmpty() }.orEmpty()

    fun setFavorite(context: Context, key: String, favorite: Boolean) {
        val now = favorites(context).filter { it != key } + listOfNotNull(key.takeIf { favorite })
        saveFavorites(context, now)
    }

    /** Moves a favorite [by] places (negative: towards the start); returns whether it moved. */
    fun moveFavorite(context: Context, key: String, by: Int): Boolean {
        val list = favorites(context).toMutableList()
        val from = list.indexOf(key)
        val to = from + by
        if (from < 0 || to !in list.indices) return false
        list.add(to, list.removeAt(from))
        saveFavorites(context, list)
        return true
    }

    private fun saveFavorites(context: Context, keys: List<String>) =
        prefs(context).edit().putString(FAVORITES, keys.joinToString("\n")).apply()

    private const val HIDDEN = "hidden"
    private const val FAVORITES = "favorites"
    private const val SEEN_SERVICES = "seenServices"

    private fun prefs(context: Context) = context.getSharedPreferences("home", Context.MODE_PRIVATE)

    private fun tile(pm: PackageManager, activity: ActivityInfo, intent: Intent, tv: Boolean, service: Boolean = false): Tile {
        val app = activity.applicationInfo
        @Suppress("DEPRECATION")
        val game = (Build.VERSION.SDK_INT >= 26 && app.category == ApplicationInfo.CATEGORY_GAME) ||
            app.flags and ApplicationInfo.FLAG_IS_GAME != 0
        return Tile(
            component = intent.component!!,
            label = activity.loadLabel(pm).toString(),
            banner = activity.loadBanner(pm) ?: app.loadBanner(pm),
            icon = activity.loadIcon(pm),
            intent = intent,
            removable = app.flags and ApplicationInfo.FLAG_SYSTEM == 0,
            tv = tv,
            game = game,
            service = service,
        )
    }
}
