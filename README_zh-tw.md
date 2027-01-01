<p align="center">
  <img src="docs/icon.png" width="160" alt="Meteor I18n Support">
</p>

<h1 align="center">Meteor I18n Support</h1>

<p align="center"><a href="./README.md">简体中文</a> · 繁體中文 · <a href="./README_en-us.md">English</a></p>

<p align="center">
  <img src="https://img.shields.io/github/repo-size/xjjakm/Meteor-I18n-Support-plugin" alt="repo-size">
  <img src="https://img.shields.io/github/downloads/xjjakm/Meteor-I18n-Support-plugin/total" alt="Downloads">
  <img src="https://img.shields.io/github/languages/code-size/xjjakm/Meteor-I18n-Support-plugin" alt="GitHub code size in bytes">
  <img src="https://img.shields.io/github/license/xjjakm/Meteor-I18n-Support-plugin?logo=mdBook&color=FF8C00" alt="license">
</p>

> 本倉庫現開放接受問題回報(issues)和拉取請求(pull requests)，從本倉庫下載的mod的bug和翻譯問題請務必提交到本倉庫，因為這個分支的程式碼和yalu的差別非常大。

#### 這個插件為Meteor本體添加了lang語言檔案支援，使大部分文字可以進行非硬編碼更改
#### 這個復刻添加了繁體中文(台灣)語言支援，且只支援最新版本
### 怎麼用？
1. 從 Actions 或 Releases 中下載對應正確mc版本的mod
2. 下載對應版本的 meteor 本體（還需 fabric api（模組版本 ≥26.2-5））
3. 把這個mod加入mods資料夾

