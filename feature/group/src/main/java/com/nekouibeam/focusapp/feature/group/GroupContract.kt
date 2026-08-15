package com.nekouibeam.focusapp.feature.group

import com.nekouibeam.focusapp.core.model.LocalAccount
import com.nekouibeam.focusapp.core.model.Relationship
import com.nekouibeam.focusapp.core.model.RelationshipType

/**
 * 群組（本機模擬邀請制）。對應群組 Figma：帳號 ID + 寶貝/朋友身分 + 通知紀錄。
 */
sealed interface GroupUiState {
    data object Loading : GroupUiState

    data class Content(
        val myAccountId: String,
        val myName: String,
        val myChildren: List<Relationship> = emptyList(),   // 我的寶貝
        val myParents: List<Relationship> = emptyList(),    // 我的家長
        val myFriends: List<Relationship> = emptyList(),    // 我的朋友
        val incomingRequests: List<Relationship> = emptyList(),
        val history: List<Relationship> = emptyList(),      // 收藏夾：已回應的關係紀錄
        val addDialog: AddRelationshipDialogState? = null,
        val allLocalAccounts: List<LocalAccount> = emptyList() // 測試工具用
    ) : GroupUiState
}

data class AddRelationshipDialogState(
    val accountIdInput: String = "",
    val type: RelationshipType = RelationshipType.CHILD,
    val isSending: Boolean = false
)

sealed interface GroupUiEvent {
    data object ShowAddDialog : GroupUiEvent
    data object DismissAddDialog : GroupUiEvent
    data class AccountIdInputChanged(val value: String) : GroupUiEvent
    data class TypeChanged(val type: RelationshipType) : GroupUiEvent
    data object SendInvite : GroupUiEvent
    data class Respond(val relationshipId: String, val accept: Boolean) : GroupUiEvent

    // 測試工具用
    data class SwitchAccount(val accountId: String) : GroupUiEvent
    data class CreateTestAccount(val name: String) : GroupUiEvent
    data class ShowMessage(val message: String) : GroupUiEvent
}

sealed interface GroupEffect {
    data class ShowMessage(val text: String) : GroupEffect
}
