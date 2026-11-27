package com.example.login_page.ui.activities

import android.Manifest
import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.login_page.R
import com.example.login_page.firestore.FireStoreClass
import com.example.login_page.model.User
import com.example.login_page.utils.Constants
import com.example.login_page.utils.GlideLoader
import com.example.login_page.utils.LBV_Button
import com.example.login_page.utils.LBV_EditText
import com.example.login_page.utils.LBV_RadioButton
import com.google.android.material.appbar.MaterialToolbar
import java.io.IOException




import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import kotlin.collections.get


class UserProfileActivity : BaseActivity(), View.OnClickListener {

    // Store the logged-in user's details received from the Intent.
    private lateinit var mUserDetails: User
    // Stores the URI (location reference) of the image selected from the gallery.
    // Initially null because the user has not selected an image yet.
    private var mselectImageFileUri: Uri? = null

    // Stores the URI of the image captured by the camera.
    // Initially null because no camera image has been captured.
    private var cameraImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display
        enableEdgeToEdge()

        // Load the User Profile layout
        setContentView(R.layout.activity_user_profile)

        // Apply system bar insets to the main layout
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }
////////////////////////////////////////////////////////////////////////////////////////////////
        // Configure the Toolbar
        setupActionBar()
//////////////////////////////////////////////////////////////////////////////////////////////////


        // Check whether the Intent contains the user's details.
        if (intent.hasExtra(Constants.EXTRA_USER_DETAILS)) {

                    // Retrieve the User object from the Intent on Android 13 and later.
                    mUserDetails = if (Build.VERSION.SDK_INT >= 33) {
                        intent.getSerializableExtra(
                            Constants.EXTRA_USER_DETAILS,
                            User::class.java
                        ) ?: return
                    } else {

                        // Use the legacy method on older Android versions.
                        @Suppress("DEPRECATION")
                        (intent.getSerializableExtra(
                            Constants.EXTRA_USER_DETAILS
                        ) as? User) ?: return
                    }

        } else {

                    // Close this screen if no user details were provided.
                    finish()
                    return
        }

        // Find the First Name input field.
        val firstName =
            findViewById<LBV_EditText>(R.id.et_profile_first_name)

        // Allow the user to edit their first name.
        firstName.isEnabled = true

        // Display the user's current first name.
        firstName.setText(mUserDetails.firstName)

        // Find the Last Name input field.
        val lastName =
            findViewById<LBV_EditText>(R.id.et_profile_last_name)

        // Allow the user to edit their last name.
        lastName.isEnabled = true

        // Display the user's current last name.
        lastName.setText(mUserDetails.lastName)




/////////////////////////////////////////////////////////////////////////////////
       // Find the TextView from the XML layout
        val emailText: TextView = findViewById(R.id.tv_profile_email)

        // Get the SharedPreferences file
        val sharedPreferences = getSharedPreferences(
            Constants.MYSHOPPAL_PREFERENCES,
            MODE_PRIVATE
        )

        // Get the logged-in user's email from SharedPreferences
        val email = sharedPreferences.getString(
            Constants.LOGGED_IN_EMAIL,
            ""
        ) ?: ""

        // Display a greeting with the logged-in user's email
        emailText.text = "${email}"
