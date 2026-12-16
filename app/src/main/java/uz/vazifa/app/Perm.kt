package uz.vazifa.app

import android.app.AppOpsManager
import android.content.Context
import android.os.Process
import android.provider.Settings

object Perm {
    fun overlay(c: Context) = Settings.canDrawOverlays(c)
    fun usage(c: Context): Boolean {
        val ao = c.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        return ao.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), c.packageName) == AppOpsManager.MODE_ALLOWED
    }
}
