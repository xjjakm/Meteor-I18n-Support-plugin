package com.yalu.addon.util;

import com.yalu.addon.mixin.*;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.gui.tabs.Tabs;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.config.Config;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

import static com.yalu.addon.TranslateAddon.*;

/**
 * 无需重启就能将所有已经 <init> 过的模块、设置、分类、Tab、命令、HUD 等字段
 * 按照当前语言重新翻译。由 LanguageManager.setSelected() 切换语言时调用。
 */
public final class LanguageRefresh {

    private static final Logger LOGGER = LOG;

    private LanguageRefresh() {}

    public static void applyAll() {
        applyAll(false);
    }

    /** @param forceTranslatorReload 强制重载 Translator 标准语言文件，绕过幂等去重（手动 reload 用） */
    public static void applyAll(boolean forceTranslatorReload) {
        try {
            if (getMC() == null || getMC().getResourceManager() == null) return;

            // 1. 重新加载 Translator（标准语言文件 zh_cn.json / en_us.json 等）
            if (forceTranslatorReload) {
                TRANSLATOR.forceReload(getMC().getResourceManager());
            } else {
                TRANSLATOR.reload(getMC().getResourceManager());
            }

            int modulesDone = 0, settingsDone = 0, groupsDone = 0, categoriesDone = 0,
                tabsDone = 0, commandsDone = 0, hudDone = 0, presetDone = 0;

            // 2. 重翻译所有 Module
            for (Module module : Modules.get().getAll()) {
                // module.name 字段永远保持原始英文；title/description 会被翻译。
                ((ModuleAccessor) module).setTitle(TransEngine.transModuleName(module));
                ((ModuleAccessor) module).setDescription(TransEngine.transModuleDescription(module));
                modulesDone++;

                // 3. 该 Module 下所有 SettingGroup + Setting
                if (module.settings != null) {
                    for (SettingGroup group : module.settings.groups) {
                        // SettingGroup 名称（仅记录显示用中文标题，不改动 name 序列化键）
                        recordGroupTitle(group, TransEngine.transGroupName(module, group));
                        groupsDone++;

                        // Settings
                        for (Setting<?> setting : ((SettingGroupAccessor) group).getSettings()) {
                            ((SettingAccessor) setting).setTitle(TransEngine.transSettingName(setting));
                            ((SettingAccessor) setting).setDescription(TransEngine.transSettingDes(setting));
                            recordDropdownValues(setting);
                            settingsDone++;
                        }
                    }
                }
            }

            // 3.5 重翻译不属于任何 Module 的独立 Settings（HUD、GUI 主题等）。
            // 这三种 Settings 不会被遍历 Modules 的循环覆盖，若不在此重翻，
            // 它们的 Setting.title 会停留在游戏启动时的语言。
            Hud hud = Hud.get();
            if (hud != null) {
                int[] standalone = translateStandalone("hud", hud.settings);
                groupsDone += standalone[0];
                settingsDone += standalone[1];

                // HUD 元素标题/描述 + 预设名称
                for (HudElementInfo<?> info : hud.infos.values()) {
                    ((HudElementInfoAccessor) info).setTitle(TransEngine.transHudTitle(info));
                    ((HudElementInfoAccessor) info).setDescription(TransEngine.transHudDescription(info));
                    for (HudElementInfo.Preset preset : info.presets) {
                        ((PresetAccessor) preset).setTitle(TransEngine.transHudPresetTitle(info, preset));
                        presetDone++;
                    }
                    hudDone++;
                }
            }

            GuiTheme guiTheme = GuiThemes.get();
            if (guiTheme != null) {
                int[] standalone = translateStandalone("gui_theme", guiTheme.settings);
                groupsDone += standalone[0];
                settingsDone += standalone[1];
            }

            // 配置系统设置（与上方独立 Settings 采用相同的 Setting.* 键格式）
            Config config = Config.get();
            if (config != null) {
                int[] standalone = translateStandalone("config", config.settings);
                groupsDone += standalone[0];
                settingsDone += standalone[1];
            }

            // 4. 重翻译所有 Category（包括第三方的）
            for (Category category : Modules.loopCategories()) {
                String translated = TransEngine.transCategoryName(category);
                if (!translated.equals(category.name)) {
                    ((CategoryAccessor) category).setName(translated);
                }
                categoriesDone++;
            }

            // 5. 重翻译所有 Tab
            for (Tab tab : Tabs.get()) {
                String translated = TransEngine.transTabName(tab);
                if (!translated.equals(tab.name)) {
                    ((TabAccessor) tab).setName(translated);
                }
                tabsDone++;
            }

            // 6. 重翻译所有命令标题/描述
            for (Command command : Commands.COMMANDS) {
                ((CommandAccessor) command).setTitle(TransEngine.transCommandTitle(command));
                ((CommandAccessor) command).setDescription(TransEngine.transCommandDescription(command));
                commandsDone++;
            }

            LOGGER.info("[MeteorTranslation] Language refreshed: modules={}, settings={}, groups={}, categories={}, tabs={}, commands={}, hud elements={}, hud presets={} | source={}, languages={}, keys={}",
                modulesDone, settingsDone, groupsDone, categoriesDone, tabsDone, commandsDone, hudDone, presetDone,
                TRANSLATOR.getLoadedSource(), String.join(", ", TRANSLATOR.getLoadedLangCodes()), TRANSLATOR.getLoadedKeyCount());

        } catch (Throwable t) {
            LOGGER.error("[MeteorTranslation] Failed to apply language refresh", t);
        }
    }

