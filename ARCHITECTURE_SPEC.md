# FocusApp 開發架構書（ARCHITECTURE_SPEC）

```yaml
doc_version: "2.3"
last_updated: "2026-07-22"
audience: ["AI coding agents", "human developers"]
language: "zh-TW (identifiers in English)"
supersedes: ["SYS_DOC_FORAI.md", "DATABASE_DESIGN.md"]
storage_strategy: >
  兩階段：Phase-L（現行）= 純本地，Room 為唯一 SSOT，不接 Firebase；
  Phase-C（後續）= 加入雲端同步。全域規則見 SYNC-000。
authority: >
  本文件是 FocusApp 的單一權威架構規格（Single Source of Truth），
  已完整併入 SYS_DOC_FORAI.md 與 DATABASE_DESIGN.md 的內容。
  與舊文件的刻意差異記錄於第 13 節；衝突時一律以本文件為準。
status_legend:
  IMPLEMENTED: 已有可運作的程式碼
  PLANNED: 已定案設計、尚未實作
  PROPOSED: 建議方案、可討論
```

---

## 1. 系統概述

### 1.1 產品定義

FocusApp 是一款**親子專注力管理 Android App**。家長與小孩各自在自己的裝置上使用，透過雲端即時同步。核心循環：家長指派任務與 App 使用規則 → 小孩進入專注模式完成任務（期間攔截違規 App）→ 完成後獲得虛擬貨幣「BABY 幣」→ 兌換家長核准的願望。

### 1.2 角色定義

| 角色 | enum 值 | 權限摘要 |
| :--- | :--- | :--- |
| 家長 | `UserRole.PARENT` | 發起綁定、指派/驗收任務、設定 AppRule、審核願望、查看儀表板 |
| 小孩 | `UserRole.CHILD` | 確認綁定、執行任務、進入專注模式、賺取/花費 BABY 幣、提出願望 |

### 1.2.1 裝置模型（依階段而異）

```
Phase-L（現行，純本地）:
  單機模式。App 安裝於小孩的裝置；家長於同一台裝置輸入 PIN 進入家長模式，
  進行任務指派、驗收、AppRule 設定與願望審核。角色切換 = PIN 閘門（BR-014）。
  :feature:group 的跨裝置綁定已解除封存，目前用於本地多帳號模擬測試。

Phase-C（雲端同步啟用後）:
  雙裝置模式。家長與小孩各自的裝置經 Firebase 即時同步，
  WF-001 email 綁定流程重新掛載，PIN 閘門保留（小孩裝置上的家長操作仍需 PIN）。
```

### 1.3 開發模式

團隊規模 5 人，高度依賴多模組開發以避免合併衝突；每人負責獨立的 feature 模組，共用 core 層。

### 1.4 技術棧（固定，不可替換）

| 層面 | 選型 | 版本鎖定 |
| :--- | :--- | :--- |
| 語言 | Kotlin（編譯目標 JVM 17） | 2.2.21 |
| UI | Jetpack Compose + Material 3 | Compose BOM 2024.02.00 |
| 導航 | Compose Navigation | 2.9.7 |
| DI | Hilt | 2.51.1 |
| 註解處理 | KSP | 2.2.21-2.0.5 |
| 本地結構化資料 | Room | 2.6.1 |
| 本地鍵值資料 | DataStore Preferences | 1.0.0 |
| 雲端同步 | Firebase Realtime Database | BOM 34.11.0 |
| 非同步 | Kotlin Coroutines + Flow | 1.7.3 |
| App 攔截 | AccessibilityService（`TYPE_WINDOW_STATE_CHANGED`） | Android API |
| 建置 | Gradle Version Catalog（`gradle/libs.versions.toml`） | AGP 9.0.0 |

SDK 版本：`compileSdk = 36`、`minSdk = 26`、`targetSdk = 36`。compileSdk 與 Java 17 由根目錄 `build.gradle.kts` 的 `subprojects` 區塊統一管理（見 GRADLE-001）。

---

## 2. 模組架構

### 2.1 模組清單

```
:app                    組裝層：NavHost、Application、Hilt 根 [IMPLEMENTED]
:feature:auth           角色選擇與 PIN 閘門        [簡易實作, Phase-L 關鍵路徑]
:feature:group          親子綁定                  [IMPLEMENTED, 已整合]
:feature:schedule       任務與行事曆              [骨架, Phase-L 優先]
:feature:focus          專注模式計時              [骨架, Phase-L 優先]
:feature:rewards        BABY 幣與願望             [骨架, Phase-L 優先]
:feature:app_management App 黑白名單管控          [骨架, Phase-L 優先]
:feature:dashboard      家長儀表板（統計圖表 + AI 動機分析）[骨架]
:feature:settings       設定（帳號重設、切換）    [簡易實作, 骨架]
:core:model             純 Kotlin domain model（JVM Library）[IMPLEMENTED]
:core:common            共用工具：時間轉換、日誌（JVM Library）[骨架]
:core:ui                Theme 與共用 Compose 元件 [PLANNED]
:core:data              Repository（唯一資料入口）[IMPLEMENTED: group 範圍]
:core:database          Room                      [Phase-L 關鍵路徑]
:core:datastore         DataStore                 [IMPLEMENTED: session 範圍]
:core:network           Firebase 資料來源         [IMPLEMENTED: group 範圍, Phase-L 封存]
:core:accessibility     AccessibilityService：監聽 TYPE_WINDOW_STATE_CHANGED，
                        依 FocusRepository 狀態執行跳轉攔截 [PLANNED, 高風險]
:core:ai                AI 建議幣值與數據分析（JVM Library）[PLANNED]
```

