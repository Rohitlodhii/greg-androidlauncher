package com.example.mylauncher.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mylauncher.model.AppInfo
import com.example.mylauncher.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application.applicationContext)
    private val _apps = MutableLiveData<List<AppInfo>>()
    val apps: LiveData<List<AppInfo>> = _apps

    private var cachedApps: List<AppInfo> = emptyList()

    fun loadApps() {
        viewModelScope.launch {
            val installedApps = withContext(Dispatchers.IO) {
                repository.getInstalledApps()
            }
            cachedApps = installedApps
            _apps.postValue(installedApps)
        }
    }

    fun search(query: String) {
        val filteredApps = if (query.isBlank()) {
            cachedApps
        } else {
            cachedApps.filter { it.name.contains(query, ignoreCase = true) }
        }
        _apps.value = filteredApps
    }
}
