# 狼人殺 Telegram 機器人

這是一個使用 Kotlin 和 Spring Boot 建立的 Telegram 狼人殺遊戲機器人。

## 功能

*   在 Telegram 群組中建立新的狼人殺遊戲。
*   允許玩家加入遊戲。
*   自動分配角色（狼人、預言家、村民）。
*   透過私訊將角色告知玩家。
*   管理遊戲的基本狀態（等待玩家、進行中）。

## 設定指南

### 必要條件

*   Java 17 或更高版本。
*   Gradle 8.x 或更高版本。

### 步驟

1.  **取得 Telegram Bot Token**
    *   在 Telegram 中找到 `@BotFather`。
    *   輸入 `/newbot` 指令並按照提示操作。
    *   BotFather 會提供您一個獨特的 token，請妥善保管。

2.  **設定專案**
    *   複製此專案：`git clone <repository-url>`
    *   導覽至專案目錄：`cd werewolf-bot`
    *   開啟 `src/main/resources/application.properties` 檔案。
    *   將您的 bot token 和 username 填入對應的欄位：
        ```properties
        telegram.bot.username=<your-bot-username>
        telegram.bot.token=<your-bot-token>
        ```

3.  **執行應用程式**
    *   使用 Gradle 執行應用程式：
        ```bash
        ./gradlew bootRun
        ```
    *   您的機器人現在應該已經上線了。

## 使用方法

將您的機器人新增到一個 Telegram 群組中，並使用以下指令：

*   `/start`：在目前的群組中建立一個新的狼人殺遊戲。
*   `/join`：加入目前正在等待玩家的遊戲。
*   `/startgame`：開始遊戲。遊戲需要至少 5 名玩家才能開始。遊戲開始後，所有玩家都會收到自己的角色私訊。

## 遊戲流程

```mermaid
graph TD
    A[使用者在群組中輸入 /start] --> B{遊戲是否已在進行？};
    B -- 是 --> C[傳送「遊戲已在進行中」訊息];
    B -- 否 --> D[建立新遊戲];
    D --> E[傳送「新遊戲已建立」訊息];

    subgraph 玩家加入階段
        F[使用者輸入 /join] --> G{遊戲是否正在等待玩家？};
        G -- 是 --> H{玩家是否已加入？};
        G -- 否 --> I[傳送「遊戲已開始」訊息];
        H -- 是 --> J[傳送「您已加入」訊息];
        H -- 否 --> K[將玩家加入遊戲];
        K --> L[傳送「<玩家名稱> 已加入」訊息];
    end

    M[使用者輸入 /startgame] --> N{玩家人數是否足夠？};
    N -- 是 --> O[開始遊戲];
    N -- 否 --> P[傳送「玩家人數不足」訊息];
    O --> Q[分配角色];
    Q --> R[透過私訊傳送角色];
    R --> S[傳送「遊戲已開始」訊息];
```
