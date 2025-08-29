package com.example.agrilink.ui.theme.screens.orders.placeOrderForm

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.agrilink.data.OrderViewModel
import com.example.agrilink.models.Order
import java.util.UUID

@Composable
fun PlaceOrderSection(
    viewModel: OrderViewModel,
    context: Context = LocalContext.current
) {
    // State to control visibility of the form
    var showForm by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {

        // Button to show/hide the form
        Button(
            onClick = { showForm = !showForm },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (showForm) "Cancel" else "Place New Order")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Show the form only if user wants to place an order
        if (showForm) {
            var itemName by remember { mutableStateOf("") }
            var quantity by remember { mutableStateOf("") }

            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Item Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Quantity") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (itemName.isNotBlank() && quantity.isNotBlank() && quantity.toIntOrNull() != null && quantity.toInt() > 0) {
                        val order = Order(
                            orderId = UUID.randomUUID().toString(),
                            itemName = itemName,
                            quantity = quantity.toInt(),
                            status = "Pending"
                        )
                        viewModel.placeOrder(context, order)
                        itemName = ""
                        quantity = ""
                        showForm = false // hide form after placing order
                        Toast.makeText(context, "Order placed successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Please enter valid item and quantity", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Submit Order")
            }
        }
    }
}
