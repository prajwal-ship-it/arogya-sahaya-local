package com.arogyasahaya.local.viewmodel

import androidx.lifecycle.*
import com.arogyasahaya.local.database.HealthRecordEntity
import com.arogyasahaya.local.repository.HealthRepository
import kotlinx.coroutines.launch

class MainViewModel(private val repository: HealthRepository) : ViewModel() {
    val allRecords: LiveData<List<HealthRecordEntity>> = repository.allRecords.asLiveData()

    fun insert(record: HealthRecordEntity) = viewModelScope.launch {
        repository.insert(record)
    }
}

class MainViewModelFactory(private val repository: HealthRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
