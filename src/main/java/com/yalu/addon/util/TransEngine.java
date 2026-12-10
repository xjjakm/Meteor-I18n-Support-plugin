package com.yalu.addon.util;

import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;

import static com.yalu.addon.TranslateAddon.TRANSLATOR;

/**
 * 唯一翻译引擎：按 {@link KeyBuilder} 的键规则查询标准语言文件，并返回写回 Meteor 对象的文本。
 * 未命中的键会由 Translator 记录进 meteori18n/miss/当前语言.json。
 */
public final class TransEngine {
    private TransEngine() {}

    // --- Module ---

    public static String transModuleName(Module module) {
        return TRANSLATOR.Translate(KeyBuilder.moduleName(module), module.name);
    }

    public static String transModuleDescription(Module module) {
        return TRANSLATOR.Translate(KeyBuilder.moduleDescription(module), module.description);
    }

    public static String transGroupName(Module module, SettingGroup group) {
        String original = NameCache.group(group);
        return TRANSLATOR.Translate(KeyBuilder.moduleGroup(module, group), original);
    }

    // --- Setting ---

    public static String transSettingName(Setting<?> setting) {
        return TRANSLATOR.Translate(KeyBuilder.settingName(setting), setting.name);
    }

    public static String transSettingDes(Setting<?> setting) {
        return TRANSLATOR.Translate(KeyBuilder.settingDescription(setting), setting.description);
    }

    public static String transSystemGroupName(String systemId, SettingGroup group) {
        String original = NameCache.group(group);
        return TRANSLATOR.Translate(KeyBuilder.systemGroup(systemId, group), original);
    }

    // --- Category / Tab ---

    public static String transCategoryName(Category category) {
        String original = NameCache.category(category);
        return TRANSLATOR.Translate(KeyBuilder.category(category), original);
    }

    public static String transTabName(Tab tab) {
        String original = NameCache.tab(tab);
        return TRANSLATOR.Translate(KeyBuilder.tab(tab), original);
    }

    // --- Command ---

    public static String transCommandTitle(Command command) {
        return TRANSLATOR.Translate(KeyBuilder.commandTitle(command), Utils.nameToTitle(command.getName()));
    }

    public static String transCommandDescription(Command command) {
        return TRANSLATOR.Translate(KeyBuilder.commandDescription(command), command.getDescription());
    }

    // --- HUD ---

    public static String transHudTitle(HudElementInfo<?> info) {
        return TRANSLATOR.Translate(KeyBuilder.hudName(info), info.title);
    }

    public static String transHudDescription(HudElementInfo<?> info) {
        return TRANSLATOR.Translate(KeyBuilder.hudDescription(info), info.description);
    }

    public static String transHudPresetTitle(HudElementInfo<?> info, HudElementInfo.Preset preset) {
        String original = NameCache.preset(preset);
        return TRANSLATOR.Translate(KeyBuilder.hudPresetName(info, original), original);
    }
}
