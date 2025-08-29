package com.example.agrilink.ui.theme.screens.farmers

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.database.*

data class Farmer(
    val farmerId: String? = null,
    val name: String? = null,
    val location: String? = null,
    val phone: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmersListScreen(navController: NavController) {
    val context = LocalContext.current
    val farmers = remember { mutableStateListOf<Farmer>() }

    // Fetch farmers from Firebase
    LaunchedEffect(Unit) {
        val db = FirebaseDatabase
            .getInstance("https://agrilink-4dbaf-default-rtdb.firebaseio.com/")
            .getReference("farmers")

        db.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                farmers.clear()
                for (farmerSnap in snapshot.children) {
                    val farmer = farmerSnap.getValue(Farmer::class.java)
                    if (farmer != null) farmers.add(farmer)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Failed to load farmers", Toast.LENGTH_SHORT).show()
            }
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Browse Farmers") })
        }
    ) { paddingValues ->
        if (farmers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("No farmers available")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                items(farmers) { farmer ->
                    FarmerCard(farmer, context) {
                        // Navigate to the farmer's products
                        navController.navigate("farmerProducts/${farmer.farmerId}")
                    }
                }
            }
        }
    }
}

@Composable
fun FarmerCard(farmer: Farmer, context: Context, onViewProducts: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onViewProducts() },
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Name: ${farmer.name ?: "Unknown"}", style = MaterialTheme.typography.bodyLarge)
            Text("Location: ${farmer.location ?: "Not set"}")
            Text("Phone: ${farmer.phone ?: "Not available"}")
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onViewProducts) {
                Text("View Products")
            }
        }
    }
}
