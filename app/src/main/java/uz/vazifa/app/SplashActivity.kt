package uz.vazifa.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout

class SplashActivity : Activity() {
    private val h = Handler(Looper.getMainLooper())

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val root = FrameLayout(this).apply { setBackgroundColor(C.BG) }
        root.addView(PatternView(this), FrameLayout.LayoutParams(MATCH, MATCH))

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val emblem = EmblemView(this, animated = true, loading = true)
        col.addView(emblem, LinearLayout.LayoutParams(dp(168), dp(168)))
        val title = tv("Vazifa", 34f, C.TEXT, 2, true)
        col.addView(title, lp(WRAP, WRAP, dp(28)))
        val sub = tv("Yuklanmoqda...", 14f, C.MUTED, 0, true)
        col.addView(sub, lp(WRAP, WRAP, dp(4)))
        root.addView(col, FrameLayout.LayoutParams(MATCH, MATCH))

        val footer = tv("Karakhujayev Anaskhon", 13f, C.MUTED, 0, true)
        root.addView(footer, FrameLayout.LayoutParams(MATCH, WRAP, Gravity.BOTTOM).apply { bottomMargin = dp(40) })
        setContentView(root)

        emblem.alpha = 0f; emblem.scaleX = 0.5f; emblem.scaleY = 0.5f
        emblem.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(800)
            .setInterpolator(OvershootInterpolator(1.4f)).start()
        listOf(title, sub, footer).forEachIndexed { i, v ->
            v.alpha = 0f; v.translationY = dp(16).toFloat()
            v.animate().alpha(1f).translationY(0f).setStartDelay(350L + i * 150L).setDuration(500).start()
        }

        h.postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2700)
    }

    override fun onDestroy() {
        h.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
