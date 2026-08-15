package com.nekouibeam.focusapp.feature.group

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nekouibeam.focusapp.core.model.LocalAccount
import com.nekouibeam.focusapp.core.model.Relationship
import com.nekouibeam.focusapp.core.model.RelationshipStatus
import com.nekouibeam.focusapp.core.model.RelationshipType
import com.nekouibeam.focusapp.core.ui.FocusCard
import com.nekouibeam.focusapp.core.ui.FocusPillShape
import com.nekouibeam.focusapp.core.ui.FocusPrimaryButton
import com.nekouibeam.focusapp.core.ui.FocusSecondaryButton
import com.nekouibeam.focusapp.core.ui.FocusShapes
import com.nekouibeam.focusapp.core.ui.MemberAvatar
import com.nekouibeam.focusapp.core.ui.RoleBadge
import com.nekouibeam.focusapp.core.ui.SectionHeader

/** 對外唯一入口（stateful）。 */
@Composable
fun GroupRoute(viewModel: GroupViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is GroupEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (uiState is GroupUiState.Content) {
                FocusPrimaryButton(
                    text = "＋ 邀請",
                    onClick = { viewModel.onEvent(GroupUiEvent.ShowAddDialog) },
                    height = 48.dp
                )
            }
        }
    ) { padding ->
        GroupScreen(uiState, viewModel::onEvent, Modifier.padding(padding))
    }
}

@Composable
fun GroupScreen(
    state: GroupUiState,
    onEvent: (GroupUiEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        GroupUiState.Loading -> Box(modifier.fillMaxSize()) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
        is GroupUiState.Content -> GroupContent(state, onEvent, modifier)
    }
}