//////////////////////////////////////////////////////////////////////////////////////

        // Set a click listener on the profile image.
        findViewById<ImageView>(
            R.id.iv_profile_image
        ).setOnClickListener(this)

        // Set a click listener on the Submit button.
        findViewById<LBV_Button>(
            R.id.btn_submit
        ).setOnClickListener(this)
    }


    private fun setupActionBar() {

        // Find the MaterialToolbar from the XML layout
        val toolbar = findViewById<MaterialToolbar>(
            R.id.toolbar_user_profile
        )

        // Set the Toolbar as the Activity's ActionBar
        setSupportActionBar(toolbar)

        // Get the ActionBar
        val actionBar = supportActionBar

        // Check whether the ActionBar exists
        if (actionBar != null) {

            // Show the back/up button
            actionBar.setDisplayHomeAsUpEnabled(true)

            // Set a custom back arrow icon
            actionBar.setHomeAsUpIndicator(
                R.drawable.arrow_back_button_ios_24
            )
        }

        // Handle clicks on the Toolbar back arrow.
        toolbar.setNavigationOnClickListener {

            // Open LoginActivity.
            val intent = Intent(
                this,
                LoginActivity::class.java
            )
            startActivity(intent)

            // Close UserProfileActivity.
            finish()
        }
    }


    override fun onClick(v: View?) {

        // Check whether the clicked view is not null.
        if (v != null) {

            // Identify which view the user clicked.
            when (v.id) {

                // Execute this block when the profile image is clicked.
                R.id.iv_profile_image -> {

                    // Ask the user to choose Camera or Gallery.
                    showImageSourceDialog()
                }



                R.id.btn_submit -> {

                    if (validateUserProfileDetails()) {

                        // Get the selected local image.
                        val imageUri = mselectImageFileUri ?: return

                        // Get profile details.
                        val firstName = findViewById<LBV_EditText>(
                            R.id.et_profile_first_name
                        ).text.toString().trim()

                        val lastName = findViewById<LBV_EditText>(
                            R.id.et_profile_last_name
                        ).text.toString().trim()

                        val mobileNumber = findViewById<LBV_EditText>(
                            R.id.et_profile_mobile
                        ).text.toString().trim()

                        val mobileLong = mobileNumber.toLongOrNull()

                        if (mobileLong == null) {
                            showErrorSnackBar(
                                "Please enter a valid mobile number.",
                                true
                            )
                            return
                        }

                        // Get the selected gender.
                        val rbMale = findViewById<LBV_RadioButton>(
                            R.id.rb_male
                        )

                        val gender = if (rbMale.isChecked) {
                            Constants.MALE
                        } else {
                            Constants.FEMALE
                        }

                        // Prepare profile data before uploading.
                        val userHashMap = HashMap<String, Any>()

                        userHashMap[Constants.FIRSTNAME] = firstName
                        userHashMap[Constants.LASTNAME] = lastName
                        userHashMap[Constants.MOBILE] = mobileLong
                        userHashMap[Constants.GENDER] = gender
                        userHashMap[Constants.COMPLETE_PROFILE] = true

                        // Show the loading dialog.
                        showProgressDialog(
                            resources.getString(R.string.please_Wait)
                        )

                        // Upload first; Firestore will be updated in onSuccess().
                        uploadProfileImage(imageUri, userHashMap)
                    }
                }


            }
        }
    }

    // This function is called after the user's profile has been
    // successfully updated in Firestore.

    fun userProfileUpdateSuccess() {

        // Hide the progress dialog after the profile update succeeds.
        hideProgressDialog()

        // Display the profile update success message.
        showErrorSnackBar(
            resources.getString(R.string.msg_profile_update_success),
            false
        )

        // Navigate to DashBoardActivity.
        val intent = Intent(
            this@UserProfileActivity,
            DashBoardActivity::class.java
        )
        startActivity(intent)

        // Close UserProfileActivity after 3 seconds.
        Handler(mainLooper).postDelayed({
            finish()
        }, 3000)
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String?>,
        grantResults: IntArray
    ) {
        // Call the parent Activity's method to handle permission results.
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        // Check whether the result belongs to the storage permission request.
        if (requestCode == Constants.READ_STORAGE_PERMISSION_CODE) {

            // Check that the result array is not empty and permission was granted.
            if (
                grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {

                // Display a success message when permission is granted.
                /*showErrorSnackBar(
                    "Storage permission is granted.",
                    false
                )*/


                // Pass the current Activity context to the showImageChooser() function.
                Constants.showImageChooser(this)

            } else {

                // Display an error message when permission is denied.
                showErrorSnackBar(
                    getString(R.string.READ_STORAGE_PERMISSION_DENIED),
                    true
                )
            }

        }  else if
        // Check whether the returned request code matches the camera permission request.

                (requestCode == Constants.CAMERA_PERMISSION_CODE) {

                // Check whether the permission result array contains a result
                // and whether the camera permission has been granted.
                    if (
                        grantResults.isNotEmpty() &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED
                    ) {

                        // Open the camera and store the URI for the captured image.
                        cameraImageUri = Constants.openCamera(this)
                        //openCamera()

                    } else {

                        // Display an error message when the user denies camera permission.
                        showErrorSnackBar(
                            getString(R.string.READ_CAMERA_PERMISSION_DENIED),
                            true
                        )
                    }
        }


        }



// Receive the result from the camera or gallery.
@Deprecated("Uses the legacy activity result API")
override fun onActivityResult(
    requestCode: Int,
    resultCode: Int,
    data: Intent?
) {
    super.onActivityResult(requestCode, resultCode, data)

    // Stop if the operation was cancelled.
    if (resultCode != RESULT_OK) {
        Log.e(
            "ImageSelection",
            "Image selection or capture cancelled"
        )

        if (requestCode == Constants.CAMERA_REQUEST_CODE) {
            cameraImageUri = null
        }
        return
    }

    // Identify the image source.
    when (requestCode) {

        // Handle the captured camera image.
        Constants.CAMERA_REQUEST_CODE -> {
            mselectImageFileUri = cameraImageUri
            cameraImageUri = null
        }

        // Handle the selected gallery image.
        Constants.PICK_IMAGE_REQUEST_CODE -> {
            mselectImageFileUri = data?.data
        }

        // Ignore unrelated results.
        else -> return
    }

    // Display the image if its URI is available.
    mselectImageFileUri?.let { uri ->

        val profileImage = findViewById<ImageView>(
            R.id.iv_profile_image
        )

        GlideLoader(this).loadImage(
            uri.toString(),
            profileImage
        )

    } ?: run {

        // Display an error if the URI is missing.
        Toast.makeText(
            this,
            R.string.Image_selection_Failed,
            Toast.LENGTH_SHORT
        ).show()
    }
}




    private fun validateUserProfileDetails(): Boolean {

        // Get the First Name input field.
        val firstName =
            findViewById<LBV_EditText>(R.id.et_profile_first_name)

        // Get the Last Name input field.
        val lastName =
            findViewById<LBV_EditText>(R.id.et_profile_last_name)

        // Get the Mobile Number input field.
        val mobile =
            findViewById<LBV_EditText>(R.id.et_profile_mobile)

        val imageUri = mselectImageFileUri
        // Use a when expression to validate each input field.
        return when {

            // Check whether the First Name field is empty.
            TextUtils.isEmpty(
                firstName.text.toString().trim()
            ) -> {

                // Display an error Snackbar if the First Name is empty.
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_first_name
                    ),
                    true
                )

                // Return false because the validation has failed.
                false
            }

            // Check whether the Last Name field is empty.
            TextUtils.isEmpty(
                lastName.text.toString().trim()
            ) -> {

                // Display an error Snackbar if the Last Name is empty.
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_last_name
                    ),
                    true
                )

                // Return false because the validation has failed.
                false
            }


            // Check whether the Mobile Number field is empty.
            TextUtils.isEmpty(
                mobile.text.toString().trim()
            ) -> {

                // Display an error Snackbar if the Mobile Number is empty.
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_mobile
                    ),
                    true
                )

                // Return false because the validation has failed.
                false
            }

            // Validate the mobile number format.
            !mobile.text.toString().trim().matches(Regex("^\\d{10}$")) -> {
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_mobile_type
                    ),
                    true
                )
                false
            }

            // Validate Profile Image.
            imageUri == null -> {
                showErrorSnackBar(
                    resources.getString(
                        R.string.err_meg_enter_image
                    ),
                    true
                )
                false
            }

            // Execute this block when all required fields are filled.
            else -> {

                /*// Display the progress dialog with the Please Wait message.
                showProgressDialog(
                    resources.getString(
                        R.string.please_Wait
                    )
                )*/

                // Return true because the validation was successful.
                true
            }
        }
    }




    /**
     * Uploads the selected profile image to Cloudinary.
     *
     * @param imageUri URI of the image selected by the user.
     * @param userHashMap HashMap containing the user's profile information
     *                    that will be updated in Firestore.
     */
    private fun uploadProfileImage(
        imageUri: Uri,
        userHashMap: HashMap<String, Any>
    ) {

        // Start the Cloudinary upload process using the selected image URI.
        MediaManager.get()
            .upload(imageUri)

            // Use the unsigned upload preset configured in Cloudinary.
            .unsigned("Lakshan")

            // Register callbacks to handle different upload events.
            .callback(object : UploadCallback {

                // Called when the upload process starts.
                override fun onStart(requestId: String) {
                    Log.d("Cloudinary", "Upload started")
                }

                // Called periodically to report upload progress.
                override fun onProgress(
                    requestId: String,
                    bytes: Long,
                    totalBytes: Long
                ) {
                    // Display the number of bytes uploaded and the total size.
                    Log.d(
                        "Cloudinary",
                        "Uploading: $bytes / $totalBytes"
                    )
                }

                // Called when Cloudinary successfully uploads the image.
                override fun onSuccess(
                    requestId: String,
                    resultData: Map<*, *>
                ) {

                    // Retrieve the secure HTTPS URL of the uploaded image.
                    val secureUrl = resultData["secure_url"] as? String

                    // Check whether Cloudinary returned a valid image URL.
                    if (secureUrl.isNullOrBlank()) {

                        // Run UI operations on the main thread.
                        runOnUiThread {
                            // Hide the progress dialog because the upload response
                            // did not contain a valid image URL.
                            hideProgressDialog()

                            // Display an error message to the user.
                            showErrorSnackBar(
                                "Image URL was not returned.",
                                true
                            )
                        }

                        // Stop processing because the image URL is unavailable.
                        return
                    }

                    // Add the Cloudinary image URL to the profile data.
                    userHashMap[Constants.PROFILE_IMAGE] = secureUrl

                    // Update the user's profile fields in Firestore.
                    runOnUiThread {
                        FireStoreClass().updateUserProfileData(
                            this@UserProfileActivity,
                            userHashMap
                        )
                    }

                    // Log the actual uploaded image URL for debugging.
                    Log.d(
                        "Cloudinary",
                        "Image URL: $secureUrl"
                    )
                }

                // Called when the upload fails.
                override fun onError(
                    requestId: String,
                    error: ErrorInfo
                ) {

                    // Log the error details for debugging.
                    Log.e(
                        "Cloudinary",
                        "Upload failed: ${error.description}"
                    )

                    // Display the upload error on the main UI thread.
                    runOnUiThread {
                        Toast.makeText(
                            this@UserProfileActivity,
                            "Image upload failed: ${error.description}",
                            Toast.LENGTH_LONG
                        ).show()

                        // Hide the progress dialog after the failure.
                        hideProgressDialog()
                    }
                }

                // Called when Cloudinary schedules the upload for another attempt.
                override fun onReschedule(
                    requestId: String,
                    error: ErrorInfo
                ) {

                    // Log the reason the upload was rescheduled.
                    Log.d(
                        "Cloudinary",
                        "Upload rescheduled: ${error.description}"
                    )
                }
            })

            // Start sending the image to Cloudinary.
            .dispatch()
    }


    private fun showImageSourceDialog() {

        // Display the available image selection options.
        val options = arrayOf("Camera", "Gallery")

        AlertDialog.Builder(this)
            .setTitle("Select Profile Image")
            .setItems(options) { _, which ->

                when (which) {

                    // Open the camera after checking permission.
                    0 -> checkCameraPermission()

                    // Open the system photo picker.
                    1 -> openGallery()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }


    private fun openGallery(){
    // Check whether READ_EXTERNAL_STORAGE permission
    // has already been granted by the user.
    if (ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    ) {

        // Display a message when permission is already granted.
        /*showErrorSnackBar(
            "You Already Have This Permission...",
            false
        )*/


        // Pass the current Activity context to the showImageChooser() function.
        Constants.showImageChooser(this)

    } else {

        // Request storage permission from the user.
        ActivityCompat.requestPermissions(
            this,

            // Specify the permission that needs to be requested.
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            ),

            // Pass a request code to identify this permission request.
            Constants.READ_STORAGE_PERMISSION_CODE
        )
    }
}



    private fun checkCameraPermission() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            // Open the camera and store the URI for the captured image.
            cameraImageUri = Constants.openCamera(this)

        } else {
            // Request camera permission.
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                Constants.CAMERA_PERMISSION_CODE
            )
        }
    }

    // Open the camera and save the captured image to a URI.
    /*private fun openCamera() {

        // Create a location for the captured image.
        cameraImageUri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            ContentValues().apply {
                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    "profile_${System.currentTimeMillis()}.jpg"
                )
                put(
                    MediaStore.Images.Media.MIME_TYPE,
                    "image/jpeg"
                )
            }
        )

        val imageUri = cameraImageUri

        if (imageUri == null) {
            Toast.makeText(
                this,
                "Unable to create an image file.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Prepare the camera intent.
        val cameraIntent = Intent(
            MediaStore.ACTION_IMAGE_CAPTURE
        ).apply {
            putExtra(
                MediaStore.EXTRA_OUTPUT,
                imageUri
            )
        }

        // Launch the camera if an app can handle the intent.
        if (cameraIntent.resolveActivity(packageManager) != null) {
            try {
                startActivityForResult(
                    cameraIntent,
                    Constants.CAMERA_REQUEST_CODE
                )
            } catch (e: Exception) {
                cameraImageUri = null

                Log.e("Camera", "Unable to open camera", e)

                Toast.makeText(
                    this,
                    "Unable to open the camera.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            cameraImageUri = null

            Toast.makeText(
                this,
                "No camera application is available.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }*/


    /*private fun saveProfileImageUrl(secureUrl: String) {

        // Replace this with your actual logged-in user's document ID.
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId.isNullOrBlank()) {
            Toast.makeText(
                this,
                "User not logged in",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(userId)
            .update("image", secureUrl)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Profile image saved successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { error ->
                Log.e("Firestore", "Failed to save image URL", error)

                Toast.makeText(
                    this,
                    "Failed to save profile image URL",
                    Toast.LENGTH_LONG
                ).show()
            }
    }*/






}