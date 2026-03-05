package com.hotelmanagement.app  // <- match your package name here

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

// Data class for sending user info
data class User(
    val name: String,
    val email: String,
    val password: String,
    val role: String? = "receptionist"
)

// Data class for login response
data class LoginResponse(
    val token: String,
    val role: String
)

interface ApiService {

    @POST("auth/register")       // Node.js endpoint for registration
    fun registerUser(@Body user: User): Call<User>

    @POST("auth/login")          // Node.js endpoint for login
    fun loginUser(@Body user: User): Call<LoginResponse>
}