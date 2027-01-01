<p align="center">
  <img src="docs/icon.png" width="160" alt="Meteor I18n Support">
</p>

<h1 align="center">Meteor I18n Support</h1>

<p align="center">简体中文 · <a href="./README_zh-tw.md">繁體中文</a> · <a href="./README_en-us.md">English</a></p>

<p align="center">
  <img src="https://img.shields.io/github/repo-size/xjjakm/Meteor-I18n-Support-plugin" alt="repo-size">
  <img src="https://img.shields.io/github/downloads/xjjakm/Meteor-I18n-Support-plugin/total" alt="Downloads">
  <img src="https://img.shields.io/github/languages/code-size/xjjakm/Meteor-I18n-Support-plugin" alt="GitHub code size in bytes">
  <img src="https://img.shields.io/github/license/xjjakm/Meteor-I18n-Support-plugin?logo=mdBook&color=FF8C00" alt="license">
</p>

> 本仓库现开放接受问题报告(issues)和拉取请求(pull requests)，从本仓库下载的mod的bug和翻译问题请务必提交到本仓库，因为这个分支的代码和yalu的差别非常大。

#### 这个插件为Meteor本体添加了lang语言文件支持，使大部分文字可以进行非硬编码更改
#### 这个复刻添加了繁體中文(台灣)语言支持,且只支持最新版本
### 怎么用？
1. 从 Actions 或者 Releases 中下载对应正确mc版本的mod
2. 下载对应版本的 meteor 本体(还需fabric api（模组版本 ≥26.2-5）)
3. 把这个mod添加到mods文件夹

