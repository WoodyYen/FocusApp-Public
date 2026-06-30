# Module dependency graph

## `:app`

```mermaid
---
config:
  layout: elk
  elk:
    nodePlacementStrategy: SIMPLE
    spacing:
      nodeNode: 80
      edgeNode: 40
      edgeEdge: 30
---
graph TB
  subgraph :feature
    direction TB
    :feature:auth[auth]:::android-feature
    :feature:schedule[schedule]:::android-feature
    :feature:focus[focus]:::android-feature
    :feature:rewards[rewards]:::android-feature
    :feature:group[group]:::android-feature
    :feature:app_management[app_management]:::android-feature
    :feature:dashboard[dashboard]:::android-feature
    :feature:settings[settings]:::android-feature
  end

  subgraph :core
    direction TB
    :core:accessibility[accessibility]:::android-library
    :core:common[common]:::jvm-library
    :core:data[data]:::android-library
    :core:database[database]:::android-library
    :core:datastore[datastore]:::android-library
    :core:model[model]:::jvm-library
    :core:network[network]:::android-library
    :core:ui[ui]:::android-library
    :core:ai[ai]:::jvm-library
  end

  :app[app]:::android-application

  %% 隱形線條：強制 Feature 壓在 Core 上方
  :feature:auth ~~~ :core:accessibility
  :feature:focus ~~~ :core:common
  :feature:settings ~~~ :core:database

  %% ==========================================
  %% 1. App 依賴 (負責將所有模組綁定，包含 Dagger Hilt 注入)
  %% ==========================================
  :app -.-> :core:data
  :app -.-> :core:model
  :app -.-> :core:ui
  :app -.-> :core:common
  :app -.-> :core:accessibility
  :app -.-> :feature:auth
  :app -.-> :feature:schedule
  :app -.-> :feature:focus
  :app -.-> :feature:rewards
  :app -.-> :feature:group
  :app -.-> :feature:app_management
  :app -.-> :feature:dashboard
  :app -.-> :feature:settings

  %% ==========================================
  %% 2. Feature 依賴 (UI 畫面需要資料、共用元件與工具)
  %% ==========================================
  :feature:auth -.-> :core:data
  :feature:auth -.-> :core:model
  :feature:auth -.-> :core:ui
  :feature:auth -.-> :core:common

  :feature:schedule -.-> :core:data
  :feature:schedule -.-> :core:model
  :feature:schedule -.-> :core:ui
  :feature:schedule -.-> :core:common

  :feature:focus -.-> :core:data
  :feature:focus -.-> :core:model
  :feature:focus -.-> :core:ui
  :feature:focus -.-> :core:common

  :feature:rewards -.-> :core:data
  :feature:rewards -.-> :core:model
  :feature:rewards -.-> :core:ui
  :feature:rewards -.-> :core:common
  :feature:rewards -.-> :core:ai

  :feature:group -.-> :core:data
  :feature:group -.-> :core:model
  :feature:group -.-> :core:ui
  :feature:group -.-> :core:common

  :feature:app_management -.-> :core:data
  :feature:app_management -.-> :core:model
  :feature:app_management -.-> :core:ui
  :feature:app_management -.-> :core:common

  :feature:dashboard -.-> :core:data
  :feature:dashboard -.-> :core:model
  :feature:dashboard -.-> :core:ui
  :feature:dashboard -.-> :core:common
  :feature:dashboard -.-> :core:ai

  :feature:settings -.-> :core:data
  :feature:settings -.-> :core:model
  :feature:settings -.-> :core:ui
  :feature:settings -.-> :core:common

  %% ==========================================
  %% 3. Accessibility 特殊服務 (背景攔截器)
  %% ==========================================
  :core:accessibility -.-> :core:data
  :core:accessibility -.-> :core:model
  :core:accessibility -.-> :core:ui
  :core:accessibility -.-> :core:common

  %% ==========================================
  %% 4. Data 層依賴 (Data 是大腦，負責協調各種資料來源)
  %% ==========================================
  :core:data -.-> :core:common
  :core:data --> :core:database
  :core:data --> :core:datastore
  :core:data --> :core:model
  :core:data --> :core:network

  %% ==========================================
  %% 5. 基礎建設層 (底層只認識模型與通用邏輯)
  %% ==========================================
  :core:database --> :core:model
  :core:database -.-> :core:common

  :core:datastore --> :core:model
  :core:datastore -.-> :core:common

  :core:network --> :core:model
  :core:network -.-> :core:common

  :core:ui --> :core:model
  :core:ui -.-> :core:common

classDef android-application fill:#CAFFBF,stroke:#000,stroke-width:2px,color:#000;
classDef android-feature fill:#FFD6A5,stroke:#000,stroke-width:2px,color:#000;
classDef android-library fill:#9BF6FF,stroke:#000,stroke-width:2px,color:#000;
classDef android-test fill:#A0C4FF,stroke:#000,stroke-width:2px,color:#000;
classDef jvm-library fill:#BDB2FF,stroke:#000,stroke-width:2px,color:#000;
classDef unknown fill:#FFADAD,stroke:#000,stroke-width:2px,color:#000;
```
