package com.cws.garmisch.auth.presentation.dto

import jakarta.validation.constraints.NotBlank
import java.util.UUID

data class FirebaseLoginRequest(
    @field:NotBlank(message = "Firebase token is required")
    val firebaseToken: String
)

data class AuthResponse(
    val token: String,
    val user: UserResponse
)

data class UserResponse(
    val id: UUID,
    val email: String,
    val name: String,
    val firebaseUid: String?
)

data class ErrorResponse(
    val error: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

