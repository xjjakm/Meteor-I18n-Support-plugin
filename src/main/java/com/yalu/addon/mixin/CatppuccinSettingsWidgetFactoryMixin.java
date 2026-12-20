package com.yalu.addon.mixin;

import com.yalu.addon.TranslateAddon;
import me.pindour.catppuccin.gui.themes.catppuccin.CatppuccinSettingsWidgetFactory;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.settings.FontFaceSetting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Catppuccin 主题有独立的设置渲染工厂，其 group() 同样直接读取 group.name 作为分组标题。
 * 与 DefaultSettingsWidgetFactoryMixin 一样：不改写 group.name（NBT 序列化键），
 * 仅在这里用记录的中文标题替代显示用原值，保证颜色等设置重启后能正确恢复。
 * <p>
 * 另外 Catppuccin 的 fontW 是独立实现，不经过 DefaultSettingsWidgetFactory.fontW，
 * 其字体名标签与 Select 按钮的文本在 RichText 构造时经 gui() 处理。这里同样用
 * font 作用域包住 fontW，使其按 font.Meteor.* 翻译，而不是回落到 Gui.Meteor.*。
 */
@Mixin(value = CatppuccinSettingsWidgetFactory.class, remap = false)
public class CatppuccinSettingsWidgetFactoryMixin {

    @Redirect(
        method = "group",
        at = @At(value = "FIELD", target = "Lmeteordevelopment/meteorclient/settings/SettingGroup;name:Ljava/lang/String;"),
        remap = false
    )
    private String redirectGroupName(SettingGroup group) {
        return TranslateAddon.groupTitle(group);
    }

    @Inject(method = "fontW", at = @At("HEAD"))
    private void onFontWStart(WTable table, FontFaceSetting setting, CallbackInfo ci) {
        TranslateAddon.enterFontScreen();
    }

    @Inject(method = "fontW", at = @At("RETURN"))
    private void onFontWEnd(WTable table, FontFaceSetting setting, CallbackInfo ci) {
        TranslateAddon.exitFontScreen();
    }
}