# 🚀 FocusApp 團隊協作開發手冊

這份手冊旨在幫助組員理解本專案的 **多模組架構** 以及 **開發規範**。在動手寫程式碼前，請務必詳閱。

---

## 1. 三層架構：誰該做什麼？

為了讓五個人開發時互不干擾，我們把 App 拆成三個等級：

### 🟩 應用程式層 (`:app`) —— **「總機與膠水」**
* **角色**：它是 App 的入口，負責把所有功能模組黏在一起。
* **腳色**：管理 **全域導航 (Navigation)** 與 **依賴注入 (Hilt)** 的頂層配置。
* **互動**：它認識所有人，但幾乎沒有業務邏輯。

### 🟧 功能畫面層 (`:feature:xxx`) —— **「店面櫃台」**
* **角色**：使用者看得到的畫面 (Compose UI) 與控制畫面的邏輯 (ViewModel)。
* **限制**：**模組之間禁止互相引用**（例如：`:feature:auth` 不能直接呼叫 `:feature:schedule`）。如果需要換頁，請透過 `:app` 處理。
* **互動**：只跟底下的 `:core` 層拿資料。

### 🟦 核心基礎層 (`:core:xxx`) —— **「大腦與臟器」**
* **角色**：處理資料儲存、網路連線、系統服務（攔截 App）與共用工具。
* **重點模組**：
    * **`:core:model`**：定義所有人的「共通字典」（Task, User 等 Data Class）。
    * **`:core:data`**：**唯一合法的資料來源**。所有畫面要拿資料，都必須經過這裡的 `Repository`。

---

## 2. 全域編譯與版本控制 (Gradle 運作)

為了避免大家各自亂加版本導致衝突，我們採用 **「中控化」** 管理：

1. **統一版本**：所有依賴版本（如 Compose, Room, Hilt）都寫在根目錄的 `gradle/libs.versions.toml`。
2. **極簡化配置**：當你開啟各模組的 `build.gradle.kts` 時，你會發現內容很少。
    * **禁止**：手動在子模組寫 `compileSdk`, `minSdk`, `targetSdk` 或 Java 版本。
    * **原因**：根目錄的 `build.gradle.kts` 已經透過 `subprojects` 自動幫所有模組設定好了。
3. **JDK 自動化管理 (Toolchain)**：
    * 我們啟用了 **Gradle Daemon Toolchain**。你**不需要**手動在 Android Studio 設定中選擇 Gradle JDK 版本。
    * 系統會根據 `gradle/gradle-daemon-jvm.properties` 自動下載或選取 **JDK 21** 來執行編譯，確保所有人的環境完全一致。
4. **如果你要加新 Library**：請先去 `libs.versions.toml` 定義，再到你的模組內 `implementation(libs.xxx)`。

---

## 3. 功能開發建議與順序

請根據你分配到的功能，參考以下開發路徑：

### 📍 分工 1：專注模式 (計時器 + 攔截)
* **涉及模組**：`:feature:focus` (UI), `:core:accessibility` (攔截邏輯), `:core:data` (狀態記錄)。
* **建議順序**：
    1. 在 `:core:model` 定義 `FocusSession` 模型。
    2. 在 `:core:accessibility` 實作系統服務，監聽視窗切換。
    3. 在 `:core:data` 建立 `FocusRepository` 判斷是否該攔截。
    4. 最後開發 `:feature:focus` 的倒數畫面。

### 📍 分工 2：群組與關係 (家長/小孩關係 + 通知)
* **涉及模組**：`:feature:group` (UI), `:core:network` (Firebase), `:core:data` (關係管理)。
* **建議順序**：
    1. 在 `:core:network` 實作 Firebase Realtime Database 的讀寫。
    2. 在 `:core:data` 實作邀請碼產生與驗證邏輯。
    3. 開發 `:feature:group` 的邀請與收件匣 UI。

### 📍 分工 3：行程管理 (家長與小孩雙方)
* **涉及模組**：`:feature:schedule` (UI), `:core:database` (Room), `:core:data` (任務權限)。
* **建議順序**：
    1. 在 `:core:database` 建立 `TaskDao` 與資料表。
    2. 在 `:core:data` 實作 `TaskRepository`（需包含判斷目前使用者是家長還是小孩的邏輯）。
    3. 開發 `:feature:schedule` 的 CRUD 畫面。

### 📍 分工 4：帳號與主導航 (登入 + 主頁 + 引導)
* **涉及模組**：`:feature:auth` (UI), `:app` (導航與主頁), `:core:datastore` (登入狀態)。
* **建議順序**：
    1. 在 `:core:datastore` 實作使用者角色（Parent/Child）的本地持久化。
    2. 開發 `:feature:auth` 的註冊/角色選擇流程。
    3. 在 `:app` 的 `MainActivity` 建立 `NavHost` 串連所有模組。

### 📍 分工 5：獎勵與任務系統 (經濟系統)
* **涉及模組**：`:feature:rewards` (UI), `:core:ai` (建議邏輯), `:core:data` (幣值更新)。
* **建議順序**：
    1. 在 `:core:model` 定義 `WishItem` 與 `BabyCoin` 結構。
    2. 在 `:core:ai` 寫入計算建議幣值的算法。
    3. 開發 `:feature:rewards` 的願望清單與兌換 UI。

---

## 4. 開發三大鐵律 (The Three No's)

1. **不可繞過 Data 層**：ViewModel 只能呼叫 `Repository`，不可以跳過它直接去動 `Dao` 或 `Firebase`。
2. **不可跨模組依賴**：Feature A 絕對不能 import Feature B。
3. **不可在 Model 寫 Android 代碼**：`:core:model` 必須是純 Kotlin，這樣單元測試才跑得快。

**如果你不確定程式碼該放哪裡，請先在群組討論，不要直接亂塞！**
