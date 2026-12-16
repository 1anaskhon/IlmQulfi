package uz.vazifa.app

import android.app.*
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.app.ServiceCompat

class LockService : Service() {

    private val h = Handler(Looper.getMainLooper())
    private lateinit var wm: WindowManager
    private var overlay: View? = null
    private var overlayPkg = ""
    private var current = ""
    private val unlockedUntil = HashMap<String, Long>()

    private val tick = object : Runnable {
        override fun run() {
            try { check() } catch (_: Exception) {}
            h.postDelayed(this, 600)
        }
    }

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("vazifa", "Vazifa", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "vazifa")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("Vazifa ishlayapti")
            .setContentText("Tanlangan ilovalar ochilishidan oldin misol so‘raladi")
            .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
            .build()
        ServiceCompat.startForeground(this, 1, n,
            if (Build.VERSION.SDK_INT >= 34) android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0)
        h.post(tick)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY
    override fun onBind(i: Intent?): IBinder? = null

    override fun onDestroy() {
        h.removeCallbacks(tick)
        hide()
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun poll() {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val ev = usm.queryEvents(now - 5000, now)
        val e = UsageEvents.Event()
        while (ev.hasNextEvent()) {
            ev.getNextEvent(e)
            if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) current = e.packageName
        }
    }

    private fun check() {
        poll()
        val locked = Prefs.locked(this)
        val now = System.currentTimeMillis()
        if (current in locked && current != packageName) {
            if (overlay != null && overlayPkg != current) hide()
            if (overlay == null && (unlockedUntil[current] ?: 0L) < now) show(current)
        } else if (overlay != null) {
            hide()
        }
    }

    private fun goHome() {
        hide()
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun hide() {
        overlay?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        overlay = null
        overlayPkg = ""
    }

    private fun show(pkg: String) {
        val label = try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
        } catch (_: Exception) { "Ilova" }

        val root = object : FrameLayout(this) {
            override fun dispatchKeyEvent(e: KeyEvent): Boolean {
                if (e.keyCode == KeyEvent.KEYCODE_BACK) {
                    if (e.action == KeyEvent.ACTION_UP) goHome()
                    return true
                }
                return super.dispatchKeyEvent(e)
            }
        }
        root.setBackgroundColor(C.BG)
        root.addView(PatternView(this), FrameLayout.LayoutParams(MATCH, MATCH))

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        col.addView(EmblemView(this), LinearLayout.LayoutParams(dp(72), dp(72)))
        col.addView(tv("Ilova qulflangan", 13f, C.ACCENT, 1, true), lp(WRAP, WRAP, dp(16)))
        col.addView(tv(label, 26f, C.TEXT, 2, true), lp(MATCH, WRAP, dp(4)))
        col.addView(tv("Ochish uchun misolni yeching", 14f, C.MUTED, 0, true), lp(MATCH, WRAP, dp(4)))
        val card = TaskCard(this, Prefs.level(this), "MISOL") {
            unlockedUntil[pkg] = System.currentTimeMillis() + Prefs.minutes(this) * 60_000L
            h.postDelayed({ hide() }, 400)
        }
        col.addView(card, lp(MATCH, WRAP, dp(24)))
        col.addView(btn("Bosh ekranga qaytish", Kind.SECONDARY) { goHome() }, lp(MATCH, WRAP, dp(16)))
        root.addView(col, FrameLayout.LayoutParams(MATCH, MATCH))

        val params = WindowManager.LayoutParams(
            MATCH, MATCH,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.OPAQUE
        ).apply {
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        }
        wm.addView(root, params)
        overlay = root
        overlayPkg = pkg
    }
}
