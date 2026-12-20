package com.yalu.addon.mixin;

import com.yalu.addon.TranslateAddon;
import meteordevelopment.meteorclient.gui.screens.settings.FontFaceSettingScreen;
import org.apache.commons.lang3.Strings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FontFaceSettingScreen 的翻译键从 Gui.Meteor.* 迁移到 font.Meteor.*：
 * <ul>
 *   <li>构造/initWidgets/initTable 期间打开 fontScreenDepth，使 gui() 走 font.Meteor. 前缀
 *       （界面标题、字体名标签等）；</li>
 *   <li>字体列表的过滤同时匹配原始字体名与翻译后的名称，允许在输入框中输入译名筛选。</li>
 * </ul>
 */
@Mixin(value = FontFaceSettingScreen.class, remap = false)
public class FontFaceSettingScreenMixin {

    @Inject(method = "<init>(Lmeteordevelopment/meteorclient/gui/GuiTheme;Lmeteordevelopment/meteorclient/settings/FontFaceSetting;)V",
        at = @At("HEAD"))
    private void yalu$enterInit(CallbackInfo ci) {
        TranslateAddon.enterFontScreen();
    }

    @Inject(method = "<init>(Lmeteordevelopment/meteorclient/gui/GuiTheme;Lmeteordevelopment/meteorclient/settings/FontFaceSetting;)V",
        at = @At("RETURN"))
    private void yalu$exitInit(CallbackInfo ci) {
        TranslateAddon.exitFontScreen();
    }

    @Inject(method = "initWidgets", at = @At("HEAD"))
    private void yalu$enterInitWidgets(CallbackInfo ci) {
        TranslateAddon.enterFontScreen();
    }

    @Inject(method = "initWidgets", at = @At("RETURN"))
    private void yalu$exitInitWidgets(CallbackInfo ci) {
        TranslateAddon.exitFontScreen();
    }

    @Inject(method = "initTable", at = @At("HEAD"))
    private void yalu$enterInitTable(CallbackInfo ci) {
        TranslateAddon.enterFontScreen();
    }

    @Inject(method = "initTable", at = @At("RETURN"))
    private void yalu$exitInitTable(CallbackInfo ci) {
        TranslateAddon.exitFontScreen();
    }

    /** 过滤时把译名也纳入匹配范围（输入译名也能筛出对应字体）。 */
    @Redirect(method = "initTable",
        at = @At(value = "INVOKE",
            target = "Lorg/apache/commons/lang3/Strings;contains(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z"))
    private static boolean yalu$filterContains(Strings strings, CharSequence name, CharSequence filter) {
        return strings.contains(name, filter)
            || strings.contains(TranslateAddon.font(name.toString()), filter);
    }
}
