package com.example.login_page.utils

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatEditText

// Custom EditText that uses Libre Baskerville Bold font
class LBV_EditText(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatEditText(context, attrs) {  //// Helps the custom EditText work with different Android versions

    // This block runs when the EditText is created
    init {
        applyFont()
    }

    // Function to apply the custom font
    private fun applyFont() {

        // Load the Libre Baskerville font from the assets folder
        val typeface = Typeface.createFromAsset(
            context.assets,
            "LibreBaskerville-VariableFont_wght.ttf"
        )

        // Apply the font and make the text bold
        setTypeface(typeface, Typeface.BOLD)
    }
}