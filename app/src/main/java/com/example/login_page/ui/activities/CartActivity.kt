package com.example.login_page.ui.activities

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.login_page.R
import com.example.login_page.model.Product
import com.example.login_page.utils.GlideLoader
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import java.util.Locale

class CartActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar

    private lateinit var ivUserImage: ImageView
    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView

    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var llProducts: LinearLayout
    private lateinit var tvTotal: TextView
    private lateinit var btnPlaceOrder: MaterialButton

    private val fireStore = FirebaseFirestore.getInstance()

    private var userId: String = ""

    private var cartOrderIds = mutableListOf<String>()

    private var cartTotal = 0.0

    private data class CartProductEntry(
        val orderId: String,
        val productId: String,
        val quantity: Int,
        val status: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        initializeViews()
        setupToolbar()

        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser == null) {
            Toast.makeText(
                this,
                "Please login first",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        userId = currentUser.uid

        loadUserDetails()
    }

    private fun initializeViews() {

        toolbar = findViewById(R.id.toolbar_cart)

        ivUserImage = findViewById(R.id.iv_cart_user_image)
        tvUserName = findViewById(R.id.tv_cart_user_name)
        tvUserEmail = findViewById(R.id.tv_cart_user_email)

        progressBar = findViewById(R.id.pb_cart_loading)
        tvEmpty = findViewById(R.id.tv_cart_empty)
        llProducts = findViewById(R.id.ll_cart_products)

        tvTotal = findViewById(R.id.tv_cart_total)
        btnPlaceOrder = findViewById(R.id.btn_place_order)

        btnPlaceOrder.setOnClickListener {
            showPlaceOrderConfirmation()
        }
    }

    private fun setupToolbar() {

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    // Load user details first

    private fun loadUserDetails() {

        fireStore.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    val firstName =
                        document.getString("firstName") ?: ""

                    val lastName =
                        document.getString("lastName") ?: ""

                    val email =
                        document.getString("email") ?: ""

                    val image =
                        document.getString("image") ?: ""

                    tvUserName.text =
                        "$firstName $lastName".trim()

                    tvUserEmail.text = email

                    if (image.isNotEmpty()) {
                        GlideLoader(this).loadImage(
                            image,
                            ivUserImage
                        )
                    }
                }

                // Load orders after user details

                loadOrders()

            }
            .addOnFailureListener {

                tvUserName.text = "Customer"
                tvUserEmail.text = ""

                loadOrders()
            }
    }

    // Load all orders belonging to current user

    private fun loadOrders() {

        showLoading(true)

        llProducts.removeAllViews()

        cartOrderIds.clear()
        cartTotal = 0.0

        tvTotal.text = "Cart Total: LKR 0.00"

        fireStore.collection("orders")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { documents ->

                if (documents.isEmpty) {

                    showEmptyCart()
                    showLoading(false)
                    return@addOnSuccessListener
                }

                val entries = mutableListOf<CartProductEntry>()

                for (document in documents) {

                    val orderId = document.id

                    val status =
                        document.getString("status") ?: "CART"

                    val isCart = isCartOrder(status)

                    if (isCart) {
                        cartOrderIds.add(orderId)
                    }

                    val productList =
                        document.get("products") as? List<*>
                            ?: continue

                    for (item in productList) {

                        val productMap =
                            item as? Map<*, *> ?: continue

                        val productId =
                            productMap["productId"] as? String
                                ?: continue

                        val quantity =
                            (productMap["qty"] as? Number)?.toInt()
                                ?: 1

                        entries.add(
                            CartProductEntry(
                                orderId = orderId,
                                productId = productId,
                                quantity = quantity,
                                status = status
                            )
                        )
                    }
                }

                if (entries.isEmpty()) {

                    showEmptyCart()
                    showLoading(false)
                    return@addOnSuccessListener
                }

                loadProductDetails(entries)
            }
            .addOnFailureListener { error ->

                showLoading(false)

                Toast.makeText(
                    this,
                    error.localizedMessage ?: "Failed to load orders",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun isCartOrder(status: String): Boolean {

        return status == "CART"
    }

    // Load product details from products collection

    private fun loadProductDetails(
        entries: List<CartProductEntry>
    ) {

        val productTasks = mutableListOf<Task<DocumentSnapshot>>()

        for (entry in entries) {

            productTasks.add(
                fireStore.collection("products")
                    .document(entry.productId)
                    .get()
            )
        }

        Tasks.whenAllSuccess<DocumentSnapshot>(productTasks)
            .addOnSuccessListener { snapshots ->

                for (index in entries.indices) {

                    val entry = entries[index]
                    val snapshot = snapshots[index]

                    if (!snapshot.exists()) {
                        continue
                    }

                    val product = snapshot.toObject(Product::class.java)
                        ?.copy(id = snapshot.id)
                        ?: continue

                    displayProduct(entry, product)
                }

                updateTotal()
                showLoading(false)
            }
            .addOnFailureListener { error ->

                showLoading(false)

                Toast.makeText(
                    this,
                    error.localizedMessage ?: "Failed to load products",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // Display product card

    private fun displayProduct(
        entry: CartProductEntry,
        product: Product
    ) {

        val card = layoutInflater.inflate(
            R.layout.item_cart_product,
            llProducts,
            false
        )

        val image =
            card.findViewById<ImageView>(
                R.id.iv_cart_product_image
            )

        val name =
            card.findViewById<TextView>(
                R.id.tv_cart_product_name
            )

        val price =
            card.findViewById<TextView>(
                R.id.tv_cart_product_price
            )

        val quantity =
            card.findViewById<TextView>(
                R.id.tv_cart_product_quantity
            )

        val status =
            card.findViewById<TextView>(
                R.id.tv_cart_order_status
            )

        val itemTotal =
            card.findViewById<TextView>(
                R.id.tv_cart_item_total
            )

        val removeButton =
            card.findViewById<MaterialButton>(
                R.id.btn_remove_cart_product
            )

        // Product image

        if (product.imageUrl.isNotEmpty()) {

            GlideLoader(this).loadImage(
                product.imageUrl,
                image
            )
        }

        // Product information

        name.text = product.name

        price.text = formatCurrency(product.price)

        quantity.text = "Quantity: ${entry.quantity}"

        val total = product.price * entry.quantity

        itemTotal.text = formatCurrency(total)

        // Order status

        status.text = "Status: ${getStatusText(entry.status)}"

        status.setTextColor(
            getStatusColor(entry.status)
        )

        // Calculate only CART products in cart total

        if (isCartOrder(entry.status)) {

            cartTotal += total

            removeButton.visibility = View.VISIBLE

            removeButton.setOnClickListener {

                showRemoveConfirmation(entry.orderId)
            }

        } else {

            // Already placed orders cannot be removed from cart

            removeButton.visibility = View.GONE
        }

        llProducts.addView(card)
    }

    // Status display text

    private fun getStatusText(status: String): String {

        return when (status) {

            "CART" -> "Shopping Cart"

            "PENDING" -> "Order Placed"

            "CONFIRMED" -> "Accepted by Shop"

            "PREPARING" -> "Being Prepared"

            "READY" -> "Ready for Collection"

            "COMPLETED" -> "Order Completed"

            else -> "Unknown Status"
        }
    }

    // Status colors

    private fun getStatusColor(status: String): Int {

        return when (status) {

            "CART" ->
                getColor(R.color.status_cart)

            "PENDING" ->
                getColor(R.color.status_pending)

            "CONFIRMED" ->
                getColor(R.color.status_confirmed)

            "PREPARING" ->
                getColor(R.color.status_preparing)

            "READY" ->
                getColor(R.color.status_ready)

            "COMPLETED" ->
                getColor(R.color.status_completed)

            else ->
                getColor(R.color.status_default)
        }
    }

    // Update cart total

    private fun updateTotal() {

        tvTotal.text =
            "Cart Total: ${formatCurrency(cartTotal)}"

        btnPlaceOrder.visibility =
            if (cartOrderIds.isNotEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }

        tvEmpty.visibility =
            if (cartOrderIds.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }

        if (cartOrderIds.isEmpty()) {
            tvEmpty.text = "Your cart is empty. Check your order statuses above."
        }
    }

    // Show confirmation before placing order

    private fun showPlaceOrderConfirmation() {

        if (cartOrderIds.isEmpty()) {

            Toast.makeText(
                this,
                "Your cart is empty",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        AlertDialog.Builder(this)
            .setTitle("Place Order")
            .setMessage(
                "Are you sure you want to place this order?"
            )
            .setPositiveButton("Yes") { _, _ ->

                placeOrder()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Change CART status to PENDING

    private fun placeOrder() {

        if (cartOrderIds.isEmpty()) return

        btnPlaceOrder.isEnabled = false

        showLoading(true)

        val batch = fireStore.batch()

        for (orderId in cartOrderIds) {

            val orderRef = fireStore
                .collection("orders")
                .document(orderId)

            batch.update(
                orderRef,
                mapOf(
                    "status" to "PENDING",
                    "placedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        batch.commit()
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Your order has been placed successfully!",
                    Toast.LENGTH_LONG
                ).show()

                // Reload orders to display PENDING status

                loadOrders()
            }
            .addOnFailureListener { error ->

                showLoading(false)

                btnPlaceOrder.isEnabled = true

                Toast.makeText(
                    this,
                    error.localizedMessage ?: "Unable to place order",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // Remove confirmation

    private fun showRemoveConfirmation(orderId: String) {

        AlertDialog.Builder(this)
            .setTitle("Remove Product")
            .setMessage(
                "Are you sure you want to remove this product from your cart?"
            )
            .setPositiveButton("Remove") { _, _ ->

                removeCartOrder(orderId)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Delete CART order document

    private fun removeCartOrder(orderId: String) {

        showLoading(true)

        fireStore.collection("orders")
            .document(orderId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists() ||
                    !isCartOrder(document.getString("status") ?: "CART")
                ) {

                    showLoading(false)

                    Toast.makeText(
                        this,
                        "This order can no longer be removed from the cart",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadOrders()
                    return@addOnSuccessListener
                }

                fireStore.collection("orders")
                    .document(orderId)
                    .delete()
                    .addOnSuccessListener {

                        Toast.makeText(
                            this,
                            "Product removed from cart",
                            Toast.LENGTH_SHORT
                        ).show()

                        loadOrders()
                    }
                    .addOnFailureListener { error ->

                        showLoading(false)

                        Toast.makeText(
                            this,
                            error.localizedMessage ?: "Remove failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
            .addOnFailureListener { error ->

                showLoading(false)

                Toast.makeText(
                    this,
                    error.localizedMessage ?: "Unable to check order",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun showEmptyCart() {

        llProducts.removeAllViews()

        tvEmpty.visibility = View.VISIBLE
        tvEmpty.text = "Your cart is empty"

        tvTotal.text = "Cart Total: LKR 0.00"

        btnPlaceOrder.visibility = View.GONE

        cartTotal = 0.0
    }

    private fun showLoading(show: Boolean) {

        progressBar.visibility =
            if (show) View.VISIBLE else View.GONE

        if (show) {
            btnPlaceOrder.isEnabled = false
        } else {
            btnPlaceOrder.isEnabled = true
        }
    }

    private fun formatCurrency(amount: Double): String {

        return String.format(
            Locale.US,
            "LKR %,.2f",
            amount
        )
    }
}