### 注意事项
- ！！！本插件对游戏版本有较为严格的要求
- ！！！本插件未进行全面的测试，与其他插件一起使用时可能小概率存在冲突，若游戏崩溃，可以尝试将本插件删除，也可以交问题报告
- ！！！本插件现已适配 [Catppuccin addon](https://github.com/X-C-0/catppuccin-addon) 和 [Meteor+](https://github.com/MeteorClientPlus/MeteorPlus) 的相关内容，如果遇到这和两个插件一起运行而导致的的问题请上报
- ！！！本插件可以同步支持其他Meteor插件 运行时未翻译的文本会记录到 `meteori18n/miss/xx_xx.json`，翻译后放入 `meteori18n/lang/xx_xx.json` 即可
- ！！！本插件不会默认适配已经汉化过的Meteor客户端
- ！！！[MeteorCN](https://github.com/dingzhen-vape/MeteorCN)不会更新了

### 特性
- Meteor本体的语言文件是通过硬编码的方式实现的，即在代码中直接写死了所有文字。

- 本分支现改回原本的翻译方式（mixins直改系统已在`26.2-8`移除，通用翻译表于`26.2-9`移除）

翻译方式：Translator 语言文件系统（标准 key-value）
**文件：** [zh_cn.json](src/main/resources/assets/yalu/lang/zh_cn.json) / [zh_tw.json](src/main/resources/assets/yalu/lang/zh_tw.json) / [en_us.json](src/main/resources/assets/yalu/lang/en_us.json) 

**核心类：** [Translator.java](src/main/java/com/yalu/addon/Translator.java) + [TransEngine.java](src/main/java/com/yalu/addon/util/TransEngine.java) + [KeyBuilder.java](src/main/java/com/yalu/addon/util/KeyBuilder.java) + 各 Mixin（ModuleMixin、SettingMixin、CategoryMixin、TabMixin 等）

**原理：** 通过 Minecraft 的 `ResourceManager` 加载标准 JSON 语言文件，建立 `key → 翻译` 的 HashMap。各类 Mixin 在对象初始化时调用 `TRANSLATOR.Translate(key, fallbackName)` 替换字段（如 `title`、`description`、`name`）。

**覆盖范围（共 5295 条键，三份语言文件一致）：**

| 前缀 | 键数 | 覆盖内容 |
| ---- | ---- | -------- |
| `Module` | 725 | 模块名、模块描述、设置分组名（含 Meteor+ / Meteor-I18n-Support） |
| `Setting` | 3245 | 设置名与描述（含 Meteor+、HUD / Config / GUI 主题的独立设置） |
| `Gui` | 489 | 通用 GUI 文本、标签、分节标题、占位符 |
| `Dropdown` | 340 | 下拉框选项（Meteor 与 Catppuccin 主题） |
| `Particles` | 129 | 粒子选择界面标题与粒子名 |
| `font` | 108 | 字体选择界面的字体名、字体类型与 Select 按钮 |
| `Command` | 86 | 43 条命令 × 标题/描述（Meteor 39 + Meteor+ 4） |
| `Button` | 58 | Meteor GUI 按钮 |
| `Hud` | 30 | 15 个 HUD 元素 × 名称/描述 |
| `hud_preset` | 22 | HUD 预设名称 |
| `meteori18n` | 32 | 插件自身命令输出与聊天前缀 |
| `about` | 9 | 关于页面 |
| `Category` | 8 | 模块分类 |
| `Tab` | 7 | 标签页 |
| `mixinButton` | 6 | 原版样式注入按钮 |
| `modmenu` | 1 | ModMenu 集成 |

**键格式：**
- 模块：`Module.{来源}.{模块}` / `.Description`；设置分组：`Module.{来源}.{模块}.{分组}.name`
- 设置：`Setting.{来源}.{设置}` / `.Description`；独立分组：`Setting.{hud|config|gui_theme}.{分组}.name`
- 命令：`Command.{来源}.{命令}.title` / `.description`
- HUD 元素：`Hud.{来源}.{分组}.{元素}.name` / `.description`
- HUD 预设：`hud_preset.{来源}.{元素}.{预设}.name`
- 分类 / 标签页：`Category.Meteor.{分类}`、`Tab.Meteor.{标签页}`
- 字体：`font.Meteor.{字体名}`、`font.Meteor.{regular|bold|italic|bold_italic|select}`
- 粒子：`Particles.Meteor.{粒子id}`；粒子选择界面标题固定为 `Particles.Meteor.Title`

`{来源}` 由插件的 `addon.name` 推导（`Meteor`、`Meteor+`、`Meteor-I18n-Support` 等）；分类与标签页固定使用 `Meteor` 前缀。

**多插件前缀支持：** `ModuleMixin` 的 `@Inject onInit` 从 `addon.name` 动态获取插件前缀（如 `Meteor`、`Meteor+`、`Meteor-I18n-Support`），使各插件的模块/设置翻译能使用各自前缀的 key（`Module.Meteor+.*`、`Module.Meteor-I18n-Support.*` 等）

**GUI 渲染层覆盖（按控件类型划分键空间）：**
- 通用 GUI 文本：标签 / 分节标题 / 占位符 / 屏幕绘制文本（`Gui.Meteor.*`，如 `(Microsoft)` → `(正版)`）
- Meteor GUI 按钮：`WButton` / `WConfirmedButton` 渲染期翻译（`Button.Meteor.*`，如 Save → 保存）
- 下拉框选项：Meteor 主题与 Catppuccin 主题实现均已覆盖（`Dropdown.Meteor.*`，如 LowestDistance → 距离最近）
- 字体选择界面：标题、字体名与渲染路径统一使用 `font.Meteor.*`（如 `font.Meteor.arial`、`font.Meteor.select`），上级设置页的字体值同样走该命名空间；字体类型下拉框使用 `Dropdown.Meteor.regular` 等
- 粒子选择界面：标题与粒子名统一使用 `Particles.Meteor.*`（标题为 `Particles.Meteor.Title`，粒子名为 `Particles.Meteor.{粒子id}`），不再落到 `Gui.Meteor.*`
- 原版样式注入按钮：多人游戏界面的 账号/代理、断线界面的 重新连接/自动重连、书本的 Copy/Paste（`mixinButton.Meteor.*`）
- 插件自身消息：命令输出与聊天前缀（`meteori18n.*`）
- 动态模板：含数字的文本按模板翻译，不生成多余键（如 `(N selected)` → `（已选 N 项）`、`Reconnect (2.3)`）

**过滤保护（不会被翻译/记录到语言文件）：** 第三方 mod 的原版样式按钮（如 ViaFabricPlus）、原版 translatable 文本、输入框实时输入、账号用户名、按键名（`RCONTROL` 等）

**缺失键自动记录：** 运行时遇到的未翻译键会自动去重追加到 `meteori18n/miss/当前语言.json`；启动时还会静态枚举所有下拉框候选值一并记录。`miss/xx_xx.json` 记录 jar 内 `en_us` 有而目标语言缺失的键（目标语言文件不存在时即完整 `en_us` 内容，复制完成前不记录新键），切换语言后从头记录；目标语言相对 `en_us` 多出的键写入 `meteori18n/add/xx_xx.json`。启动时是否清空这两个目录由 `meteori18n/config.json` 的 `autoClearMiss` / `autoClearAdd`（默认 `true`）控制，也可通过 `/meteori18n autoclear` 修改。`Translator` 启动日志输出分组键数统计（`total=N [Button=..., Dropdown=..., ...]`）

#### 实时语言切换（无需重启游戏）
**核心类：** [LanguageManagerMixin.java](src/main/java/com/yalu/addon/mixin/LanguageManagerMixin.java) + [LanguageRefresh.java](src/main/java/com/yalu/addon/util/LanguageRefresh.java) + [NameCache.java](src/main/java/com/yalu/addon/util/NameCache.java) + [SettingAccessor.java](src/main/java/com/yalu/addon/mixin/SettingAccessor.java)

**原理：** `LanguageManagerMixin` 注入 `LanguageManager.setSelected()` 的 TAIL，在玩家切换语言后执行：`LanguageRefresh.applyAll()` — 遍历所有已注册的 Module / SettingGroup / Setting / Category / Tab / Command / HUD 元素 / HUD 预设，使用原始英文名作为 key 重新查询 TRANSLATOR 并更新字段

此外，`TranslateAddon.onInitialize()` 也会调用 `LanguageRefresh.applyAll()`：由于 `TranslateAddon.<clinit>` 中创建 `CATEGORY` 时 MC 尚为 null，部分模块/分类/Tab 的 Mixin.onInit 无法翻译，需等 MC 就绪后统一补翻译。

**原始名称找回策略：**
- Module.name — 始终保持英文，直接用作翻译 key
- Category — 通过 `NameCache.category()` 缓存原始英文名（使用 `IdentityHashMap` 防止 `hashCode()` 依赖可变 `name` 导致缓存失效）
- Tab — 通过 `NameCache.tab()` 缓存原始英文名
- SettingGroup — 通过 `NameCache.group()` 缓存原始英文名
- Setting — 通过 `SettingAccessor.getName()` Mixin Accessor 读取 `name` 字段（未被翻译的原始英文）

#### 聊天命令（这里使用Fabric API）
**核心类：** [MeteorI18nCommand.java](src/main/java/com/yalu/addon/commands/MeteorI18nCommand.java)（在 [TranslateAddon.onInitialize](src/main/java/com/yalu/addon/TranslateAddon.java) 通过 `ClientCommandRegistrationCallback` 注册）

提供 `/meteori18n` 命令，直接输入会显示帮助信息；所有输出（含前缀 `[彗星翻译]`）均从标准语言文件 `meteori18n.*` 键读取，随当前语言本地化，不经过 Meteor 聊天管线：

| 子命令 | 说明 |
| ------ | ---- |
| `/meteori18n` / `/meteori18n help` | 显示帮助信息 |
| `/meteori18n reload` | 与游戏内切换语言完全一致地重新加载并应用三套翻译（强制重载标准语言文件，绕过幂等去重，可按需热加载游戏外修改的 `zh_cn.json`），并重建聊天前缀、刷新打开的 GUI/HUD 编辑器 |
| `/meteori18n info` | 显示当前加载的语言代码、翻译来源（jar / folder）与已加载翻译键数 |
| `/meteori18n load <jar\|folder> <auto\|xx_xx>` | 设置翻译来源与语言（`auto` 跟随游戏语言），写入 `meteori18n/config.json` 并立即重载 |
| `/meteori18n autoclear <miss\|add> [true\|false]` | 查看/设置启动时是否清空 `meteori18n/miss` 或 `meteori18n/add`（无参数时显示当前值） |

**说明：**
- 聊天输出统一走 `meteori18n.*` 标准语言键（如 `reload.success` 等），不再硬编码中文
- 外部翻译目录为 `<游戏目录>/meteori18n/lang/xx_xx.json`：首次启动时由 jar 内语言文件复制生成，之后 jar 更新会合并新增键到外部文件（已有键保留外部值）
- `load folder` 时只读取外部目录中的语言文件（不加载 jar 内同名文件），修改文件后执行 `/meteori18n reload` 即可热加载；`load jar` 则只使用内置翻译

### 待办事项
- 不知道

### 鸣谢
[dingzhen-vape](https://github.com/dingzhen-vape)

AI

Meteor开发者

Wurst客户端提供语言文件I18n支持思路

[KJH50](https://github.com/KJH50)的中文补丁

### 效果图

![Meteor 主题主界面](docs/zh_cn/26.4/26.4-Meteor-main.png)

![Meteor 主题 KillAura](docs/zh_cn/26.4/26.4-Meteor-killura.png)

![Catppuccin 主题主界面](docs/zh_cn/26.3/26.3-Catppuccin-main.png)

![Catppuccin 主题 KillAura](docs/zh_cn/26.3/26.3-Catppuccin-killura.png)
