package com.yalu.addon.mixin;


import com.yalu.addon.TranslateAddon;
import com.yalu.addon.settings.ExtraSettings;
import meteordevelopment.meteorclient.gui.DefaultSettingsWidgetFactory;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.utils.SettingsWidgetFactory;
import meteordevelopment.meteorclient.gui.widgets.WLabel;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.settings.FontFaceSetting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DefaultSettingsWidgetFactory.class)
public abstract class DefaultSettingsWidgetFactoryMixin extends SettingsWidgetFactory {
public DefaultSettingsWidgetFactoryMixin(GuiTheme theme) {
super(theme);
}

@Inject(method = "<init>", at = @At("TAIL"), remap = false)
private void onInit(GuiTheme theme, CallbackInfo ci) {
new ExtraSettings(factories, this.theme).addSettings();
}

/**
 * 渲染设置组分组标题时，用记录的中文标题替代 group.name 原值。
 * 不再改写 group.name（它同时是 NBT 序列化键，改了会导致设置重载回默认），
 * 只在这里叠加显示层翻译。上侧 group() 的唯一一处读取即为分组标题。
 */
@Redirect(
    method = "group",
    at = @At(value = "FIELD", target = "Lmeteordevelopment/meteorclient/settings/SettingGroup;name:Ljava/lang/String;"),
    remap = false
)
private String redirectGroupName(SettingGroup group) {
return TranslateAddon.groupTitle(group);
}

/**
 * 上级设置页（ConfigTab$ConfigScreen 等）里字体的“字体名”标签也用 font.Meteor.*：
 * fontW 构建标签期间打开 fontScreenDepth，WLabelMixin 的 gui() 因而改用 font.Meteor. 前缀。
 */
@Inject(method = "fontW", at = @At("HEAD"), remap = false)
private void yalu$enterFontW(WTable table, FontFaceSetting setting, CallbackInfo ci) {
TranslateAddon.enterFontScreen();
}

@Inject(method = "fontW", at = @At("RETURN"), remap = false)
private void yalu$exitFontW(WTable table, FontFaceSetting setting, CallbackInfo ci) {
TranslateAddon.exitFontScreen();
}

/** 字体切换后刷新标签文本（lambda$fontW$1），同样走 font.Meteor. 前缀；Meteor 版本变化时允许缺失。 */
@Inject(method = "lambda$fontW$1", at = @At("HEAD"), remap = false, require = 0)
private static void yalu$enterFontWUpdate(WLabel label, FontFaceSetting setting, CallbackInfo ci) {
TranslateAddon.enterFontScreen();
}

@Inject(method = "lambda$fontW$1", at = @At("RETURN"), remap = false, require = 0)
private static void yalu$exitFontWUpdate(WLabel label, FontFaceSetting setting, CallbackInfo ci) {
TranslateAddon.exitFontScreen();
}
}