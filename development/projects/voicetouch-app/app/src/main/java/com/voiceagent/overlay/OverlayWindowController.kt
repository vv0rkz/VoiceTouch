package com.voiceagent.overlay

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
public class OverlayWindowController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val overlayStateStore: OverlayStateStore,
) {
    public interface PushToTalkListener {
        public fun onPressStart()
        public fun onPressEnd()
    }

    private val windowManager: WindowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val overlayView: OverlayOrbView = OverlayOrbView(context)
    private val params: WindowManager.LayoutParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.BOTTOM or Gravity.END
        x = 24
        y = 180
    }
    private var attached: Boolean = false
    private var stateJob: Job? = null
    private var pushToTalkListener: PushToTalkListener? = null

    public fun bind(scope: CoroutineScope, listener: PushToTalkListener) {
        pushToTalkListener = listener
        overlayView.setPushToTalkCallbacks(
            onStart = {
                overlayStateStore.setPressing(true)
                overlayStateStore.setPhase(OverlayPhase.AWAKENING)
                pushToTalkListener?.onPressStart()
            },
            onEnd = {
                overlayStateStore.setPressing(false)
                pushToTalkListener?.onPressEnd()
            },
            onTap = {
                overlayStateStore.showHint("Hold to talk")
            },
        )
        if (stateJob == null) {
            stateJob = scope.launch {
                overlayStateStore.state.collectLatest { render(it) }
            }
        }
    }

    public fun unbind() {
        pushToTalkListener = null
        stateJob?.cancel()
        stateJob = null
        detach()
    }

    public fun canDrawOverlays(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

    public fun show() {
        overlayStateStore.show()
    }

    public fun hide() {
        overlayStateStore.hide()
    }

    private fun render(state: OverlayUiState) {
        if (!state.isVisible) {
            detach()
            return
        }
        if (!canDrawOverlays()) {
            Timber.tag(TAG).w("Overlay permission missing, cannot show orb")
            detach()
            return
        }
        attachIfNeeded()
        overlayView.render(state)
    }

    private fun attachIfNeeded() {
        if (attached) return
        runCatching {
            windowManager.addView(overlayView, params)
            attached = true
            Timber.tag(TAG).d("Overlay attached x=%d y=%d", params.x, params.y)
        }.onFailure { error ->
            attached = false
            Timber.tag(TAG).e(error, "Overlay attach failed")
        }
    }

    private fun detach() {
        if (!attached) return
        runCatching { windowManager.removeView(overlayView) }
        attached = false
    }

    private companion object {
        const val TAG = "OverlayWindow"
    }
}

