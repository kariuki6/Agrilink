package com.example.agrilink.ui.theme.screens.orders

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.agrilink.data.OrderViewModel
import com.example.agrilink.models.Order

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyOrdersScreen(
    navController: NavController,
    viewModel: OrderViewModel = viewModel()
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var selectedOrderId by remember { mutableStateOf<String?>(null) }
    val orders by remember { derivedStateOf { viewModel.orders } }

    LaunchedEffect(Unit) {
        viewModel.fetchOrders()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Orders", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.mediumTopAppBarColors(containerColor = Color(0xFF4CAF50))
            )
        },
        containerColor = Color(0xFFF1F5F9)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // Orders list
            if (orders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No orders yet.",
                        style = MaterialTheme.typography.bodyLarge.copy(color = Color.Gray)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 180.dp), // leave space for the bottom form
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(orders, key = { it.orderId ?: "" }) { order ->
                        OrderItem(order = order) { orderId ->
                            selectedOrderId = orderId
                            showDialog = true
                        }
                    }
                }
            }

            // Bottom-fixed PlaceOrderForm
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                PlaceOrderForm(context = context, viewModel = viewModel)
            }

            // Cancel order dialog
            if (showDialog && selectedOrderId != null) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text("Cancel Order", fontWeight = FontWeight.Bold) },
                    text = { Text("Are you sure you want to cancel this order?") },
                    confirmButton = {
                        TextButton(onClick = {
                            selectedOrderId?.let { viewModel.deleteOrder(context, it) }
                            showDialog = false
                        }) { Text("Yes, Cancel", color = Color.Red) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) { Text("No") }
                    },
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}

@Composable
fun OrderItem(order: Order, onCancelClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFB2FF59), Color(0xFF69F0AE))
                    )
                )
                .padding(16.dp)
        ) {
            Text("Order ID: ${order.orderId ?: "Unknown"}", fontWeight = FontWeight.SemiBold)
            Text("Item: ${order.itemName ?: "N/A"}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Quantity: ${order.quantity ?: 0}", fontWeight = FontWeight.Medium)
            Text("Status: ${order.status ?: "Pending"}", fontWeight = FontWeight.Medium, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { order.orderId?.let { onCancelClick(it) } },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Cancel Order", color = Color.White)
            }
        }
    }
}

@Composable
fun PlaceOrderForm(context: Context, viewModel: OrderViewModel) {
    var itemName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Place New Order", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        OutlinedTextField(
            value = itemName,
            onValueChange = { itemName = it },
            label = { Text("Item Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = quantity,
            onValueChange = { quantity = it },
            label = { Text("Quantity") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (itemName.isBlank() || quantity.isBlank()) {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val order = Order(
                    itemName = itemName,
                    quantity = quantity.toIntOrNull() ?: 0,
                    status = "Pending"
                )
                viewModel.placeOrder(context, order) {
                    itemName = ""
                    quantity = ""
                }
            },
            modifier = Modifier.align(Alignment.End),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
        ) {
            Text("Place Order", color = Color.White)
        }
    }
}
