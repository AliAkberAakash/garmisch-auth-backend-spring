package com.cws.garmisch.auth.infrastructure.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*
import javax.crypto.SecretKey

@Service
class JwtTokenService {

    private val logger = LoggerFactory.getLogger(JwtTokenService::class.java)

    @Value("\${jwt.secret}")
    private lateinit var jwtSecret: String

    @Value("\${jwt.expiration-days}")
    private var expirationDays: Long = 7

    private val secretKey: SecretKey by lazy {
        Keys.hmacShaKeyFor(jwtSecret.toByteArray())
    }

    /**
     * Generates a JWT token for the authenticated user
     * @param userId The user's database ID (UUID)
     * @param email The user's email
     * @return JWT token string
     */
    fun generateToken(userId: UUID, email: String): String {
        val now = Instant.now()
        val expirationDate = Date.from(now.plus(expirationDays, ChronoUnit.DAYS))

        val token = Jwts.builder()
            .subject(userId.toString())
            .claim("email", email)
            .issuedAt(Date.from(now))
            .expiration(expirationDate)
            .signWith(secretKey)
            .compact()

        logger.debug("Generated JWT token for user: {}", userId)
        return token
    }

    /**
     * Validates a JWT token and returns the claims
     * @param token The JWT token to validate
     * @return Claims if valid, null if invalid
     */
    fun validateToken(token: String): Claims? {
        return try {
            val claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .payload

            logger.debug("Successfully validated JWT token for user: ${claims.subject}")
            claims
        } catch (e: Exception) {
            logger.error("JWT validation failed: ${e.message}")
            null
        }
    }

    /**
     * Extracts user ID from JWT token
     */
    fun getUserIdFromToken(token: String): UUID? {
        return try {
            validateToken(token)?.subject?.let { UUID.fromString(it) }
        } catch (e: IllegalArgumentException) {
            logger.error("Invalid UUID in token: ${e.message}")
            null
        }
    }

    /**
     * Checks if token is expired
     */
    fun isTokenExpired(token: String): Boolean {
        val claims = validateToken(token) ?: return true
        return claims.expiration.before(Date())
    }
}

