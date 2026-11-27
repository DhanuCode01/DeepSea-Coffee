package com.example.login_page.firestore

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.login_page.model.Product
import com.example.login_page.ui.activities.LoginActivity
import com.example.login_page.ui.activities.SignInActivity
import com.example.login_page.ui.activities.UserProfileActivity
import com.example.login_page.model.User
import com.example.login_page.ui.activities.AddProductActivity
import com.example.login_page.ui.fragment.DashBoardFragment
import com.example.login_page.ui.fragment.ProductFragment
import com.example.login_page.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.example.login_page.model.Order



class FireStoreClass {

    // Create an instance of Firebase Firestore
    private val mFireStore = FirebaseFirestore.getInstance()


    // Save the registered user's details in Firestore
    fun registerUser(
        activity: SignInActivity,
        userInfo: User
    ) {

        // Access the "users" collection in Cloud Firestore
        // Constants.USERS contains the collection name
        mFireStore.collection(Constants.USERS)

            // Use the Firebase Authentication UID
            // as the Firestore document ID
            .document(userInfo.id)

            // Save the User object into Firestore
            // SetOptions.merge() updates existing fields
            // without removing other fields
            .set(userInfo, SetOptions.merge())

            // This block runs when Firestore saves the data successfully
            .addOnSuccessListener {

                // Notify SignInActivity that the user
                // registration was successfully completed
                activity.userRegistrationSuccess(userInfo.id)
            }

            // This block runs if Firestore fails to save the data
            .addOnFailureListener { e ->

                // Hide the progress dialog
                activity.hideProgressDialog()


                // Print the error details in Logcat
                Log.e(
                    activity.javaClass.simpleName,
                    "Error while registering the user",
                    e
                )
            }
    }

    // Returns the unique ID (UID) of the currently logged-in Firebase user
    fun getCurrentUserID(): String {

        // Get the currently logged-in user from Firebase Authentication
        val currentUser = FirebaseAuth.getInstance().currentUser

        // Create an empty String to store the user's UID
        var currentUserID = ""

        // Check whether a user is currently logged in
        if (currentUser != null) {

            // Get the unique Firebase UID of the logged-in user
            currentUserID = currentUser.uid
        }

        // Return the user's UID
        // If no user is logged in, it returns an empty String
        return currentUserID
    }



    // Get the current user's details from Firestore
    fun getUserDetails(activity: Activity) {

        // Open the "users" collection
        mFireStore.collection(Constants.USERS)

            // Open the document using the logged-in user's UID
            .document(getCurrentUserID())

            // Get the document from Firestore
            .get()

            // Runs when the document is successfully retrieved
            .addOnSuccessListener { document ->

                // Print the Firestore document in Logcat
                Log.i(
                    activity.javaClass.simpleName,
                    document.toString()
                )

                // Convert the Firestore document into a User object
                val user = document.toObject(User::class.java)!!




                // Get the SharedPreferences file using the preferences name
                // defined in the Constants object
                val sharedPreferences = activity.getSharedPreferences(
                    Constants.MYSHOPPAL_PREFERENCES,
                    Context.MODE_PRIVATE
                )

                // Create an Editor to add or update data
                // inside the SharedPreferences file
                val editor: SharedPreferences.Editor = sharedPreferences.edit()

                // Store the logged-in user's first name and last name
                // using LOGGED_IN_USERNAME as the key
                editor.putString(
                    Constants.LOGGED_IN_USERNAME,
                    "${user.firstName},${user.lastName}"
                )
                // Store the logged-in user's email
                // using LOGGED_IN_EMAIL as the key
                editor.putString(
                    Constants.LOGGED_IN_EMAIL,
                    "${user.email}"
                )

                // Apply the changes and save the data to SharedPreferences
                editor.apply()






                // Check which Activity requested the user details
                when (activity) {

                    // If LoginActivity requested the details
                    is LoginActivity -> {

                        // Notify LoginActivity that the user
                        // has successfully logged in
                        activity.UserLoggedInSuccess(user)
                    }
                }
            }

            // Runs if Firestore fails to retrieve the document
            .addOnFailureListener { e ->
                // Check which Activity requested the user details
                when(activity){
                    is LoginActivity -> {
                        // Hide the progress dialog
                        activity.hideProgressDialog()
                        // Print the error details in Logcat
                        Log.e(
                            activity.javaClass.simpleName,
                            "Error while getting user details",
                            e
                        )

                    }
                }

            }
    }



