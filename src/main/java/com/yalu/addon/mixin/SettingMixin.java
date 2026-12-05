package com.yalu.addon.mixin;

import com.yalu.addon.util.TransEngine;
import meteordevelopment.meteorclient.settings.IVisible;
import meteordevelopment.meteorclient.settings.Setting;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

import static com.yalu.addon.TranslateAddon.TRANSLATOR;
import static com.yalu.addon.TranslateAddon.getMC;

@Mixin(value = Setting.class, remap = false)
public class SettingMixin {

    @Mutable
    @Final
    @Shadow
    public String title;
    @Mutable
    @Final
    @Shadow
    public String description;

    @Inject(method = "<init>", at = @At("TAIL"))
    public void init(String name, String description, Object defaultValue, Consumer onChanged, Consumer onModuleActivated, IVisible visible, CallbackInfo ci) {
        TRANSLATOR.reload(getMC().getResourceManager());
        Setting<?> self = (Setting<?>) (Object) this;
        this.title = TransEngine.transSettingName(self);
        this.description = TransEngine.transSettingDes(self);
    }
}
