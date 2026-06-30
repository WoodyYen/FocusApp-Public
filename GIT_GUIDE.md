# 🌿 FocusApp Git/GitHub 團隊協作規範

為了維持 `FocusApp` 代碼庫的整潔，並確保五人開發時不互相覆蓋進度，請所有成員嚴格遵守以下 Git 協作流程。

---

## 1. 分支策略 (Branching Strategy)

本專案採用 **GitHub Flow**，原則上只有一個長期分支：

*   **`main` (正式分支)**：始終保持可編譯、可運行的狀態。嚴禁直接在 `main` 上進行 `commit`。

### 📌 功能分支命名規範
當你要開發新功能或修復 Bug 時，請從 `main` 拉出新分支，命名格式如下：
*   **功能開發**：`feature/功能名稱` (例如：`feature/timer-ui`, `feature/room-db`)
*   **錯誤修復**：`bugfix/問題描述` (例如：`bugfix/login-crash`)
*   **文件更新**：`docs/內容` (例如：`docs/git-guide`)
*   **重構代碼**：`refactor/模組名` (例如：`refactor/core-data`)

---

## 2. 提交規範 (Commit Message)

為了讓開發歷史一目了然，請遵守 **Conventional Commits** 格式：
`類型: 簡短描述 (相關模組)`

*   **`feat`**: 新功能 (Feature)
*   **`fix`**: 修復 Bug
*   **`docs`**: 僅文件變更
*   **`style`**: 不影響程式邏輯的格式變更 (空白、格式化、分號等)
*   **`refactor`**: 重構 (既非修復也非功能增加)
*   **`chore`**: 構建過程或輔助工具的變更 (如 Gradle 依賴更新)

**範例：**
*   `feat: 實作專注計時器 UI (:feature:focus)`
*   `fix: 修正資料庫重複插入 Task 的問題 (:core:database)`
*   `chore: 更新 Compose 到 1.5.0 版本`

---

## 3. 合併流程 (Pull Request & Code Review)

所有代碼進入 `main` 分支前，必須經過 **Pull Request (PR)** 流程：

1.  **Push 分支**：將你的本地分支推送到 GitHub。
2.  **建立 PR**：在 GitHub 頁面點擊 "New pull request"。
    *   **標題**：同 Commit 規範。
    *   **內容**：簡述你做了什麼、影響了哪些模組、有沒有需要注意的地方。
3.  **Code Review (同儕審查)**：
    *   每則 PR 至少需要 **1 名其他組員** 的 `Approve` 才能合併。
    *   若有衝突，由 **PR 提出者** 負責在本地解完衝突並重新推送到該分支。
4.  **合併 (Merge)**：審查通過後，建議使用 **"Squash and merge"**（將所有細碎的 commit 壓縮成一個），保持 `main` 分支的線性整潔。

---

## 4. 防範衝突的小技巧

*   **頻繁 Pull**：開始工作前、或要推代碼前，先 `git pull origin main`，確保你的基礎是最新的。
*   **原子化開發**：一個分支只做一件事。不要在開發「登入畫面」的分支順便去修「設定頁面」的文字。
*   **溝通**：如果你要改動到 `:core:model` 或 `:core:data` 等公用模組，請先在群組告知，因為這最容易引發衝突。

---

## 5. 常用指令速查

```bash
# 1. 建立並切換新分支
git checkout -b feature/your-feature

# 2. 暫存變更
git add .

# 3. 提交
git commit -m "feat: 描述內容"

# 4. 推送到 GitHub
git push origin feature/your-feature

# 5. 如果 main 有更新，同步到自己的分支 (Rebase)
git checkout feature/your-feature
git pull --rebase origin main
```
