
package com.example.login_page.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

import com.example.login_page.R
import com.example.login_page.ui.fragment.AboutUsFragment
import com.example.login_page.ui.fragment.DashBoardFragment
import com.example.login_page.ui.fragment.ProductFragment

import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class DashBoardActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    // Special users who can access Admin
    private val specialUsers = setOf(
        "lakshanshanaka327@gmail.com"

    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_dash_board)

        bottomNavigation = findViewById(R.id.bottom_navigation)

        // Check user and display appropriate menu items
        setupUserNavigation()

        // Display Dashboard initially
        if (savedInstanceState == null) {
            loadFragment(DashBoardFragment())
            bottomNavigation.selectedItemId = R.id.nav_dashboard
        }

        // Bottom navigation click listener
        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_dashboard -> {
                    loadFragment(DashBoardFragment())
                    true
                }

                R.id.nav_products -> {
                    loadFragment(ProductFragment())
                    true
                }

                R.id.nav_about_us -> {
                    loadFragment(AboutUsFragment())
                    true
                }

                R.id.nav_admin -> {

                    // Verify special user
                    if (isSpecialUser()) {

                        val intent = Intent(
                            this,
                            AdminProductActivity::class.java
                        )

                        startActivity(intent)

                        true

                    } else {
                        false
                    }
                }

                else -> false
            }
        }
    }

    // Check logged-in Firebase user
    private fun setupUserNavigation() {

        val adminItem = bottomNavigation.menu.findItem(R.id.nav_admin)

        adminItem.isVisible = isSpecialUser()
    }

    // Check whether current email belongs to a special user
    private fun isSpecialUser(): Boolean {

        val email = FirebaseAuth.getInstance()
            .currentUser?.email
            ?.trim()
            ?.lowercase()

        return email != null && email in specialUsers
    }

    // Load selected fragment
    private fun loadFragment(fragment: Fragment) {

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
