package com.cws.garmisch.auth.infrastructure.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseToken
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class FirebaseAuthService {

    private val logger = LoggerFactory.getLogger(FirebaseAuthService::class.java)

    /**
     * Verifies a Firebase ID token and returns the decoded token
     * @param idToken The Firebase ID token to verify
     * @return FirebaseToken containing user claims
     * @throws FirebaseAuthException if token is invalid
     */
    fun verifyToken(idToken: String): FirebaseToken {
        return try {
            val decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken)
            logger.debug("Successfully verified Firebase token for user: ${decodedToken.uid}")
            decodedToken
        } catch (e: FirebaseAuthException) {
            logger.error("Firebase token verification failed: ${e.message}")
            throw InvalidFirebaseTokenException("Invalid Firebase token: ${e.message}")
        } catch (e: Exception) {
            logger.error("Unexpected error during token verification: ${e.message}", e)
            throw InvalidFirebaseTokenException("Token verification failed")
        }
    }

    /**
     * Extracts user information from Firebase token
     */
    data class FirebaseUserInfo(
        val uid: String,
        val email: String?,
        val name: String?,
        val emailVerified: Boolean
    )

    fun extractUserInfo(token: FirebaseToken): FirebaseUserInfo {
        return FirebaseUserInfo(
            uid = token.uid,
            email = token.email,
            name = token.name,
            emailVerified = token.isEmailVerified
        )
    }
}

class InvalidFirebaseTokenException(message: String) : RuntimeException(message)

