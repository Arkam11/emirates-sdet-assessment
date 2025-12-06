package com.assessment.login

import kotlinx.coroutines.delay

/**
 * Simple AuthRepository stub: simulates network login and offline handling
 */
class AuthRepository {

    private val validUser = "user"
    private val validPass = "pass"
    private var tokenStorage: String? = null

    suspend fun login(username: String, password: String, isOffline: Boolean): Result<String> {
        if (isOffline) {
            return Result.failure(Exception("No network"))
        }
        delay(200) // simulate network
        return if (username == validUser && password == validPass) {
            val token = "TOKEN12345"
            tokenStorage = token
            Result.success(token)
        } else {
            Result.failure(Exception("Invalid credentials"))
        }
    }

    fun getSavedToken(): String? = tokenStorage
}