### 2.2 依賴規則（強制）

```
規則 DEP-001: :feature:* 只准依賴 {:core:data, :core:model, :core:ui, :core:common}
規則 DEP-002: :feature:* 之間禁止互相依賴；跨 feature 導航一律由 :app 的 NavHost 處理
規則 DEP-003: :core:data 依賴 {:core:database, :core:datastore, :core:network, :core:model, :core:common}
規則 DEP-004: :core:database / :core:datastore / :core:network 只准依賴 :core:model（與 :core:common）
規則 DEP-005: :core:model 是純 Kotlin，禁止依賴任何 Android / Firebase / Room API
規則 DEP-006: 只有 :core:network 准 import com.google.firebase.*
规则 DEP-007: 只有 :core:database 准 import androidx.room.*
規則 DEP-008: Feature 層禁止直接觸碰任何 DataSource；一律經由 Repository 介面
```

### 2.3 資料流方向（UDF，強制）

```
UI (Compose, stateless)
  ↑ UiState: StateFlow<GroupUiState>（狀態向下）
  ↓ UiEvent: onEvent(GroupUiEvent)（事件向上）
ViewModel (@HiltViewModel)
  ↕ Repository 介面（suspend fun 回傳 Result<T>；觀察用 Flow<T>）
:core:data Repository 實作
  ↕ RemoteDataSource 介面 / DAO / DataStore wrapper
:core:network / :core:database / :core:datastore
```

```
規則 UDF-001: 每個 feature 定義 sealed interface XxxUiState / XxxUiEvent / XxxEffect
規則 UDF-002: 一次性事件（Snackbar、導航）走 Channel<Effect>，禁止放進 UiState
規則 UDF-003: Composable 分兩層：XxxRoute()（stateful，注入 ViewModel）與
              XxxScreen(state, onEvent)（stateless，可 Preview 可測試）
規則 UDF-004: ViewModel 禁止 import 任何 Firebase / Room / DataStore API
```

### 2.4 Gradle 規範（極度重要）

```
規則 GRADLE-001: compileSdk(36)、minSdk(26)、Java 17 由根目錄 build.gradle.kts 的
                 subprojects 區塊統一管理。模組層級的 build.gradle.kts 嚴禁出現
                 compileSdk、minSdk、compileOptions、jvmTarget。
規則 GRADLE-002: Android 模組的 android { } 區塊只准保留 namespace（:app 例外，
                 可含 defaultConfig 的 applicationId/targetSdk/version 與 buildFeatures）；
                 純 Kotlin 模組（:core:model、:core:common、:core:ai）不准有 android 區塊。
規則 GRADLE-003: 所有依賴版本一律經 gradle/libs.versions.toml（Version Catalog）引用，
                 禁止在模組 build 檔內寫死版本字串。
```

---

## 3. 資料架構

### 3.1 儲存分層與資料所有權

| 儲存層 | 內容 | 真實來源（SSOT） |
| :--- | :--- | :--- |
| DataStore（本機） | 裝置身分：userId、role、email、PIN hash、is_focus_mode | 本機（兩階段皆是） |
| Room（本機） | tasks、focus_sessions、app_rules、wishes、coin_transactions | **Phase-L：唯一 SSOT** |
| Firebase RTDB（雲端） | 跨裝置共享實體 + email 索引 | Phase-C 啟用；寫入衝突時的 SSOT |

### 3.2 階段化同步策略

```
規則 SYNC-000（階段宣告）: 目前為 Phase-L。所有業務實體只寫 Room，
    不得 import 或呼叫 :core:network（:feature:group 封存範圍除外）。
    Repository 介面簽名以 Phase-C 為準設計，Phase-L 只提供 Local 實作——
    切換至 Phase-C 時僅替換 :core:data 的實作與 DI 綁定，Feature 層零改動。

規則 SYNC-001（Phase-C 的 Offline-first 雙寫）:
  寫入: Repository 先寫 Room（樂觀更新）→ 推送 Firebase → 失敗時以 isDirty 標記待重送
  讀取: UI 一律觀察 Room 的 Flow（Phase-L 與 Phase-C 相同，這正是切換無痛的原因）
  回流: Repository 常駐監聽 Firebase → upsert 回 Room
規則 SYNC-002（衝突解決）: Last-Write-Wins，比較欄位 updatedAt（epoch millis）。
    Phase-L 雖無衝突，所有實體仍必須帶 updatedAt 並於每次寫入更新——為 Phase-C 預留。
規則 SYNC-003: Room schema 自 Phase-L 起即包含 isDirty 欄位（預設 0），
    Phase-L 不讀取此欄位，Phase-C 的補送機制直接使用，免資料庫遷移。
規則 SYNC-004: :feature:group（跨裝置綁定）本質上依賴雲端，Phase-L 期間整組封存：
    模組與程式碼保留於 repo，:app 不掛載其路由、app/build.gradle.kts 暫時移除
    google-services plugin（否則缺少 google-services.json 會導致建置失敗）。
```

