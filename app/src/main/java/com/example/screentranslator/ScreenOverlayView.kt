package com.example.screentranslator

import android.content.Context
import android.graphics.*
import android.view.View

data class TranslatedBlock(val rect: Rect, val text: String, val bgColor: Int)

class ScreenOverlayView(context: Context) : View(context) {

    private var blocks: List<TranslatedBlock> = emptyList()
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        typeface = Typeface.DEFAULT_BOLD
    }

    fun updateBlocks(newBlocks: List<TranslatedBlock>) {
        blocks = newBlocks
        invalidate()
    }

    fun clear() {
        blocks = emptyList()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (block in blocks) {
            bgPaint.color = block.bgColor
            val rectF = RectF(block.rect)
            canvas.drawRoundRect(rectF, 6f, 6f, bgPaint)

            val lum = Color.luminance(block.bgColor)
            textPaint.color = if (lum > 0.5f) Color.BLACK else Color.WHITE

            var textSize = block.rect.height().toFloat().coerceAtMost(48f)
            textPaint.textSize = textSize
            val targetWidth = block.rect.width().toFloat() * 0.96f

            while (textPaint.measureText(block.text) > targetWidth && textSize > 10f) {
                textSize -= 1f
                textPaint.textSize = textSize
            }

            val fm = textPaint.fontMetrics
            val y = block.rect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(block.text, block.rect.left + 4f, y, textPaint)
        }
    }
}
