package com.cws.garmisch.auth.infrastructure.security

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import jakarta.annotation.PostConstruct

/**
 * Validates security configuration on application startup
 */
@Component
class SecurityConfigValidator {

    private val logger = LoggerFactory.getLogger(SecurityConfigValidator::class.java)

    @Value("\${jwt.secret}")
    private lateinit var jwtSecret: String

    @Value("\${firebase.service-account-path}")
    private lateinit var firebaseServiceAccountPath: String

    @PostConstruct
    fun validateConfiguration() {
        logger.info("Validating security configuration...")

        // Validate JWT secret strength
        if (jwtSecret.length < 32) {
            val error = "JWT_SECRET is too short! Must be at least 32 characters (256 bits). Current length: ${jwtSecret.length}"
            logger.error(error)
            throw IllegalStateException(error)
        }

        // Check for common weak secrets
        val weakSecrets = listOf(
            "your-secret-key-change-this-in-production-min-256-bits",
            "secret",
            "change-this",
            "your-super-secret-key-min-32-characters-long-for-256-bits",
            "REPLACE_WITH_OUTPUT_FROM_openssl_rand_base64_32"
        )

        if (weakSecrets.any { jwtSecret.contains(it, ignoreCase = true) }) {
            val error = "JWT_SECRET appears to be a default/example value. Please generate a secure random secret!"
            logger.error(error)
            throw IllegalStateException(error)
        }

        logger.info("✓ JWT secret validation passed")

        // Validate Firebase service account path
        if (firebaseServiceAccountPath.isBlank()) {
            logger.error("FIREBASE_SERVICE_ACCOUNT_PATH is not set!")
            throw IllegalStateException("FIREBASE_SERVICE_ACCOUNT_PATH must be configured")
        }

        logger.info("✓ Firebase configuration validation passed")
        logger.info("Security configuration validation completed successfully")
    }
}

