package com.example.mylauncher.util

import android.content.Context
import android.graphics.drawable.Drawable
import android.net.Uri

object WallpaperManager {
    private const val PREFS_NAME = "launcher_prefs"
    private const val KEY_WALLPAPER_URI = "wallpaper_uri"

    fun getSystemWallpaper(context: Context): Drawable? {
        return try {
            android.app.WallpaperManager.getInstance(context).drawable
        } catch (_: SecurityException) {
            null
        }
    }

    fun saveWallpaperUri(context: Context, uri: Uri) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WALLPAPER_URI, uri.toString())
            .apply()
    }

    fun getSavedWallpaperUri(context: Context): Uri? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WALLPAPER_URI, null)
            ?: return null
        return Uri.parse(raw)
    }

    fun clearSavedWallpaper(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_WALLPAPER_URI)
            .apply()
    }
}
