
package com.example.login_page.ui.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.login_page.R
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

class AdminOrdersFragment : Fragment() {

    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var ordersContainer: LinearLayout

    private val fireStore = FirebaseFirestore.getInstance()

    // Special administrator email
    private val adminEmail = "lakshanshanaka327@gmail.com"

    // Active order statuses
    private val activeStatuses = listOf(
        "PENDING",
        "CONFIRMED",
        "READY"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_admin_orders,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        progressBar = view.findViewById(R.id.pb_admin_orders)
        tvEmpty = view.findViewById(R.id.tv_admin_orders_empty)
        ordersContainer = view.findViewById(R.id.ll_admin_orders)

        loadOrders()
    }

    // ==========================================
    // LOAD ORDERS
    // ==========================================

    private fun loadOrders() {

        showLoading(true)

        ordersContainer.removeAllViews()

        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser == null) {

            showLoading(false)

            Toast.makeText(
                requireContext(),
                "Please login first",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // Verify administrator email
        val email = currentUser.email
            ?.trim()
            ?.lowercase()

        if (email != adminEmail) {

            showLoading(false)

            Toast.makeText(
                requireContext(),
                "You are not an administrator",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        // Load all orders from Firestore
        fireStore.collection("orders")
            .get()
            .addOnSuccessListener { documents ->

                if (!isAdded) return@addOnSuccessListener

                val orders = documents.filter { document ->

                    val status =
                        document.getString("status") ?: "CART"

                    status in activeStatuses

                }.sortedBy { document ->

                    activeStatuses.indexOf(
                        document.getString("status")
                    )
                }

                ordersContainer.removeAllViews()

                if (orders.isEmpty()) {

                    tvEmpty.visibility = View.VISIBLE
                    tvEmpty.text = "No pending orders"

                } else {

                    tvEmpty.visibility = View.GONE

                    orders.forEach { order ->
                        displayOrder(order)
                    }
                }

                showLoading(false)
            }
            .addOnFailureListener { error ->

                if (!isAdded) return@addOnFailureListener

                showLoading(false)

                Log.e(
                    "ADMIN_ORDER",
                    "Orders loading failed",
                    error
                )

                Toast.makeText(
                    requireContext(),
                    error.localizedMessage ?: "Failed to load orders",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // ==========================================
    // DISPLAY ORDER
    // ==========================================

    private fun displayOrder(
        document: DocumentSnapshot
    ) {

        val card = layoutInflater.inflate(
            R.layout.item_admin_order,
            ordersContainer,
            false
        )

        // Initialize views
        val tvOrderId =
            card.findViewById<TextView>(R.id.tv_admin_order_id)

        val tvCustomer =
            card.findViewById<TextView>(R.id.tv_admin_order_customer)

        val tvProducts =
            card.findViewById<TextView>(R.id.tv_admin_order_products)

        val tvStatus =
            card.findViewById<TextView>(R.id.tv_admin_order_status)

        val btnUpdate =
            card.findViewById<MaterialButton>(
                R.id.btn_update_order_status
            )

        // Get order details
        val orderId = document.id

        val userId =
            document.getString("userId") ?: ""

        val status =
            document.getString("status") ?: "PENDING"

        val productList =
            document.get("products") as? List<*>
                ?: emptyList<Any>()

        // Display order ID
        tvOrderId.text = "Order ID: $orderId"

        // ======================================
        // LOAD CUSTOMER DETAILS
        // ======================================

        tvCustomer.text = "Customer: Loading..."

        if (userId.isNotBlank()) {

            fireStore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { user ->

                    if (!isAdded) return@addOnSuccessListener

                    if (user.exists()) {

                        val firstName =
                            user.getString("firstName") ?: ""

                        val lastName =
                            user.getString("lastName") ?: ""

                        val email =
                            user.getString("email") ?: ""

                        val fullName =
                            "$firstName $lastName".trim()

                        tvCustomer.text =
                            "Customer: ${fullName.ifBlank { "Unknown" }}\n$email"

                    } else {

                        tvCustomer.text = "Customer: $userId"
                    }
                }
                .addOnFailureListener { error ->

                    Log.e(
                        "ADMIN_ORDER",
                        "Customer loading failed",
                        error
                    )

                    if (isAdded) {
                        tvCustomer.text = "Customer: $userId"
                    }
                }

        } else {

            tvCustomer.text = "Customer: Unknown"
        }

        // ======================================
        // LOAD PRODUCT NAMES AND QUANTITIES
        // ======================================

        val productDetails = productList.mapNotNull { item ->

            val product = item as? Map<*, *>
                ?: return@mapNotNull null

            val productId =
                product["productId"] as? String
                    ?: return@mapNotNull null

            val qty =
                (product["qty"] as? Number)?.toInt() ?: 1

            Pair(productId, qty)
        }

        if (productDetails.isEmpty()) {

            tvProducts.text = "Products: No products found"

        } else {

            // Temporary loading text
            val productNames = MutableList(productDetails.size) {
                "Loading..."
            }

            tvProducts.text =
                "Products:\n${productNames.joinToString("\n")}"

            // Retrieve each product name using its document ID
            productDetails.forEachIndexed { index, item ->

                val productId = item.first
                val qty = item.second

                fireStore.collection("products")
                    .document(productId)
                    .get()
                    .addOnSuccessListener { productDocument ->

                        if (!isAdded) return@addOnSuccessListener

                        val productName =
                            productDocument.getString("name")
                                ?: "Unknown Product"

                        productNames[index] =
                            "$productName × $qty"

                        tvProducts.text =
                            "Products:\n${productNames.joinToString("\n")}"
                    }
                    .addOnFailureListener { error ->

                        Log.e(
                            "ADMIN_ORDER",
                            "Product loading failed: $productId",
                            error
                        )

                        if (!isAdded) return@addOnFailureListener

                        productNames[index] =
                            "Unknown Product × $qty"

                        tvProducts.text =
                            "Products:\n${productNames.joinToString("\n")}"
                    }
            }
        }

        // ======================================
        // DISPLAY ORDER STATUS
        // ======================================

        tvStatus.text = "Status: $status"

        btnUpdate.text = when (status) {

            "PENDING" -> "Confirm Order"

            "CONFIRMED" -> "Mark as Ready"

            "READY" -> "Complete Order"

            else -> "Update"
        }

        // ======================================
        // UPDATE ORDER BUTTON
        // ======================================

        btnUpdate.setOnClickListener {

            when (status) {

                "PENDING" -> {
                    updateOrderStatus(
                        orderId,
                        "CONFIRMED"
                    )
                }

                "CONFIRMED" -> {
                    updateOrderStatus(
                        orderId,
                        "READY"
                    )
                }

                "READY" -> {
                    showCompleteConfirmation(orderId)
                }
            }
        }

        // Add order card to container
        ordersContainer.addView(card)
    }

    // ==========================================
    // UPDATE ORDER STATUS
    // ==========================================

    private fun updateOrderStatus(
        orderId: String,
        newStatus: String
    ) {

        fireStore.collection("orders")
            .document(orderId)
            .update("status", newStatus)
            .addOnSuccessListener {

                if (!isAdded) return@addOnSuccessListener

                Toast.makeText(
                    requireContext(),
                    "Order updated to $newStatus",
                    Toast.LENGTH_SHORT
                ).show()

                loadOrders()
            }
            .addOnFailureListener { error ->

                if (!isAdded) return@addOnFailureListener

                Log.e(
                    "ADMIN_ORDER",
                    "Status update failed",
                    error
                )

                Toast.makeText(
                    requireContext(),
                    error.localizedMessage ?: "Status update failed",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // ==========================================
    // COMPLETE ORDER CONFIRMATION
    // ==========================================

    private fun showCompleteConfirmation(
        orderId: String
    ) {

        AlertDialog.Builder(requireContext())
            .setTitle("Complete Order")
            .setMessage(
                "Are you sure you want to complete this order? " +
                        "The order will be permanently deleted from Firestore."
            )
            .setPositiveButton("Complete") { _, _ ->

                completeOrder(orderId)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ==========================================
    // DELETE COMPLETED ORDER
    // ==========================================

    private fun completeOrder(
        orderId: String
    ) {

        fireStore.collection("orders")
            .document(orderId)
            .delete()
            .addOnSuccessListener {

                if (!isAdded) return@addOnSuccessListener

                Toast.makeText(
                    requireContext(),
                    "Order completed and removed successfully",
                    Toast.LENGTH_LONG
                ).show()

                loadOrders()
            }
            .addOnFailureListener { error ->

                if (!isAdded) return@addOnFailureListener

                Log.e(
                    "ADMIN_ORDER",
                    "Order deletion failed",
                    error
                )

                Toast.makeText(
                    requireContext(),
                    error.localizedMessage ?: "Failed to complete order",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // ==========================================
    // LOADING INDICATOR
    // ==========================================

    private fun showLoading(show: Boolean) {

        progressBar.visibility =
            if (show) View.VISIBLE else View.GONE
    }
}