---

## 4. 實體定義（Domain Model）

所有實體位於 `:core:model`，純 Kotlin data class。時間欄位一律 `Long`（UTC epoch milliseconds）。

### 4.1 User [PARTIAL：目前僅本機 UserSession]

| 欄位 | 型別 | 約束 | 說明 |
| :--- | :--- | :--- | :--- |
| userId | String | PK, UUID v4 | 首次啟動時本機產生 |
| email | String? | UNIQUE（經 /user_emails 索引） | 綁定用識別 |
| role | UserRole? | enum PARENT / CHILD | |
| createdAt | Long | NOT NULL | |
| fcmToken | String? | | [PLANNED] 推播用 |

本機投影：`UserSession(userId, role, email)` [IMPLEMENTED]。

### 4.2 Relationship [IMPLEMENTED]

| 欄位 | 型別 | 約束 | 說明 |
| :--- | :--- | :--- | :--- |
| id | String | PK, Firebase push key | |
| parentId | String | FK → User.userId, INDEXED | |
| parentEmail | String | NOT NULL | 顯示給小孩，供其辨識邀請者 |
| childId | String | FK → User.userId, INDEXED | |
| childEmail | String | NOT NULL | 顯示給家長 |
| status | RelationshipStatus | enum PENDING / ACCEPTED | |
| createdAt | Long | NOT NULL | |

狀態機：

```
(家長送出邀請) → PENDING → [小孩確認] → ACCEPTED → [任一方解除] → (刪除)
                 PENDING → [小孩婉拒 或 家長收回] → (刪除)
不存在其他轉移。禁止 ACCEPTED → PENDING。
```

### 4.3 Task [PLANNED]

| 欄位 | 型別 | 約束 | 說明 |
| :--- | :--- | :--- | :--- |
| id | String | PK, push key | |
| childId | String | FK, INDEXED | 任務執行者 |
| createdBy | String | FK → User.userId | 家長或小孩本人 |
| title | String | NOT NULL, ≤ 50 字 | |
| description | String | 可空字串 | |
| startAt / endAt | Long | endAt > startAt | 排程區間 |
| requiresFocus | Boolean | default false | true 時完成需通過專注模式 |
| coinReward | Int | ≥ 0 | 完成獎勵 |
| status | TaskStatus | 見狀態機 | |
| createdAt / updatedAt | Long | NOT NULL | updatedAt 用於 SYNC-002 |

狀態機：

```
TODO → IN_PROGRESS → DONE → [家長驗收] → VERIFIED（發放 coinReward，見 BR-020）
任何狀態 → [家長刪除] → (刪除)
VERIFIED 為終態，禁止回退。
```

### 4.4 FocusSession [PLANNED]

| 欄位 | 型別 | 約束 |
| :--- | :--- | :--- |
| id | String | PK, push key |
| childId | String | FK, INDEXED |
| taskId | String? | FK → Task.id，可為 null（自由專注） |
| startAt | Long | NOT NULL |
| endAt | Long? | 進行中為 null |
| plannedDurationMs | Long | > 0 |
| result | FocusResult | enum COMPLETED / ABORTED / INTERRUPTED |
| interruptionCount | Int | ≥ 0，攔截服務回報的違規次數 |

### 4.5 AppRule [PLANNED]

| 欄位 | 型別 | 約束 |
| :--- | :--- | :--- |
| id | String | PK, push key |
| childId | String | FK, INDEXED |
| packageName | String | UNIQUE per childId |
| appLabel | String | 顯示名稱快照 |
| policy | AppPolicy | enum WHITELIST / BLACKLIST |
| setBy | String | FK → User.userId，必須為家長（BR-013） |
| createdAt / updatedAt | Long | |

### 4.6 Wish（願望） [PLANNED]

| 欄位 | 型別 | 約束 |
| :--- | :--- | :--- |
| id | String | PK, push key |
| childId | String | FK, INDEXED |
| title | String | ≤ 50 字 |
| costCoins | Int | > 0，由家長定案 |
| aiSuggestedCost | Int? | :core:ai 產出，僅供家長參考 |
| status | WishStatus | 見狀態機 |
| createdAt / updatedAt | Long | |

狀態機：

```
PROPOSED → [家長核准] → APPROVED → [小孩兌換, 餘額足夠] → REDEEMED（寫入負向 CoinTransaction）
PROPOSED → [家長拒絕] → REJECTED（終態）
REDEEMED 為終態。
```

### 4.7 CoinTransaction（BABY 幣帳本） [PLANNED]