     //Updates the logged-in user's profile information in Firestore.
    fun updateUserProfileData(
        activity: Activity,
        userHashMap: HashMap<String, Any>
    ) {

        // Access the "users" collection in the Firestore database.
        mFireStore.collection(Constants.USERS)

            // Select the document belonging to the currently logged-in user.
            // getCurrentUserID() returns the ID of the current Firebase user.
            .document(getCurrentUserID())

            // Update only the fields provided in userHashMap.
            // Existing fields not included in the map remain unchanged.
            .update(userHashMap)

            // Execute this callback when Firestore successfully updates the document.
            .addOnSuccessListener {

                // Check which Activity requested the update.
                when (activity) {

                    // If UserProfileActivity initiated the update,
                    // call its success function to hide the progress dialog,
                    // display a success message, and navigate to MainActivity.
                    is UserProfileActivity -> {
                        activity.userProfileUpdateSuccess()
                    }
                }
            }

            // Execute this callback if the Firestore update fails.
            .addOnFailureListener { e ->

                // Check which Activity requested the update.
                when (activity) {

                    // If UserProfileActivity initiated the update,
                    // hide the progress dialog because the operation failed.
                    is UserProfileActivity -> {
                        activity.hideProgressDialog()
                    }
                }

                // Write the error details to Logcat to help identify
                // the reason for the failed Firestore update.
                Log.e(
                    activity.javaClass.simpleName,
                    "Error while updating the user details.",
                    e
                )
            }
    }


    //Product///////////////////////////////////////////////////////


    fun addProduct(
        activity: AddProductActivity,
        product: Product
    ) {
        // Create a new document using the product ID.
        mFireStore.collection(Constants.PRODUCTS)
            .document(product.id)
            .set(product)
            .addOnSuccessListener {
                Log.d("FireStoreClass", "Product added successfully: ${product.id}")
                // Notify the Activity that the product was added.
                activity.productAddSuccess()

            }
            .addOnFailureListener { error ->

                // Hide the loading dialog.
                activity.hideProgressDialog()

                // Log the Firebase error.
                Log.e(
                    "FireStoreClass",
                    "Error while adding product",
                    error
                )

                // Display an error message.
                activity.showProductAddError(
                    error.localizedMessage
                        ?: "Failed to add product."
                )
            }
    }




    /**
     * Retrieves products from the Firestore PRODUCTS collection.
     * Sends the retrieved products to the ProductFragment.
     */
    fun getProducts(fragment: ProductFragment) {

        // Open the PRODUCTS collection and retrieve all documents.
        mFireStore.collection(Constants.PRODUCTS)
            .get()

            // Execute when Firestore successfully retrieves the documents.
            .addOnSuccessListener { snapshot ->

                // Convert Firestore documents into Product objects.
                val products = snapshot.documents.mapNotNull { document ->

                    try {
                        // Convert the document and assign its Firestore ID.
                        document.toObject(Product::class.java)?.copy(
                            id = document.id
                        )
                    } catch (e: Exception) {

                        // Log an error if a product cannot be converted.
                        Log.e(
                            "Firestore",
                            "Error reading product: ${document.id}",
                            e
                        )

                        // Skip this invalid product.
                        null
                    }
                }

                // Send the product list to the productFragment.
                fragment.productSuccess(products)
            }

            // Execute if Firestore fails to retrieve the products.
            .addOnFailureListener { e ->

                // Log the Firestore error.
                Log.e("Firestore", "Error getting products", e)

                // Notify the fragment about the failure.
                fragment.productFailure(
                    e.message ?: "Failed to load products"
                )
            }
    }


    ///////////////////////////////////////////////////////////////////////////////////////
    fun addOrder(order: Order, fragment: ProductFragment) {

        val orderRef = mFireStore
            .collection(Constants.ORDERS)
            .document()

        val newOrder = order.copy(
            orderId = orderRef.id,
            status = "CART"
        )

        orderRef.set(newOrder)
            .addOnSuccessListener {
                fragment.orderAddSuccess(newOrder)
            }
            .addOnFailureListener { error ->
                fragment.orderAddFailure(
                    error.localizedMessage ?: "Failed to add order"
                )
            }
    }

}