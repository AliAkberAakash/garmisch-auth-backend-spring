package com.cws.garmisch.auth.presentation.controller

import com.cws.garmisch.auth.application.usecase.FirebaseLoginUseCase
import com.cws.garmisch.auth.application.usecase.GetCurrentUserUseCase
import com.cws.garmisch.auth.presentation.dto.AuthResponse
import com.cws.garmisch.auth.presentation.dto.FirebaseLoginRequest
import com.cws.garmisch.auth.presentation.dto.UserResponse
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val firebaseLoginUseCase: FirebaseLoginUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) {

    private val logger = LoggerFactory.getLogger(AuthController::class.java)

    /**
     * Authenticate user with Firebase token
     * @param request Contains Firebase ID token
     * @return JWT token and user information
     */
    @PostMapping("/firebase-login")
    fun firebaseLogin(@Valid @RequestBody request: FirebaseLoginRequest): ResponseEntity<AuthResponse> {
        logger.info("Firebase login attempt")

        val result = firebaseLoginUseCase.execute(request.firebaseToken)

        val response = AuthResponse(
            token = result.token,
            user = UserResponse(
                id = result.user.id,
                email = result.user.email,
                name = result.user.name,
                firebaseUid = result.user.firebaseUid
            )
        )

        return ResponseEntity.ok(response)
    }

    /**
     * Get current authenticated user information
     * @param authentication Spring Security authentication object
     * @return Current user information
     */
    @GetMapping("/me")
    fun getCurrentUser(authentication: Authentication): ResponseEntity<UserResponse> {
        val userId = authentication.principal as UUID
        logger.debug("Get current user request for userId: $userId")

        val user = getCurrentUserUseCase.execute(userId)

        val response = UserResponse(
            id = user.id!!,
            email = user.email,
            name = user.name,
            firebaseUid = user.firebaseUid
        )

        return ResponseEntity.ok(response)
    }
}

