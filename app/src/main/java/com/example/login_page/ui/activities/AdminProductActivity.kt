
package com.example.login_page.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.login_page.R
import com.example.login_page.ui.fragment.AdminOrdersFragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class AdminProductActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var toolbar: MaterialToolbar
    private lateinit var drawerToggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_product)

        // Initialize views
        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.navigation_view)
        toolbar = findViewById(R.id.toolbar_admin_product)

        // Handle system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // Configure toolbar
        setupActionBar()

        // Configure navigation drawer
        setupNavigationDrawer()

        // Configure Android back button and gestures
        setupBackPressedHandler()

        // Load Orders as default screen
        if (savedInstanceState == null) {
            navigationView.setCheckedItem(R.id.nav_admin_orders)
            loadOrders()
        }
    }

    // Configure Toolbar and Hamburger Icon
    private fun setupActionBar() {

        setSupportActionBar(toolbar)

        // No back arrow
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        // Configure hamburger menu
        drawerToggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )

        drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()
    }

    // Configure Navigation Drawer
    private fun setupNavigationDrawer() {

        navigationView.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_admin_orders -> {
                    loadOrders()
                    toolbar.title = "Orders"
                }

                R.id.nav_admin_add_product -> {

                    val intent = Intent(
                        this,
                        AddProductActivity::class.java
                    )

                    startActivity(intent)
                }

                R.id.nav_admin_update_product -> {

                    Toast.makeText(
                        this,
                        "Update Product selected",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            drawerLayout.closeDrawer(GravityCompat.START)

            true
        }
    }

    // Default Orders Screen
    private fun loadOrders() {

        toolbar.title = "Orders"

        supportFragmentManager.beginTransaction()
            .replace(
                R.id.admin_fragment_container,
                AdminOrdersFragment()
            )
            .commit()
    }

    // Handle Android Back Button and Gestures
    private fun setupBackPressedHandler() {

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (drawerLayout.isDrawerOpen(GravityCompat.START)) {

                        // Close navigation drawer
                        drawerLayout.closeDrawer(GravityCompat.START)

                    } else {

                        // Continue normal back navigation
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )
    }
}
