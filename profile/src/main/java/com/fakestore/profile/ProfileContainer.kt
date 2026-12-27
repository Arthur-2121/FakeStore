package com.fakestore.profile

import android.content.Context
import com.fakestore.profile.data.ProfileRepositoryImpl
import com.fakestore.profile.reminder.ReminderScheduler
import com.fakestore.profile.ui.ProfileViewModel

class ProfileContainer(context: Context) {
    private val repository = ProfileRepositoryImpl(context.applicationContext)
    private val reminders = ReminderScheduler(context.applicationContext)

    fun createViewModel() = ProfileViewModel(repository, reminders)
}
