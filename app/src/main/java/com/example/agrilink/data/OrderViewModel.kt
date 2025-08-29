package com.example.agrilink.data

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.agrilink.models.Order
import com.google.firebase.database.*

class OrderViewModel : ViewModel() {

    private val db: DatabaseReference = FirebaseDatabase
        .getInstance("https://agrilink-4dbaf-default-rtdb.firebaseio.com/")
        .getReference("orders")

    private val _orders = mutableStateListOf<Order>()
    val orders: List<Order> get() = _orders

    fun placeOrder(context: Context, order: Order, onSuccess: () -> Unit = {}) {
        val orderId = db.push().key ?: return Toast.makeText(context, "Failed to generate order ID", Toast.LENGTH_SHORT).show()

        order.orderId = orderId

        db.child(orderId)
            .setValue(order)
            .addOnSuccessListener {
                Toast.makeText(context, "Order placed successfully!", Toast.LENGTH_SHORT).show()
                _orders.add(order)
                onSuccess()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Failed to place order: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    fun fetchOrders() {
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _orders.clear()
                for (orderSnapshot in snapshot.children) {
                    val order = orderSnapshot.getValue(Order::class.java)
                    if (order != null) _orders.add(order)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun cancelOrder(context: Context, orderId: String) {
        db.child(orderId).child("status").setValue("Cancelled")
            .addOnSuccessListener {
                Toast.makeText(context, "Order cancelled successfully!", Toast.LENGTH_SHORT).show()
                _orders.find { it.orderId == orderId }?.status = "Cancelled"
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Failed to cancel: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    fun deleteOrder(context: Context, orderId: String) {
        db.child(orderId).removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "Order deleted successfully!", Toast.LENGTH_SHORT).show()
                _orders.removeAll { it.orderId == orderId }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Failed to delete: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
