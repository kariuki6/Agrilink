package com.example.agrilink.data

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.agrilink.models.Product
import com.google.firebase.database.*

class ProductViewModel : ViewModel() {

    private val db: DatabaseReference = FirebaseDatabase
        .getInstance("https://agrilink-4dbaf-default-rtdb.firebaseio.com/")
        .getReference("products")

    private val _products = mutableStateListOf<Product>()
    val products: List<Product> get() = _products

    fun postProduct(context: Context, product: Product, onSuccess: () -> Unit = {}) {
        val productId = db.push().key ?: return Toast.makeText(context, "Failed to generate product ID", Toast.LENGTH_SHORT).show()
        product.productId = productId

        db.child(productId)
            .setValue(product)
            .addOnSuccessListener {
                Toast.makeText(context, "Product posted successfully!", Toast.LENGTH_SHORT).show()
                _products.add(product)
                onSuccess() // Navigate after success
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    fun fetchProducts() {
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _products.clear()
                for (productSnapshot in snapshot.children) {
                    val product = productSnapshot.getValue(Product::class.java)
                    if (product != null) _products.add(product)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun deleteProduct(context: Context, productId: String) {
        db.child(productId).removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "Deleted!", Toast.LENGTH_SHORT).show()
                _products.removeAll { it.productId == productId }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
