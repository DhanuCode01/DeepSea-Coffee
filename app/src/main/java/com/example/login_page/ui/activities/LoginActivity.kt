package com.example.login_page.ui.activities

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.login_page.R
import com.example.login_page.firestore.FireStoreClass
import com.example.login_page.model.User
import com.example.login_page.utils.Constants
import com.example.login_page.utils.LBV_EditText
import com.example.login_page.utils.LBV_TextViewBold
import com.example.login_page.utils.LBV_Button
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : BaseActivity(), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display
        enableEdgeToEdge()

        // Connect this Activity with activity_login.xml
        setContentView(R.layout.activity_login)

        // Handle system bar padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->

            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }


        // Find the Register TextView
        val tvRegister =
            findViewById<LBV_TextViewBold>(R.id.tv_register)

        // Set click listener
        tvRegister.setOnClickListener(this)


        // Find the Login Button
        val tvLogin =
            findViewById<LBV_Button>(R.id.btn_login)

        // Set click listener
        tvLogin.setOnClickListener(this)


        // Find the ForgotPassword TextView
        val tvForgotPassword =
            findViewById<LBV_TextViewBold>(R.id.tv_forgot_password)

        // Set click listener
        tvForgotPassword.setOnClickListener(this)

    }

    override fun onClick(v: View) {

        when (v.id) {

            R.id.tv_forgot_password -> {

                // Create Intent to open ForgotPasswordActivity
                val intent =
                    Intent(this@LoginActivity, ForgotPasswordActivity::class.java)

                // Open forgot password page
                startActivity(intent)
            }

            R.id.btn_login -> {

                /*// Login action
                Log.d("LoginActivity", "Login action executed")*/
                logInRegisteredUser()
            }

            R.id.tv_register -> {

                // Create Intent to open SignInActivity
                val intent =
                    Intent(this@LoginActivity, SignInActivity::class.java)

                // Open Sign Up page
                startActivity(intent)
            }
        }
    }


    private fun validateLoginDetails(): Boolean {

        // Get the email EditText from the XML layout
        val email = findViewById<LBV_EditText>(R.id.et_email)

        // Get the password EditText from the XML layout
        val password = findViewById<LBV_EditText>(R.id.et_password)


        // Check the validation conditions one by one
        return when {

            // Check whether the email field is empty
            TextUtils.isEmpty(email.text.toString().trim { it <= ' ' }) -> {

                // Show an error message if email is empty
                showErrorSnackBar(
                    resources.getString(R.string.err_meg_enter_email),
                    true
                )

                // Return false because validation failed
                false
            }


            // Check whether the password field is empty
            TextUtils.isEmpty(password.text.toString().trim { it <= ' ' }) -> {

                // Show an error message if password is empty
                showErrorSnackBar(
                    resources.getString(R.string.err_meg_enter_password),
                    true
                )

                // Return false because validation failed
                false
            }


            // If email and password are not empty
            else -> {

                // Show a success message
                /*showErrorSnackBar(
                    "Your Details are valid",
                    false
                )*/

                // Return true because validation was successful
                true
            }
        }


    }
    private fun logInRegisteredUser() {

        // First validate the email and password fields
        if (validateLoginDetails()) {

            // Show the progress dialog while Firebase is processing the login
            showProgressDialog(
                resources.getString(R.string.please_Wait)
            )

            // Get the email EditText from the XML layout
            val email = findViewById<LBV_EditText>(R.id.et_email)

            // Get the password EditText from the XML layout
            val password = findViewById<LBV_EditText>(R.id.et_password)


            // Get the email text from the EditText
            val emailText = email.text.toString().trim { it <= ' ' }

            // Get the password text from the EditText
            val passwordText = password.text.toString().trim { it <= ' ' }


            // Sign in the user using Firebase Authentication
            FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(emailText, passwordText)

                // This listener runs when Firebase finishes the login request
                .addOnCompleteListener { task ->



                    // Check whether the Firebase Authentication login was successful
                    if (task.isSuccessful) {

                        // Login was successful.
                        // Now retrieve the logged-in user's additional details
                        // from the Firestore "users" collection.
                        // The current Firebase Authentication UID is used
                        // to find the correct user's Firestore document.
                        FireStoreClass().getUserDetails(this@LoginActivity)

                    } else {

                        // Firebase Authentication login failed,
                        // so hide the progress dialog.
                        hideProgressDialog()

                        // Display the error message returned by Firebase
                        // to inform the user why the login failed.
                        showErrorSnackBar(
                            task.exception?.message.toString(),
                            true
                        )
                    }
                }
        }
    }


    // This method is called after the user's details
    // have been successfully retrieved from Firestore.

    fun UserLoggedInSuccess(user: User) {

        // Hide the progress dialog because the login process
        // and user details retrieval are complete.
        hideProgressDialog()

        // Display the user's first name in Logcat
        // for testing and debugging purposes.
        Log.i("First Name: ", user.firstName)

        // Display the user's last name in Logcat
        // for testing and debugging purposes.
        Log.i("Last Name: ", user.lastName)

        // Display the user's email address in Logcat
        // for testing and debugging purposes.
        Log.i("Email: ", user.email)

        // Check whether the user's profile has been completed.
        if (user.profileCompleted == false) {

            // If the user's profile is not completed, open UserProfileActivity
            // so the user can view and update their profile information.
                        val intent = Intent(
                            this@LoginActivity,
                            UserProfileActivity::class.java
                        )

            // Pass the logged-in user's details to UserProfileActivity.
            // The receiving Activity can use this User object to populate
            // the first-name and last-name fields.
                        intent.putExtra(
                            Constants.EXTRA_USER_DETAILS,
                            user
                        )

            // Open the UserProfileActivity screen.
                        startActivity(intent)



        } else {

            // If the profile is  completed, open DashBoardActivity
            // so the user can continue to the main application screen.
            startActivity(
                Intent(
                    this@LoginActivity,
                    DashBoardActivity::class.java
                )
            )
        }

        // Close LoginActivity so the user cannot return to
        // the login screen using the Back button.
        finish()
    }

}