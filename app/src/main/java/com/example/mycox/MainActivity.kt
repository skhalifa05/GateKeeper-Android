package com.example.mycox

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_homepage)

        val tabDaily = findViewById<TextView>(R.id.tab_daily_quotes)
        val tabCoxPro = findViewById<TextView>(R.id.tab_cox_pro)

        // ✅ Card inner layouts
        val dailyQuotesLayout = findViewById<View>(R.id.daily_quotes_layout)
        val coxProLayout = findViewById<View>(R.id.cox_pro_layout)

        // ✅ For CHIP section (inside Cox Pro)
        val customLinkInput = findViewById<EditText>(R.id.custom_link_input)
        val writeToChipBtn = findViewById<MaterialButton>(R.id.write_chip_button)

        val neonYellow = ContextCompat.getColor(this, R.color.tab_neon_yellow)
        val grey = ContextCompat.getColor(this, R.color.tab_grey)

        // ✅ Initialize default states
        tabDaily.background = createLeftTabDrawable(neonYellow)   // Daily selected
        tabCoxPro.background = createRightTabDrawable(grey)       // Cox Pro unselected
        dailyQuotesLayout.visibility = View.VISIBLE
        coxProLayout.visibility = View.GONE

        // ✅ Enable/disable Write to Chip based on input validity
        customLinkInput?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val text = s.toString().trim()
                val isValidUrl = Patterns.WEB_URL.matcher(text).matches()
                writeToChipBtn.isEnabled = isValidUrl
                writeToChipBtn.alpha = if (isValidUrl) 1.0f else 0.5f // visually dim when disabled
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // ✅ Tab click listeners
        val tabClickListener = View.OnClickListener { v: View ->
            if (v.id == R.id.tab_daily_quotes) {
                animateTabBackground(tabDaily, grey, neonYellow, isLeft = true)
                animateTabBackground(tabCoxPro, neonYellow, grey, isLeft = false)

                // Show Quotes layout
                dailyQuotesLayout.visibility = View.VISIBLE
                coxProLayout.visibility = View.GONE

            } else if (v.id == R.id.tab_cox_pro) {
                animateTabBackground(tabCoxPro, grey, neonYellow, isLeft = false)
                animateTabBackground(tabDaily, neonYellow, grey, isLeft = true)

                // Show Cox Pro layout
                coxProLayout.visibility = View.VISIBLE
                dailyQuotesLayout.visibility = View.GONE
            }
        }

        tabDaily.setOnClickListener(tabClickListener)
        tabCoxPro.setOnClickListener(tabClickListener)
    }

    // ✅ Animates between colors
    private fun animateTabBackground(tab: TextView, fromColor: Int, toColor: Int, isLeft: Boolean) {
        val colorAnimation = ValueAnimator.ofObject(ArgbEvaluator(), fromColor, toColor)
        colorAnimation.duration = 300 // ms

        colorAnimation.addUpdateListener { animator ->
            val color = animator.animatedValue as Int
            tab.background = if (isLeft) {
                createLeftTabDrawable(color)
            } else {
                createRightTabDrawable(color)
            }
        }

        colorAnimation.start()
    }

    // ✅ helper: left tab (rounded left only)
    private fun createLeftTabDrawable(color: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadii = floatArrayOf(32f, 32f, 0f, 0f, 0f, 0f, 32f, 32f)
        setColor(color)
        setStroke(4, ContextCompat.getColor(this@MainActivity, android.R.color.black))
    }

    // ✅ helper: right tab (rounded right only)
    private fun createRightTabDrawable(color: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadii = floatArrayOf(0f, 0f, 32f, 32f, 32f, 32f, 0f, 0f)
        setColor(color)
        setStroke(4, ContextCompat.getColor(this@MainActivity, android.R.color.black))
    }
}