| 欄位 | 型別 | 約束 |
| :--- | :--- | :--- |
| id | String | PK, push key |
| childId | String | FK, INDEXED |
| amount | Int | ≠ 0；正 = 入帳、負 = 扣款 |
| reason | CoinReason | enum TASK_REWARD / WISH_REDEEM / PARENT_ADJUSTMENT |
| refId | String? | 對應 Task.id 或 Wish.id |
| createdAt | Long | NOT NULL |

```
規則 BR-021（帳本不可變）: CoinTransaction 只可新增（append-only），禁止修改與刪除。
規則 BR-022（餘額為衍生值）: balance(childId) = SUM(amount)。禁止另存可變的餘額欄位。
規則 BR-023: 兌換願望前必須檢查 balance ≥ costCoins，不足時拒絕並回報錯誤。
```

### 4.8 Schedule（排程模板） [PLANNED]

| 欄位 | 型別 | 約束 | 說明 |
| :--- | :--- | :--- | :--- |
| id | String | PK, push key | |
| childId | String | FK, INDEXED | 關聯到小孩 |
| createdBy | String | FK → User.userId | 家長或小孩建立 |
| title | String | NOT NULL, ≤ 50 字 | 行程名稱 |
| startHour / startMinute | Int | 0-23 / 0-59 | 開始時間（鬧鐘式） |
| endHour / endMinute | Int | 0-23 / 0-59 | 結束時間 |
| repeatDays | String | 逗號分隔 | 週期重複（如 "MON,WED"），空為單次 |
| specificDate | Long? | nullable | 單次行程日期 |
| isEnabled | Boolean | default true | 鬧鐘式開關 |
| requiresFocus | Boolean | default false | true 時觸發專注模式 |
| defaultBonus | Int? | nullable | 家長設定之預設獎勵 |
| createdAt / updatedAt | Long | NOT NULL | |

### 4.9 ScheduleRecord（每次行程紀錄） [PLANNED]

| 欄位 | 型別 | 約束 | 說明 |
| :--- | :--- | :--- | :--- |
| id | String | PK, push key | |
| scheduleId | String | FK, INDEXED | 對應的排程模板 |
| date | Long | NOT NULL | 發生日期（epoch ms） |
| status | RecordStatus | enum PENDING / COMPLETED / VERIFIED | 狀態 |
| bonus | Int? | nullable | 繼承 defaultBonus，可調 |
| isBonusApproved | Boolean | default false | 家長審核狀態 |
| isBonusDistributed | Boolean | default false | |
| extraBonus | Int? | nullable | 事後追加 |
| isExtraBonusDistributed | Boolean | default false | |
| createdAt | Long | NOT NULL | |

狀態機：`PENDING → [小孩完成] → COMPLETED → [家長驗收] → VERIFIED（發放 Bonus）`

### 4.10 實體關係總表

| 關係 | 基數 | 實作方式 |
| :--- | :--- | :--- |
| User(PARENT) — Relationship | 1 : * | Relationship.parentId |
| User(CHILD) — Relationship | 1 : * | Relationship.childId（家長與小孩為 M : N，經 Relationship 中介） |
| User(CHILD) — Task | 1 : * | Task.childId |
| User(CHILD) — Schedule | 1 : * | Schedule.childId |
| User(CHILD) — FocusSession | 1 : * | FocusSession.childId |
| User(CHILD) — AppRule | 1 : * | AppRule.childId |
| User(CHILD) — Wish | 1 : * | Wish.childId |
| User(CHILD) — CoinTransaction | 1 : * | CoinTransaction.childId |
| Task — FocusSession | 0..1 : * | FocusSession.taskId（nullable） |
| Schedule — ScheduleRecord | 1 : * | ScheduleRecord.scheduleId |
| Wish — CoinTransaction | 1 : 0..1 | REDEEMED 時產生一筆負向交易，refId = Wish.id |

### 4.11 Mermaid ER（機器可讀）

```mermaid
erDiagram
    USER ||--o{ RELATIONSHIP : "as parent"
    USER ||--o{ RELATIONSHIP : "as child"
    USER ||--o{ TASK : owns
    USER ||--o{ SCHEDULE : owns
    USER ||--o{ FOCUS_SESSION : owns
    USER ||--o{ APP_RULE : "governed by"
    USER ||--o{ WISH : proposes
    USER ||--o{ COIN_TRANSACTION : "ledger of"
    TASK |o--o{ FOCUS_SESSION : "focused via"
    SCHEDULE ||--o{ SCHEDULE_RECORD : "generates"
    WISH |o--o| COIN_TRANSACTION : "redeem debits"

    RELATIONSHIP {
        string id PK
        string parentId FK
        string parentEmail
        string childId FK
        string childEmail
        enum status "PENDING|ACCEPTED"
        long createdAt
    }
    TASK {
        string id PK
        string childId FK
        string createdBy FK
        string title
        long startAt
        long endAt
        boolean requiresFocus
        int coinReward
        enum status "TODO|IN_PROGRESS|DONE|VERIFIED"
        long updatedAt
    }
    FOCUS_SESSION {
        string id PK
        string childId FK
        string taskId FK "nullable"
        long startAt
        long endAt "nullable"
        enum result "COMPLETED|ABORTED|INTERRUPTED"
        int interruptionCount
    }
    APP_RULE {
        string id PK
        string childId FK
        string packageName
        enum policy "WHITELIST|BLACKLIST"
        string setBy FK
    }
    WISH {
        string id PK
        string childId FK
        int costCoins
        int aiSuggestedCost "nullable"
        enum status "PROPOSED|APPROVED|REDEEMED|REJECTED"
    }
    COIN_TRANSACTION {
        string id PK
        string childId FK
        int amount
        enum reason "TASK_REWARD|WISH_REDEEM|PARENT_ADJUSTMENT"
        string refId "nullable"
        long createdAt
    }
    SCHEDULE {
        string id PK
        string childId FK
        string createdBy FK
        string title
        int startHour
        int startMinute
        int endHour
        int endMinute
        string repeatDays
        long specificDate "nullable"
        boolean isEnabled
        boolean requiresFocus
        int defaultBonus "nullable"
        long createdAt
        long updatedAt
    }
    SCHEDULE_RECORD {
        string id PK
        string scheduleId FK
        long date
        enum status "PENDING|COMPLETED|VERIFIED"
        int bonus "nullable"
        boolean isBonusApproved
        boolean isBonusDistributed
        int extraBonus "nullable"
        boolean isExtraBonusDistributed
        long createdAt
    }
```

