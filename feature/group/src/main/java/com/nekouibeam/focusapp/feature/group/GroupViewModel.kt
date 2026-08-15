package com.nekouibeam.focusapp.feature.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nekouibeam.focusapp.core.data.repository.AccountRepository
import com.nekouibeam.focusapp.core.data.repository.RelationshipRepository
import com.nekouibeam.focusapp.core.data.repository.SessionRepository
import com.nekouibeam.focusapp.core.model.RelationshipStatus
import com.nekouibeam.focusapp.core.model.RelationshipType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val relationshipRepository: RelationshipRepository,
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val addDialog = MutableStateFlow<AddRelationshipDialogState?>(null)

    private val _effects = Channel<GroupEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val uiState: StateFlow<GroupUiState> = combine(
        sessionRepository.session,
        relationshipRepository.observeMyRelationships(),
        accountRepository.observeAccounts(),
        addDialog
    ) { session, relationships, accounts, dialog ->
        val me = session.userId
        GroupUiState.Content(
            myAccountId = me,
            myName = session.name ?: "",
            myChildren = relationships.filter {
                it.fromAccountId == me && it.type == RelationshipType.CHILD && it.status == RelationshipStatus.ACCEPTED
            },
            myParents = relationships.filter {
                it.toAccountId == me && it.type == RelationshipType.CHILD && it.status == RelationshipStatus.ACCEPTED
            },
            myFriends = relationships.filter {
                it.type == RelationshipType.FRIEND && it.status == RelationshipStatus.ACCEPTED &&
                    (it.fromAccountId == me || it.toAccountId == me)
            },
            incomingRequests = relationships.filter {
                it.toAccountId == me && it.status == RelationshipStatus.PENDING
            },
            history = relationships.filter { it.status != RelationshipStatus.PENDING },
            addDialog = dialog,
            allLocalAccounts = accounts
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GroupUiState.Loading)

    fun onEvent(event: GroupUiEvent) {
        when (event) {
            GroupUiEvent.ShowAddDialog -> addDialog.update { AddRelationshipDialogState() }
            GroupUiEvent.DismissAddDialog -> addDialog.update { null }
            is GroupUiEvent.AccountIdInputChanged ->
                addDialog.update { it?.copy(accountIdInput = event.value) }
            is GroupUiEvent.TypeChanged ->
                addDialog.update { it?.copy(type = event.type) }
            GroupUiEvent.SendInvite -> sendInvite()
            is GroupUiEvent.Respond -> respond(event.relationshipId, event.accept)
            is GroupUiEvent.SwitchAccount -> viewModelScope.launch {
                accountRepository.switchActive(event.accountId)
            }
            is GroupUiEvent.CreateTestAccount -> viewModelScope.launch {
                accountRepository.createAccount(event.name)
            }
            is GroupUiEvent.ShowMessage -> viewModelScope.launch {
                _effects.send(GroupEffect.ShowMessage(event.message))
            }
        }
    }

    private fun sendInvite() {
        val dialog = addDialog.value ?: return
        viewModelScope.launch {
            addDialog.update { it?.copy(isSending = true) }
            relationshipRepository.sendInvite(dialog.accountIdInput, dialog.type)
                .onSuccess {
                    addDialog.update { null }
                    _effects.send(GroupEffect.ShowMessage("邀請已送出，等待對方回應"))
                }
                .onFailure { sendError(it) }
            addDialog.update { it?.copy(isSending = false) }
        }
    }

    private fun respond(relationshipId: String, accept: Boolean) {
        viewModelScope.launch {
            val relationships = relationshipRepository.observeMyRelationships().first()
            val target = relationships.find { it.id == relationshipId }
            relationshipRepository.respond(relationshipId, accept)
                .onSuccess {
                    val roleWord = if (target?.type == RelationshipType.FRIEND) "朋友" else "寶貝"
                    val text = if (accept) {
                        "已成為 ${target?.fromAccountName} 的$roleWord！"
                    } else {
                        "${target?.fromAccountName} 哭哭，你拒絕了邀請"
                    }
                    _effects.send(GroupEffect.ShowMessage(text))
                }
                .onFailure { sendError(it) }
        }
    }

    private suspend fun sendError(throwable: Throwable) {
        _effects.send(GroupEffect.ShowMessage(throwable.message ?: "發生未知錯誤"))
    }
}
