package uz.vazifa.app

import android.animation.ValueAnimator
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.sin

object C {
    const val BG = 0xFF0F1923.toInt()
    const val SURFACE = 0xFF172432.toInt()
    const val SURFACE2 = 0xFF1F3043.toInt()
    const val LINE = 0xFF2B4157.toInt()
    const val PRIMARY = 0xFF2EC4B6.toInt()
    const val ON_PRIMARY = 0xFF08222B.toInt()
    const val ACCENT = 0xFFFFB703.toInt()
    const val TEXT = 0xFFF1F5F9.toInt()
    const val MUTED = 0xFF93A5B8.toInt()
    const val OK = 0xFF3DD68C.toInt()
    const val BAD = 0xFFFF5D6C.toInt()
}

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

fun lp(w: Int, h: Int, top: Int = 0) = LinearLayout.LayoutParams(w, h).apply { topMargin = top }

/** weight: 0 = Regular, 1 = SemiBold, 2 = Bold */
fun Context.font(weight: Int): Typeface = resources.getFont(
    when (weight) {
        2 -> R.font.poppins_bold
        1 -> R.font.poppins_semibold
        else -> R.font.poppins_regular
    }
)

fun Context.shape(color: Int, radius: Int, strokeColor: Int = 0, strokeDp: Int = 0) =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (strokeDp > 0) setStroke(dp(strokeDp), strokeColor)
    }

fun Context.tv(t: String, sp: Float, color: Int, weight: Int = 0, center: Boolean = false) =
    TextView(this).apply {
        text = t
        textSize = sp
        setTextColor(color)
        typeface = font(weight)
        if (center) gravity = Gravity.CENTER
    }

enum class Kind { PRIMARY, SECONDARY, DANGER }

fun Context.btn(t: String, kind: Kind = Kind.PRIMARY, onClick: () -> Unit): TextView {
    val bg: Int; val fg: Int; val stroke: Int
    when (kind) {
        Kind.PRIMARY -> { bg = C.PRIMARY; fg = C.ON_PRIMARY; stroke = 0 }
        Kind.SECONDARY -> { bg = 0; fg = C.PRIMARY; stroke = C.PRIMARY }
        Kind.DANGER -> { bg = C.BAD; fg = Color.WHITE; stroke = 0 }
    }
    return TextView(this).apply {
        text = t
        gravity = Gravity.CENTER
        textSize = 16f
        setTextColor(fg)
        typeface = font(1)
        minHeight = dp(52)
        setPadding(dp(20), dp(8), dp(20), dp(8))
        background = RippleDrawable(
            ColorStateList.valueOf(0x33FFFFFF),
            shape(bg, 14, stroke, if (stroke != 0) 2 else 0), null
        )
        isClickable = true
        setOnClickListener { onClick() }
    }
}

fun Context.surfaceCard() = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    background = shape(C.SURFACE, 20, C.LINE, 1)
    setPadding(dp(20), dp(20), dp(20), dp(20))
}

fun Context.dot(color: Int) = View(this).apply {
    background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }
}

fun Context.divider() = View(this).apply { setBackgroundColor(C.LINE) }

/** Sharq naqshi: sakkiz qirrali yulduzlar (juda xira) */
class PatternView(c: Context, tint: Int = 0x12FFFFFF) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = c.dp(1).toFloat()
        color = tint
    }

    private fun star(cx: Float, cy: Float, big: Float, small: Float): Path {
        val path = Path()
        for (i in 0 until 16) {
            val a = Math.PI / 8 * i - Math.PI / 2
            val r = if (i % 2 == 0) big else small
            val x = cx + (r * Math.cos(a)).toFloat()
            val y = cy + (r * Math.sin(a)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    override fun onDraw(canvas: Canvas) {
        val step = context.dp(56).toFloat()
        val big = step * 0.46f
        val small = big * 0.62f
        var row = 0
        var y = 0f
        while (y < height + step) {
            var x = if (row % 2 == 0) 0f else step / 2
            while (x < width + step) {
                canvas.drawPath(star(x, y, big, small), p)
                x += step
            }
            y += step / 2
            row++
        }
    }
}

/** Ilova emblemasi: sakkiz qirrali yulduz. animated = aylanadi, loading = atrofida yuklanish yoyi */
class EmblemView(c: Context, private val animated: Boolean = false, private val loading: Boolean = false) : View(c) {
    private var angle = 0f
    private var anim: ValueAnimator? = null

    private val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = C.ACCENT }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = 0x552EC4B6 }
    private val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = C.PRIMARY; strokeCap = Paint.Cap.ROUND
    }
    private val core = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = C.BG }
    private val coreLine = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = C.PRIMARY }
    private val dotP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = C.PRIMARY }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (animated) {
            anim = ValueAnimator.ofFloat(0f, 360f).apply {
                duration = 6000
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener { angle = it.animatedValue as Float; invalidate() }
                start()
            }
        }
    }

    override fun onDetachedFromWindow() {
        anim?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(cv: Canvas) {
        val s = minOf(width, height).toFloat()
        val cx = width / 2f
        val cy = height / 2f

        ring.strokeWidth = s * 0.012f
        cv.drawCircle(cx, cy, s * 0.48f, ring)

        if (loading) {
            arc.strokeWidth = s * 0.035f
            val r = s * 0.46f
            val start = angle * 3
            val sweep = 100f + 60f * sin(Math.toRadians((angle * 3).toDouble())).toFloat()
            cv.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), start, sweep, false, arc)
        }

        val h = s * 0.33f * 0.72f
        cv.save()
        cv.rotate(angle, cx, cy)
        cv.drawRect(cx - h, cy - h, cx + h, cy + h, gold)
        cv.rotate(45f, cx, cy)
        cv.drawRect(cx - h, cy - h, cx + h, cy + h, gold)
        cv.restore()

        cv.drawCircle(cx, cy, s * 0.15f, core)
        coreLine.strokeWidth = s * 0.02f
        cv.drawCircle(cx, cy, s * 0.15f, coreLine)
        cv.drawCircle(cx, cy, s * 0.05f, dotP)
    }
}
