package com.yalu.addon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import static com.yalu.addon.TranslateAddon.gui;

/**
* WCatppuccinLabel.set(String) 绕过了 WLabel.set()（没有调用 super），
* 所以在 Catppuccin 主题下 WLabelMixin 收不到动态文本更新。
* 本 mixin 在 Catppuccin 标签层调用 gui()（标准语言文件，Gui.Meteor.* 键）。
* 不使用通用翻译表。
*/
@Mixin(targets = "me.pindour.catppuccin.gui.themes.catppuccin.widgets.WCatppuccinLabel", remap = false)
public class WCatppuccinLabelMixin {

@ModifyVariable(method = "set(Ljava/lang/String;)V", at = @At("HEAD"), argsOnly = true)
private String onSet(String text) {
return gui(text);
}
}