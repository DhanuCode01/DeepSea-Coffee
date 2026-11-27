package com.example.login_page.utils

import android.app.Activity
import android.content.Intent
import android.provider.MediaStore




import android.content.ContentValues
import android.net.Uri
import android.util.Log
import android.widget.Toast


// Define an object to store constant values used throughout the application
object Constants {

    // Firestore collection name where user information is stored
    const val USERS: String = "users"


    // Name of the SharedPreferences file used to store application preferences
    const val MYSHOPPAL_PREFERENCES: String = "MyShopPalPrefs"


    // Key used to store and retrieve the logged-in user's username
    const val LOGGED_IN_USERNAME: String = "Logged_In_UserName"

    // Key used to store and retrieve the logged-in user's username
    const val LOGGED_IN_EMAIL: String = "Logged_In_Email"

    // Key used to pass user details between Activities.
    const val EXTRA_USER_DETAILS: String = "UserDetails"





    // Store the string value used to represent the Male gender in the database.
    const val MALE: String = "male"

    // Store the string value used to represent the Female gender in the database.
    const val FEMALE: String = "female"

    // Define the Firestore field name used to store the user's mobile number.
    const val MOBILE: String = "mobile"

    // Define the Firestore field name used to store the user's gender.
    const val GENDER: String = "gender"

    // Define the Firestore field name used to store the user's first name.
    const val FIRSTNAME: String = "firstName"

    // Define the Firestore field name used to store the user's last name.
    const val LASTNAME: String = "lastName"

    // Define the Firestore field name used to store the user's image.
    const val PROFILE_IMAGE: String = "image"

    // Define the Firestore field name used to store the user's image.
    const val COMPLETE_PROFILE: String = "profileCompleted"


    // Constant key used to identify the user's profile image
    // when storing or retrieving the image from cloud storage.
    const val USER_PROFILE_IMAGE: String = "User_profile_Image"






    // Constant code used to identify the storage permission request.
    const val READ_STORAGE_PERMISSION_CODE = 2

    // Constant code used to identify the image selection request.
    const val PICK_IMAGE_REQUEST_CODE = 1

    // Function to open the device gallery and allow the user to select an image.
    fun showImageChooser(activity: Activity) {

        // Create an Intent to select an image from the device gallery.
        val galleryIntent = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )

        // Launch the gallery and use the request code to identify
        // the result when the selected image is returned.
        activity.startActivityForResult(
            galleryIntent,
            PICK_IMAGE_REQUEST_CODE
        )
    }


    // Function to open the device camera and capture an image.
    fun openCamera(activity: Activity): Uri? {

        // Create a content URI for the captured image.
        val imageUri = activity.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            ContentValues().apply {
                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    "image_${System.currentTimeMillis()}.jpg"
                )
                put(
                    MediaStore.Images.Media.MIME_TYPE,
                    "image/jpeg"
                )
            }
        )

        // Check whether the image URI was created successfully.
        if (imageUri == null) {
            Toast.makeText(
                activity,
                "Unable to create an image file.",
                Toast.LENGTH_SHORT
            ).show()
            return null
        }

        // Prepare the camera intent.
        val cameraIntent = Intent(
            MediaStore.ACTION_IMAGE_CAPTURE
        ).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, imageUri)

            // Grant the camera application access to the image URI.
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newUri(
                activity.contentResolver,
                "Captured image",
                imageUri

            )
            //Log.d("Camera", "Image URI created: $imageUri")
        }

        // Check whether a camera application is available.
        if (cameraIntent.resolveActivity(activity.packageManager) == null) {
            activity.contentResolver.delete(imageUri, null, null)

            Toast.makeText(
                activity,
                "No camera application is available.",
                Toast.LENGTH_SHORT
            ).show()

            return null
        }

        return try {

            // Open the camera using the shared request code.
            activity.startActivityForResult(
                cameraIntent,
                CAMERA_REQUEST_CODE
            )

            // Return the URI so the Activity can use the captured image.
            imageUri

        } catch (e: Exception) {

            // Remove the unused image entry if the camera cannot open.
            activity.contentResolver.delete(imageUri, null, null)

            Log.e("Constants", "Unable to open camera", e)

            Toast.makeText(
                activity,
                "Unable to open the camera.",
                Toast.LENGTH_SHORT
            ).show()

            null
        }
    }


    // Request code used to identify the camera permission result.
    const val CAMERA_PERMISSION_CODE = 100

    // Request code used to identify the result returned by the camera.
    const val CAMERA_REQUEST_CODE = 101



    //Products/////////////////////////////////////////////////////////

    // Firestore collection name where user information is stored
    const val PRODUCTS: String = "products"
    /**
     * Gets the file extension of the selected file using its MIME type.
     *
     * @param activity The current Android Activity.
     * @param uri The URI of the selected file.
     * @return The file extension, or an empty string if unavailable.
     */
/*    fun getFileExtension(activity: Activity, uri: Uri?): String {

        // Check whether the URI is null.
        if (uri == null) {
            return ""
        }

        // Get the MIME type of the selected file using ContentResolver.
        val mimeType = activity.contentResolver.getType(uri)

        // Convert the MIME type into a file extension and return it.
        return MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mimeType) ?: ""
    }*/



    //Order/////////////////////////////////////////////////////////

    // Firestore collection name where user information is stored
    const val ORDERS: String = "orders"

}