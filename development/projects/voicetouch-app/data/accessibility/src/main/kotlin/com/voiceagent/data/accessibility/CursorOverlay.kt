package com.voiceagent.data.accessibility

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.voiceagent.domain.model.CursorSpeed
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
public class CursorOverlay @Inject constructor(
    @ApplicationContext
    private val context: Context,
) {
    private val windowManager: WindowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val cursorView: View = View(context).apply { background = CursorDrawable(context) }
    private val sizePx: Int = context.dpToPx(48f)
    private val params: WindowManager.LayoutParams = WindowManager.LayoutParams(
        sizePx,
        sizePx,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        android.graphics.PixelFormat.TRANSLUCENT,
    ).apply { gravity = Gravity.TOP or Gravity.START }
    private var visible: Boolean = false
    private var pos: Point = Point(Int.MIN_VALUE, Int.MIN_VALUE)
    private var speed: CursorSpeed = CursorSpeed.normal

    public fun show() {
        if (visible) return
        ensureInitialPosition()
        params.x = pos.x
        params.y = pos.y
        windowManager.addView(cursorView, params)
        visible = true
    }

    public fun hide() {
        if (!visible) return
        windowManager.removeView(cursorView)
        visible = false
    }

    public fun isVisible(): Boolean = visible

    public fun position(): Point = Point(pos.x, pos.y)

    public fun moveBy(dx: Int, dy: Int) {
        moveTo(pos.x + dx, pos.y + dy)
    }

    public fun moveTo(x: Int, y: Int) {
        val displaySize = Point().also { windowManager.defaultDisplay.getRealSize(it) }
        val clampedX = x.coerceIn(0, (displaySize.x - sizePx).coerceAtLeast(0))
        val clampedY = y.coerceIn(0, (displaySize.y - sizePx).coerceAtLeast(0))
        pos = Point(clampedX, clampedY)
        if (visible) {
            params.x = clampedX
            params.y = clampedY
            windowManager.updateViewLayout(cursorView, params)
        }
    }

    public fun setSpeed(speed: CursorSpeed) {
        this.speed = speed
    }

    public fun speedMultiplier(): Float = CursorGestureGeometry.speedMultiplier(speed)

    private fun ensureInitialPosition() {
        if (pos.x != Int.MIN_VALUE) return
        val size = Point().also { windowManager.defaultDisplay.getRealSize(it) }
        pos = Point((size.x - sizePx) / 2, (size.y - sizePx) / 2)
    }
}

private class CursorDrawable(context: Context) : Drawable() {
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = context.dpToPx(2f).toFloat()
        color = Color.WHITE
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(130, 80, 170, 255)
    }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    override fun draw(canvas: Canvas) {
        val cx = bounds.exactCenterX()
        val cy = bounds.exactCenterY()
        val radius = (bounds.width().coerceAtMost(bounds.height()) / 2f) - stroke.strokeWidth
        canvas.drawCircle(cx, cy, radius, fill)
        canvas.drawCircle(cx, cy, radius, stroke)
        canvas.drawCircle(cx, cy, radius * 0.125f, dot)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) = Unit
    override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
}

private fun Context.dpToPx(dp: Float): Int = TypedValue.applyDimension(
    TypedValue.COMPLEX_UNIT_DIP,
    dp,
    resources.displayMetrics,
).toInt()
