package ru.urfu.fakestore.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.urfu.fakestore.domain.ProfileRepository
import ru.urfu.fakestore.domain.model.Profile

class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {
    private val _profile = MutableStateFlow(repository.load())
    val profile = _profile.asStateFlow()

    private val _draft = MutableStateFlow(_profile.value)
    val draft = _draft.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _resume = MutableStateFlow<String?>(null)
    val resume = _resume.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved = _saved.asStateFlow()

    fun edit() {
        _draft.value = _profile.value
        _saved.value = false
        _error.value = null
    }

    fun setName(name: String) {
        _draft.value = _draft.value.copy(fullName = name)
    }

    fun setUrl(url: String) {
        _draft.value = _draft.value.copy(resumeUrl = url)
    }

    fun selectPhoto(uri: String) = action {
        val localUri = repository.copyAvatar(uri)
        _draft.value = _draft.value.copy(avatarUri = localUri)
    }

    fun cameraUri(): String? = try {
        repository.createCameraFile()
    } catch (e: Exception) {
        _error.value = "Не удалось создать файл для камеры"
        null
    }

    fun cameraResult(uri: String) {
        _draft.value = _draft.value.copy(avatarUri = uri)
    }

    fun save() {
        val value = _draft.value.copy(
            fullName = _draft.value.fullName.trim(),
            resumeUrl = _draft.value.resumeUrl.trim()
        )
        if (!value.isResumeUrlValid()) {
            _error.value = "Введите ссылку HTTPS на PDF"
            return
        }
        action {
            repository.save(value)
            _profile.value = value
            _draft.value = value
            _saved.value = true
        }
    }

    fun openResume() {
        val url = _profile.value.resumeUrl
        if (url.isBlank()) {
            _error.value = "Сначала укажите ссылку на резюме"
            return
        }
        action { _resume.value = repository.downloadResume(url) }
    }

    fun consumeResume() { _resume.value = null }
    fun consumeSaved() { _saved.value = false }
    fun clearError() { _error.value = null }
    fun showError(message: String) { _error.value = message }

    private fun action(block: suspend () -> Unit) {
        if (_busy.value) return
        _busy.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "Не удалось выполнить действие. Проверьте файл или подключение."
            } finally {
                _busy.value = false
            }
        }
    }
}
