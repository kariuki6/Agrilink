package com.example.agrilink.ui.theme.screens.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.agrilink.models.Order
import com.google.firebase.database.*

@Composable
fun ViewOrderScreen(navController: NavController) {
    var orderList by remember { mutableStateOf(listOf<Order>()) }
    var showDialog by remember { mutableStateOf(false) }
    var orderToCancel by remember { mutableStateOf<Order?>(null) }

    val database = FirebaseDatabase.getInstance().getReference("orders")


    LaunchedEffect(Unit) {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val orders = mutableListOf<Order>()
                for (orderSnapshot in snapshot.children) {
                    val order = orderSnapshot.getValue(Order::class.java)
                    if (order != null) {
                        orders.add(order.copy(orderId = orderSnapshot.key ?: "")) // FIXED
                    }
                }
                orderList = orders
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })
    }


    if (showDialog && orderToCancel != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Cancel Order") },
            text = { Text("Are you sure you want to cancel this order?") },
            confirmButton = {
                TextButton(onClick = {
                    orderToCancel?.let { order ->
                        if (order.orderId!!.isNotEmpty()) {
                            order.orderId?.let { database.child(it).removeValue() } // DELETE ORDER
                        }
                    }
                    showDialog = false
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("No")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "All Orders", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(orderList) { order ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Item: ${order.itemName}")
                        Text(text = "Quantity: ${order.quantity}")
                        Text(text = "Status: ${order.status}")

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                orderToCancel = order
                                showDialog = true // Show confirmation dialog
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Cancel Order")
                        }
                    }
                }
            }
        }
    }
}