@Composable
private fun GroupContent(
    state: GroupUiState.Content,
    onEvent: (GroupUiEvent) -> Unit,
    modifier: Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("群組", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                Text(
                    "我的帳號：${state.myAccountId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (state.incomingRequests.isNotEmpty()) {
            item { SectionHeader("新的邀請") }
            items(state.incomingRequests, key = { "incoming-${it.id}" }) { request ->
                IncomingRequestCard(request, onEvent)
            }
        }

        item { SectionHeader("我的寶貝") }
        if (state.myChildren.isEmpty()) {
            item {
                Text(
                    "還沒有寶貝，點右下角「＋邀請」加一個吧！",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(state.myChildren, key = { "child-${it.id}" }) { rel ->
            MemberRow(name = rel.toAccountName, accountId = rel.toAccountId, isParent = false)
        }

        if (state.myParents.isNotEmpty()) {
            item { SectionHeader("我的家長") }
            items(state.myParents, key = { "parent-${it.id}" }) { rel ->
                MemberRow(name = rel.fromAccountName, accountId = rel.fromAccountId, isParent = true)
            }
        }

        item { SectionHeader("我的朋友") }
        if (state.myFriends.isEmpty()) {
            item {
                Text(
                    "還沒有朋友",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(state.myFriends, key = { "friend-${it.id}" }) { rel ->
            val otherIsFrom = rel.fromAccountId == state.myAccountId
            MemberRow(
                name = if (otherIsFrom) rel.toAccountName else rel.fromAccountName,
                accountId = if (otherIsFrom) rel.toAccountId else rel.fromAccountId,
                isParent = false
            )
        }

        if (state.history.isNotEmpty()) {
            item { SectionHeader("通知紀錄") }
            items(state.history, key = { "history-${it.id}" }) { rel ->
                HistoryRow(rel, state.myAccountId)
            }
        }

        item { Spacer(Modifier.height(32.dp)) }
        item { TestingToolsSection(state.allLocalAccounts, state.myAccountId, onEvent) }
    }

    state.addDialog?.let { dialog -> AddRelationshipDialog(dialog, onEvent) }
}

@Composable
private fun TestingToolsSection(
    accounts: List<LocalAccount>,
    currentId: String,
    onEvent: (GroupUiEvent) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = FocusShapes.medium
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("🛠️ 開發者測試工具", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Text("快速切換身分：", style = MaterialTheme.typography.bodySmall)
            Column {
                accounts.forEachIndexed { index, acc ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "帳號 ${index + 1} (${acc.accountId})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (acc.accountId == currentId) MaterialTheme.colorScheme.primary else Color.Unspecified
                        )
                        Row {
                            TextButton(onClick = {
                                clipboardManager.setText(AnnotatedString(acc.accountId))
                                onEvent(GroupUiEvent.ShowMessage("已複製 ID: ${acc.accountId}"))
                            }) {
                                Text("複製ID")
                            }
                            if (acc.accountId != currentId) {
                                TextButton(onClick = { onEvent(GroupUiEvent.SwitchAccount(acc.accountId)) }) {
                                Text("切換")
                                }
                            } else {
                                Text("（目前）", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 14.dp, end = 12.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            FocusSecondaryButton(
                text = "＋ 建立測試帳號",
                onClick = { onEvent(GroupUiEvent.CreateTestAccount("帳號 ${accounts.size + 1}")) },
                height = 36.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun IncomingRequestCard(request: Relationship, onEvent: (GroupUiEvent) -> Unit) {
    val roleWord = if (request.type == RelationshipType.CHILD) "寶貝" else "朋友"
    FocusCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MemberAvatar(
                initial = request.fromAccountName.firstOrNull() ?: '?',
                isParent = request.type == RelationshipType.CHILD
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${request.fromAccountName}（${request.fromAccountId}）", style = MaterialTheme.typography.titleMedium)
                Text(
                    "邀請你成為他的$roleWord",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FocusPrimaryButton(
                text = "接受",
                onClick = { onEvent(GroupUiEvent.Respond(request.id, true)) },
                height = 44.dp,
                modifier = Modifier.weight(1f)
            )
            FocusSecondaryButton(
                text = "拒絕",
                onClick = { onEvent(GroupUiEvent.Respond(request.id, false)) },
                height = 44.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MemberRow(name: String, accountId: String, isParent: Boolean) {
    FocusCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MemberAvatar(initial = name.firstOrNull() ?: '?', isParent = isParent)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text(
                    accountId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HistoryRow(relationship: Relationship, myAccountId: String) {
    val iSentIt = relationship.fromAccountId == myAccountId
    val otherName = if (iSentIt) relationship.toAccountName else relationship.fromAccountName
    val roleWord = if (relationship.type == RelationshipType.CHILD) "寶貝" else "朋友"
    val text = when (relationship.status) {
        RelationshipStatus.ACCEPTED ->
            if (iSentIt) "$otherName 已成為你的$roleWord" else "你已成為 $otherName 的$roleWord"
        RelationshipStatus.REJECTED ->
            if (iSentIt) "$otherName 拒絕成為你的$roleWord" else "你拒絕了 $otherName 的邀請"
        RelationshipStatus.PENDING -> return
    }
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    )
}

@Composable
private fun AddRelationshipDialog(dlg: AddRelationshipDialogState, onEvent: (GroupUiEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(GroupUiEvent.DismissAddDialog) },
        shape = FocusShapes.medium,
        title = { Text("邀請新成員") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = dlg.accountIdInput,
                    onValueChange = { onEvent(GroupUiEvent.AccountIdInputChanged(it)) },
                    label = { Text("對方的帳號ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("對方是你的…", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = dlg.type == RelationshipType.CHILD,
                        onClick = { onEvent(GroupUiEvent.TypeChanged(RelationshipType.CHILD)) },
                        label = { Text("寶貝") },
                        shape = FocusPillShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                    FilterChip(
                        selected = dlg.type == RelationshipType.FRIEND,
                        onClick = { onEvent(GroupUiEvent.TypeChanged(RelationshipType.FRIEND)) },
                        label = { Text("朋友") },
                        shape = FocusPillShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }
        },
        confirmButton = {
            FocusPrimaryButton(
                text = if (dlg.isSending) "送出中…" else "送出邀請",
                onClick = { onEvent(GroupUiEvent.SendInvite) },
                enabled = dlg.accountIdInput.isNotBlank() && !dlg.isSending,
                bouncy = false,
                height = 44.dp
            )
        },
        dismissButton = {
            FocusSecondaryButton(text = "取消", onClick = { onEvent(GroupUiEvent.DismissAddDialog) }, height = 44.dp)
        }
    )
}

// ============ Android Studio 預覽（假資料）============
@androidx.compose.ui.tooling.preview.Preview(name = "群組-有資料", showBackground = true)
@androidx.compose.runtime.Composable
private fun GroupContentPreview() {
    val now = System.currentTimeMillis()
    com.nekouibeam.focusapp.core.ui.FocusAppTheme {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background) {
            GroupScreen(
                state = GroupUiState.Content(
                    myAccountId = "112306",
                    myName = "小明",
                    myChildren = listOf(
                        Relationship("r1", "112306", "小明", "112568", "小華", RelationshipType.CHILD, RelationshipStatus.ACCEPTED, now)
                    ),
                    myFriends = listOf(
                        Relationship("r2", "112306", "小明", "121255", "阿凱", RelationshipType.FRIEND, RelationshipStatus.ACCEPTED, now)
                    ),
                    incomingRequests = listOf(
                        Relationship("r3", "414646", "小美", "112306", "小明", RelationshipType.FRIEND, RelationshipStatus.PENDING, now)
                    ),
                    history = listOf(
                        Relationship("r4", "112306", "小明", "999999", "小豪", RelationshipType.CHILD, RelationshipStatus.REJECTED, now)
                    )
                ),
                onEvent = {}
            )
        }
    }
}
