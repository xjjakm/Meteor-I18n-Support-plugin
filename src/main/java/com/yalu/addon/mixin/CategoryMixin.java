package com.yalu.addon.mixin;

import com.yalu.addon.util.TransEngine;
import meteordevelopment.meteorclient.systems.modules.Category;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.yalu.addon.TranslateAddon.TRANSLATOR;
import static com.yalu.addon.TranslateAddon.getMC;

@Mixin(value = Category.class, remap = false)
public abstract class CategoryMixin {
    @Mutable
    @Shadow
    @Final
    public String name;

    @Inject(method = "<init>*", at = @At("RETURN"))
    public void onInit(CallbackInfo ci) {
        // 插件静态初始化（TranslateAddon 的 CATEGORY）早于 Minecraft 实例创建，
        // 此时无法读取资源管理器，保持原名即可，后续 onInitialize/PostInit 会补翻。
        if (getMC() == null || getMC().getResourceManager() == null) return;

        Category self = (Category) (Object) this;
        TRANSLATOR.reload(getMC().getResourceManager());
        String translated = TransEngine.transCategoryName(self);
        if (!translated.equals(self.name)) {
            ((CategoryAccessor) this).setName(translated);
        }
    }
}
