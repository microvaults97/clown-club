package com.ladmoqo4.tagvun.data.local

import android.content.Context
import android.content.SharedPreferences

class ProgressPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun readString(key: String, fallback: String): String =
        prefs.getString(key, fallback) ?: fallback

    fun writeString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    companion object {
        private const val FILE_NAME = "clownclub_prefs"

        const val KEY_TOTAL_DUST = "total_dust"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_GEMS_CUT_TOTAL = "gems_cut_total"
        const val KEY_ACTIVE_TOOL = "active_tool_id"
        const val KEY_UNLOCKED_TOOLS = "unlocked_tool_ids"
        const val KEY_COLLECTION = "collection_json"
        const val KEY_ASSIST_MARKERS = "assist_markers"
        const val KEY_PLANE_GUIDES = "plane_guides"
        const val KEY_CUT_CONFIRM = "cut_confirm"
    }
}
