package ru.urfu.fakestore.domain

import ru.urfu.fakestore.domain.model.Profile

interface ProfileRepository {
    fun load(): Profile
    suspend fun save(profile: Profile)
    suspend fun copyAvatar(uri: String): String
    fun createCameraFile(): String
    suspend fun downloadResume(url: String): String
}
