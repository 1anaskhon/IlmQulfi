package uz.vazifa.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (Prefs.enabled(c) && Perm.overlay(c) && Perm.usage(c)) {
            c.startForegroundService(Intent(c, LockService::class.java))
        }
    }
}
