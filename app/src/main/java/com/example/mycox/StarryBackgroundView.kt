package com.example.mycox

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

class StarryBackgroundView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val numStars = 100
    private val stars = mutableListOf<Star>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = android.graphics.Color.WHITE
    }

    init {
        generateStars()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (star in stars) {
            paint.alpha = (star.opacity * 255).toInt()
            canvas.drawCircle(star.x, star.y, star.size, paint)
        }
    }

    private fun generateStars() {
        stars.clear()
        for (i in 0 until numStars) {
            val x = Random.nextFloat() * width.coerceAtLeast(1)
            val y = Random.nextFloat() * height.coerceAtLeast(1)
            val size = Random.nextFloat() * 3f + 1f
            val opacity = Random.nextDouble(0.2, 1.0)

            val star = Star(x, y, size, opacity.toFloat())
            stars.add(star)
            animateStar(star)
        }
    }

    private fun animateStar(star: Star) {
        val animator = ValueAnimator.ofFloat(0.2f, 1f).apply {
            duration = Random.nextLong(500, 1500) // between 0.5s and 1.5s
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE

            addUpdateListener {
                star.opacity = it.animatedValue as Float
                invalidate()
            }
        }
        animator.start()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        generateStars() // regenerate stars whenever size changes
    }
}

data class Star(
    var x: Float,
    var y: Float,
    var size: Float,
    var opacity: Float
)