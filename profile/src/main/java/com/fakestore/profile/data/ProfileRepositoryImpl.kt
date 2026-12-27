package com.fakestore.profile.data

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.fakestore.profile.domain.ProfileRepository
import com.fakestore.profile.domain.model.Profile
import java.io.File
import java.io.IOException

class ProfileRepositoryImpl(private val context: Context) : ProfileRepository {
    private val preferences = context.getSharedPreferences("profile", Context.MODE_PRIVATE)
    private val downloader = ResumeDownloader()
    private val avatarDir = File(context.filesDir, "avatars")

    override fun load() = Profile(
        fullName = preferences.getString("fullName", "") ?: "",
        avatarUri = preferences.getString("avatarUri", "") ?: "",
        resumeUrl = preferences.getString("resumeUrl", "") ?: "",
        classTime = preferences.getString("classTime", "") ?: ""
    )

    override suspend fun save(profile: Profile) = withContext(Dispatchers.IO) {
        val saved = preferences.edit()
            .putString("fullName", profile.fullName)
            .putString("avatarUri", profile.avatarUri)
            .putString("resumeUrl", profile.resumeUrl)
            .putString("classTime", profile.classTime)
            .commit()
        if (!saved) throw IOException("Не удалось сохранить профиль")
        // После сохранения оставляем только выбранную фотографию.
        avatarDir.listFiles()?.forEach { file ->
            if (fileUri(file) != profile.avatarUri) file.delete()
        }
        Unit
    }

    override suspend fun copyAvatar(uri: String): String = withContext(Dispatchers.IO) {
        val source = Uri.parse(uri)
        val type = context.contentResolver.getType(source)
        val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(type) ?: "jpg"
        avatarDir.mkdirs()
        val file = File.createTempFile("avatar_", ".$extension", avatarDir)
        try {
            val input = context.contentResolver.openInputStream(source)
                ?: throw IOException("Не удалось открыть фото")
            input.use { stream ->
                file.outputStream().use { stream.copyTo(it) }
            }
            fileUri(file)
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    }

    override fun createCameraFile(): String {
        avatarDir.mkdirs()
        return fileUri(File.createTempFile("camera_", ".jpg", avatarDir))
    }

    override suspend fun downloadResume(url: String): String = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "resumes")
        dir.mkdirs()
        val file = File.createTempFile("resume_", ".pdf", dir)
        downloader.download(url, file)
        fileUri(file)
    }

    private fun fileUri(file: File): String =
        FileProvider.getUriForFile(context, "${context.packageName}.files", file).toString()
}
