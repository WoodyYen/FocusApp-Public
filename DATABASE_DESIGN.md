# 🗄️ FocusApp 資料庫設計與資料流規範

在 FocusApp 中，我們根據資料的**性質**將其存放在不同的位置。所有資料存取都必須透過 `:core:data` 層進行調度。

---

## 1. 資料存取地圖 (Data Mapping)

| 資料類型 | 內容舉例 | 儲存位置 | 理由 |
| :--- | :--- | :--- | :--- |
| **結構化業務資料** | 任務內容、歷史專注紀錄、白名單/黑名單、離線清單 | **Room (SQLite)** | 支援複雜查詢，確保離線可用 |
| **全域設定與狀態** | 使用者角色 (家長/小孩)、PIN 碼、主題設定 | **DataStore** | 輕量、高效、適合儲存簡單的鍵值對 |
| **跨裝置即時同步** | 幣值餘額、審核狀態、收件匣通知、群組關係 | **Firebase** | 確保家長與小孩手機間的資料即時一致 |

---

## 2. 三大儲存元件配置

### 🟦 `:core:database` (本地結構化資料)
使用 **Jetpack Room**。這是 App 的「本地快取層」。
* **Entity**: 定義資料表。
    * `TaskEntity`: 包含 `id`, `title`, `isCompleted` 等。
    * `AppRuleEntity`: 儲存應用程式包名 (Package Name) 與管控狀態 (白名單/黑名單)。
* **DAO**: 定義 SQL。務必回傳 `Flow<T>`，讓資料庫更新時 UI 能自動重繪。
* **開發注意**：所有存入 Room 的資料，在取出後應由 Repository 轉換為 `:core:model`。

### 🟨 `:core:datastore` (本地設定與角色)
使用 **Preferences DataStore**。
* **關鍵 Key**：
    * `user_id`: 全域唯一的裝置識別碼。
    * `active_account_id`: 目前正在模擬的帳號 ID。
    * `user_role`: 儲存 `PARENT` 或 `CHILD`。
    * `is_focus_mode`: 紀錄當前是否意外中斷專注（用於當機後恢復）。
    * `parent_pin`: 儲存家長模式的四位數加密字串。

### 🟧 `:core:network` (雲端即時同步)
使用 **Firebase Realtime Database**。這是 App 的「真實來源層 (SSOT)」。
* **路徑設計 (Schema)**：
    * `/users/{uid}/balance`: 儲存 BABY 幣餘額。
    * `/groups/{groupId}/members`: 紀錄關係綁定。
    * `/tasks/{userId}/{taskId}`: 雲端備份的任務清單。
    * `/app_rules/{userId}/{packageName}`: 遠端同步的應用程式白名單設定。

---

## 3. 資料取用模式 (Repository Pattern)

開發者在開發功能時，**不准直接讀取上述任何資料庫**。必須透過 `:core:data` 模組中的 `Repository`。

### 運作情境範例：行程管理 (Schedule)
當使用者開啟畫面時，`TaskRepository` 的運作邏輯如下：

1. **讀取 (Read)**：
   * 同時從 **Room** 讀取快取（讓使用者立刻看到東西）。
   * 監聽 **Firebase** 的變化。當雲端有新任務（例如家長幫小孩加了行程），Firebase Listener 會收到通知。
   * Repository 收到後，將新資料更新進 **Room**。
   * 因為 UI 觀察的是 **Room** 的 `Flow`，所以畫面會瞬間更新。

2. **寫入 (Write)**：
   * 使用者新增任務。
   * Repository 先寫入 **Room** (確保離線也能看到)。
   * 然後推送到 **Firebase** (同步給另一端)。

---

## 4. 給開發者的建議步驟

如果你負責的功能需要存取新資料，請按此順序操作：

1. **定義 Model**：在 `:core:model` 建立純 Kotlin 的 Data Class。
2. **選擇儲存地**：
    * 如果是設定值 ➡️ 去 `:core:datastore`。
    * 如果是業務資料 ➡️ 去 `:core:database` 寫 Entity 與 DAO。
    * 如果要同步 ➡️ 去 `:core:network` 寫 Firebase 讀寫邏輯。
3. **實作 Repository**：在 `:core:data` 寫入整合邏輯，將底層 Entity 轉為 Model。
4. **注入 ViewModel**：在你的 Feature 模組中 `@Inject` 該 Repository 並呼叫。

---

## 5. 目前已實作之資料表欄位 (Current Database Schema)

### 🟦 Room 資料表 (SQLite)

#### **accounts (AccountEntity)**
| 欄位 | 型別 | 說明 |
| :--- | :--- | :--- |
| `accountId` | String | 主鍵 (PK)，隨機產生的 6 位數 ID |
| `name` | String | 使用者名稱 |
| `createdAt` | Long | 建立時間 (Timestamp) |

#### **relationships (RelationshipEntity)**
| 欄位 | 型別 | 說明 |
| :--- | :--- | :--- |
| `id` | String | 主鍵 (PK)，UUID |
| `fromAccountId` | String | 邀請發送者 ID (Index) |
| `fromAccountName` | String | 邀請發送者名稱 |
| `toAccountId` | String | 邀請接收者 ID (Index) |
| `toAccountName` | String | 邀請接收者名稱 |
| `type` | String | 關係類型 (CHILD / FRIEND) |
| `status` | String | 關係狀態 (PENDING / ACCEPTED / REJECTED) |
| `createdAt` | Long | 建立時間 (Timestamp) |

### 🟨 DataStore 鍵值 (Key-Value)
| Key | 型別 | 說明 |
| :--- | :--- | :--- |
| `user_id` | String | 裝置唯一識別碼 (UUID) |
| `active_account_id` | String | 當前登入/活動中的帳號 ID |
| `user_role` | String | 使用者角色 (PARENT / CHILD) |
| `is_focus_mode` | Boolean | 是否處於專注模式 |
| `parent_pin` | String | 家長模式 PIN 碼 (SHA-256 Hash) |
