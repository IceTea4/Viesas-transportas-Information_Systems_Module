package org.group1.transport.ui.screen.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.group1.transport.db.Role
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao
import org.group1.transport.db.UserEntity

data class UsersUiState(
    val isAdmin: Boolean = false,
    val query: String = "",
    val selectedUser: UserEntity? = null,
    val message: String? = null,
    val deleteConfirmTarget: UserEntity? = null,
    val blockConfirmTarget: UserEntity? = null
)

class UserAdminViewModel(
    private val userDao: UserDao
) : ViewModel() {

    private val _ui = MutableStateFlow(UsersUiState())
    val ui: StateFlow<UsersUiState> = _ui

    private val allUsersFlow = userDao.selectAll()

    val users: StateFlow<List<UserEntity>> =
        combine(allUsersFlow, _ui) { all, state ->
            val q = state.query.trim().lowercase()
            val filtered = if (q.isEmpty()) all else all.filter {
                it.username.lowercase().contains(q)
            }
            filtered
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            SessionManager.loggedInUserId.collect { id ->
                if (id == null) {
                    _ui.value = _ui.value.copy(isAdmin = false)
                } else {
                    val me = userDao.select(id).first() // suspends until value available
                    _ui.value = _ui.value.copy(isAdmin = (me.role == Role.ADMINISTRATOR))
                }
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _ui.value = _ui.value.copy(query = newQuery)
    }

    fun onUserSelected(user: UserEntity) {
        _ui.value = _ui.value.copy(selectedUser = user, message = null)
    }

    fun closeDialog() {
        _ui.value = _ui.value.copy(selectedUser = null, message = null, deleteConfirmTarget = null, blockConfirmTarget = null)
    }

    private suspend fun isSelf(target: UserEntity): Boolean {
        val id = SessionManager.loggedInUserId.first()
        return id != null && id == target.id
    }

    fun requestDelete(user: UserEntity) {
        if (!ui.value.isAdmin) {
            _ui.value = _ui.value.copy(message = "You do not have permission to perform this action.")
            return
        }
        _ui.value = _ui.value.copy(deleteConfirmTarget = user)
    }

    fun confirmDelete() {
        val target = ui.value.deleteConfirmTarget ?: return
        viewModelScope.launch {
            if (isSelf(target)) {
                _ui.value = _ui.value.copy(message = "You cannot delete your own account.", deleteConfirmTarget = null)
                return@launch
            }
            try {
                userDao.delete(target)
                _ui.value = _ui.value.copy(message = "User deleted.", deleteConfirmTarget = null, selectedUser = null)
            } catch (e: Exception) {
                _ui.value = _ui.value.copy(message = "Failed to delete user.", deleteConfirmTarget = null)
            }
        }
    }

    fun cancelDelete() {
        _ui.value = _ui.value.copy(deleteConfirmTarget = null)
    }

    fun requestBlockToggle(user: UserEntity) {
        if (!ui.value.isAdmin) {
            _ui.value = _ui.value.copy(message = "You do not have permission to perform this action.")
            return
        }
        _ui.value = _ui.value.copy(blockConfirmTarget = user)
    }

    fun confirmBlockToggle() {
        val target = ui.value.blockConfirmTarget ?: return
        viewModelScope.launch {
            val updated = target.copy(isBlocked = !target.isBlocked)
            val ok = userDao.update(updated) > 0
            _ui.value = _ui.value.copy(
                message = if (ok) {
                    if (updated.isBlocked) "User blocked." else "User unblocked."
                } else "Failed to update user.",
                blockConfirmTarget = null,
                selectedUser = updated
            )
        }
    }

    fun cancelBlockToggle() {
        _ui.value = _ui.value.copy(blockConfirmTarget = null)
    }

    fun changeRole(user: UserEntity, role: Role) {
        if (!ui.value.isAdmin) {
            _ui.value = _ui.value.copy(message = "You do not have permission to perform this action.")
            return
        }
        viewModelScope.launch {
            val updated = user.copy(role = role)
            val ok = userDao.update(updated) > 0
            _ui.value = _ui.value.copy(
                message = if (ok) "Role changed to ${role.name}." else "Failed to change role.",
                selectedUser = updated
            )
        }
    }
}