---

## 5. Firebase Realtime Database Schema [整節屬 Phase-C；Phase-L 不使用]

### 5.1 路徑結構

```
/user_emails/{emailKey}          : String userId          [IMPLEMENTED]
    emailKey = email.trim().lowercase().replace(".", ",")
    （Firebase key 禁用 . # $ [ ] /；「.」以「,」編碼）

/groups/{relationshipId}                                   [IMPLEMENTED]
    { parentId, parentEmail, childId, childEmail,
      status: "PENDING"|"ACCEPTED", createdAt }
    .indexOn: ["parentId", "childId"]

/tasks/{childId}/{taskId}                                  [PLANNED]
/schedules/{childId}/{scheduleId}                          [PLANNED]
/schedule_records/{childId}/{recordId}                     [PLANNED]
/focus_sessions/{childId}/{sessionId}                      [PLANNED]
/app_rules/{childId}/{ruleId}                              [PLANNED]
/wishes/{childId}/{wishId}                                 [PLANNED]
/coin_transactions/{childId}/{txId}                        [PLANNED]
    （以 childId 作為第一層 key，天然分片，家長依綁定的 childId 訂閱）

/users/{userId}                                            [PLANNED]
    { email, role, fcmToken, createdAt }
```

### 5.2 DTO 慣例

```
規則 DTO-001: :core:network 的 DTO 全欄位需有預設值（Firebase 反序列化需要無參數建構子）
規則 DTO-002: 節點 key（push key）不寫入節點內容；讀取時以 @get:Exclude var id 回填
規則 DTO-003: enum 在 DTO 中一律以 String 儲存；Repository 負責 String↔enum 轉換，
              未知值 fallback 至安全預設（如 PENDING）
```

### 5.3 安全規則（現況 vs 上線要求）

```
現況 [開發用]: /groups 全開放讀寫；/user_emails 僅允許建立與同值覆寫。
規則 SEC-001 [上線前強制]: 導入 Firebase Auth（含 email 驗證），
    所有路徑改為僅當事人可讀寫，例如
    /groups: ".write": "auth != null && (newData.child('parentId').val() === auth.uid
                        || newData.child('childId').val() === auth.uid)"
規則 SEC-002: /coin_transactions 上線後僅允許新增（validate !data.exists()），落實 BR-021。
```

---

## 6. Room Schema [PLANNED]

`:core:database`，database 名稱 `focus_app.db`，version 1。

```sql
CREATE TABLE tasks (
    id TEXT PRIMARY KEY, childId TEXT NOT NULL, createdBy TEXT NOT NULL,
    title TEXT NOT NULL, description TEXT NOT NULL DEFAULT '',
    startAt INTEGER NOT NULL, endAt INTEGER NOT NULL,
    requiresFocus INTEGER NOT NULL DEFAULT 0, coinReward INTEGER NOT NULL DEFAULT 0,
    status TEXT NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL,
    isDirty INTEGER NOT NULL DEFAULT 0   -- SYNC-001 待重送標記
);
CREATE INDEX idx_tasks_child ON tasks(childId);

CREATE TABLE schedules (
    id TEXT PRIMARY KEY, childId TEXT NOT NULL, createdBy TEXT NOT NULL,
    title TEXT NOT NULL, startHour INTEGER NOT NULL, startMinute INTEGER NOT NULL,
    endHour INTEGER NOT NULL, endMinute INTEGER NOT NULL, repeatDays TEXT NOT NULL,
    specificDate INTEGER, isEnabled INTEGER NOT NULL DEFAULT 1,
    requiresFocus INTEGER NOT NULL DEFAULT 0, defaultBonus INTEGER,
    createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL,
    isDirty INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX idx_schedules_child ON schedules(childId);

CREATE TABLE schedule_records (
    id TEXT PRIMARY KEY, scheduleId TEXT NOT NULL, date INTEGER NOT NULL,
    status TEXT NOT NULL, bonus INTEGER, isBonusApproved INTEGER NOT NULL DEFAULT 0,
    isBonusDistributed INTEGER NOT NULL DEFAULT 0, extraBonus INTEGER,
    isExtraBonusDistributed INTEGER NOT NULL DEFAULT 0, createdAt INTEGER NOT NULL,
    isDirty INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX idx_records_schedule ON schedule_records(scheduleId);

-- focus_sessions / app_rules / wishes / coin_transactions 同構，
-- 欄位對應第 4 節實體定義，皆含 isDirty 欄位（coin_transactions 除外，僅追加）。
```

