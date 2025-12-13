package org.group1.transport.ui.screen.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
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
            if (q.isEmpty()) all else all.filter { it.username.lowercase().contains(q) }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            SessionManager.loggedInUserId.collect { id ->
                if (id == null) {
                    _ui.value = _ui.value.copy(isAdmin = false)
                } else {
                    val me = userDao.select(id).first()
                    _ui.value = _ui.value.copy(isAdmin = (me.role == Role.ADMINISTRATOR))
                }
            }
        }
    }

    fun showMessage(msg: String?) { _ui.value = _ui.value.copy(message = msg) }
    fun onQueryChange(newQuery: String) { _ui.value = _ui.value.copy(query = newQuery) }
    fun onUserSelected(user: UserEntity) { _ui.value = _ui.value.copy(selectedUser = user, message = null) }
    fun closeDialog() { _ui.value = _ui.value.copy(selectedUser = null, message = null, deleteConfirmTarget = null, blockConfirmTarget = null) }

    private suspend fun isSelf(target: UserEntity): Boolean {
        val id = SessionManager.loggedInUserId.first()
        return id != null && id == target.id
    }

    // Remove
    fun requestDelete(user: UserEntity) {
        viewModelScope.launch {
            if (!ui.value.isAdmin) { showMessage("You do not have permission."); return@launch }
            if (user.role == Role.ADMINISTRATOR) { showMessage("Cannot remove an administrator."); return@launch }
            if (isSelf(user)) { showMessage("You cannot delete your own account."); return@launch }
            _ui.value = _ui.value.copy(deleteConfirmTarget = user)
        }
    }
    fun confirmDelete() {
        val target = ui.value.deleteConfirmTarget ?: return
        viewModelScope.launch {
            try {
                userDao.delete(target)
                showMessage("User deleted.")
                _ui.value = _ui.value.copy(deleteConfirmTarget = null, selectedUser = null)
            } catch (e: Exception) {
                showMessage("Failed to delete user.")
                _ui.value = _ui.value.copy(deleteConfirmTarget = null)
            }
        }
    }
    fun cancelDelete() { _ui.value = _ui.value.copy(deleteConfirmTarget = null) }

    // Block / Unblock
    fun requestBlockToggle(user: UserEntity) {
        viewModelScope.launch {
            if (!ui.value.isAdmin) { showMessage("You do not have permission."); return@launch }
            if (user.role == Role.ADMINISTRATOR) { showMessage("Cannot block an administrator."); return@launch }
            if (isSelf(user)) { showMessage("You cannot block yourself."); return@launch }
            _ui.value = _ui.value.copy(blockConfirmTarget = user)
        }
    }
    fun confirmBlockToggle() {
        val target = ui.value.blockConfirmTarget ?: return
        viewModelScope.launch {
            val updated = target.copy(isBlocked = !target.isBlocked)
            val ok = userDao.update(updated) > 0
            showMessage(
                if (ok) {
                    if (updated.isBlocked) "User blocked." else "User unblocked."
                } else "Failed to update user."
            )
            _ui.value = _ui.value.copy(blockConfirmTarget = null)
            // Do NOT set selectedUser here; leave dialog closed
        }
    }
    fun cancelBlockToggle() { _ui.value = _ui.value.copy(blockConfirmTarget = null) }

    // Role change
    fun changeRole(user: UserEntity, role: Role) {
        viewModelScope.launch {
            if (!ui.value.isAdmin) {
                showMessage("You do not have permission.")
                return@launch
            }
            val updated = user.copy(role = role)
            val ok = userDao.update(updated) > 0
            if (!ok) {
                showMessage("Failed to change role.")
            }
            // Do NOT set selectedUser; list will reflect the change via Flow
        }
    }
}