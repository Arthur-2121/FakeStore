package com.fakestore.domain

import com.fakestore.domain.model.Profile

interface ProfileRepository {
    fun load(): Profile
    suspend fun save(profile: Profile)
    suspend fun copyAvatar(uri: String): String
    fun createCameraFile(): String
    suspend fun downloadResume(url: String): String
}
