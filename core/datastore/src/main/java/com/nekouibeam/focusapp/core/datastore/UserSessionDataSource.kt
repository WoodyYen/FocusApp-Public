package com.nekouibeam.focusapp.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 目前「正在扮演哪個帳號」的指標（本機模擬多帳號用）。
 * 帳號本身（名字、清單）存在 Room（AccountEntity），這裡只存指標。
 */
@Singleton
class UserSessionDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    private object Keys {
        val ACTIVE_ACCOUNT_ID = stringPreferencesKey("active_account_id")
    }

    /** 目前作為哪個帳號使用；尚未建立任何帳號時為 null。 */
    val activeAccountId: Flow<String?> = dataStore.data.map { it[Keys.ACTIVE_ACCOUNT_ID] }

    suspend fun setActiveAccount(accountId: String) {
        dataStore.edit { prefs -> prefs[Keys.ACTIVE_ACCOUNT_ID] = accountId }
    }

    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}
