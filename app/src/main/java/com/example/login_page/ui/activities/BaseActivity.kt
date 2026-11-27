package com.example.login_page.ui.activities

import android.app.Dialog
import android.app.ProgressDialog
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.login_page.R
import com.example.login_page.utils.LBV_TextViewBold
import com.google.android.material.snackbar.Snackbar
import org.w3c.dom.Text


open class BaseActivity : AppCompatActivity() {

    //Progress Bar
    private lateinit var mProgressDialog: Dialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    }


    fun showErrorSnackBar(
        message: String,              // Message that will be displayed in the Snackbar
        errorMessage: Boolean         // true = error color, false = success color
    ) {

        // Create the Snackbar
        val snackBar = Snackbar.make(
            findViewById(android.R.id.content), // Use the current Activity's root view
            message,                            // Text to display
            Snackbar.LENGTH_LONG                // How long the Snackbar will be visible
        )

        // Get the actual Snackbar view
        // We use this view to change its background color
        val snackBarView = snackBar.view

        // Check whether this is an error message
        if (errorMessage) {

            // Set the Snackbar background color to the error color
            snackBarView.backgroundTintList =
                ContextCompat.getColorStateList(
                    this,                       // Current Activity context
                    R.color.colorSnackBarError  // Error color from colors.xml
                )

        } else {

            // If it is not an error, use the success color
            snackBarView.backgroundTintList =
                ContextCompat.getColorStateList(
                    this,                         // Current Activity context
                    R.color.colorSnackBarSuccess // Success color from colors.xml
                )
        }

        // Finally, display the Snackbar on the screen
        snackBar.show()
    }

    // Shows a custom progress dialog with the given text message
    fun showProgressDialog(text: String) {

        // Create a new Dialog using the current Activity context
        mProgressDialog = Dialog(this)

        // Set the custom XML layout for the dialog
        // dialog_progress.xml contains the ProgressBar and TextView
        mProgressDialog.setContentView(
            R.layout.dialog_progress
        )

        // Find the TextView inside the dialog layout
        // and store it in the tvProgressText variable
        val tvProgressText =
            mProgressDialog.findViewById<LBV_TextViewBold>(
                R.id.tv_progress_text
            )

        // Set the text received from the function parameter
        // Example: showProgressDialog("Please wait...")
        tvProgressText.text = text

        // Prevent the user from closing the dialog
        // by pressing the Back button
        mProgressDialog.setCancelable(false)

        // Prevent the user from closing the dialog
        // by tapping outside the dialog
        mProgressDialog.setCanceledOnTouchOutside(false)

        // Display the progress dialog on the screen
        mProgressDialog.show()
    }


    // Hides the progress dialog
    fun hideProgressDialog() {

        // Check whether mProgressDialog has been initialized
        // AND check whether the dialog is currently visible
        if (::mProgressDialog.isInitialized &&
            mProgressDialog.isShowing
        ) {

            // Close/remove the progress dialog from the screen
            mProgressDialog.dismiss()
        }
    }
}