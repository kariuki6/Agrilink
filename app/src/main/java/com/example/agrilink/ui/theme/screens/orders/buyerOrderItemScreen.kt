package com.example.agrilink.ui.theme.screens.orders



import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agrilink.models.Order

@Composable
fun BuyerOrderItem(
    order: Order,
    userRole: String,
    onCancel: (String) -> Unit = {},
    onDelete: (String) -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Item: ${order.itemName}")
            Text("Quantity: ${order.quantity}")
            Text("Status: ${order.status}")

            if (userRole == "buyer") {
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    TextButton(onClick = { order.orderId?.let(onCancel) }) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = { order.orderId?.let(onDelete) }) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}
