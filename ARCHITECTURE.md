# FocusApp 架構設計與運作說明文件

## 1. 系統架構總覽 (Architecture Overview)

FocusApp 採用 Google 官方推薦的 **現代 Android 架構 (Modern Android Architecture)** 與 **多模組化 (Multi-module)** 策略。
本架構的核心精神為 **「關注點分離 (Separation of Concerns)」** 與 **「單向資料流 (Unidirectional Data Flow, UDF)」**。

透過將系統拆分為 `:app`、`:feature` 與 `:core` 三大層級，我們確保了：
1. **開發平行化**：五位開發者可以各自在不同的模組開發，極大化減少 Git 合併衝突 (Merge Conflicts)。
2. **高可測試性**：業務邏輯與 UI 畫面分離，使得單元測試變得非常容易。
3. **擴展性與維護性**：底層改動不影響上層 UI，上層 UI 替換也不會破壞底層資料庫。

---

## 2. 模組分層解析 (Module Hierarchy)

專案嚴格遵守「由上而下」的單向依賴原則，上層可以呼叫下層，下層**絕對不可**反向呼叫上層。

### 🟩 應用程式層 (App Layer)
* **`:app`**
    * **角色**：專案的總樞紐與入口。
    * **職責**：
        1. 透過 `MainActivity` 啟動應用，並作為 Hilt `@AndroidEntryPoint`。
        2. 管理全局的 **Navigation (導航圖)**，負責將使用者從 `:feature:auth` (登入) 帶往 `:feature:schedule` (行程) 或 `:feature:focus` (專注)。
        3. 負責 Dagger Hilt 依賴注入的頂層組裝 (`FocusApplication`)。
    * **依賴規則**：依賴所有的 `:feature` 與 `:core` 模組，但本身不包含任何具體的業務邏輯。

### 🟧 功能畫面層 (Feature Layer)
*包含所有使用者看得見的 UI 畫面與狀態管理者 (ViewModel)。本層級內的模組**嚴禁互相依賴**。*
* **`:feature:auth`**：註冊與登入畫面，包含角色選擇（家長/小孩）。
* **`:feature:schedule`**：行事曆與任務清單畫面，負責任務的 CRUD 與家長審核介面。
* **`:feature:focus`**：專注計時器畫面，包含計時與攔截邏輯。
* **`:feature:rewards`**：BABY 幣累積、願望清單、家長審核與 AI 建議畫面。
* **`:feature:group`**：家長與小孩的關係綁定介面（邀請碼/狀態）。
* **`:feature:app_management`**：手機 App 黑白名單的列表展示與管控 UI。
* **`:feature:dashboard`**：專注數據統計圖表與 AI 每週動機回報畫面。
* **`:feature:settings`**：帳號切換與解除綁定等設定畫面。
* **職責**：使用 **Jetpack Compose** 繪製無狀態 (Stateless) UI，並透過 ViewModel 訂閱來自 `:core:data` 的資料流 (`Flow`)。

### 🟦 核心基礎層 (Core Layer)
*應用程式的「大腦與臟器」，提供跨功能共用的邏輯、資料庫與系統服務。*

**A. 資料調度區 (Data Handling)**
* **`:core:data`**：**最關鍵的模組**。包含所有的 `Repository`（如 `TaskRepository`, `FocusRepository`）。它是 Feature 層獲取資料的**唯一合法管道**，負責決定資料該從本地端還是雲端拿。
* **`:core:database`**：底層本地資料庫。實作 Room Database 與 DAO。
* **`:core:datastore`**：輕量級本地儲存。實作 Preferences DataStore，用來存儲「家長模式 PIN 碼」或「深色主題設定」。
* **`:core:network`**：遠端網路通訊。實作 Firebase Realtime Database 邏輯，處理跨裝置資料同步。

**B. 系統與共用服務區 (System & Shared)**
* **`:core:accessibility`**：**本專案核心技術亮點**。實作 Android `AccessibilityService`，在背景默默監聽系統事件，執行「跳轉攔截」邏輯。
* **`:core:ui`**：共用的 Compose UI 元件庫（如：自定義按鈕、主題色盤、字體排版）。
* **`:core:common`**：共用的純粹邏輯工具（如：時間戳記轉換工具、日誌系統）。
* **`:core:ai`**：AI 邏輯封裝（如：建議幣值計算、數據分析建議）。
* **`:core:model` (純 Kotlin)**：專案的「通用字典」。定義所有的 Data Class（如 `Task`, `FocusSession`, `User`, `AppRule`），**所有模組都必須依賴它**。

