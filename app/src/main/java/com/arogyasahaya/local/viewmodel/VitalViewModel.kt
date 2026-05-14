package com.arogyasahaya.local.viewmodel

import androidx.lifecycle.*
import com.arogyasahaya.local.database.VitalLogEntity
import com.arogyasahaya.local.repository.VitalRepository
import kotlinx.coroutines.launch

class VitalViewModel(private val repository: VitalRepository) : ViewModel() {

    val allVitalLogs: LiveData<List<VitalLogEntity>> = repository.allVitalLogs.asLiveData()

    fun insert(vitalLog: VitalLogEntity) = viewModelScope.launch {
        repository.insert(vitalLog)
    }

    fun delete(vitalLog: VitalLogEntity) = viewModelScope.launch {
        repository.delete(vitalLog)
    }
}

class VitalViewModelFactory(private val repository: VitalRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VitalViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VitalViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
