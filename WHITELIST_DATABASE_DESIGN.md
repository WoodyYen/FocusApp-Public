# 🛡️ FocusApp 白名單功能資料庫設計規範

本文件定義了實作「應用程式白名單 (App Whitelist)」功能所需的資料表結構、欄位屬性及其關聯性。

---

## 1. 資料表設計 (Room Entities)

### 🟦 A. `AppInfoEntity` (本地應用程式快取)
**用途**：儲存手機上已安裝 App 的基本資訊，避免每次 UI 渲染都要重新掃描系統。
*   **packageName** (String, PK): 應用程式包名（例如 `com.google.android.youtube`）。
*   **appName** (String): 應用程式名稱。
*   **iconPath** (String?): 本地圖示快取路徑。
*   **appCategory** (String): 類別（如：社交、教育、遊戲），用於分類篩選。
*   **isSystemApp** (Boolean): 是否為系統內建程式。

### 🟦 B. `WhitelistRuleEntity` (白名單規則)
**用途**：核心規則表。定義哪個使用者（小孩）可以使用哪個 App。
*   **id** (Long, PK, AutoIncrement): 自增主鍵。
*   **userId** (String): 使用者 ID (Firebase UID)。
*   **packageName** (String): 對應 `AppInfoEntity` 的包名。
*   **isAllowed** (Boolean): 是否允許使用。`true` 代表白名單，`false` 代表黑名單（強制鎖定）。
*   **ruleType** (Enum): 規則類型。
    * `ALWAYS_ALLOWED`: 任何時候都能用（如：電話、字典）。
    * `FOCUS_ONLY`: 只有在「專注模式」啟動時才禁用的排除項。
    * `TIME_LIMITED`: 搭配時段設定。
*   **lastUpdated** (Long): 最後修改時間戳記，用於與 Firebase 同步比對。

### 🟦 C. `UserEntity` (使用者快取)
**用途**：紀錄當前登入者資訊與角色。
*   **uid** (String, PK): Firebase UID。
*   **role** (String): `PARENT` 或 `CHILD`。
*   **currentGroupId** (String?): 所屬家庭群組 ID。

---

## 2. 實體關係 (Relationships)

| 關聯對象 | 關係類型 | 說明 |
| :--- | :--- | :--- |
| **User <-> WhitelistRule** | **1 : N (一對多)** | 一個小孩擁有多條白名單規則。 |
| **AppInfo <-> WhitelistRule** | **1 : N (一對多)** | 一個 App 套用在不同小孩身上可能有不同的規則。 |
| **User <-> AppInfo** | **M : N (多對多)** | **核心邏輯**。透過 `WhitelistRule` 作為中間表 (Join Table)，連結使用者與其可用的應用程式。 |

---

## 3. Firebase 資料路徑 (Cloud Schema)

為了確保家長端設定後，小孩端能即時更新，Firebase 端的路徑設計如下。我們採用 **「以使用者為中心」** 的扁平化結構：

### 📁 路徑結構範例
```json
{
  "app_rules": {
    "{child_uid}": {
      "com_android_chrome": {
        "packageName": "com.android.chrome",
        "isAllowed": true,
        "ruleType": "FOCUS_ONLY",
        "lastUpdated": 1715000000
      },
      "com_tencent_ig": {
        "packageName": "com.tencent.ig",
        "isAllowed": false,
        "ruleType": "ALWAYS_BLOCKED",
        "lastUpdated": 1715000000
      }
    }
  }
}
```

### 📝 欄位與設計邏輯說明：
1.  **`app_rules` (Root Node)**：所有白名單規則的根節點。
2.  **`{child_uid}` (Key)**：使用小孩的 Firebase UID 作為第一層索引。
    *   *優點*：小孩端只需監聽 `app_rules/自己UID`，確保隱私且節省流量。
3.  **`package_name_key` (Key)**：由於 Firebase Key 不可包含點號 (`.`)，建議將包名中的點替換為底線（例如 `com.android.chrome` 變為 `com_android_chrome`）。
4.  **`isAllowed` (Boolean)**：家長是否允許該應用程式。
5.  **`ruleType` (String/Enum)**：規則類型（ALWAYS_ALLOWED, FOCUS_ONLY 等），必須與 `:core:model` 中的定義一致。
6.  **`lastUpdated` (Long)**：伺服器端最後更新的時間戳記。
    *   *用途*：當本地資料與雲端衝突時，以時間戳記較新者為準。


---

## 4. 資料流 (Data Flow)

1.  **掃描層 (Scanner)**：`:core:accessibility` 掃描系統安裝的 App，寫入本地 `AppInfoEntity`。
2.  **設定層 (UI)**：家長在 `:feature:app_management` 勾選白名單。
3.  **寫入層 (Repository)**：
    *   同時寫入本地 `WhitelistRuleEntity`。
    *   透過 `:core:network` 推送到 Firebase。
4.  **監控層 (Service)**：小孩開啟 App 時，`:core:accessibility` 攔截器檢查 `WhitelistRuleEntity`：
    *   若 `packageName` 不在白名單內 ➡️ 跳轉至攔截畫面。
    *   若是 `ALWAYS_ALLOWED` ➡️ 放行。