package com.yalu.addon.mixin;

import meteordevelopment.meteorclient.gui.themes.meteor.widgets.input.WMeteorDropdown;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import static com.yalu.addon.TranslateAddon.dropdown;

/**
* 翻译下拉框头部渲染的当前选中值文本
* （即折叠状态下显示当前选中项的区域）。
*/
@Mixin(value = WMeteorDropdown.class, remap = false)
public class WMeteorDropdownHeaderMixin {

@Redirect(
method = "onRender(Lmeteordevelopment/meteorclient/gui/renderer/GuiRenderer;DDD)V",
at = @At(value = "INVOKE", target = "Ljava/lang/Object;toString()Ljava/lang/String;")
)
private String onHeaderValueToString(Object value) {
return dropdown(value.toString());
}
}