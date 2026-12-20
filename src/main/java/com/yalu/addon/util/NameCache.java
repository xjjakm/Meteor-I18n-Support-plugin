package com.yalu.addon.util;

import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.modules.Category;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 在翻译改写这些名称之前，先快照保存原始（英文）名称。
 * 翻译为了显示会改写 Category#name、Tab#name 和 SettingGroup#name，
 * 若不快照，后续读取这些字段生成键名时就会拿到译文。
 *
 * 使用 IdentityHashMap（按引用）而不是 HashMap（按 hashCode），
 * 因为 Category 可能基于可变的 name 字段重写 hashCode/equals。
 * 名称一旦缓存，就绝不能再用译文重新计算。
 */
public final class NameCache {
    private static final Map<Category, String> CATEGORY_ORIGINAL =
        Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<Tab, String> TAB_ORIGINAL =
        Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<SettingGroup, String> GROUP_ORIGINAL =
        Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<HudElementInfo.Preset, String> PRESET_ORIGINAL =
        Collections.synchronizedMap(new IdentityHashMap<>());

    private NameCache() {}

    /** 返回原始分类名，首次观察时记录。 */
    public static String category(Category category) {
        String cached = CATEGORY_ORIGINAL.get(category);
        if (cached != null) return cached;
        synchronized (CATEGORY_ORIGINAL) {
            cached = CATEGORY_ORIGINAL.get(category);
            if (cached == null) {
                cached = category.name;
                CATEGORY_ORIGINAL.put(category, cached);
            }
        }
        return cached;
    }

    /** 返回原始标签页名，首次观察时记录。 */
    public static String tab(Tab tab) {
        String cached = TAB_ORIGINAL.get(tab);
        if (cached != null) return cached;
        synchronized (TAB_ORIGINAL) {
            cached = TAB_ORIGINAL.get(tab);
            if (cached == null) {
                cached = tab.name;
                TAB_ORIGINAL.put(tab, cached);
            }
        }
        return cached;
    }

    /** 返回原始分组名，首次观察时记录。 */
    public static String group(SettingGroup group) {
        String cached = GROUP_ORIGINAL.get(group);
        if (cached != null) return cached;
        synchronized (GROUP_ORIGINAL) {
            cached = GROUP_ORIGINAL.get(group);
            if (cached == null) {
                cached = group.name;
                GROUP_ORIGINAL.put(group, cached);
            }
        }
        return cached;
    }

    /** 返回原始 HUD 预设标题，首次观察时记录。 */
    public static String preset(HudElementInfo.Preset preset) {
        String cached = PRESET_ORIGINAL.get(preset);
        if (cached != null) return cached;
        synchronized (PRESET_ORIGINAL) {
            cached = PRESET_ORIGINAL.get(preset);
            if (cached == null) {
                cached = preset.title;
                PRESET_ORIGINAL.put(preset, cached);
            }
        }
        return cached;
    }
}
