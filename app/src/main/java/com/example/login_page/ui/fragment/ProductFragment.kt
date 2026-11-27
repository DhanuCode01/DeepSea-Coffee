package com.example.login_page.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.login_page.R
import com.example.login_page.firestore.FireStoreClass
import com.example.login_page.model.Product
import com.example.login_page.model.Order
import com.example.login_page.model.OrderItem
import com.example.login_page.ui.activities.CartActivity
import com.example.login_page.ui.adapter.ImageSliderAdapter
import com.example.login_page.utils.GlideLoader
import com.example.login_page.utils.LBV_Button
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import java.util.Locale

class ProductFragment : Fragment(R.layout.fragment_product) {

    // Product container
    private var productsContainer: LinearLayout? = null

    // Image slider
    private var imageSlider: ViewPager2? = null
    private var sliderIndicator: TextView? = null

    // Slider handler
    private val sliderHandler = Handler(Looper.getMainLooper())

    // Seven slider images
    private val sliderImages = listOf(
        R.drawable.slider_1,
        R.drawable.slider_2,
        R.drawable.slider_3,
        R.drawable.slider_4,
        R.drawable.slider_5,
        R.drawable.slider_6,
        R.drawable.slider_7
    )

    // Automatically change slider image
    private val sliderRunnable = object : Runnable {

        override fun run() {

            val slider = imageSlider ?: return

            val nextPosition =
                (slider.currentItem + 1) % sliderImages.size

            slider.setCurrentItem(nextPosition, true)

            sliderHandler.postDelayed(this, 3000)
        }
    }

    // Update page indicator
    private val sliderPageCallback =
        object : ViewPager2.OnPageChangeCallback() {

            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)

