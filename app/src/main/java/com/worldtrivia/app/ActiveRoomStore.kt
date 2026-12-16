package com.worldtrivia.app

import android.content.Context

internal object ActiveRoomStore {
    private const val PREFS = "high_nrg_active_room"
    fun read(context: Context): String? = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("private_code", null)
    fun save(context: Context, code: String) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("private_code", code).apply()
    fun clear(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("private_code").apply()
}
