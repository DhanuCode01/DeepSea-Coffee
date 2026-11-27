
package com.example.login_page.utils
// Import Android Context to access application resources.
import android.content.Context
import android.util.Log
// Import ImageView to display the loaded image.
import android.widget.ImageView
// Import Glide to load images efficiently.
import com.bumptech.glide.Glide
import java.io.IOException

// Create a reusable class for loading images with Glide.
class GlideLoader(val context: Context) {

    // Load an image  into the provided ImageView.
    fun loadImage(image: Any, imageView: ImageView) {
        try {

            // Start the Glide image-loading request using the Context.
            Glide.with(context)

                // Specify the image  to load.
                .load(image)

                // Display a placeholder while the image is loading.
                .placeholder(android.R.drawable.ic_menu_gallery)

                // Crop the image to fill the ImageView.
                .centerCrop()

                // Display the loaded image in the ImageView.
                .into(imageView)

        }catch (e: IOException){
            Log.e("Request Cancelled", "Image selection cancelled",e)
        }

    }
}
