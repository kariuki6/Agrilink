package com.example.agrilink.ui.theme.screens.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.agrilink.models.Profile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProfileViewModel : ViewModel() {
    private val db = FirebaseDatabase.getInstance().getReference("users")
    private val auth = FirebaseAuth.getInstance()

    private val _profile = MutableStateFlow(Profile())
    val profile: StateFlow<Profile> = _profile

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private var profileListener: ValueEventListener? = null

    init {
        listenToProfileChanges()
    }

    fun updateName(newName: String) {
        _profile.value = _profile.value.copy(name = newName)
    }

    fun updatePhone(newPhone: String) {
        _profile.value = _profile.value.copy(phone = newPhone)
    }

    fun updateLocation(newLocation: String) {
        _profile.value = _profile.value.copy(location = newLocation)
    }

    fun updateSpecialty(newSpecialty: String) {
        _profile.value = _profile.value.copy(specialty = newSpecialty)
    }

    fun saveProfile(
        onNavigate: (String) -> Unit,
        onFailure: (Exception?) -> Unit = {}
    ) {
        val userId = auth.currentUser?.uid ?: return
        val updatedProfile = _profile.value

        db.child(userId).child("profile").setValue(updatedProfile)
            .addOnSuccessListener {
                db.child(userId).child("role").get()
                    .addOnSuccessListener { snapshot ->
                        val role = snapshot.getValue(String::class.java) ?: "buyer"
                        onNavigate(role)
                    }
                    .addOnFailureListener { e -> onFailure(e) }
            }
            .addOnFailureListener { e -> onFailure(e) }
    }

    private fun listenToProfileChanges() {
        val userId = auth.currentUser?.uid ?: return
        profileListener?.let { db.child(userId).removeEventListener(it) }

        profileListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val profileSnapshot = snapshot.child("profile")
                val loadedProfile = profileSnapshot.getValue(Profile::class.java)
                if (loadedProfile != null) {
                    _profile.value = loadedProfile
                } else {
                    val email = auth.currentUser?.email ?: ""
                    val defaultProfile = Profile(name = "", phone = "", email = email)
                    db.child(userId).child("profile").setValue(defaultProfile)
                    _profile.value = defaultProfile
                }
                _isLoading.value = false
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("ProfileViewModel", "Failed to load profile: ${error.message}")
                _isLoading.value = false
            }
        }
        db.child(userId).addValueEventListener(profileListener!!)
    }

    override fun onCleared() {
        super.onCleared()
        profileListener?.let { db.removeEventListener(it) }
    }
}
