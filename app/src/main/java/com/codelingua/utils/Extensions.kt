package com.codelingua.utils

import android.content.Context
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Toast

fun View.show() {
    visibility = View.VISIBLE
}

fun View.hide() {
    visibility = View.GONE
}

fun Context.toast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

/**
 * Subtle entrance: fade + small upward slide with staggered delay.
 */
fun View.animateEntranceFadeSlide(index: Int, baseDelayMs: Long = 36L) {
    val dy = 10f * resources.displayMetrics.density
    alpha = 0f
    translationY = dy
    animate()
        .alpha(1f)
        .translationY(0f)
        .setDuration(260L)
        .setStartDelay(index * baseDelayMs)
        .setInterpolator(DecelerateInterpolator())
        .start()
}
