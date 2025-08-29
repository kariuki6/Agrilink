package com.example.agrilink.data

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.agrilink.models.Famers
import com.google.firebase.database.*

class FarmersViewModel : ViewModel() {

    private val db: DatabaseReference = FirebaseDatabase
        .getInstance("https://agrilink-4dbaf-default-rtdb.firebaseio.com/")
        .getReference("farmers")

    private val _farmers = mutableStateListOf<Famers>()
    val farmers: List<Famers> get() = _farmers

    fun fetchFarmers() {
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _farmers.clear()
                for (farmerSnapshot in snapshot.children) {
                    val farmer = farmerSnapshot.getValue(Famers::class.java)
                    if (farmer != null) _farmers.add(farmer)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}

