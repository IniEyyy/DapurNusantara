package com.dapurnusantara.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.dapurnusantara.R
import kotlin.math.min

class StampView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val cabai = ContextCompat.getColor(context, R.color.cabai)
    private val kunyit = ContextCompat.getColor(context, R.color.kunyit)
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val typeface: Typeface? = ResourcesCompat.getFont(context, R.font.archivo_black)

    var text: String = "PILIHAN HARI INI"
        set(value) {
            field = value
            contentDescription = value.replace('\n', ' ')
            invalidate()
        }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = (84 * density).toInt()
        setMeasuredDimension(
            resolveSize(size, widthMeasureSpec),
            resolveSize(size, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) / 2f - 3 * density

        canvas.save()
        canvas.rotate(-9f, cx, cy)

        paint.style = Paint.Style.FILL
        paint.color = kunyit
        canvas.drawCircle(cx, cy, radius, paint)

        paint.style = Paint.Style.STROKE
        paint.color = cabai
        paint.strokeWidth = 2.6f * density
        canvas.drawCircle(cx, cy, radius - 1.5f * density, paint)
        paint.strokeWidth = 1f * density
        canvas.drawCircle(cx, cy, radius - 6f * density, paint)

        val words = text.split('\n')
            .flatMap { it.split(' ') }
            .filter { it.isNotBlank() }
        val lines = when {
            words.isEmpty() -> listOf("")
            words.size == 1 -> listOf(words[0])
            else -> {
                val half = (words.size + 1) / 2
                listOf(
                    words.take(half).joinToString(" "),
                    words.drop(half).joinToString(" ")
                )
            }
        }
        paint.style = Paint.Style.FILL
        paint.color = cabai
        paint.typeface = typeface
        paint.textAlign = Paint.Align.CENTER
        val textSize = if (lines.size > 1) 10.5f * density else 12f * density
        paint.textSize = textSize
        val lineHeight = textSize * 1.12f
        val firstBaseline = cy - (lines.size - 1) * lineHeight / 2f + textSize * 0.35f
        lines.forEachIndexed { index, line ->
            canvas.drawText(line, cx, firstBaseline + index * lineHeight, paint)
        }
        canvas.restore()
    }
}