private class OverlayOrbView(context: Context) : FrameLayout(context) {
    private val defaultPebbleColors: IntArray = intArrayOf(
        Color.argb(220, 180, 150, 255),
        Color.argb(220, 130, 210, 220),
    )
    private val pulse: View = View(context).apply {
        layoutParams = LayoutParams(dp(84), dp(84), Gravity.CENTER)
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.argb(48, 185, 150, 255))
        }
        alpha = 0f
    }

    private val ring: View = View(context).apply {
        layoutParams = LayoutParams(dp(64), dp(64), Gravity.CENTER)
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setStroke(dp(2), Color.argb(220, 230, 215, 255))
            setColor(Color.TRANSPARENT)
        }
        alpha = 0f
    }

    private val pebble: View = View(context).apply {
        layoutParams = LayoutParams(dp(56), dp(56), Gravity.CENTER)
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            defaultPebbleColors,
        ).apply {
            shape = GradientDrawable.OVAL
        }
        alpha = 0.7f
    }

    private var breathingAnimator: ObjectAnimator? = null
    private var breathingAnimatorY: ObjectAnimator? = null
    private var ringAnimator: ObjectAnimator? = null
    private var pulseAnimator: ObjectAnimator? = null
    private var onPressStart: (() -> Unit)? = null
    private var onPressEnd: (() -> Unit)? = null
    private var onTapNoHold: (() -> Unit)? = null

    private var pttStarted = false
    private var renderedPhase: OverlayPhase? = null
    private var renderedPulseToken: Long = -1L
    private val holdRunnable = Runnable {
        if (!pttStarted) {
            pttStarted = true
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            onPressStart?.invoke()
        }
    }

    init {
        clipChildren = false
        clipToPadding = false
        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        val container = FrameLayout(context).apply {
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.CENTER
            }
            setPadding(dp(6), dp(6), dp(6), dp(6))
            addView(pulse)
            addView(ring)
            addView(pebble)
        }
        addView(container)
        setupTouch()
        applyIdleBreathing()
    }

    fun setPushToTalkCallbacks(
        onStart: () -> Unit,
        onEnd: () -> Unit,
        onTap: () -> Unit,
    ) {
        onPressStart = onStart
        onPressEnd = onEnd
        onTapNoHold = onTap
    }

    fun render(state: OverlayUiState) {
        val phaseChanged = state.phase != renderedPhase
        if (phaseChanged) {
            resetPebbleTransform()
        }
        renderedPhase = state.phase
        when (state.phase) {
            OverlayPhase.IDLE -> {
                resetPebbleGradient()
                pebble.alpha = 0.62f
                stopActiveAnimators()
                applyIdleBreathing()
            }
            OverlayPhase.AWAKENING -> {
                if (!phaseChanged) return
                resetPebbleGradient()
                stopIdleBreathing()
                pebble.animate().scaleX(1.15f).scaleY(1.15f).alpha(1f).setDuration(220).withEndAction {
                    pebble.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                }.start()
            }
            OverlayPhase.LISTENING -> {
                resetPebbleGradient()
                stopIdleBreathing()
                if (phaseChanged) {
                    ring.alpha = 0f
                    animatePulse()
                }
            }
            OverlayPhase.INTERPRETING -> {
                if (!phaseChanged) return
                resetPebbleGradient()
                stopIdleBreathing()
                pulse.alpha = 0f
                animateRing()
            }
            OverlayPhase.EXECUTING -> {
                resetPebbleGradient()
                stopIdleBreathing()
                ring.alpha = 0f
                pulse.alpha = 0f
                if (phaseChanged) {
                    pebble.animate().rotationBy(18f).setDuration(90).withEndAction {
                        pebble.animate().rotation(0f).setDuration(120).start()
                    }.start()
                }
                if (state.cuePulseToken != renderedPulseToken || phaseChanged) {
                    renderedPulseToken = state.cuePulseToken
                    flashCue()
                }
            }
            OverlayPhase.CONFUSED -> {
                if (!phaseChanged) return
                stopIdleBreathing()
                val confusedTint = Color.argb(230, 236, 165, 98)
                (pebble.background as? GradientDrawable)?.setColor(confusedTint)
                pebble.animate().translationX(dp(6).toFloat()).setDuration(80).withEndAction {
                    pebble.animate().translationX((-dp(6)).toFloat()).setDuration(120).withEndAction {
                        pebble.animate().translationX(0f).setDuration(80).start()
                    }.start()
                }.start()
            }
            OverlayPhase.DONE -> {
                if (!phaseChanged) return
                resetPebbleGradient()
                stopIdleBreathing()
                flashCue()
                pebble.animate().scaleX(1.08f).scaleY(1.08f).setDuration(100).withEndAction {
                    pebble.animate().scaleX(1f).scaleY(1f).setDuration(160).start()
                }.start()
            }
        }
    }

    private fun setupTouch() {
        setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    pttStarted = false
                    removeCallbacks(holdRunnable)
                    postDelayed(holdRunnable, 140L)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    // Orb is pinned in MVP: ignore all move gestures.
                    true
                }
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL,
                -> {
                    removeCallbacks(holdRunnable)
                    val isUp = event.actionMasked == MotionEvent.ACTION_UP
                    if (pttStarted) {
                        pttStarted = false
                        onPressEnd?.invoke()
                    } else if (isUp) {
                        onTapNoHold?.invoke()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun applyIdleBreathing() {
        if (breathingAnimator != null) return
        breathingAnimator = ObjectAnimator.ofFloat(pebble, View.SCALE_X, 0.95f, 1.0f).apply {
            duration = 1600
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
        ObjectAnimator.ofFloat(pebble, View.SCALE_Y, 0.95f, 1.0f).apply {
            duration = 1600
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }.also { breathingAnimatorY = it }
    }

    private fun stopIdleBreathing() {
        breathingAnimator?.cancel()
        breathingAnimator = null
        breathingAnimatorY?.cancel()
        breathingAnimatorY = null
        pebble.scaleX = 1f
        pebble.scaleY = 1f
    }

    private fun animateRing() {
        pulseAnimator?.cancel()
        pulse.alpha = 0f
        ring.alpha = 1f
        ringAnimator?.cancel()
        ringAnimator = ObjectAnimator.ofFloat(ring, View.ROTATION, 0f, 360f).apply {
            duration = 900
            repeatCount = ObjectAnimator.INFINITE
            interpolator = null
            start()
        }
    }

    private fun animatePulse() {
        ringAnimator?.cancel()
        ring.alpha = 0f
        pulseAnimator?.cancel()
        pulseAnimator = ObjectAnimator.ofFloat(pulse, View.ALPHA, 0.2f, 0.85f, 0.2f).apply {
            duration = 900
            repeatCount = ObjectAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun flashCue() {
        pulseAnimator?.cancel()
        ringAnimator?.cancel()
        pulse.alpha = 0f
        ring.alpha = 0f
        pulse.scaleX = 0.6f
        pulse.scaleY = 0.6f
        pulse.animate().alpha(0.75f).scaleX(1.25f).scaleY(1.25f).setDuration(180).withEndAction {
            pulse.animate().alpha(0f).scaleX(1.05f).scaleY(1.05f).setDuration(200).start()
        }.start()
    }

    private fun stopActiveAnimators() {
        ringAnimator?.cancel()
        ringAnimator = null
        pulseAnimator?.cancel()
        pulseAnimator = null
        ring.alpha = 0f
        pulse.alpha = 0f
    }

    private fun resetPebbleGradient() {
        pebble.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            defaultPebbleColors,
        ).apply {
            shape = GradientDrawable.OVAL
        }
    }

    private fun resetPebbleTransform() {
        pebble.animate().cancel()
        pebble.translationX = 0f
        pebble.translationY = 0f
        pebble.rotation = 0f
        pebble.scaleX = 1f
        pebble.scaleY = 1f
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
