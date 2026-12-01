package com.mytv.launcher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import kotlin.math.hypot
import kotlin.math.max

/** Время суток: утро 6–12, день 12–18, вечер 18–23, ночь 23–6. */
enum class DayPart {
    MORNING, DAY, EVENING, NIGHT;

    companion object {
        fun forHour(hour: Int) = when (hour) {
            in 6..11 -> MORNING
            in 12..17 -> DAY
            in 18..22 -> EVENING
            else -> NIGHT
        }
    }
}

/** Фон-заставка: плавный градиент, зависит от времени суток. Вечерний — как в макете. */
class SkyView(context: Context) : View(context) {

    private class Palette(top: String, bottom: String, glowA: String, glowB: String) {
        val top = Color.parseColor(top)
        val bottom = Color.parseColor(bottom)
        val glowA = Color.parseColor(glowA)
        val glowB = Color.parseColor(glowB)
    }

    private val palettes = mapOf(
        DayPart.EVENING to Palette("#070A18", "#1B1938", "#A5536B", "#3D4FA0"),
        DayPart.MORNING to Palette("#121C36", "#3B4A73", "#E0976B", "#4F86C8"),
        DayPart.DAY to Palette("#0C2142", "#1D4A7C", "#35A0B4", "#6A82E0"),
        DayPart.NIGHT to Palette("#03040A", "#0B0E20", "#262B5C", "#173552")
    )

    private val paint = Paint()
    private var base: Shader? = null
    private var glowA: Shader? = null
    private var glowB: Shader? = null

    var part: DayPart = DayPart.EVENING
        set(value) {
            if (field != value) {
                field = value
                rebuild()
                invalidate()
            }
        }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        rebuild()
    }

    private fun rebuild() {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val p = palettes.getValue(part)
        base = LinearGradient(0f, 0f, 0f, h, p.top, p.bottom, Shader.TileMode.CLAMP)
        glowA = glow(w * 0.15f, h, p.glowA, w, h)
        glowB = glow(w * 0.90f, h * 0.85f, p.glowB, w, h)
    }

    private fun glow(cx: Float, cy: Float, color: Int, w: Float, h: Float): Shader {
        val radius = 0.55f * hypot(max(cx, w - cx), max(cy, h - cy))
        return RadialGradient(cx, cy, radius, color, color and 0x00FFFFFF, Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        for (s in arrayOf(base, glowA, glowB)) {
            paint.shader = s ?: continue
            canvas.drawRect(0f, 0f, w, h, paint)
        }
    }
}