```
規則 DB-001: Entity 類別命名 XxxEntity，與 domain model 分離；
             mapper 函式 XxxEntity.toModel() / Xxx.toEntity() 放在 :core:data
規則 DB-002: DAO 查詢回傳 Flow<List<XxxEntity>>；寫入為 suspend fun
```

---

## 7. DataStore Keys [IMPLEMENTED: 前三項]

檔名：`focus_app_preferences`

| Key | 型別 | 說明 | 狀態 |
| :--- | :--- | :--- | :--- |
| `user_id` | String | UUID，首次啟動產生 | IMPLEMENTED |
| `active_account_id` | String | 目前作為哪個帳號使用（本機模擬用） | IMPLEMENTED |
| `user_role` | String | UserRole.name | IMPLEMENTED |
| `user_email` | String | 已於遠端登記成功的 email | IMPLEMENTED |
| `parent_pin_hash` | String | SHA-256(pin + salt) 十六進位 | PLANNED |
| `pin_salt` | String | 每裝置隨機 16 bytes | PLANNED |
| `is_focus_mode` | Boolean | 專注模式開關（攔截服務讀取；同時用於 App 當機/被殺後重啟時恢復專注狀態） | PLANNED |

```
規則 SEC-003: PIN 一律以 hash 儲存，禁止儲存明文或可逆加密。驗證 = 比對 hash。
```

---

## 8. 核心工作流程

### 8.1 WF-001 親子綁定 [IMPLEMENTED, Phase-L 封存；Phase-C 重新掛載]

```
前置: 雙方各自完成角色選擇與 email 登記（email 寫入 /user_emails 索引，
      家長也必須登記——小孩需憑 parentEmail 辨識邀請者，兒童安全要求）。

1. PARENT: 輸入 childEmail → Repository.sendBindingRequest(childEmail)
   1a. 查 /user_emails 取得 childId；查無 → Error("找不到這個 email…")
   1b. 檢查 BR-002/BR-003（不可綁自己、不可重複）
   1c. 建立 /groups/{pushKey} status=PENDING
2. CHILD: App 內即時監聽（callbackFlow）→ 「新的綁定邀請」卡片自動出現
3. CHILD: 確認 → status=ACCEPTED；婉拒 → 刪除節點
4. 雙方 UI 經 Flow 即時同步，無手動刷新。

備註: 系統級推播（App 未開啟時通知）需 FCM + Cloud Function 監聽 /groups
      onCreate 事件 [PLANNED]，不影響本流程架構。
```

### 8.2 WF-002 專注任務循環 [PLANNED, Phase-L 優先]

```
Phase-L 前置: 「PARENT 操作」= 於同一台裝置通過 PIN 閘門進入家長模式（WF-004）。
             資料讀寫全部走 Room，不涉及網路。

1. PARENT 建立 Task(requiresFocus=true, coinReward=N) → 同步至 CHILD
2. CHILD 開始任務 → Task.status=IN_PROGRESS → 建立 FocusSession
   → is_focus_mode=true → :core:accessibility 依 AppRule 開始攔截
3. 期間切換 App 觸發 TYPE_WINDOW_STATE_CHANGED → :core:accessibility 讀取
   is_focus_mode 與 AppRule → 命中 BLACKLIST（或不在 WHITELIST）則導回 FocusApp
   → interruptionCount++
4. 計時完成 → FocusSession.result=COMPLETED → is_focus_mode=false
   → Task.status=DONE
5. PARENT 驗收 → Task.status=VERIFIED
   → 原子性寫入 CoinTransaction(+N, TASK_REWARD, refId=taskId)（BR-020）
```

### 8.3 WF-003 願望兌換 [PLANNED]

```
1. CHILD 提出 Wish(PROPOSED)（可附 :core:ai 的 aiSuggestedCost 供家長參考）
2. PARENT 核准（定案 costCoins）→ APPROVED，或拒絕 → REJECTED
3. CHILD 兌換: 檢查 balance ≥ costCoins（BR-023）
   → 原子性寫入 CoinTransaction(-costCoins, WISH_REDEEM, refId=wishId)
   → Wish.status=REDEEMED
```

### 8.4 WF-004 PIN 閘門（家長模式切換） [Phase-L 關鍵路徑]

```
1. 首次設定: 家長於設定頁建立 4-6 位 PIN
   → 產生隨機 salt（16 bytes）→ 儲存 SHA-256(pin + salt) 與 salt 至 DataStore（SEC-003）
2. 進入家長模式: 輸入 PIN → hash 比對 → 通過則切換 UI 至家長視角
3. 防暴力: 連續錯誤 5 次 → 鎖定 60 秒（時間倒數存 DataStore，殺 App 無法重置）
4. 退出: 家長操作完成後手動退出，或閒置 5 分鐘自動退回小孩視角
```

