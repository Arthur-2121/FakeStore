package com.fakestore.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.fakestore.profile.domain.ProfileRepository
import com.fakestore.profile.domain.model.Profile
import com.fakestore.profile.domain.model.ReminderTime
import com.fakestore.profile.reminder.ReminderScheduler

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val reminders: ReminderScheduler
) : ViewModel() {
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

    fun setClassTime(time: String) {
        _draft.value = _draft.value.copy(classTime = time)
        _error.value = null
    }

    fun canScheduleReminder(): Boolean = reminders.canSchedule()
    fun notificationsEnabled(): Boolean = reminders.notificationsEnabled()

    fun validateDraft(): Boolean {
        val value = _draft.value
        _error.value = when {
            !value.copy(resumeUrl = value.resumeUrl.trim()).isResumeUrlValid() ->
                "Введите ссылку HTTPS на PDF"
            ReminderTime.parse(value.classTime) == null -> "Введите время в формате HH:mm"
            ReminderTime.todayMillis(value.classTime) == null -> "Выберите время позже текущего на сегодня"
            else -> null
        }
        return _error.value == null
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
        if (!validateDraft()) return
        if (!canScheduleReminder() || !notificationsEnabled()) {
            _error.value = "Разрешите точные напоминания и уведомления"
            return
        }
        val time = ReminderTime.todayMillis(value.classTime) ?: return
        action {
            repository.save(value)
            _profile.value = value
            _draft.value = value
            try {
                reminders.schedule(time, value.fullName)
                _saved.value = true
            } catch (e: SecurityException) {
                _error.value = "Не удалось поставить напоминание. Проверьте разрешения."
            }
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
