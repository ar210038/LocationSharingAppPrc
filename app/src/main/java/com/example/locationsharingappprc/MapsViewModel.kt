package com.example.locationsharingappprc

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration

class MapsViewModel(private val repo: UserRepository) : ViewModel() {

    private val _singleUser = MutableLiveData<AppUser?>()
    val singleUser: LiveData<AppUser?> get() = _singleUser

    private val _allUsers = MutableLiveData<List<AppUser>>()
    val allUsers: LiveData<List<AppUser>> get() = _allUsers

    private var singleUserListener: ListenerRegistration? = null
    private var allUsersListener: ListenerRegistration? = null

    fun loadSingleUser(userId: String) {
        singleUserListener?.remove()
        singleUserListener = repo.getUserLive(userId) { user ->
            _singleUser.postValue(user)
        }
    }

    fun loadAllUsers() {
        allUsersListener?.remove()
        allUsersListener = repo.getAllUsersLive { list ->
            _allUsers.postValue(list)
        }
    }

    override fun onCleared() {
        super.onCleared()
        singleUserListener?.remove()
        allUsersListener?.remove()
    }
}