---

## 9. 業務規則索引（Business Rules）

| ID | 規則 | 狀態 |
| :--- | :--- | :--- |
| BR-001 | 綁定由家長發起（輸入小孩 email），由小孩確認 | IMPLEMENTED |
| BR-002 | 禁止自我綁定（parentId ≠ childId 且 parentEmail ≠ childEmail） | IMPLEMENTED |
| BR-003 | 同一 (parentId, childId) 至多存在一筆 Relationship（含 PENDING） | IMPLEMENTED |
| BR-004 | 一個 email 只能對應一個 userId；同 userId 重複登記為冪等 | IMPLEMENTED |
| BR-005 | 只有 CHILD 角色可確認/婉拒邀請；只有 PARENT 可發起 | IMPLEMENTED |
| BR-010 | 小孩可同時綁定多位家長；家長可綁定多位小孩（M:N） | IMPLEMENTED |
| BR-013 | AppRule 僅家長可增刪改；小孩僅可讀 | PLANNED |
| BR-014 | 進入家長模式（於小孩裝置）需通過 PIN hash 驗證 | PLANNED |
| BR-020 | Task 進入 VERIFIED 與 CoinTransaction 入帳必須為同一原子操作 | PLANNED |
| BR-021 | CoinTransaction 帳本僅追加，禁止修改刪除 | PLANNED |
| BR-022 | BABY 幣餘額為帳本總和的衍生值，禁止另存可變餘額 | PLANNED |
| BR-023 | 兌換前必須驗證餘額充足 | PLANNED |
| BR-030 | 專注模式攔截以 AppRule 為準；FocusApp 自身與系統 UI 永遠豁免 | PLANNED |

## 10. 全域慣例（Conventions）

```
CONV-001 時間: 一律 Long（UTC epoch milliseconds）。禁止 String 日期、禁止 java.util.Date。
CONV-002 ID: 雲端實體用 Firebase push key；本機身分用 UUID v4 字串。
CONV-003 錯誤: Repository 的單次操作回傳 Result<T>，錯誤訊息為使用者可讀的 zh-TW 文案；
              觀察型 API 回傳 Flow<T>，錯誤經 catch 轉為 Effect。
CONV-004 命名: Entity=XxxEntity(Room)、Dto=XxxDto(Firebase)、domain=Xxx、
              UI 契約=XxxUiState/XxxUiEvent/XxxEffect、畫面=XxxRoute/XxxScreen。
CONV-005 UI 取色: 一律經 MaterialTheme.colorScheme，禁止 feature 內寫死 Hex
              （色票定義見 UI_DESIGN_SPEC.md）。
CONV-006 文案: 小孩端避免「失敗/錯誤」字眼；錯誤文案由 Repository 層產生。
CONV-007 UI 技術: 除 AndroidManifest 與必要系統設定檔外禁止 XML；
              所有 UI 一律以 Jetpack Compose 撰寫。
CONV-008 DI 強制: ViewModel、Repository、DataSource、DAO 一律經 Hilt 注入
              （@HiltViewModel / @Inject / @Module + @Binds），禁止手動實例化。
```

## 11. AI Agent 作業指引

新增一個實體時，依序完成以下檔案（缺一即為不完整實作）：

```
1. :core:model/Xxx.kt                 — data class + enum（純 Kotlin）
2. :core:network/model/XxxDto.kt      — 全欄位預設值（DTO-001）
3. :core:network/XxxRemoteDataSource  — interface + Firebase 實作 + DI @Binds
4. :core:database/XxxEntity + XxxDao  — 含 isDirty 欄位（若參與同步）
5. :core:data/repository/XxxRepository — interface + Default 實作 + mapper + DI @Binds
6. :feature:xxx/XxxContract.kt        — UiState/UiEvent/Effect
7. :feature:xxx/XxxViewModel.kt       — combine(...).stateIn(WhileSubscribed(5000))
8. :feature:xxx/XxxScreen.kt          — Route(stateful) + Screen(stateless)
9. :app NavHost                       — 註冊路由
10. 本文件                            — 更新第 4/5/6/9 節並將狀態改為 IMPLEMENTED
```

禁止事項速查：

```
✗ feature 之間互相 import
✗ ViewModel import Firebase/Room
✗ 在 UiState 放一次性事件
✗ 儲存可變的幣值餘額
✗ 明文儲存 PIN
✗ String 型別的時間欄位
✗ 未經 Repository 直接呼叫 DataSource
```

## 12. 已知風險與待辦

