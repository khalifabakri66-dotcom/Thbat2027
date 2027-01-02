package com.interlinksudan.thbat2027.ui.app

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.interlinksudan.thbat2027.data.app.AppStartupRepository

class AppStartupViewModel(private val repository: AppStartupRepository) : ViewModel() {
    fun isLocationProcessed() = repository.isLocationProcessed()
    fun markLocationProcessed() = repository.markLocationProcessed()
    fun hasLocationPrompted() = repository.hasLocationPrompted()
    fun markLocationPrompted() = repository.markLocationPrompted()
    fun hasNotificationPrompted() = repository.hasNotificationPrompted()
    fun markNotificationPrompted() = repository.markNotificationPrompted()
}

class AppStartupViewModelFactory(private val applicationContext: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(AppStartupViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return AppStartupViewModel(AppStartupRepository(applicationContext)) as T
    }
}
