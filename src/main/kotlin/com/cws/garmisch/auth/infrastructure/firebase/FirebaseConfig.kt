package com.cws.garmisch.auth.infrastructure.firebase

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.io.FileInputStream

@Configuration
class FirebaseConfig {

    private val logger = LoggerFactory.getLogger(FirebaseConfig::class.java)

    @Value("\${firebase.service-account-path}")
    private lateinit var serviceAccountPath: String

    @Bean
    fun initializeFirebase(): FirebaseApp {
        return try {
            val options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(FileInputStream(serviceAccountPath)))
                .build()

            val app = FirebaseApp.initializeApp(options)
            logger.info("Firebase initialized successfully")
            app
        } catch (e: Exception) {
            logger.error("Failed to initialize Firebase: ${e.message}", e)
            throw IllegalStateException("Firebase initialization failed", e)
        }
    }
}

