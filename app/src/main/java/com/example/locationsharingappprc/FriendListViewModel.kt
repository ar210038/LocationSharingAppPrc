package com.example.locationsharingappprc

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class FriendListViewModel(private val repo: UserRepository) : ViewModel() {
    private val _userList = MutableLiveData<List<AppUser>>()
    val usersList: LiveData<List<AppUser>> get() = _userList

    fun fetchUsers() {
        repo.getAllUsers { list ->
            _userList.postValue(list)
        }
    }

    fun logout() {
        repo.logout()
    }
}