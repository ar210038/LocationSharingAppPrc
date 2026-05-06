package com.example.locationsharingappprc

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MyProfileViewModel(private val repo: UserRepository) : ViewModel() {

    private val _user = MutableLiveData<AppUser?>()
    val user: LiveData<AppUser?> get() = _user

    val displayNameUpdateResult = MutableLiveData<Boolean>()

    fun loadUser(userId: String) {
        repo.getUserById(userId) { _user.postValue(it) }
    }

    fun updateDisplayName(userId: String, displayName: String) {
        repo.updateDisplayName(userId, displayName) { success ->
            displayNameUpdateResult.postValue(success)
        }
    }

    fun shareLocation(userId: String, lat: Double, lng: Double) {
        repo.updateLocation(userId, lat, lng)
    }
}