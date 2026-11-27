package com.example.login_page.ui.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.login_page.R

class Splash_Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        // Wait for 3 seconds before opening the MainActivity
        Handler().postDelayed({

            // Create an Intent to navigate from Splash_Activity to LoginActivity
            val intent = Intent(this@Splash_Activity, LoginActivity::class.java)

            // Start the LoginActivity
            startActivity(intent)

            // Close the Splash Activity so the user cannot return to it
            finish()

        }, 3000) // 3000 milliseconds = 3 seconds



    }

}