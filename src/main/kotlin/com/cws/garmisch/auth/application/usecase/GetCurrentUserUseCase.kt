package com.cws.garmisch.auth.application.usecase

import com.cws.garmisch.auth.domain.entity.User
import com.cws.garmisch.auth.domain.repository.UserRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class GetCurrentUserUseCase(
    private val userRepository: UserRepository
) {

    /**
     * Retrieves the current authenticated user by ID
     * @param userId The user's database ID from JWT
     * @return User entity
     * @throws UserNotFoundException if user not found
     */
    fun execute(userId: UUID): User {
        return userRepository.findById(userId)
            .orElseThrow { UserNotFoundException("User not found with id: $userId") }
    }
}

class UserNotFoundException(message: String) : RuntimeException(message)

