
package com.example.login_page.Cloudinary

// Import the Android Application class.
// This class runs when the application starts.
import android.app.Application

// Import Cloudinary's MediaManager to configure and manage uploads.
import com.cloudinary.android.MediaManager

class MyShopApplication : Application() {

    // Called when the application is created,
    // before the app's activities are started.
    override fun onCreate() {
        // Execute the parent Application's onCreate() method.
        super.onCreate()

        // Create a HashMap to store Cloudinary configuration settings.
        val config = HashMap<String, String>()

        // Set the Cloudinary cloud name for your account.
        config["cloud_name"] = "djus7nzbi"

        // Initialize Cloudinary only once during application startup.
        try {
            // Pass the application context and configuration
            // to the Cloudinary SDK.
            MediaManager.init(this, config)

        } catch (e: IllegalStateException) {
            // Ignore this exception if Cloudinary has already
            // been initialized.
        }
    }
}
