package com.yalu.addon.util;

import meteordevelopment.meteorclient.addons.AddonManager;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import java.util.Set;
import java.util.stream.Collectors;

public class TransUtil {
private static final Minecraft mc = Minecraft.getInstance();

/**
* Translate a key using Minecraft's language system.
* Falls back to en_us.json content via MC's language chain.
* If the key is not found in any language file, extracts
* a readable short name from the key itself as last resort.
*/
public static String trans(String key) {
String result = Component.translatable(key).getString();
// If translation equals the key itself, it means no translation was found
// in any language file (including en_us). Extract a readable fallback
// from the key rather than showing the raw key string.
if (result.equals(key)) {
return fallbackFromKey(key);
}
return result;
}

/**
* 判断翻译键是否在语言文件中真实命中（被翻译过）。
* 用于动态名称场景（如第三方 PathManager Tab）：若未命中则保持原始，不被覆写。
*/
public static boolean hasTranslation(String key) {
if (key == null || key.isEmpty()) return false;
String result = Component.translatable(key).getString();
return !result.equals(key);
}

/**
* Extract a readable short name from a translation key as fallback.
* e.g. "meteor.meteor_client.combat.auto_armor.name" → "auto_armor"
* e.g. "meteor.hud.meteor.active_modules.description" → "active_modules"
*/
private static String fallbackFromKey(String key) {
String[] parts = key.split("\\.");
if (parts.length >= 2) {
String last = parts[parts.length - 1];
String secondLast = parts[parts.length - 2];
// Keys always end with .name or .description
if (last.equals("name") || last.equals("description")) {
return secondLast;
}
}
return key;
}

public static Set<String> getAddonNames() {
return AddonManager.ADDONS.stream().map(addon -> addon.name).map(TransUtil::baseFormat).collect(Collectors.toSet());
}

public static String getAddonName(Module m) {
return TransUtil.baseFormat(m.addon == null ? "unknow_addon" : m.addon.name);
}

/**
 * 语言文件键中的“来源”段（如 Module.Meteor.* / Command.Meteor.* 里的 Meteor）。
 * 保留大小写，仅把空格换成连字符；Meteor 本体统一记为 Meteor。
 */
public static String addonName(MeteorAddon addon) {
if (addon == null || addon.name == null) return "Meteor";
String name = addon.name.replace(" ", "-");
return name.equals("Meteor-Client") ? "Meteor" : name;
}

/**
 * 根据类名的包前缀反查所属 addon（Setting / Command 等没有 addon 引用的对象使用）。
 * 未匹配到任何 addon 时按 Meteor 本体处理。
 */
public static String addonName(Class<?> cls) {
String className = cls == null ? "" : cls.getName();
MeteorAddon matched = null;
int matchedLength = -1;
for (MeteorAddon addon : AddonManager.ADDONS) {
String pkg = addon.getPackage();
if (pkg == null || pkg.isEmpty() || !className.startsWith(pkg)) continue;
// 取最长匹配的包名，避免第三方插件包名嵌套在 Meteor 包下时被误判为 Meteor 本体
if (pkg.length() > matchedLength) {
matched = addon;
matchedLength = pkg.length();
}
}
return matched != null ? addonName(matched) : "Meteor";
}

public static String baseFormat(String s) {
//把某些Addon作者的不规范模块命名还原
s = s.toLowerCase();
s = s.replace(" ", "_");
s = s.replace("-", "_");
s = s.replace(".", "_");
s = s.replace("\"", "_");
return s;
}
public static String formatValue(String s){
s = s.replace("\"", "\\\"");
return s;
}
}