package com.commercialbreakbreak.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast

/**
 * The menu a held Select (or Menu) opens on a tile, and the hidden apps' list, the same on every
 * screen. [changed] rebuilds the caller's screen after a change, focusing the tile with the given
 * key if there is one.
 */
class AppMenu(private val activity: Activity, private val views: TileViews, private val changed: (focus: String?) -> Unit) {

    /**
     * [tile]'s menu: Open; Add to or Remove from favorites; Move ([move], favorites on the home
     * screen only); and for apps (not Commercial Break²'s services) App info, Uninstall (apps that
     * aren't part of the system) and Hide. [around] is the tiles next to it, where the focus goes
     * when it's hidden.
     */
    fun show(tile: Tile, around: List<Tile>, move: (() -> Unit)? = null) {
        val favorite = tile.key in Apps.favorites(activity)
        val actions = listOfNotNull(
            "Open" to { views.launch(tile.intent, tile.label) },
            if (favorite) "Remove from favorites" to { setFavorite(tile, false) }
            else "Add to favorites" to { setFavorite(tile, true) },
            move?.let { ("Move" to it).takeIf { favorite } },
            ("App info" to { views.launch(appInfo(tile.packageName), "App info") }).takeIf { !tile.service },
            ("Uninstall" to { uninstall(tile) }).takeIf { tile.removable && !tile.service },
            ("Hide" to { hide(tile, around) }).takeIf { !tile.service },
        )
        dialog().setTitle(tile.label)
            .setItems(actions.map { it.first }.toTypedArray()) { _, which -> actions[which].second() }
            .show()
    }

    /** The hidden apps, to open one or show it again. */
    fun showHidden(hidden: List<Tile>) {
        dialog().setTitle("Hidden apps")
            .setItems(hidden.map { it.label }.toTypedArray()) { _, which ->
                val tile = hidden[which]
                dialog().setTitle(tile.label)
                    .setItems(arrayOf("Open", "Show again")) { _, choice ->
                        if (choice == 0) {
                            views.launch(tile.intent, tile.label)
                        } else {
                            Apps.setHidden(activity, tile.packageName, false)
                            changed(null)
                        }
                    }
                    .show()
            }
            .show()
    }

    private fun setFavorite(tile: Tile, favorite: Boolean) {
        Apps.setFavorite(activity, tile.key, favorite)
        changed(tile.key)
        Toast.makeText(activity, if (favorite) "${tile.label} added to Favorites" else "${tile.label} removed from Favorites",
            Toast.LENGTH_SHORT).show()
    }

    /** Hides an app; the focus moves to the tile after it (or before it, at the end). */
    private fun hide(tile: Tile, around: List<Tile>) {
        val at = around.indexOf(tile)
        val neighbour = around.getOrNull(at + 1) ?: around.getOrNull(at - 1)
        Apps.setHidden(activity, tile.packageName, true)
        changed(neighbour?.key)
        Toast.makeText(activity, "${tile.label} hidden. Bring it back in Settings, Hidden apps.", Toast.LENGTH_LONG).show()
    }

    /** Android's own uninstall prompt; the screens update when the app is gone. */
    private fun uninstall(tile: Tile) {
        views.launch(Intent(Intent.ACTION_DELETE, Uri.fromParts("package", tile.packageName, null)), "Uninstall")
    }

    private fun appInfo(packageName: String) =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private fun dialog() = AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
}
