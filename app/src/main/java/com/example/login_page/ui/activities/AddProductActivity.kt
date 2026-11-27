package com.example.login_page.ui.activities

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.login_page.R
import com.example.login_page.firestore.FireStoreClass
import com.example.login_page.model.Product
import com.example.login_page.utils.Constants
import com.example.login_page.utils.GlideLoader
import com.example.login_page.utils.LBV_EditText
import com.google.android.material.appbar.MaterialToolbar
import java.util.UUID


class AddProductActivity : BaseActivity(), View.OnClickListener {

    private var cameraImageUri: Uri? = null
    private var mSelectedImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_product)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Configure the Toolbar
        setupActionBar()
        ////////////////////////////////////////////////////////////////////////
        // Register the Save Product button click listener.
        findViewById<View>(R.id.btn_save_product)
            .setOnClickListener(this)

        findViewById<View>(R.id.card_product_image)
            .setOnClickListener(this)
    }





    private fun setupActionBar() {

        // Find the MaterialToolbar from the XML layout
        val toolbar = findViewById<MaterialToolbar>(
            R.id.toolbar_add_product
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
        when (v?.id) {

            R.id.card_product_image -> {
                showImageSourceDialog()
            }

            R.id.btn_save_product -> {
                if (!validateProductDetails()) return

                val name = findViewById<LBV_EditText>(
                    R.id.et_product_name
                ).text.toString().trim()

                val description = findViewById<LBV_EditText>(
                    R.id.et_product_description
                ).text.toString().trim()

                val price = findViewById<LBV_EditText>(
                    R.id.et_product_price
                ).text.toString().trim().toDoubleOrNull()
                    ?: return

                // Generate a unique ID for this new product.
                val productId = UUID.randomUUID().toString()

                // Show loading while the image and product are saved.
                showProgressDialog("Uploading product...")

                // Upload image first, then add the product.
                uploadProductImage(
                    imageUri = mSelectedImageUri!!,
                    productId = productId,
                    name = name,
                    description = description,
                    price = price
                )
            }
        }
    }




    private fun validateProductDetails(): Boolean {

        // Get the Product Name input field.
        val productName =
            findViewById<LBV_EditText>(R.id.et_product_name)

        // Get the Product Description input field.
        val productDescription =
            findViewById<LBV_EditText>(R.id.et_product_description)

        // Get the Product Price input field.
        val productPrice =
            findViewById<LBV_EditText>(R.id.et_product_price)


        // Get the entered values.
        val name = productName.text.toString().trim()
        val description = productDescription.text.toString().trim()
        val price = productPrice.text.toString().trim()

        return when {

            // Validate Product Name.
            TextUtils.isEmpty(name) -> {
                showErrorSnackBar(
                    getString(R.string.err_meg_enter_product_name),
                    true
                )
                false
            }

            // Validate Product Description.
            TextUtils.isEmpty(description) -> {
                showErrorSnackBar(
                    getString(R.string.err_meg_enter_product_description),
                    true
                )
                false
            }

            // Validate Product Price.
            TextUtils.isEmpty(price) -> {
                showErrorSnackBar(
                    getString(R.string.err_meg_enter_product_price),
                    true
                )
                false
            }


            // Validate that the price is a positive number.
            price.toDoubleOrNull()?.let {
                it <= 0.0 || !it.isFinite()
            } != false -> {
                showErrorSnackBar(
                    getString(R.string.err_meg_enter_valid_product_price),
                    true
                )
                false
            }
            // Validate Product Image.
                mSelectedImageUri  == null -> {
                    showErrorSnackBar(
                        getString(R.string.err_meg_enter_product_image),
                        true
                    )
                    false
                }

            // All fields are valid.
                else -> true
        }
    }


    private fun showImageSourceDialog() {

        // Display the available image selection options.
        val options = arrayOf("Camera", "Gallery")

        AlertDialog.Builder(this)
            .setTitle("Select Product Image")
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



    private fun uploadProductImage(
        imageUri: Uri,
        productId: String,
        name: String,
        description: String,
        price: Double
    ) {
        MediaManager.get()
            .upload(imageUri)
            .unsigned("Dhanushka")
            .callback(object : UploadCallback {

                override fun onStart(requestId: String) {
                    Log.d("Cloudinary", "Product upload started")
                }

                override fun onProgress(
                    requestId: String,
                    bytes: Long,
                    totalBytes: Long
                ) {
                    Log.d(
                        "Cloudinary",
                        "Uploading: $bytes / $totalBytes"
                    )
                }

                override fun onSuccess(
                    requestId: String,
                    resultData: Map<*, *>
                ) {
                    val imageUrl =
                        resultData["secure_url"] as? String

                    runOnUiThread {
                        if (imageUrl.isNullOrBlank()) {
                            hideProgressDialog()
                            showErrorSnackBar(
                                getString(R.string.cloudinary_not_return),
                                true
                            )
                            return@runOnUiThread
                        }

                        // Create the product with the uploaded image URL.
                        val product = Product(
                            id = productId,
                            name = name,
                            description = description,
                            price = price,
                            imageUrl = imageUrl,
                            category = "Coffee",
                            rating = 0.0,
                            stockQuantity = 0,
                            isActive = true
                        )

                        // Add a new product document in Firestore.
                        FireStoreClass().addProduct(
                            this@AddProductActivity,
                            product
                        )
                    }
                }

                override fun onError(
                    requestId: String,
                    error: ErrorInfo
                ) {
                    Log.e(
                        "Cloudinary",
                        "Product image upload failed: ${error.description}"
                    )

                    runOnUiThread {
                        hideProgressDialog()
                        showErrorSnackBar(
                            "Image upload failed: ${error.description}",true
                        )
                    }
                }

                override fun onReschedule(
                    requestId: String,
                    error: ErrorInfo
                ) {
                    Log.w(
                        "Cloudinary",
                        "Upload rescheduled: ${error.description}"
                    )
                }
            })
            .dispatch()
    }



    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK) {
            if (requestCode == Constants.CAMERA_REQUEST_CODE) {
                cameraImageUri = null
            }

            Log.d("ProductImage", "Image selection cancelled")
            return
        }

        when (requestCode) {
            Constants.CAMERA_REQUEST_CODE -> {
                mSelectedImageUri = cameraImageUri
                cameraImageUri = null
            }

            Constants.PICK_IMAGE_REQUEST_CODE -> {
                mSelectedImageUri = data?.data
            }

            else -> return
        }

        val imageUri = mSelectedImageUri

        if (imageUri == null) {
            showErrorSnackBar(
                getString(R.string.please_select_product_image),
                true
            )
            return
        }

        // Find the ImageView belonging to the Add Product screen.
        val imageView = findViewById<ImageView>(
            R.id.iv_product_image
        )

        if (imageView == null) {
            Log.e(
                "ProductImage",
                "iv_product_image was not found in the Add Product layout"
            )
            return
        }

        // Display the selected camera or gallery image.
        GlideLoader(this).loadImage(
            imageUri.toString(),
            imageView
        )

        Log.d("ProductImage", "Selected image URI: $imageUri")
    }




    fun productAddSuccess() {
        hideProgressDialog()

        showErrorSnackBar(
            getString(R.string.product_saved_successfully),
            false
        )

        // Close this screen after adding the product.
        findViewById<View>(R.id.btn_save_product).isEnabled = false

        findViewById<View>(R.id.btn_save_product).postDelayed({
            finish()
        }, 1500)
    }

    fun showProductAddError(message: String) {
        showErrorSnackBar(message, true)
    }

}





