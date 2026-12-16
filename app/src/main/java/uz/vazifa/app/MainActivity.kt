package uz.vazifa.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    override fun onResume() {
        super.onResume()
        setContentView(build())
    }

    private fun seg(options: List<String>, selected: Int, onPick: (Int) -> Unit): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = shape(C.SURFACE2, 14)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        options.forEachIndexed { i, name ->
            val on = i == selected
            row.addView(
                tv(name, 14f, if (on) C.ON_PRIMARY else C.MUTED, 1, true).apply {
                    if (on) background = shape(C.PRIMARY, 10)
                    minHeight = dp(40)
                    isClickable = true
                    setOnClickListener { onPick(i); setContentView(build()) }
                },
                LinearLayout.LayoutParams(0, WRAP, 1f)
            )
        }
        return row
    }

    private fun permRow(label: String, ok: Boolean, action: () -> Unit): View {
        val r = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        r.addView(tv(label, 15f, C.TEXT, 1))
        val st = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        st.addView(dot(if (ok) C.OK else C.BAD), LinearLayout.LayoutParams(dp(8), dp(8)).apply { rightMargin = dp(8) })
        st.addView(tv(if (ok) "Berilgan" else "Berilmagan", 13f, if (ok) C.OK else C.BAD, 1))
        r.addView(st, lp(WRAP, WRAP, dp(4)))
        if (!ok) r.addView(btn("Ruxsat berish", Kind.SECONDARY, action), lp(MATCH, WRAP, dp(12)))
        return r
    }

    private fun build(): View {
        val root = ScrollView(this).apply { setBackgroundColor(C.BG) }
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(col)

        // Sarlavha
        val header = FrameLayout(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(0xFF1B3B55.toInt(), C.BG))
        }
        header.addView(PatternView(this), FrameLayout.LayoutParams(MATCH, MATCH))
        val ht = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(56), dp(24), dp(24))
        }
        ht.addView(EmblemView(this), LinearLayout.LayoutParams(dp(64), dp(64)))
        val tc = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        tc.addView(tv("Assalomu alaykum", 14f, C.MUTED))
        tc.addView(tv("Vazifa", 32f, C.TEXT, 2))
        tc.addView(tv("Avval vazifa, keyin o‘yin", 14f, C.PRIMARY, 1))
        ht.addView(tc, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(16) })
        header.addView(ht)
        col.addView(header, lp(MATCH, WRAP))

        fun add(v: View) = col.addView(v, lp(MATCH, WRAP).apply { setMargins(dp(20), dp(16), dp(20), 0) })

        // Holat
        val on = Prefs.enabled(this)
        val n = Prefs.locked(this).size
        val status = surfaceCard()
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(dot(if (on) C.OK else C.MUTED), LinearLayout.LayoutParams(dp(12), dp(12)).apply { rightMargin = dp(12) })
        top.addView(tv(if (on) "Himoya yoqilgan" else "Himoya o‘chirilgan", 20f, C.TEXT, 2))
        status.addView(top)
        status.addView(tv("Qulflangan ilovalar: $n ta", 14f, C.MUTED), lp(MATCH, WRAP, dp(8)))
        status.addView(
            btn(if (on) "Himoyani o‘chirish" else "Himoyani yoqish", if (on) Kind.DANGER else Kind.PRIMARY) { toggle(!on) },
            lp(MATCH, WRAP, dp(20))
        )
        add(status)

        // Ruxsatlar
        val perms = surfaceCard()
        perms.addView(tv("Ruxsatlar", 18f, C.TEXT, 2))
        perms.addView(permRow("Boshqa ilovalar ustida ko‘rsatish", Perm.overlay(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }, lp(MATCH, WRAP, dp(16)))
        perms.addView(divider(), lp(MATCH, dp(1), dp(16)))
        perms.addView(permRow("Foydalanish statistikasiga kirish", Perm.usage(this)) {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }, lp(MATCH, WRAP, dp(16)))
        add(perms)

        // Sozlamalar
        val levels = listOf("Oson", "O‘rta", "Qiyin")
        val mins = listOf(1, 5, 15, 30)
        val set = surfaceCard()
        set.addView(tv("Sozlamalar", 18f, C.TEXT, 2))
        set.addView(tv("Misol qiyinligi", 14f, C.MUTED, 1), lp(MATCH, WRAP, dp(16)))
        set.addView(seg(levels, Prefs.level(this) - 1) { Prefs.setLevel(this, it + 1) }, lp(MATCH, WRAP, dp(8)))
        set.addView(tv("Yechgandan keyin ilova ochiq turish vaqti", 14f, C.MUTED, 1), lp(MATCH, WRAP, dp(20)))
        set.addView(
            seg(mins.map { "$it daq" }, mins.indexOf(Prefs.minutes(this)).coerceAtLeast(0)) { Prefs.setMinutes(this, mins[it]) },
            lp(MATCH, WRAP, dp(8))
        )
        set.addView(btn("Ilovalarni tanlash", Kind.SECONDARY) { pickApps() }, lp(MATCH, WRAP, dp(24)))
        add(set)

        add(btn("Mashq qilish") { startActivity(Intent(this, PracticeActivity::class.java)) })

        col.addView(tv("Karakhujayev Anaskhon", 13f, C.MUTED, 0, true), lp(MATCH, WRAP, dp(32)))
        col.addView(View(this), lp(MATCH, dp(32)))
        return root
    }

    private fun toggle(enable: Boolean) {
        if (enable) {
            if (!Perm.overlay(this) || !Perm.usage(this)) {
                Toast.makeText(this, "Avval ikkala ruxsatni bering", Toast.LENGTH_LONG).show()
                return
            }
            if (Prefs.locked(this).isEmpty()) {
                Toast.makeText(this, "Avval qulflanadigan ilovalarni tanlang", Toast.LENGTH_LONG).show()
                return
            }
            Prefs.setEnabled(this, true)
            startForegroundService(Intent(this, LockService::class.java))
        } else {
            Prefs.setEnabled(this, false)
            stopService(Intent(this, LockService::class.java))
        }
        setContentView(build())
    }

    private fun pickApps() {
        val q = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(q, 0)
            .map { it.activityInfo.packageName to it.loadLabel(packageManager).toString() }
            .filter { it.first != packageName }
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase() }
        val chosen = Prefs.locked(this).toMutableSet()
        AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
            .setTitle("Qaysi ilovalar qulflansin?")
            .setMultiChoiceItems(
                apps.map { it.second }.toTypedArray(),
                BooleanArray(apps.size) { apps[it].first in chosen }
            ) { _, i, checked -> if (checked) chosen.add(apps[i].first) else chosen.remove(apps[i].first) }
            .setPositiveButton("Saqlash") { _, _ -> Prefs.setLocked(this, chosen); setContentView(build()) }
            .setNegativeButton("Bekor", null)
            .show()
    }
}
