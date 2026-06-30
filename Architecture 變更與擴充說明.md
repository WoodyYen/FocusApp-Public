# 🤖 FocusApp 架構變更與擴充設計 (V2)

基於最新版本的 App 互動流程圖，FocusApp 從原本的「個人效率工具」正式轉變為「**親子互動與雙端狀態同步的管控平台**」。此變更高度依賴帳戶角色（家長/小孩）的權限劃分與遠端資料庫（Firebase）的即時同步。

---

## 1. 專案總覽變更 (Project Overview Updates)
* **核心功能更新**：
    1. **移除**：多人專注虛擬空間。
    2. **新增：雙端角色系統**（家長端與小孩端邏輯分離與權限控制）。
    3. **新增：關係綁定系統**（邀請碼/帳號配對與狀態同意機制）。
    4. **新增：任務與經濟系統**（BABY 幣累積、願望清單許願、家長審核與 AI 建議幣值）。
    5. **新增：應用程式管控清單**（家長端雲端設定黑/白名單，小孩端 `AccessibilityService` 依此執行攔截）。
    6. **新增：數據統計與 AI 報表**（每週專注數據視覺化圖表與 AI 動機分析）。

---

## 2. Feature 層模組擴充與調整 (UI & Presentation Layer)
對應首頁的六大互動區塊，`:feature` 層需要進行以下重構：

### 🟢 移除的模組
* 🗑️ **`:feature:space`**：多人虛擬空間已廢棄。

### 🟡 新增的模組
* ➕ **`:feature:auth`**：處理註冊/登入，以及**角色選擇**（身分為家長或小孩）。
* ➕ **`:feature:group`**：對應「群組」。處理發送邀請、接收/拒絕邀請的 UI 與邏輯。
* ➕ **`:feature:rewards`**：對應「獎勵&任務」。處理 BABY 幣的累積與消耗、願望清單（許願/兌換）、家長審核介面、以及 AI 建議數值呈現。
* ➕ **`:feature:app_management`**：對應「個人」。處理手機 App 黑白名單的列表展示與家長端權限切換 UI。
* ➕ **`:feature:dashboard`** (或 `:feature:stats`)：對應「其他」中的成長紀錄。展示專注與任務統計圖表、AI 每週回報。

### 🔵 修改的模組
* 🔄 **`:feature:calendar` ➡️ 擴充為 `:feature:schedule`**：對應「行程」。除了原本的 CRUD，需加入**權限判斷**（家長可幫小孩加行程）與**狀態審核**（家長點擊「已完成」才發放額外 BABY 幣）。
* 🔄 **`:feature:focus`**：對應「專注」。維持計時與攔截警告，但需結合 `:core:data` 中的計時回調，將專注時間轉換為 BABY 幣並寫入資料庫。
* 🔄 **`:feature:settings`**：擴充「切換帳號（家長切換不同小孩的數據）」與「移除寶貝」的設定功能。

---

## 3. Core 層模組擴充與調整 (Business Logic & Shared Resources)
為了支撐複雜的雙端同步與新功能，Core 層需大幅擴充 Data Model 與 Repository。

### 🔧 `:core:model` (資料模型擴充)
需新增以下純 Data Class：
* `User`: 包含 `userId`, `role` (Parent/Child), `babyCoins` 餘額。
* `Relationship`: 紀錄 ParentID 與 ChildID 的綁定狀態 (Pending/Accepted)。
* `AppRule`: 紀錄應用程式的包名 (Package Name) 以及狀態 (Blacklist/Whitelist/Default)。
* `WishItem`: 紀錄願望名稱、連結、所需幣值、兌換狀態。
* `ScheduleItem` / `TaskItem`: 新增 `requiresParentApproval` (Boolean), `rewardCoins` (Int), `status` 等欄位。

### 📡 `:core:network` (遠端同步強化)
由於家長與小孩在不同設備上，Firebase 的重要性大幅提升：
* 需要實作監聽 (Flow/SnapshotListener) 來即時同步 **黑白名單更新**、**任務完成狀態**、**願望清單審核結果**。

### 💾 `:core:data` (資料窗口擴充)
新增以下 Repository Interface 與實作：
* `UserRepository`：管理當前登入者角色與 BABY 幣餘額。
* `RelationRepository`：處理綁定邀請、接受/拒絕邏輯。
* `RewardRepository`：處理願望清單、BABY 幣扣款與家長端審核邏輯。
* `AppControlRepository`：協調 Firebase 雲端黑白名單與本地資料庫的同步。

### 🛡️ `:core:accessibility` (攔截邏輯修改)
* **行為變更**：原本可能只依賴本地設定，現在必須即時讀取由 `AppControlRepository` (來自家長端雲端同步) 提供的黑白名單，決定是否觸發跳轉攔截。

### 🧠 新增 `:core:ai` (可選)
* 處理「AI 預設建議幣值計算」與「結合 AI 產生視覺化每週回報」的邏輯封裝（如果這些計算是在 Client 端呼叫 API，則建立此模組；若由後端處理，則併入 `:core:network`）。