package com.example.scoa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.scoa.model.database.UserDao
import com.example.scoa.model.entity.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AccountViewModel: ViewModel() {

    // Stores user details in viewModel
    private val _userDetails = MutableStateFlow<UserEntity?>(null)
    val userDetails: StateFlow<UserEntity?> = _userDetails

    // Stores whether user is editing details or viewing account screen
    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing

    // Stores error message
    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    fun getUserDetails(userDao: UserDao) {
        var userDetails: UserEntity? = null
        viewModelScope.launch {
            val firebaseUser = FirebaseAuth.getInstance().currentUser ?: return@launch
            val uid = firebaseUser.uid
            _userDetails.value = userDao.getUserByUid(uid)
        }
    }

    // Toggles whether user is editing details
    fun toggleEdit() {
        _isEditing.value = !_isEditing.value
    }

    fun updateDeliveryAddress(userDao: UserDao, newAddress: String) {
        viewModelScope.launch {
            // Address validation
            if (newAddress.isEmpty()) {
                _error.value = "Address cannot be empty"
                return@launch
            } else if (newAddress.contains("[!\"#$%£×&'•()○●□■♤♡◇♧☆▪¤《》¡¿*₩°+¥-÷./:€;\\\\<=>?@\\[\\]^_`{|}~]".toRegex())) {
                _error.value = "Address cannot contain special characters other than a comma"
                return@launch
            } else _error.value = ""

            val firebaseUser = FirebaseAuth.getInstance().currentUser ?: return@launch
            val uid = firebaseUser.uid

            try {
                userDao.updateDeliveryAddress(uid, newAddress)

                // Refresh displayed customer details
                _userDetails.value = userDao.getUserByUid(uid)

                // Clear errors and exit editing only after successful update
                _error.value = ""
                _isEditing.value = false

            } catch (e: Exception) {
                _error.value = "Unable to update address. Please try again."
            }
        }
    }

    fun clearError() {
        _error.value = ""
    }
}