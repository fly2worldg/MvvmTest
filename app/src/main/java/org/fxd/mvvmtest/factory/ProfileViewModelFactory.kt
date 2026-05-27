package org.fxd.mvvmtest.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.fxd.mvvmtest.ui.profile.ProfileViewModel

class ProfileViewModelFactory(
    private val userId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}