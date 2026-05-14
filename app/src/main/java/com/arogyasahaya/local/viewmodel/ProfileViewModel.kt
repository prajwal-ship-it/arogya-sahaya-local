package com.arogyasahaya.local.viewmodel

import androidx.lifecycle.*
import com.arogyasahaya.local.database.UserProfileEntity
import com.arogyasahaya.local.repository.ProfileRepository
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {
    
    private val _email = MutableLiveData<String>()
    val userProfile: LiveData<UserProfileEntity?> = _email.switchMap { email ->
        repository.getUserProfile(email).asLiveData()
    }

    fun loadProfile(email: String) {
        _email.value = email
    }

    fun saveProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            repository.insert(profile)
        }
    }
}

class ProfileViewModelFactory(private val repository: ProfileRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
