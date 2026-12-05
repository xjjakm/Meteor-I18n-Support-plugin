package com.yalu.addon.util;

import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;

/**
 * 统一的语言文件键生成器，翻译引擎（TransEngine）与运行时刷新共用同一套规则：
 * <pre>
 * Module.{来源}.{module}
 * Module.{来源}.{module}.Description
 * Module.{来源}.{module}.{group}.name
 * Setting.{来源}.{setting}
 * Setting.{来源}.{setting}.Description
 * Setting.{系统}.{group}.name
 * Category.Meteor.{category}
 * Tab.Meteor.{tab}
 * Command.{来源}.{command}.title / .description
 * Hud.{来源}.{group}.{element}.name / .description
 * hud_preset.{来源}.{element}.{preset}.name
 * </pre>
 */
public final class KeyBuilder {
    private KeyBuilder() {}

    // --- Module ---

    public static String moduleName(Module module) {
        return "Module." + TransUtil.addonName(module.addon) + "." + module.name;
    }

    public static String moduleDescription(Module module) {
        return moduleName(module) + ".Description";
    }

    public static String moduleGroup(Module module, SettingGroup group) {
        return moduleName(module) + "." + TransUtil.baseFormat(NameCache.group(group)) + ".name";
    }

    // --- Setting ---

    public static String settingName(Setting<?> setting) {
        return "Setting." + settingSource(setting) + "." + setting.name;
    }

    public static String settingDescription(Setting<?> setting) {
        return settingName(setting) + ".Description";
    }

    /**
     * 设置所属来源：优先按 owning Module 的 addon 判定（第三方 addon 的模块设置存于
     * Setting.{其 addon}.*），独立设置（HUD / Config / GUI 主题）没有 module，
     * 退回按其 Setting 实现类的包名判定。
     */
    private static String settingSource(Setting<?> setting) {
        if (setting.module != null && setting.module.addon != null) {
            return TransUtil.addonName(setting.module.addon);
        }
        return TransUtil.addonName(setting.getClass());
    }

    /** 不属于任何 Module 的独立设置组（hud / config / gui_theme）。 */
    public static String systemGroup(String systemId, SettingGroup group) {
        return "Setting." + systemId + "." + TransUtil.baseFormat(NameCache.group(group)) + ".name";
    }

    // --- Category / Tab ---

    public static String category(Category category) {
        return "Category.Meteor." + TransUtil.baseFormat(NameCache.category(category));
    }

    public static String tab(Tab tab) {
        return "Tab.Meteor." + TransUtil.baseFormat(NameCache.tab(tab));
    }

    // --- Command ---

    public static String commandTitle(Command command) {
        return "Command." + TransUtil.addonName(command.getClass()) + "." + command.getName() + ".title";
    }

    public static String commandDescription(Command command) {
        return "Command." + TransUtil.addonName(command.getClass()) + "." + command.getName() + ".description";
    }

    // --- HUD ---

    public static String hudName(HudElementInfo<?> info) {
        return hudPrefix(info) + ".name";
    }

    public static String hudDescription(HudElementInfo<?> info) {
        return hudPrefix(info) + ".description";
    }

    public static String hudPresetName(HudElementInfo<?> info, String originalPresetTitle) {
        return "hud_preset." + hudSource(info)
            + "." + info.name
            + "." + TransUtil.baseFormat(originalPresetTitle) + ".name";
    }

    private static String hudPrefix(HudElementInfo<?> info) {
        return "Hud." + hudSource(info) + "." + TransUtil.baseFormat(info.group.title()) + "." + info.name;
    }

    /** HUD 元素/预设的来源：由其工厂 lambda 所在类反查所属 addon。 */
    private static String hudSource(HudElementInfo<?> info) {
        return TransUtil.addonName(info.factory.getClass());
    }
}
