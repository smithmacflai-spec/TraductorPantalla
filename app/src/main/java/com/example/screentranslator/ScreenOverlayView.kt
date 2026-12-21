package com.example.screentranslator

import android.content.Context
import android.graphics.*
import android.view.View

data class TranslatedBlock(val rect: Rect, val text: String, val bgColor: Int)

class ScreenOverlayView(context: Context) : View(context) {

    private var blocks: List<TranslatedBlock> = emptyList()
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(210, 15, 15, 15) // Fondo oscurito semitransparente
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(120, 255, 255, 255)
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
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
            val rectF = RectF(
                block.rect.left - 4f,
                block.rect.top - 4f,
                block.rect.right + 4f,
                block.rect.bottom + 4f
            )

            // 1. Recuadro oscurito encima del texto original
            canvas.drawRoundRect(rectF, 8f, 8f, bgPaint)
            canvas.drawRoundRect(rectF, 8f, 8f, borderPaint)

            // 2. Autoajustar tamaño de letra para que quepa en la caja
            var textSize = block.rect.height().toFloat().coerceIn(18f, 44f)
            textPaint.textSize = textSize
            val targetWidth = (block.rect.width().toFloat()).coerceAtLeast(40f)

            while (textPaint.measureText(block.text) > targetWidth && textSize > 12f) {
                textSize -= 1f
                textPaint.textSize = textSize
            }

            // 3. Dibujar texto blanco centrado verticalmente
            val fm = textPaint.fontMetrics
            val y = block.rect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(block.text, block.rect.left.toFloat(), y, textPaint)
        }
    }
}
