package com.mytv.launcher

import android.content.Context
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()
fun Context.dpf(v: Float): Float = v * resources.displayMetrics.density

fun weight(w: Int): Typeface = Typeface.create(Typeface.DEFAULT, w, false)

fun TextView.textDp(dpSize: Float) = setTextSize(TypedValue.COMPLEX_UNIT_DIP, dpSize)

/** Плитка закреплённого приложения: сверху иконка, под ней название. В фокусе — белая и крупнее. */
class AppTile(context: Context, labelText: String, appIcon: Drawable) : LinearLayout(context) {

    private val bg = GradientDrawable().apply {
        cornerRadius = context.dpf(18f)
    }
    private val title = TextView(context)

    init {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        isFocusable = true
        isClickable = true
        background = bg

        val iconView = ImageView(context).apply {
            setImageDrawable(appIcon)
            scaleType = ImageView.ScaleType.FIT_XY
            val radius = context.dpf(13f)
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, radius)
                }
            }
            clipToOutline = true
            elevation = context.dpf(3f)
        }
        addView(iconView, LinearLayout.LayoutParams(context.dp(48), context.dp(48)))

        title.apply {
            text = labelText
            textDp(14f)
            typeface = weight(500)
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setPadding(context.dp(8), 0, context.dp(8), 0)
        }
        addView(title, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = context.dp(9)
        })

        applyFocus(false, withAnim = false)
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        applyFocus(gainFocus, withAnim = true)
    }

    private fun applyFocus(focused: Boolean, withAnim: Boolean) {
        bg.setColor(if (focused) Color.WHITE else 0x24FFFFFF)
        title.setTextColor(if (focused) Color.parseColor("#111111") else Color.WHITE)
        val scale = if (focused) 1.12f else 1f
        val z = if (focused) context.dpf(14f) else 0f
        if (withAnim) {
            animate().scaleX(scale).scaleY(scale).translationZ(z).setDuration(140).start()
        } else {
            scaleX = scale; scaleY = scale; translationZ = z
        }
    }
}

/** Большая плитка нижнего раздела «Система». В фокусе — белая рамка. */
class SystemCard(
    context: Context,
    titleText: String,
    subtitleText: String,
    iconRes: Int,
    colorFrom: Int,
    colorTo: Int
) : FrameLayout(context) {

    private val bg = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(colorFrom, colorTo)).apply {
        cornerRadius = context.dpf(28f)
    }

    init {
        isFocusable = true
        isClickable = true
        background = bg
        val pad = context.dp(26)
        setPadding(pad, pad, pad, pad)

        addView(ImageView(context).apply { setImageResource(iconRes) },
            FrameLayout.LayoutParams(context.dp(52), context.dp(52), Gravity.TOP or Gravity.START))

        val texts = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(TextView(context).apply {
            text = titleText
            textDp(24f)
            typeface = weight(600)
            setTextColor(Color.WHITE)
        })
        texts.addView(TextView(context).apply {
            text = subtitleText
            textDp(15f)
            setTextColor(Color.WHITE)
            alpha = 0.75f
        })
        addView(texts, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.START))

        applyFocus(false, withAnim = false)
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        applyFocus(gainFocus, withAnim = true)
    }

    private fun applyFocus(focused: Boolean, withAnim: Boolean) {
        bg.setStroke(context.dp(3), if (focused) Color.WHITE else Color.TRANSPARENT)
        val scale = if (focused) 1.04f else 1f
        val z = if (focused) context.dpf(16f) else 0f
        if (withAnim) {
            animate().scaleX(scale).scaleY(scale).translationZ(z).setDuration(140).start()
        } else {
            scaleX = scale; scaleY = scale; translationZ = z
        }
    }
}
