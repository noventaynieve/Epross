package com.epross.app.data.repository

import com.epross.app.data.local.UserDao
import com.epross.app.data.local.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    val loggedInUser: Flow<UserEntity?> = userDao.getLoggedInUser()

    suspend fun login(email: String, name: String = "Agrónomo Principal", role: String = "Epross Agrícola"): Boolean {
        if (email.isBlank()) return false
        userDao.logoutAll()
        val user = UserEntity(
            email = email.trim(),
            name = name,
            role = role,
            isLoggedIn = true,
            lastLoginTimestamp = System.currentTimeMillis()
        )
        userDao.insertUser(user)
        return true
    }

    suspend fun logout() {
        userDao.logoutAll()
    }
}