    /**
     * 重翻译一个独立 Settings 对象中的所有设置（title / description），并将缺失
     * 的设置组名一并写入清单。
     * 设置键名规则与 SettingMixin 一致（Setting.{来源}.{name}），
     * 设置组名采用 "Setting.{系统}.{group}.name"，系统用于区分 HUD/Config/GUI主题
     * 对应不同的独立系统设置（避免同名组互相覆盖）。
     *
     * @return {处理的分组数, 处理的设置数}
     */
    private static int[] translateStandalone(String systemId, Settings settings) {
        if (settings == null) return new int[]{0, 0};
        int groups = 0, settingsCount = 0;
        for (SettingGroup group : settings.groups) {
            // 设置组名（仅记录显示用中文标题，不改动 name 序列化键）
            recordGroupTitle(group, TransEngine.transSystemGroupName(systemId, group));
            groups++;

            for (Setting<?> setting : ((SettingGroupAccessor) group).getSettings()) {
                ((SettingAccessor) setting).setTitle(TransEngine.transSettingName(setting));
                ((SettingAccessor) setting).setDescription(TransEngine.transSettingDes(setting));
                recordDropdownValues(setting);
                settingsCount++;
            }
        }
        return new int[]{groups, settingsCount};
    }

    /**
     * 记录下拉框所有候选值的缺失翻译键，避免必须逐个点开下拉框才会写入 lang.json。
     * 这里通过设置的数据模型静态枚举（而非等待界面渲染——渲染只发生在打开界面时）：
     * - EnumSetting：遍历全部枚举常量，选项文本即 value.toString()；
     * - ProvidedStringSetting：遍历 supplier 提供的候选字符串。
     * 统一走 dropdown()，与 WMeteorDropdown 渲染路径生成的键完全一致（dropdown.{baseFormat}），
     * 因此启动时即可把这些缺失键写入 lang.json。
     */
    private static void recordDropdownValues(Setting<?> setting) {
        try {
            if (setting instanceof EnumSetting<?> enumSetting) {
                Object current = enumSetting.get();
                if (current instanceof Enum<?> e) {
                    for (Object constant : e.getDeclaringClass().getEnumConstants()) {
                        if (constant != null) dropdown(constant.toString());
                    }
                }
            } else if (setting instanceof ProvidedStringSetting provided) {
                if (provided.supplier != null) {
                    String[] options = provided.supplier.get();
                    if (options != null) {
                        for (String option : options) {
                            if (option != null) dropdown(option);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            LOGGER.error("[MeteorTranslation] Failed to record dropdown values for setting", t);
        }
    }
}
