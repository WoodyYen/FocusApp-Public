---
config:
  layout: elk
  elk:
    nodePlacementStrategy: SIMPLE
---
graph TB
subgraph :feature
direction TB
:feature:calendar[calendar]:::android-library
:feature:focus[focus]:::android-library
:feature:settings[settings]:::android-library
:feature:space[space]:::android-library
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

%% App 層的依賴 (負責將所有拼圖組合起來)
:app -.-> :core:data
:app -.-> :core:model
:app -.-> :core:ui
:app -.-> :feature:calendar
:app -.-> :feature:focus
:app -.-> :feature:settings
:app -.-> :feature:space
:app -.-> :core:accessibility

%% Feature 層的依賴 (UI 畫面需要資料與共用元件)
:feature:calendar -.-> :core:data
:feature:calendar -.-> :core:model
:feature:calendar -.-> :core:ui

:feature:focus -.-> :core:data
:feature:focus -.-> :core:model
:feature:focus -.-> :core:ui

:feature:settings -.-> :core:data
:feature:settings -.-> :core:model
:feature:settings -.-> :core:ui

:feature:space -.-> :core:data
:feature:space -.-> :core:model
:feature:space -.-> :core:ui

%% Accessibility 特殊服務 (背景攔截器)
:core:accessibility -.-> :core:data
:core:accessibility -.-> :core:model

%% Data 層的依賴 (Data 是大腦，負責協調各種資料來源)
:core:data --> :core:common
:core:data --> :core:database
:core:data --> :core:datastore
:core:data --> :core:model
:core:data --> :core:network

%% 基礎建設層 (底層只認識模型與通用邏輯)
:core:database --> :core:model
:core:datastore --> :core:model
:core:network --> :core:common
:core:network --> :core:model
:core:ui --> :core:model

classDef android-application fill:#CAFFBF,stroke:#000,stroke-width:2px,color:#000;
classDef android-feature fill:#FFD6A5,stroke:#000,stroke-width:2px,color:#000;
classDef android-library fill:#9BF6FF,stroke:#000,stroke-width:2px,color:#000;
classDef jvm-library fill:#BDB2FF,stroke:#000,stroke-width:2px,color:#000;
classDef unknown fill:#FFADAD,stroke:#000,stroke-width:2px,color:#000;