                sliderIndicator?.text =
                    "${position + 1} / ${sliderImages.size}"
            }
        }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize product container
        productsContainer =
            view.findViewById(R.id.ll_dashboard_products)

        // Initialize image slider
        imageSlider =
            view.findViewById(R.id.vp_product_slider)

        sliderIndicator =
            view.findViewById(R.id.tv_slider_indicator)

        setupImageSlider()

        // Load products from Firestore
        FireStoreClass().getProducts(this)

        // Open cart
        val btnCart =
            view.findViewById<FloatingActionButton>(R.id.fab_cart)

        btnCart.setOnClickListener {

            val intent = Intent(
                requireContext(),
                CartActivity::class.java
            )

            startActivity(intent)
        }
    }

    // Setup image slider
    private fun setupImageSlider() {

        val slider = imageSlider ?: return

        slider.adapter = ImageSliderAdapter(sliderImages)

        slider.registerOnPageChangeCallback(sliderPageCallback)

        sliderIndicator?.text = "1 / ${sliderImages.size}"
    }

    // Start automatic slider
    override fun onResume() {
        super.onResume()

        if (imageSlider != null) {

            sliderHandler.removeCallbacks(sliderRunnable)

            sliderHandler.postDelayed(
                sliderRunnable,
                3000
            )
        }
    }

    // Stop automatic slider when Fragment is paused
    override fun onPause() {
        super.onPause()

        sliderHandler.removeCallbacks(sliderRunnable)
    }

    // Clean up views and callbacks
    override fun onDestroyView() {

        sliderHandler.removeCallbacks(sliderRunnable)

        imageSlider?.unregisterOnPageChangeCallback(
            sliderPageCallback
        )

        imageSlider?.adapter = null

        imageSlider = null
        sliderIndicator = null
        productsContainer = null

        super.onDestroyView()
    }

    // Display products
    fun productSuccess(products: List<Product>) {

        val container = productsContainer ?: return

        if (!isAdded) return

        container.removeAllViews()

        if (products.isEmpty()) {

            Toast.makeText(
                requireContext(),
                "No products found.",
                Toast.LENGTH_SHORT
            ).show()

            Log.d(
                "ProductFragment",
                "No products found."
            )

            return
        }

        for (product in products) {

            // Inflate product card
            val cardView = LayoutInflater.from(requireContext())
                .inflate(
                    R.layout.item_product_card,
                    container,
                    false
                )

            // Card width and spacing
            val density = resources.displayMetrics.density

            val cardWidth = (220 * density).toInt()
            val margin = (8 * density).toInt()

            cardView.layoutParams =
                LinearLayout.LayoutParams(
                    cardWidth,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {

                    setMargins(
                        margin,
                        margin,
                        margin,
                        margin
                    )
                }

            // Find product views
            val productImage =
                cardView.findViewById<ImageView>(
                    R.id.iv_product_card_image
                )

            val productName =
                cardView.findViewById<TextView>(
                    R.id.tv_product_card_name
                )

            val productPrice =
                cardView.findViewById<TextView>(
                    R.id.tv_product_card_price
                )

            val productDescription =
                cardView.findViewById<TextView>(
                    R.id.tv_product_card_description
                )

            val productRating =
                cardView.findViewById<TextView>(
                    R.id.tv_product_STAR
                )

            // Set product details
            productName.text = product.name

            productPrice.text = String.format(
                Locale.getDefault(),
                "LKR %.2f",
                product.price
            )

            productDescription.text = product.description

            productRating.text = "⭐ ${product.rating}"

            // Load product image
            GlideLoader(requireContext())
                .loadImage(
                    product.imageUrl,
                    productImage
                )

            // Quantity selector
            val btnDecrease =
                cardView.findViewById<MaterialButton>(
                    R.id.btn_decrease_qty
                )

            val btnIncrease =
                cardView.findViewById<MaterialButton>(
                    R.id.btn_increase_qty
                )

            val tvQuantity =
                cardView.findViewById<TextView>(
                    R.id.tv_product_quantity
                )

            var quantity = 1

            tvQuantity.text = quantity.toString()

            // Increase quantity
            btnIncrease.setOnClickListener {

                quantity++

                tvQuantity.text = quantity.toString()

                Log.d(
                    "ProductFragment",
                    "${product.name} quantity increased to $quantity"
                )
            }

            // Decrease quantity
            btnDecrease.setOnClickListener {

                if (quantity > 1) {

                    quantity--

                    tvQuantity.text = quantity.toString()

                    Log.d(
                        "ProductFragment",
                        "${product.name} quantity decreased to $quantity"
                    )
                }
            }

            // Add to cart
            val btnAddOrder =
                cardView.findViewById<LBV_Button>(
                    R.id.btn_add_order
                )

            btnAddOrder.setOnClickListener {

                val userId =
                    FirebaseAuth.getInstance().currentUser?.uid

                if (userId.isNullOrEmpty()) {

                    Toast.makeText(
                        requireContext(),
                        "Please login to add products to cart",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                // Create order
                val order = Order(
                    userId = userId,
                    products = listOf(
                        OrderItem(
                            productId = product.id,
                            qty = quantity
                        )
                    )
                )

                // Save order to Firestore
                FireStoreClass().addOrder(
                    order,
                    this
                )
            }

            // Add product card to horizontal container
            container.addView(cardView)

            Log.d(
                "ProductFragment",
                "Loaded product: ${product.id}"
            )
        }

        Log.d(
            "ProductFragment",
            "Total products displayed: ${products.size}"
        )
    }

    // Product loading failure
    fun productFailure(message: String) {

        if (!isAdded) return

        Toast.makeText(
            requireContext(),
            "Failed to load products: $message",
            Toast.LENGTH_LONG
        ).show()

        Log.e(
            "ProductFragment",
            "Failed to load products: $message"
        )
    }

    // Order success
    fun orderAddSuccess(order: Order) {

        if (!isAdded) return

        Toast.makeText(
            requireContext(),
            "Added to cart successfully!",
            Toast.LENGTH_SHORT
        ).show()

        Log.d(
            "ProductFragment",
            "Order ID: ${order.orderId}"
        )
    }

    // Order failure
    fun orderAddFailure(message: String) {

        if (!isAdded) return

        Toast.makeText(
            requireContext(),
            "Failed to add product: $message",
            Toast.LENGTH_LONG
        ).show()

        Log.e(
            "ProductFragment",
            "Order error: $message"
        )
    }
}