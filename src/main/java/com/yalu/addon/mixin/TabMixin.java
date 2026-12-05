package com.yalu.addon.mixin;

import com.yalu.addon.util.TransEngine;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.yalu.addon.TranslateAddon.TRANSLATOR;
import static com.yalu.addon.TranslateAddon.getMC;

@Mixin(value = Tab.class, remap = false)
public abstract class TabMixin {
    @Mutable
    @Shadow
    @Final
    public String name;

    @Inject(method = "<init>*", at = @At("RETURN"))
    public void onInit(CallbackInfo ci) {
        Tab self = (Tab) (Object) this;
        TRANSLATOR.reload(getMC().getResourceManager());
        String translated = TransEngine.transTabName(self);
        if (!translated.equals(self.name)) {
            ((TabAccessor) this).setName(translated);
        }
    }
}
