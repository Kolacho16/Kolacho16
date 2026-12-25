package com.kokeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout

class KokeKeyboardService : InputMethodService() {
    private var caps = false
    private val rows = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l","ñ"),
        listOf("⇧","z","x","c","v","b","n","m","⌫"),
        listOf("?123",",","🌐","ESPACIO",".","↵")
    )

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(6), dp(6), dp(6))
            setBackgroundColor(Color.rgb(24, 27, 35))
        }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(makeButton("KOKEYBOARD · IA", 1f) { })
        header.addView(makeButton("⚙", 0.25f) {
            requestHideSelf(0)
            startActivity(android.content.Intent(this@KokeKeyboardService, SettingsActivity::class.java).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
        })
        root.addView(header)
        rows.forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { key ->
                val weight = if (key == "ESPACIO") 4f else if (key == "🌐" || key == "?123" || key == "⇧" || key == "⌫" || key == "↵") 1.35f else 1f
                line.addView(makeButton(key, weight) { handleKey(key) })
            }
            root.addView(line)
        }
        return root
    }

    private fun makeButton(label: String, weight: Float, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = if (label.length > 3) 15f else 23f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(53, 60, 76)))
            setPadding(0, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, dp(if (label == "KOKEYBOARD · IA" || label == "⚙") 48 else 68), weight).apply { setMargins(dp(3), dp(4), dp(3), dp(4)) }
            setOnClickListener { action() }
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()\n\n    private fun handleKey(key: String) {
        val ic: InputConnection = currentInputConnection ?: return
        when (key) {
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "↵" -> ic.commitText("\n", 1)
            "ESPACIO" -> ic.commitText(" ", 1)
            "⇧" -> caps = !caps
            "🌐" -> switchToNextInputMethod(false)
            "?123" -> { /* La capa de símbolos se añadirá en la siguiente versión. */ }
            else -> ic.commitText(if (caps) key.uppercase() else key, 1)
        }
    }
}
