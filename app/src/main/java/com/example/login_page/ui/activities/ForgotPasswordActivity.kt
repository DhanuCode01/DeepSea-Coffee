package com.example.login_page.ui.activities

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.login_page.R
import com.example.login_page.utils.LBV_EditText
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_forgot_password)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //execute actionBar
        setupActionBar()



        // Get the Reset Password button from the XML layout
        val tvSubmit = findViewById<Button>(R.id.btn_reset_password)

        // Set a click listener for the Reset Password button
        tvSubmit.setOnClickListener {

            // Call the forgotPassword() function when the button is clicked
            forgotPassword()
        }



    }
    private fun setupActionBar() {

        // Find the MaterialToolbar from the XML layout
        // using its ID: toolbar_register_activity
        val toolbar = findViewById<MaterialToolbar>(
            R.id.toolbar_forgot_password_activity
        )


        // Set the Toolbar as the Activity's ActionBar.
        //
        // After this, Android treats this Toolbar
        // as the top app bar of this Activity.
        setSupportActionBar(toolbar)


        // Get the ActionBar that we just created
        // from our Toolbar.
        //
        // supportActionBar can be null, so we need
        // to check it before using it.
        val actionBar = supportActionBar


        // Check whether the ActionBar exists.
        //
        // If it is not null, we can safely configure it.
        if (actionBar != null) {

            // Show the default "Up" / back button
            // on the left side of the Toolbar.
            actionBar.setDisplayHomeAsUpEnabled(true)


            // Replace the default back arrow with
            // our own custom drawable/icon.
            //
            // arrow_back_button_ios_24 should be
            // inside res/drawable.
            actionBar.setHomeAsUpIndicator(
                R.drawable.arrow_back_button_ios_24
            )
        }
        // Set a click listener for the Toolbar's
        // navigation button (the back arrow).
        toolbar.setNavigationOnClickListener {

            // When the user clicks the back arrow,
            // ask Android to go back to the previous Activity.
            //
            // onBackPressedDispatcher is the modern
            // Android way of handling the Back action.
            onBackPressedDispatcher.onBackPressed()
        }
    }


    private fun forgotPassword() {

        // Get the email input field from the XML layout
        val et_email = findViewById<LBV_EditText>(R.id.et_email)

        // Get the email entered by the user and remove extra spaces
        val email: String = et_email.text.toString().trim()

        // Check whether the email field is empty
        if (email.isEmpty()) {

            // Show an error message if the user has not entered an email
            showErrorSnackBar(
                resources.getString(R.string.err_meg_enter_email),
                true
            )

        } else {

            // Show a progress dialog while Firebase processes the request
            showProgressDialog(
                resources.getString(R.string.please_Wait)
            )

            // Send a password reset email using Firebase Authentication
            FirebaseAuth.getInstance()
                .sendPasswordResetEmail(email)

                // This block runs when Firebase finishes the password reset request
                .addOnCompleteListener { task ->

                    // Hide the progress dialog after the Firebase request is completed
                    hideProgressDialog()

                    // Check whether the password reset email was sent successfully
                    if (task.isSuccessful) {

                        // Display a success message to the user
                        Toast.makeText(
                            this@ForgotPasswordActivity,
                            resources.getString(R.string.email_sent_Success),
                            Toast.LENGTH_LONG
                        ).show()

                        // Wait for 3 seconds and then close the Forgot Password screen
                        android.os.Handler(mainLooper).postDelayed({

                            // Close the current ForgotPasswordActivity
                            finish()

                        }, 3000)
                        /*
                          //Alternative:
                          //Instead of Toast, you can use your custom Snackbar.

                          //Both methods show a success message, but the
                          //message is displayed differently.

                         showErrorSnackBar(
                             resources.getString(R.string.email_sent_Success),
                             false
                          )

                          android.os.Handler(mainLooper).postDelayed({
                             finish()
                         }, 3000)*/

                    } else {

                        // Display the error message if Firebase could not
                        // send the password reset email
                        showErrorSnackBar(
                            task.exception?.message ?: resources.getString(R.string.email_sent_Success),
                            true
                        )
                    }
                }
        }
    }


}
