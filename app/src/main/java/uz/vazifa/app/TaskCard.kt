package uz.vazifa.app

import android.animation.ObjectAnimator
import android.content.Context
import android.text.InputType
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout

class TaskCard(
    private val ctx: Context,
    private val level: Int,
    caption: String,
    private val onSolved: () -> Unit
) : LinearLayout(ctx) {

    private var answer = 0
    private val q = ctx.tv("", 44f, C.TEXT, 2, true)
    private val input = EditText(ctx)
    private val msg = ctx.tv(" ", 14f, C.MUTED, 1, true)

    init {
        orientation = VERTICAL
        background = ctx.shape(C.SURFACE, 20, C.LINE, 1)
        setPadding(ctx.dp(20), ctx.dp(20), ctx.dp(20), ctx.dp(20))

        addView(ctx.tv(caption, 13f, C.ACCENT, 1, true))
        addView(q, lp(MATCH, WRAP, ctx.dp(16)))

        input.apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
            gravity = Gravity.CENTER
            textSize = 26f
            typeface = ctx.font(1)
            setTextColor(C.TEXT)
            setHintTextColor(C.MUTED)
            hint = "Javobingiz"
            background = ctx.shape(C.SURFACE2, 14, C.LINE, 1)
            minHeight = ctx.dp(60)
            setPadding(ctx.dp(16), ctx.dp(8), ctx.dp(16), ctx.dp(8))
            imeOptions = EditorInfo.IME_ACTION_DONE
            setOnEditorActionListener { _, _, _ -> check(); true }
        }
        addView(input, lp(MATCH, WRAP, ctx.dp(16)))
        addView(msg, lp(MATCH, WRAP, ctx.dp(12)))
        addView(ctx.btn("Tekshirish") { check() }, lp(MATCH, WRAP, ctx.dp(12)))
        newTask()
    }

    fun newTask() {
        val t = MathGen.next(level)
        answer = t.answer
        q.text = "${t.text} = ?"
        input.setText("")
    }

    private fun check() {
        val v = input.text.toString().trim().toIntOrNull()
        if (v == answer) {
            msg.setTextColor(C.OK)
            msg.text = "To‘g‘ri javob, barakalla!"
            onSolved()
        } else {
            msg.setTextColor(C.BAD)
            msg.text = "Noto‘g‘ri. Yangi misol berildi."
            ObjectAnimator.ofFloat(this, "translationX", 0f, -24f, 24f, -16f, 16f, 0f).setDuration(350).start()
            newTask()
        }
    }
}
