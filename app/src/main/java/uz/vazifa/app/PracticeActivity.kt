package uz.vazifa.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

class PracticeActivity : Activity() {
    private var score = 0

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val frame = FrameLayout(this).apply { setBackgroundColor(C.BG) }
        frame.addView(PatternView(this), FrameLayout.LayoutParams(MATCH, MATCH))

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(56), dp(20), dp(32))
        }
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(tv("Mashq", 30f, C.TEXT, 2), LinearLayout.LayoutParams(0, WRAP, 1f))
        val scoreTv = tv("Yechilgan: 0", 14f, C.ON_PRIMARY, 1, true).apply {
            background = shape(C.PRIMARY, 20)
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        head.addView(scoreTv, LinearLayout.LayoutParams(WRAP, WRAP))
        col.addView(head)
        col.addView(tv("Cheksiz misollar bilan o‘zingizni sinang", 14f, C.MUTED), lp(MATCH, WRAP, dp(4)))

        lateinit var card: TaskCard
        card = TaskCard(this, Prefs.level(this), "MISOL") {
            score++
            scoreTv.text = "Yechilgan: $score"
            card.postDelayed({ card.newTask() }, 500)
        }
        col.addView(card, lp(MATCH, WRAP, dp(24)))
        col.addView(btn("Orqaga", Kind.SECONDARY) { finish() }, lp(MATCH, WRAP, dp(16)))

        frame.addView(ScrollView(this).apply { isFillViewport = true; addView(col) }, FrameLayout.LayoutParams(MATCH, MATCH))
        setContentView(frame)
    }
}
