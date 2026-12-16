package uz.vazifa.app

import android.content.Context

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("vazifa", Context.MODE_PRIVATE)
    fun locked(c: Context): Set<String> = sp(c).getStringSet("locked", emptySet()) ?: emptySet()
    fun setLocked(c: Context, s: Set<String>) = sp(c).edit().putStringSet("locked", HashSet(s)).apply()
    fun level(c: Context) = sp(c).getInt("level", 1)
    fun setLevel(c: Context, v: Int) = sp(c).edit().putInt("level", v).apply()
    fun minutes(c: Context) = sp(c).getInt("minutes", 5)
    fun setMinutes(c: Context, v: Int) = sp(c).edit().putInt("minutes", v).apply()
    fun enabled(c: Context) = sp(c).getBoolean("enabled", false)
    fun setEnabled(c: Context, v: Boolean) = sp(c).edit().putBoolean("enabled", v).apply()
}
