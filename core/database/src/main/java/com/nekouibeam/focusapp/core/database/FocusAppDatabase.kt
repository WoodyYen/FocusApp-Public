package com.nekouibeam.focusapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nekouibeam.focusapp.core.database.dao.AccountDao
import com.nekouibeam.focusapp.core.database.dao.RelationshipDao
import com.nekouibeam.focusapp.core.database.entity.AccountEntity
import com.nekouibeam.focusapp.core.database.entity.RelationshipEntity

/**
 * 群組功能目前唯一的 Room 資料庫定義。其他功能（任務、專注、獎勵…）尚未加入自己的
 * Entity，之後有人要加時記得把新 Entity 加進這個 @Database 的 entities 清單、Dao 加進來，
 * 版本也要一起 bump（多人合併時這裡最容易衝突，請在群組先講一聲）。
 */
@Database(
    entities = [
        AccountEntity::class,
        RelationshipEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FocusAppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun relationshipDao(): RelationshipDao
}
