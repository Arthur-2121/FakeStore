package ru.urfu.fakestore.domain.model

import java.net.URI

data class Profile(
    val fullName: String = "",
    val avatarUri: String = "",
    val resumeUrl: String = ""
) {
    fun isResumeUrlValid(): Boolean {
        if (resumeUrl.isBlank()) return true
        return try {
            val uri = URI(resumeUrl.trim())
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        } catch (e: Exception) {
            false
        }
    }
}
