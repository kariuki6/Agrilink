package com.example.agrilink.models



data class Profile(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val location: String = "",
    val specialty: String = "",
    val role: String = ""
)

data class Famers(
    var farmerId: String? = null,
    var name: String? = null,
    var location: String? = null,
    var phone: String? = null
)

