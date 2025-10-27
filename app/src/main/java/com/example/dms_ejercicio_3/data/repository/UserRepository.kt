package com.example.dms_ejercicio_3.data.repository

import com.example.dms_ejercicio_3.data.local.dao.UserDao
import com.example.dms_ejercicio_3.data.local.entities.UserEntity
import com.example.dms_ejercicio_3.domain.models.User
import com.example.dms_ejercicio_3.utils.toUser
import com.example.dms_ejercicio_3.utils.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(private val userDao: UserDao) {
    fun getUserByIdFlow(userId: String): Flow<User?> {
        return userDao.getUserById(userId).map { it?.toUser() }
    }

    fun getUserByEmailFlow(email: String): Flow<User?> {
        return userDao.getUserByEmail(email).map { it?.toUser() }
    }

    suspend fun insertUser(user: User) {
        userDao.insertUser(user.toEntity())
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user.toEntity())
    }

    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user.toEntity())
    }

    suspend fun clearUsers() {
        userDao.clearUsers()
    }
}

