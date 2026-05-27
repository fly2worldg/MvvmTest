package org.fxd.mvvmtest.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.fxd.mvvmtest.data.UserRepository
import org.fxd.mvvmtest.data.model.User

// ===== UI 状态封装（关键！）=====
data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isEditingBio: Boolean = false,
    val bioInput: String = "",
    val saveSuccess: Boolean = false
)

class ProfileViewModel(
    private val userId: String,
    private val repository: UserRepository = UserRepository()
) : ViewModel() {

    // 私有可变状态
    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))

    // 对外暴露的只读状态（Compose 订阅这个）
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUser()
    }

    // ===== 业务逻辑方法 =====

    fun loadUser() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val user = repository.fetchUser(userId)
                _uiState.update {
                    it.copy(
                        user = user,
                        isLoading = false,
                        bioInput = user.bio
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "加载失败: ${e.message}"
                    )
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                val user = repository.fetchUser(userId)
                _uiState.update {
                    it.copy(
                        user = user,
                        isRefreshing = false,
                        bioInput = user.bio
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        errorMessage = "刷新失败"
                    )
                }
            }
        }
    }

    fun onBioInputChange(newBio: String) {
        _uiState.update { it.copy(bioInput = newBio) }
    }

    fun toggleEditMode() {
        _uiState.update { current ->
            val userBio = current.user?.bio ?: ""
            current.copy(
                isEditingBio = !current.isEditingBio,
                bioInput = if (current.isEditingBio) userBio else current.bioInput,
                saveSuccess = false
            )
        }
    }

    fun saveBio() {
        val currentBio = _uiState.value.bioInput
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val success = repository.updateBio(userId, currentBio)

            _uiState.update { current ->
                if (success) {
                    current.copy(
                        user = current.user?.copy(bio = currentBio),
                        isLoading = false,
                        isEditingBio = false,
                        saveSuccess = true
                    )
                } else {
                    current.copy(
                        isLoading = false,
                        errorMessage = "保存失败"
                    )
                }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dismissSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }
}