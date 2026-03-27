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
    :feature:calendar[calendar]:::android-feature
    :feature:focus[focus]:::android-feature
    :feature:settings[settings]:::android-feature
    :feature:space[space]:::android-feature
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
  end

  :app[app]:::android-application

  %% 隱形線條：強制 Feature 壓在 Core 上方
  :feature:calendar ~~~ :core:accessibility
  :feature:focus ~~~ :core:common
  :feature:settings ~~~ :core:database
  :feature:space ~~~ :core:network

  %% ==========================================
  %% 1. App 依賴 (負責將所有模組綁定，包含 Dagger Hilt 注入)
  %% ==========================================
  :app -.-> :core:data
  :app -.-> :core:model
  :app -.-> :core:ui
  :app -.-> :core:common
  :app -.-> :core:accessibility
  :app -.-> :feature:calendar
  :app -.-> :feature:focus
  :app -.-> :feature:settings
  :app -.-> :feature:space

  %% ==========================================
  %% 2. Feature 依賴 (UI 畫面需要資料、共用元件與工具)
  %% ==========================================
  :feature:calendar -.-> :core:data
  :feature:calendar -.-> :core:model
  :feature:calendar -.-> :core:ui
  :feature:calendar -.-> :core:common

  :feature:focus -.-> :core:data
  :feature:focus -.-> :core:model
  :feature:focus -.-> :core:ui
  :feature:focus -.-> :core:common

  :feature:settings -.-> :core:data
  :feature:settings -.-> :core:model
  :feature:settings -.-> :core:ui
  :feature:settings -.-> :core:common

  :feature:space -.-> :core:data
  :feature:space -.-> :core:model
  :feature:space -.-> :core:ui
  :feature:space -.-> :core:common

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

%% App deps: index 4..12
linkStyle 4,5,6,7,8,9,10,11,12 stroke:#FF3B30,stroke-width:2px;

%% Feature deps: index 13..28
linkStyle 13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28 stroke:#007AFF,stroke-width:2px;
```
