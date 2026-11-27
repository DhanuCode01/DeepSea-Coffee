package com.example.login_page.ui.activities

import android.content.Context
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.login_page.R
import com.example.login_page.utils.Constants

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display
        enableEdgeToEdge()

        // Set the activity layout
        setContentView(R.layout.activity_main)

        // Apply system bar padding to the main layout
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->

            // Get the size of the system bars
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Apply padding so the content does not overlap
            // with the status bar and navigation bar
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            // Return the insets
            insets
        }

        // Find the TextView from the XML layout
        val tvHelloWorld: TextView = findViewById(R.id.tv_hello_world)

        // Get the SharedPreferences file
        val sharedPreferences = getSharedPreferences(
            Constants.MYSHOPPAL_PREFERENCES,
            MODE_PRIVATE
        )

        // Get the logged-in user's name from SharedPreferences
        val userName = sharedPreferences.getString(
            Constants.LOGGED_IN_USERNAME,
            ""
        ) ?: ""

        // Display a greeting with the logged-in user's name
        tvHelloWorld.text = "Hello $userName."
    }
}