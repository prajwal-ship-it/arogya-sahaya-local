package com.arogyasahaya.local.viewmodel

import androidx.lifecycle.*
import com.arogyasahaya.local.database.MedicineEntity
import com.arogyasahaya.local.repository.MedicineRepository
import kotlinx.coroutines.launch

class MedicineViewModel(private val repository: MedicineRepository) : ViewModel() {

    val allMedicines: LiveData<List<MedicineEntity>> = repository.allMedicines.asLiveData()

    fun insert(medicine: MedicineEntity) = viewModelScope.launch {
        repository.insert(medicine)
    }

    fun delete(medicine: MedicineEntity) = viewModelScope.launch {
        repository.delete(medicine)
    }
}

class MedicineViewModelFactory(private val repository: MedicineRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedicineViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MedicineViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
