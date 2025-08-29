package com.example.agrilink.ui.theme.screens.orders

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.agrilink.data.OrderViewModel
import com.example.agrilink.models.Order


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceOrderScreen(
    navController: NavHostController,
    orderViewModel: OrderViewModel = viewModel()
) {
    val context = LocalContext.current



    var showDialog by remember { mutableStateOf(false) }
    var selectedOrderId by remember { mutableStateOf<String?>(null) }
    var actionType by remember { mutableStateOf("") } // "Cancel" or "Delete"

    Scaffold(
        topBar = { TopAppBar(title = { Text("My Orders") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            // Place order form
            PlaceOrderForm(viewModel = orderViewModel, context = context)

            Spacer(modifier = Modifier.height(16.dp))

            val orders by remember { derivedStateOf { orderViewModel.orders } }

            if (orders.isEmpty()) {
                Text("No orders found", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    items(orders, key = { it.orderId ?: "" }) { order ->
                        OrderItem(
                            order = order,
                            onActionClick = { id, type ->
                                selectedOrderId = id
                                actionType = type
                                showDialog = true
                            }
                        )
                    }
                }
            }

            // Confirmation Dialog
            if (showDialog && selectedOrderId != null) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text("$actionType Order") },
                    text = { Text("Are you sure you want to $actionType this order?") },
                    confirmButton = {
                        TextButton(onClick = {
                            selectedOrderId?.let { id ->
                                if (actionType == "Cancel" || actionType == "Delete") {
                                    orderViewModel.deleteOrder(
                                        context = context,
                                        orderId = id
                                    )
                                }
                            }
                            showDialog = false
                        }) { Text("Yes") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) { Text("No") }


            }
                )
            }
        }
    }
}

@Composable
fun OrderItem(
    order: Order,
    onActionClick: (orderId: String, actionType: String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Item: ${order.itemName ?: "N/A"}", style = MaterialTheme.typography.bodyLarge)
            Text("Quantity: ${order.quantity ?: 0}", style = MaterialTheme.typography.bodyMedium)
            Text("Status: ${order.status ?: "Pending"}", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { order.orderId?.let { onActionClick(it, "Cancel") } }) {
                    Text("Cancel")
                }
                Button(onClick = { order.orderId?.let { onActionClick(it, "Delete") } }) {
                    Text("Delete")
                }
            }
        }
    }
}
