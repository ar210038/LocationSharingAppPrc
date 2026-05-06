package com.example.locationsharingappprc

data class AppUser(
    val userId: String = "",
    val userEmail: String = "",
    val displayName: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    constructor() : this("", "", null, null, null)
}