---

## 3. 核心運作方式與資料流 (Core Operations & UDF)

FocusApp 的運作嚴格遵守**單向資料流 (UDF)**：
* **狀態 (State) 向下流動**：從 Repository -> ViewModel -> Compose UI。
* **事件 (Event) 向上傳遞**：從 Compose UI (點擊按鈕) -> ViewModel -> Repository。

### 📍 情境一：新增一個任務 (行程模組)
1. **[UI 層]** 使用者在 `:feature:schedule` 輸入任務名稱並點擊「新增」。
2. **[ViewModel]** `ScheduleViewModel` 接收到 `AddTaskEvent`，呼叫 `TaskRepository.insertTask(task)`。
3. **[Data 層]** `:core:data` 中的 `TaskRepository` 呼叫 `:core:database` 裡的 `TaskDao` 將資料存入 Room SQLite。
4. **[UI 更新]** Room 資料庫更新後，自動觸發 `Flow<List<Task>>` 發送新資料。ViewModel 接收後更新 `UiState`，Compose 畫面瞬間自動重繪，顯示出新任務。

### 📍 情境二：專注模式攔截 (Accessibility 系統服務)
1. **[背景監聽]** 使用者開始專注後，跳出 App 並試圖打開 YouTube。
2. **[服務觸發]** `:core:accessibility` 的 `FocusAccessibilityService` 捕捉到視窗切換事件 (`TYPE_WINDOW_STATE_CHANGED`)。
3. **[狀態查驗]** 服務向 `:core:data` 的 `FocusRepository` 查詢：「目前是否處於專注狀態？目標 App 是否在白名單內？」
4. **[執行攔截]** 若判定違規，服務立刻觸發系統 `Intent`，強制將畫面導回 FocusApp 的「警告/嚴格模式攔截畫面」(`:feature:focus` 或 `:feature:settings`)。

---

## 4. 全域編譯與版本控制策略 (Global Build Configuration)
為貫徹 DRY (Don't Repeat Yourself) 原則，本專案採用 **「根目錄統一配置」** 策略。

* **統一 SDK 與 Java 版本**：專案根目錄的 `build.gradle.kts` 已透過 `subprojects` 攔截器，將所有模組統一設定為 `compileSdk = 36`, `minSdk = 26`, 且強制 Java 與 Kotlin 編譯器皆使用 **Java 17 (JVM Target)**。
* **Gradle Daemon Toolchain 管理**：專案已遷移至 Gradle 現代化管理模式。執行編譯的環境（Gradle JDK）透過 `gradle/gradle-daemon-jvm.properties` 統一指定為 **JDK 21**。這確保了開發、IDE 與 CI 伺服器使用完全一致的執行環境。
* **子模組極簡化**：在新增任何 `:feature` 或 `:core` 模組時，其內部的 `build.gradle.kts` **嚴禁**重複宣告 `compileSdk` 或 `compileOptions`。
    * **Android 模組**的 `android { ... }` 區塊只能留下 `namespace`。
    * **純 Kotlin 模組**完全不需要 `android` 區塊，只需宣告 plugins 與 dependencies。

## 5. 團隊協作防呆指南 (Developer Guidelines)

為確保五人團隊不會將架構寫壞，請遵守以下「三不原則」：

1. **Feature 互不相見**：`:feature:schedule` 絕對不可以 `implementation(project(":feature:focus"))`。如果行程需要跳轉到專注畫面，請交由 `:app` 模組的 Navigation 統一處理。
2. **繞過 Data 層是死罪**：Feature 模組絕對不可以跳過 `:core:data` 直接去呼叫 `:core:database` 或是 `:core:network`。所有的資料請求都必須經過 Repository 這個守門員。
3. **Model 保持純潔**：`:core:model` 是純 Kotlin 模組 (`jvm-library`)，裡面絕對不能出現任何 `import android...` 或 `import androidx...` 的程式碼。