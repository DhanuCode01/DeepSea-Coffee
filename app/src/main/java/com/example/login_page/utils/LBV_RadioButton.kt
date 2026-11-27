package com.example.login_page.utils

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatRadioButton

// Custom RadioButton that uses Libre Baskerville Bold font
class LBV_RadioButton(
    context: Context,
    attrs: AttributeSet
) : AppCompatRadioButton(context, attrs) {  //// Helps the custom Button work with different Android versions

    // This block runs when the Button is created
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

        // Apply the font and make the radio_button text bold
        setTypeface(typeface, Typeface.BOLD)
    }
}