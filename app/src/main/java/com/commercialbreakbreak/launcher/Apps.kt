package com.commercialbreakbreak.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable

/** Something the home screen shows as a tile: a Commercial Break² service or an installed app. */
class Tile(
    val component: ComponentName,
    val label: String,
    /** The 16:9 TV banner, if the activity or its app has one. */
    val banner: Drawable?,
    val icon: Drawable,
    /** How it's opened: a service's activity directly, an app through its launcher entry. */
    val intent: Intent,
)

/** Finds the tiles: Commercial Break²'s services and the apps installed on the TV. */
object Apps {
    const val CB2 = "com.commercialbreakbreak.app"
    const val CB2_RELEASES = "github.com/sirkuttin/commercial-break-break/releases"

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
                tile(pm, activity, Intent().setComponent(component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
    }

    /**
     * Every app with a launcher entry, by name, one tile per app. An app's TV-style entry
     * (LEANBACK_LAUNCHER) is used if it has one; apps with only a phone-style one (LAUNCHER, as
     * many have on Fire TV) are included too. This launcher itself is left out.
     */
    fun installed(context: Context): List<Tile> {
        val pm = context.packageManager
        val tiles = LinkedHashMap<String, Tile>()
        for (category in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            for (resolved in pm.queryIntentActivities(query, 0)) {
                val activity = resolved.activityInfo
                if (activity.packageName == context.packageName || activity.packageName in tiles) continue
                val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
                    .setComponent(ComponentName(activity.packageName, activity.name))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                tiles[activity.packageName] = tile(pm, activity, intent)
            }
        }
        return tiles.values.sortedBy { it.label.lowercase() }
    }

    private fun tile(pm: PackageManager, activity: ActivityInfo, intent: Intent) = Tile(
        component = intent.component!!,
        label = activity.loadLabel(pm).toString(),
        banner = activity.loadBanner(pm) ?: activity.applicationInfo.loadBanner(pm),
        icon = activity.loadIcon(pm),
        intent = intent,
    )
}