| ID | 項目 | 風險等級 |
| :--- | :--- | :--- |
| RISK-001 | AccessibilityService 在各廠牌（MIUI/ColorOS）省電機制下的存活性，需真機 spike | 高 |
| RISK-002 | AccessibilityService 上架 Google Play 需通過用途審查（家長監護為可接受用途，需準備聲明） | 中 |
| RISK-003 | email 目前為自我宣告（無驗證信）；Phase-C 前以 Firebase Auth email 驗證取代 | 高（Phase-C 前） |
| RISK-004 | Firebase 安全規則現為開發用寬鬆版（SEC-001） | 高（Phase-C 前） |
| RISK-005 | libs.versions.toml 存在版本矛盾：core-ktx 雙版本（1.12.0/1.18.0）、kotlin-android plugin 寫死 2.2.0 與 kotlin-compose 的 2.2.21 不一致，可能導致編譯錯誤 | 高（立即） |
| RISK-006 | :core:network 的 callbackFlow 錯誤無 catch/retry，一次錯誤即永久終止 uiState Flow（Phase-C 重新掛載 group 前必修） | 中（封存中） |
| RISK-007 | registerEmail 與 sendBindingRequest 為 get-then-set，有競態；建議關係 key 改為決定性 `${parentId}_${childId}`、登記改 runTransaction（Phase-C 前修） | 中（封存中） |
| TODO-001 | FCM 系統推播（Cloud Function 監聽 /groups onCreate）[Phase-C] | — |
| TODO-002 | :core:ui Theme 與四個共用元件（見 UI_DESIGN_SPEC.md 第 9 節） | — |
| TODO-003 | BR-020 原子性：Phase-L 以 Room @Transaction 實現；Phase-C 再加 RTDB updateChildren | — |
| TODO-004 | /user_emails 隱私：key 改為 SHA-256(email)，防止 email 枚舉 [Phase-C 前] | — |
| TODO-005 | 測試規範（TEST 規則系列）與 Fake DataSource 範例 | — |
| TODO-006 | CI：GitHub Actions 於 PR 執行 assembleDebug + lint；CODEOWNERS 指定模組負責人 | — |
| TODO-007 | R8 keep rules：開啟 minify 前為 Firebase DTO 加 -keep（反射反序列化） [Phase-C] | — |

---

## 13. 與舊文件的差異對照（Deviation Log）

本文件已完整併入 `SYS_DOC_FORAI.md` 與 `DATABASE_DESIGN.md`。以下為**刻意變更**的項目，
任何 agent 發現舊文件與本節衝突時，一律以本文件為準，且不得將舊設計「修回來」。

| ID | 舊文件設計 | 本文件設計 | 變更理由 |
| :--- | :--- | :--- | :--- |
| DEV-001 | `/users/{uid}/balance` 直接儲存 BABY 幣餘額（DATABASE_DESIGN §2） | `/coin_transactions` append-only 帳本，餘額為衍生值（BR-021/022） | 可變餘額在家長/小孩雙裝置併發寫入時有 race condition，可能弄丟或重複發幣；帳本模式天然免疫且可稽核 |
| DEV-002 | `/groups/{groupId}/members` 巢狀成員結構 | `/groups/{relationshipId}` 扁平節點，含雙方 id 與 email | 配合 `orderByChild("parentId"/"childId")` 索引查詢；已實作（IMPLEMENTED） |
| DEV-003 | `/app_rules/{userId}/{packageName}` 以包名為 key | `/app_rules/{childId}/{ruleId}`（push key）+ packageName 唯一性約束 | **原設計無法運作**：packageName 含「.」（如 com.instagram.android），是 Firebase key 的非法字元 |
| DEV-004 | `parent_pin` 儲存「四位數加密字串」 | `parent_pin_hash` + `pin_salt`（SEC-003） | 加密可逆、hash 不可逆；root 過的裝置也無法還原 PIN |
| DEV-005 | `TaskEntity.isCompleted: Boolean` | `Task.status` 四態狀態機（TODO/IN_PROGRESS/DONE/VERIFIED） | Boolean 無法表達「小孩完成、待家長驗收」的中間態，驗收發幣流程（BR-020）需要 |
| DEV-006 | 綁定流程為「邀請碼」（SYS_DOC :feature:group「邀請」） | Email 邀請流程：家長輸入小孩 email、小孩確認（WF-001） | 產品需求變更（2026-07 定案）；已實作（IMPLEMENTED） |
| DEV-007 | 「Firebase 是 SSOT」（DATABASE_DESIGN §2） | 分層 SSOT：讀取以 Room 為準、寫入衝突以 Firebase + updatedAt 為準（§3.1、SYNC-001/002） | 原句與同文件 §3 的 offline-first 流程矛盾；本文件精確化，資料流本身不變 |
| DEV-008 | 行程與任務混合為單一 `Task` 實體 | 拆分為 `Schedule` (鬧鐘式排程) 與 `Task` (懸賞/無時間要求)，並新增 `ScheduleRecord` 追蹤單次行程執行狀態 | 行程有重複週期、時間段需求，任務則無，拆開後語意與操作權限更清晰 (2026-07-22 更新) |

舊文件中**沒有**、由本文件新增的設計：Relationship 含 parentEmail/childEmail（兒童辨識邀請者）、
`/user_emails` 索引、Wish/CoinTransaction/FocusSession 的完整 schema、狀態機轉移禁令、
SYNC/SEC/DTO/DB 規則系列、isDirty 同步標記。
