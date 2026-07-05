package com.voiceagent.data.accessibility

import android.content.Context
import android.util.TypedValue
import com.voiceagent.domain.model.CursorSpeed
import com.voiceagent.domain.model.Distance
import com.voiceagent.domain.model.Intensity
import com.voiceagent.domain.model.ScrollAmount

internal object CursorGestureGeometry {
    private const val TINY_DP: Float = 24f
    private const val SMALL_DP: Float = 64f
    private const val MEDIUM_DP: Float = 160f
    private const val LARGE_DP: Float = 320f

    private const val ZOOM_SMALL_DP: Float = 80f
    private const val ZOOM_MEDIUM_DP: Float = 160f
    private const val ZOOM_LARGE_DP: Float = 240f

    fun speedMultiplier(speed: CursorSpeed): Float = when (speed) {
        CursorSpeed.slow -> 0.5f
        CursorSpeed.normal -> 1.0f
        CursorSpeed.fast -> 2.0f
    }

    fun resolveDistancePx(context: Context, distance: Distance, speed: CursorSpeed): Int {
        val baseDp = when (distance) {
            Distance.tiny -> TINY_DP
            Distance.small -> SMALL_DP
            Distance.medium -> MEDIUM_DP
            Distance.large -> LARGE_DP
            Distance.to_edge -> 0f
        }
        return context.dpToPx(baseDp * speedMultiplier(speed))
    }

    fun resolveZoomRadiusPx(context: Context, intensity: Intensity): Int = context.dpToPx(
        when (intensity) {
            Intensity.small -> ZOOM_SMALL_DP
            Intensity.medium -> ZOOM_MEDIUM_DP
            Intensity.large -> ZOOM_LARGE_DP
        },
    )

    fun resolveScrollAmountPx(axisSizePx: Int, amount: ScrollAmount): Int = when (amount) {
        ScrollAmount.small -> (axisSizePx * 0.25f).toInt()
        ScrollAmount.page -> (axisSizePx * 0.75f).toInt()
        ScrollAmount.to_end -> (axisSizePx * 0.75f).toInt()
    }
}

private fun Context.dpToPx(dp: Float): Int = TypedValue.applyDimension(
    TypedValue.COMPLEX_UNIT_DIP,
    dp,
    resources.displayMetrics,
).toInt()
