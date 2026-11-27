package com.example.login_page.ui.activities


import android.os.Bundle
import android.os.Handler
import android.text.TextUtils
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.login_page.R
import com.example.login_page.utils.LBV_TextViewBold
import com.google.android.material.appbar.MaterialToolbar
import android.widget.Button
import android.widget.CheckBox
import com.example.login_page.firestore.FireStoreClass
import com.example.login_page.model.User
import com.example.login_page.utils.LBV_EditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser


class SignInActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_in)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //execute actionBar
        setupActionBar()




        // Find the Sign In TextView from the XML layout
        val tvSignin =
            findViewById<LBV_TextViewBold>(R.id.tv_signin)

        // Set a click listener for the Sign In TextView
        tvSignin.setOnClickListener {

            //Go Back Login Screen
            onBackPressed()

        }




        // Find Register Button
        val btn_register =
            findViewById<Button>(R.id.btn_signup)

        // Register Button click
        btn_register.setOnClickListener {
            // Start the registration process
            registerUser()
        }



    }
    // This function sets up the Toolbar as the ActionBar
    // and configures the back arrow.
    private fun setupActionBar() {

        // Find the MaterialToolbar from the XML layout
        // using its ID: toolbar_register_activity
        val toolbar = findViewById<MaterialToolbar>(
            R.id.toolbar_register_activity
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
    private fun validateRegisterDetails(): Boolean {

        // Find the First Name EditText from the XML layout
        val et_first_name = findViewById<LBV_EditText>(
            R.id.et_first_name
        )

        // Find the Last Name EditText from the XML layout
        val et_last_name = findViewById<LBV_EditText>(
            R.id.et_last_name
        )

        // Find the Email EditText from the XML layout
        val et_email = findViewById<LBV_EditText>(
            R.id.et_email
        )

        // Find the Password EditText from the XML layout
        val et_password = findViewById<LBV_EditText>(
            R.id.et_password
        )

        // Find the Confirm Password EditText from the XML layout
        val et_confirm_password = findViewById<LBV_EditText>(
            R.id.et_confirm_password
        )

        // Find the Terms and Conditions CheckBox from the XML layout
        val cb_terms = findViewById<CheckBox>(
            R.id.cb_terms
        )


        // Check all registration fields one by one
        //
        // The 'when' expression checks each condition.
        // If a condition is TRUE, its code block is executed.
        // If none of the conditions are TRUE, the 'else' block is executed.
        return when {


            // Check whether the First Name field is empty
            TextUtils.isEmpty(
                et_first_name.text.toString().trim { it <= ' ' }
            ) -> {

                // Show an error Snackbar
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_first_name
                    ),
                    true
                )

                // Validation failed
                false
            }


            // Check whether the Last Name field is empty
            TextUtils.isEmpty(
                et_last_name.text.toString().trim { it <= ' ' }
            ) -> {

                // Show an error Snackbar
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_last_name
                    ),
                    true
                )

                // Validation failed
                false
            }


            // Check whether the Email field is empty
            TextUtils.isEmpty(
                et_email.text.toString().trim { it <= ' ' }
            ) -> {

                // Show an error Snackbar
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_email
                    ),
                    true
                )

                // Validation failed
                false
            }


            // Check whether the Password field is empty
            TextUtils.isEmpty(
                et_password.text.toString().trim { it <= ' ' }
            ) -> {

                // Show an error Snackbar
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_password
                    ),
                    true
                )

                // Validation failed
                false
            }


            // Check whether the Confirm Password field is empty
            TextUtils.isEmpty(
                et_confirm_password.text.toString().trim { it <= ' ' }
            ) -> {

                // Show an error Snackbar
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_confirm_password
                    ),
                    true
                )

                // Validation failed
                false
            }


            // Check whether Password and Confirm Password are different
            et_password.text.toString() !=
                    et_confirm_password.text.toString() -> {

                // Show password mismatch error
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_password_mismatch
                    ),
                    true
                )

                // Validation failed
                false
            }


            // Check whether the user accepted the Terms and Conditions
            !cb_terms.isChecked -> {

                // Show an error Snackbar
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_accept_terms
                    ),
                    true
                )

                // Validation failed
                false
            }


            // If all validation checks pass
            else -> {

                // Show success message
               /* showErrorSnackBar(
                    "Your Details are valid",
                    false
                )*/

                // Validation successful
                true
            }
        }
    }
    private fun registerUser() {
    // Find the Email EditText from the XML layout
    val et_email = findViewById<LBV_EditText>( R.id.et_email )
    // Find the Password EditText from the XML layout
    val et_password = findViewById<LBV_EditText>( R.id.et_password )
    // Check whether all registration details are valid


    if (validateRegisterDetails()) {
        // Shows the progress dialog and displays the "Please Wait" message
        showProgressDialog(
            resources.getString(R.string.please_Wait)
        )

    // Get the email entered by the user
    val email: String = et_email.text.toString().trim()

    // Get the password entered by the user
        val password: String = et_password.text.toString().trim()

    // Create a new Firebase Authentication user
        FirebaseAuth.getInstance()
            .createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->



            // Check whether Firebase Authentication registration was successful
            if (task.isSuccessful) {

                // Get the newly created Firebase user
                val firebaseUser: FirebaseUser = task.result!!.user!!


                // Get the first name entered by the user
                val firstName = findViewById<LBV_EditText>(
                    R.id.et_first_name
                ).text.toString().trim()


                // Get the last name entered by the user
                val lastName = findViewById<LBV_EditText>(
                    R.id.et_last_name
                ).text.toString().trim()


                // Create a User object using the registered user's details
                //
                // The Firebase Authentication UID is used as
                // the unique ID of the user in Firestore.
                val user = User(
                    id = firebaseUser.uid,
                    firstName = firstName,
                    lastName = lastName,
                    email = email
                )


                // Save the user's details in the Firestore "users" collection
                //
                // FireStoreClass() creates an instance of FireStoreClass.
                // "this" refers to the current SignInActivity.
                FireStoreClass().registerUser(this, user)



            } else {

                // Hide the progress dialog because registration failed
                hideProgressDialog()


                // Show the Firebase Authentication error message
                //
                // If Firebase does not provide an error message,
                // use the registration_failed string resource.
                showErrorSnackBar(
                    task.exception?.message
                        ?: resources.getString(R.string.registration_failed),
                    true
                )
            }
        }
    }

    }

    /**
     * This function is called after the user's details
     * have been successfully saved in Firestore.
     */
    fun userRegistrationSuccess(userId: String) {

        // Hide the progress dialog
        hideProgressDialog()


        // Show the successful registration message
        showErrorSnackBar(
            "${resources.getString(R.string.registered_successfully)}$userId",
            false
        )


        // Wait for 3 seconds before signing out and closing
        // the current Activity.
        Handler(mainLooper).postDelayed({

            // Sign out the newly registered user from Firebase Authentication
            FirebaseAuth.getInstance().signOut()


            // Close the current Activity
            // and return to the previous screen.
            finish()

        }, 3000) // 3000 milliseconds = 3 seconds
    }

}