### 注意事項
- ！！！本插件對遊戲版本有較為嚴格的要求
- ！！！本插件未進行全面的測試，與其他插件一起使用時可能小機率存在衝突，若遊戲崩潰，可以嘗試將本插件刪除，也可以提交問題回報
- ！！！本插件現已適配 [Catppuccin addon](https://github.com/X-C-0/catppuccin-addon) 和 [Meteor+](https://github.com/MeteorClientPlus/MeteorPlus) 的相關內容，如果遇到這兩個插件一起執行而導致的問題請上報
- ！！！本插件可以同步支援其他Meteor插件 執行時未翻譯的文字會記錄到 `meteori18n/miss/xx_xx.json`，翻譯後放入 `meteori18n/lang/xx_xx.json` 即可
- ！！！本插件不會預設適配已經漢化過的Meteor用戶端
- ！！！[MeteorCN](https://github.com/dingzhen-vape/MeteorCN)不會再更新了

### 特性
- Meteor本體的語言檔案是透過硬編碼的方式實現的，即在程式碼中直接寫死了所有文字。

- 本分支現改回原本的翻譯方式（mixins直改系統已在`26.2-8`移除，通用翻譯表於`26.2-9`移除）

翻譯方式：Translator 語言檔案系統（標準 key-value）
**檔案：** [zh_cn.json](src/main/resources/assets/yalu/lang/zh_cn.json) / [zh_tw.json](src/main/resources/assets/yalu/lang/zh_tw.json) / [en_us.json](src/main/resources/assets/yalu/lang/en_us.json) 

**核心類別：** [Translator.java](src/main/java/com/yalu/addon/Translator.java) + [TransEngine.java](src/main/java/com/yalu/addon/util/TransEngine.java) + [KeyBuilder.java](src/main/java/com/yalu/addon/util/KeyBuilder.java) + 各 Mixin（ModuleMixin、SettingMixin、CategoryMixin、TabMixin 等）

**原理：** 透過 Minecraft 的 `ResourceManager` 載入標準 JSON 語言檔案，建立 `key → 翻譯` 的 HashMap。各類 Mixin 在物件初始化時呼叫 `TRANSLATOR.Translate(key, fallbackName)` 替換欄位（如 `title`、`description`、`name`）。

**覆蓋範圍（共 5295 條鍵，三份語言檔案一致）：**

| 前綴 | 鍵數 | 覆蓋內容 |
| ---- | ---- | -------- |
| `Module` | 725 | 模組名、模組描述、設定分組名（含 Meteor+ / Meteor-I18n-Support） |
| `Setting` | 3245 | 設定名與描述（含 Meteor+、HUD / Config / GUI 主題的獨立設定） |
| `Gui` | 489 | 通用 GUI 文字、標籤、分節標題、佔位符 |
| `Dropdown` | 340 | 下拉式選單選項（Meteor 與 Catppuccin 主題） |
| `Particles` | 129 | 粒子選擇介面標題與粒子名稱 |
| `font` | 108 | 字型選擇介面的字型名稱、字型類型與 Select 按鈕 |
| `Command` | 86 | 43 條指令 × 標題/描述（Meteor 39 + Meteor+ 4） |
| `Button` | 58 | Meteor GUI 按鈕 |
| `Hud` | 30 | 15 個 HUD 元素 × 名稱/描述 |
| `hud_preset` | 22 | HUD 預設名稱 |
| `meteori18n` | 32 | 插件自身指令輸出與聊天前綴 |
| `about` | 9 | 關於頁面 |
| `Category` | 8 | 模組分類 |
| `Tab` | 7 | 分頁 |
| `mixinButton` | 6 | 原版樣式注入按鈕 |
| `modmenu` | 1 | ModMenu 整合 |

**鍵格式：**
- 模組：`Module.{來源}.{模組}` / `.Description`；設定分組：`Module.{來源}.{模組}.{分組}.name`
- 設定：`Setting.{來源}.{設定}` / `.Description`；獨立分組：`Setting.{hud|config|gui_theme}.{分組}.name`
- 指令：`Command.{來源}.{指令}.title` / `.description`
- HUD 元素：`Hud.{來源}.{分組}.{元素}.name` / `.description`
- HUD 預設：`hud_preset.{來源}.{元素}.{預設}.name`
- 分類 / 分頁：`Category.Meteor.{分類}`、`Tab.Meteor.{分頁}`
- 字型：`font.Meteor.{字型名稱}`、`font.Meteor.{regular|bold|italic|bold_italic|select}`
- 粒子：`Particles.Meteor.{粒子id}`；粒子選擇介面標題固定為 `Particles.Meteor.Title`

`{來源}` 由插件的 `addon.name` 推導（`Meteor`、`Meteor+`、`Meteor-I18n-Support` 等）；分類與分頁固定使用 `Meteor` 前綴。

**多插件前綴支援：** `ModuleMixin` 的 `@Inject onInit` 從 `addon.name` 動態取得插件前綴（如 `Meteor`、`Meteor+`、`Meteor-I18n-Support`），使各插件的模組/設定翻譯能使用各自前綴的 key（`Module.Meteor+.*`、`Module.Meteor-I18n-Support.*` 等）

**GUI 渲染層覆蓋（按控制項類型劃分鍵空間）：**
- 通用 GUI 文字：標籤 / 分節標題 / 佔位符 / 畫面繪製文字（`Gui.Meteor.*`，如 `(Microsoft)`）
- Meteor GUI 按鈕：`WButton` / `WConfirmedButton` 於渲染階段翻譯（`Button.Meteor.*`，如 Save → 儲存）
- 下拉式選單選項：Meteor 主題與 Catppuccin 主題實作均已覆蓋（`Dropdown.Meteor.*`，如 LowestDistance）
- 字型選擇介面：標題、字型名稱與渲染路徑統一使用 `font.Meteor.*`（如 `font.Meteor.arial`、`font.Meteor.select`），上級設定頁的字型值同樣走該命名空間；字型類型下拉式選單使用 `Dropdown.Meteor.regular` 等
- 粒子選擇介面：標題與粒子名稱統一使用 `Particles.Meteor.*`（標題為 `Particles.Meteor.Title`，粒子名稱為 `Particles.Meteor.{粒子id}`），不再落到 `Gui.Meteor.*`
- 原版樣式注入按鈕：多人遊戲介面的 帳號/代理、斷線介面的 重新連線/自動重連、書本的 Copy/Paste（`mixinButton.Meteor.*`）
- 插件自身訊息：命令輸出與聊天前綴（`meteori18n.*`）
- 動態範本：含數字的文字按範本翻譯，不產生多餘鍵（如 `(N selected)`、`Reconnect (2.3)`）

**過濾保護（不會被翻譯/記錄到語言檔案）：** 第三方 mod 的原版樣式按鈕（如 ViaFabricPlus）、原版 translatable 文字、輸入框即時輸入、帳號使用者名稱、按鍵名稱（`RCONTROL` 等）

**缺失鍵自動記錄：** 執行時遇到的未翻譯鍵會自動去重附加到 `meteori18n/miss/目前語言.json`；啟動時還會靜態列舉所有下拉式選單候選值一併記錄。`miss/xx_xx.json` 記錄 jar 內 `en_us` 有而目標語言缺少的鍵（目標語言檔案不存在時即完整 `en_us` 內容，複製完成前不記錄新鍵），切換語言後從頭記錄；目標語言相對 `en_us` 多出的鍵寫入 `meteori18n/add/xx_xx.json`。啟動時是否清空這兩個目錄由 `meteori18n/config.json` 的 `autoClearMiss` / `autoClearAdd`（預設 `true`）控制，也可透過 `/meteori18n autoclear` 修改。`Translator` 啟動日誌輸出分組鍵數統計（`total=N [Button=..., Dropdown=..., ...]`）

#### 即時語言切換（無需重啟遊戲）
**核心類別：** [LanguageManagerMixin.java](src/main/java/com/yalu/addon/mixin/LanguageManagerMixin.java) + [LanguageRefresh.java](src/main/java/com/yalu/addon/util/LanguageRefresh.java) + [NameCache.java](src/main/java/com/yalu/addon/util/NameCache.java) + [SettingAccessor.java](src/main/java/com/yalu/addon/mixin/SettingAccessor.java)

**原理：** `LanguageManagerMixin` 注入 `LanguageManager.setSelected()` 的 TAIL，在玩家切換語言後執行：`LanguageRefresh.applyAll()` — 遍歷所有已註冊的 Module / SettingGroup / Setting / Category / Tab / Command / HUD 元素 / HUD 預設，使用原始英文名作為 key 重新查詢 TRANSLATOR 並更新欄位

此外，`TranslateAddon.onInitialize()` 也會呼叫 `LanguageRefresh.applyAll()`：由於 `TranslateAddon.<clinit>` 中建立 `CATEGORY` 時 MC 尚為 null，部分模組/分類/Tab 的 Mixin.onInit 無法翻譯，需等 MC 就緒後統一補翻譯。

**原始名稱找回策略：**
- Module.name — 始終保持英文，直接用作翻譯 key
- Category — 透過 `NameCache.category()` 快取原始英文名（使用 `IdentityHashMap` 防止 `hashCode()` 依賴可變 `name` 導致快取失效）
- Tab — 透過 `NameCache.tab()` 快取原始英文名
- SettingGroup — 透過 `NameCache.group()` 快取原始英文名
- Setting — 透過 `SettingAccessor.getName()` Mixin Accessor 讀取 `name` 欄位（未被翻譯的原始英文）

#### 聊天指令（這裡使用Fabric API）
**核心類別：** [MeteorI18nCommand.java](src/main/java/com/yalu/addon/commands/MeteorI18nCommand.java)（在 [TranslateAddon.onInitialize](src/main/java/com/yalu/addon/TranslateAddon.java) 透過 `ClientCommandRegistrationCallback` 註冊）

提供 `/meteori18n` 指令，直接輸入會顯示說明資訊；所有輸出（含前綴 `[彗星翻譯]`）均從標準語言檔案 `meteori18n.*` 鍵讀取，隨目前語言在地化，不經過 Meteor 聊天管線：

| 子指令 | 說明 |
| ------ | ---- |
| `/meteori18n` / `/meteori18n help` | 顯示說明資訊 |
| `/meteori18n reload` | 與遊戲內切換語言完全一致地重新載入並套用三套翻譯（強制重新載入標準語言檔案，繞過冪等去重，可按需熱載入遊戲外修改的 `zh_cn.json`），並重建聊天前綴、重新整理開啟中的 GUI/HUD 編輯器 |
| `/meteori18n info` | 顯示目前載入的語言代碼、翻譯來源（jar / folder）與已載入翻譯鍵數 |
| `/meteori18n load <jar\|folder> <auto\|xx_xx>` | 設定翻譯來源與語言（`auto` 跟隨遊戲語言），寫入 `meteori18n/config.json` 並立即重新載入 |
| `/meteori18n autoclear <miss\|add> [true\|false]` | 檢視/設定啟動時是否清空 `meteori18n/miss` 或 `meteori18n/add`（無參數時顯示目前值） |

**說明：**
- 聊天輸出統一走 `meteori18n.*` 標準語言鍵（如 `reload.success` 等），不再硬編碼中文
- 外部翻譯目錄為 `<遊戲目錄>/meteori18n/lang/xx_xx.json`：首次啟動時由 jar 內語言檔案複製產生，之後 jar 更新會合併新增鍵到外部檔案（既有鍵保留外部值）
- `load folder` 時只讀取外部目錄中的語言檔案（不載入 jar 內同名檔案），修改檔案後執行 `/meteori18n reload` 即可熱載入；`load jar` 則只使用內建翻譯

### 待辦事項
- 不知道

### 鳴謝
[dingzhen-vape](https://github.com/dingzhen-vape)

AI

Meteor開發者

Wurst用戶端提供語言檔案I18n支援思路

[KJH50](https://github.com/KJH50)的中文補丁

### 效果圖

![Meteor 主題主介面](docs/zh_tw/26.4/26.4-Meteor-main.png)

![Meteor 主題 KillAura](docs/zh_tw/26.4/26.4-Meteor-killura.png)

![Catppuccin 主題主介面](docs/zh_tw/26.3/26.3-Catppuccin-main.png)

![Catppuccin 主題 KillAura](docs/zh_tw/26.3/26.3-Catppuccin-killura.png)
