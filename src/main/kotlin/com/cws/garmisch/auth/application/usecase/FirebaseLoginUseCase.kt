package com.cws.garmisch.auth.application.usecase

import com.cws.garmisch.auth.domain.entity.User
import com.cws.garmisch.auth.domain.repository.UserRepository
import com.cws.garmisch.auth.infrastructure.firebase.FirebaseAuthService
import com.cws.garmisch.auth.infrastructure.security.JwtTokenService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class FirebaseLoginUseCase(
    private val firebaseAuthService: FirebaseAuthService,
    private val userRepository: UserRepository,
    private val jwtTokenService: JwtTokenService
) {

    private val logger = LoggerFactory.getLogger(FirebaseLoginUseCase::class.java)

    /**
     * Authenticates user with Firebase token and returns JWT
     * Creates new user if doesn't exist, updates existing user
     */
    @Transactional
    fun execute(firebaseToken: String): AuthResult {
        // Verify Firebase token
        val decodedToken = firebaseAuthService.verifyToken(firebaseToken)
        val firebaseUserInfo = firebaseAuthService.extractUserInfo(decodedToken)

        // Validate required fields
        if (firebaseUserInfo.email == null) {
            throw IllegalArgumentException("Email is required from Firebase token")
        }

        if (!firebaseUserInfo.emailVerified) {
            throw IllegalArgumentException("Email must be verified")
        }

        // Find or create user
        val user = findOrCreateUser(firebaseUserInfo)

        // Generate JWT token
        val userId = user.id ?: throw IllegalStateException("User ID is null after save")
        val jwtToken = jwtTokenService.generateToken(userId, user.email)

        logger.info("Successfully authenticated user: ${user.email}")

        return AuthResult(
            token = jwtToken,
            user = UserInfo(
                id = userId,
                email = user.email,
                name = user.name,
                firebaseUid = user.firebaseUid
            )
        )
    }

    private fun findOrCreateUser(firebaseUserInfo: FirebaseAuthService.FirebaseUserInfo): User {
        val existingUser = userRepository.findByFirebaseUid(firebaseUserInfo.uid)

        return if (existingUser.isPresent) {
            // Update existing user
            val user = existingUser.get()
            if (user.email != firebaseUserInfo.email || user.name != firebaseUserInfo.name) {
                val updatedUser = user.copy(
                    email = firebaseUserInfo.email!!,
                    name = firebaseUserInfo.name ?: user.name
                )
                userRepository.save(updatedUser)
            } else {
                user
            }
        } else {
            // Create new user
            val newUser = User(
                firebaseUid = firebaseUserInfo.uid,
                email = firebaseUserInfo.email!!,
                name = firebaseUserInfo.name ?: firebaseUserInfo.email.substringBefore("@")
            )
            userRepository.save(newUser)
        }
    }

    data class AuthResult(
        val token: String,
        val user: UserInfo
    )

    data class UserInfo(
        val id: UUID,
        val email: String,
        val name: String,
        val firebaseUid: String?
    )
}

