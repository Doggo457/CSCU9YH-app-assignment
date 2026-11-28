package uk.ac.stir.cs.jotter

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.content.ContextCompat

// text box with ruled lines like a jotter page
class LinedEditText(context: Context, attrs: AttributeSet?) : AppCompatEditText(context, attrs) {

    private val linePaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.rule)
        strokeWidth = resources.displayMetrics.density
    }

    // draws the lines, then the text on top
    override fun onDraw(canvas: Canvas) {
        val left = paddingLeft.toFloat()
        val right = (width - paddingRight).toFloat()
        // first line sits 3dp under the first row of text
        var y = getLineBounds(0, null) + resources.displayMetrics.density * 3

        // keep going past the text so the whole box is ruled
        while (y < scrollY + height) {
            canvas.drawLine(left, y, right, y, linePaint)
            y += lineHeight
        }
        super.onDraw(canvas)
    }
}
