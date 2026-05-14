package com.arogyasahaya.local.repository

import com.arogyasahaya.local.database.UserDao
import com.arogyasahaya.local.database.UserProfileEntity
import kotlinx.coroutines.flow.Flow

class ProfileRepository(private val userDao: UserDao) {
    fun getUserProfile(email: String): Flow<UserProfileEntity?> = userDao.getUserProfile(email)

    suspend fun insert(profile: UserProfileEntity) {
        userDao.insertProfile(profile)
    }

    suspend fun delete(profile: UserProfileEntity) {
        userDao.deleteProfile(profile)
    }
}
