package com.yalu.addon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import static com.yalu.addon.TranslateAddon.dropdown;

/**
* 翻译下拉框控件内渲染的枚举/对象值。
* 折叠显示的值与展开后的选项列表都走 WValue.toString()。
*/
@Mixin(targets = "meteordevelopment.meteorclient.gui.themes.meteor.widgets.input.WMeteorDropdown$WValue", remap = false)
public class WMeteorDropdownValueMixin {

@Redirect(
method = "onRender(Lmeteordevelopment/meteorclient/gui/renderer/GuiRenderer;DDD)V",
at = @At(value = "INVOKE", target = "Ljava/lang/Object;toString()Ljava/lang/String;")
)
private String onValueToString(Object value) {
return dropdown(value.toString());
}
}
