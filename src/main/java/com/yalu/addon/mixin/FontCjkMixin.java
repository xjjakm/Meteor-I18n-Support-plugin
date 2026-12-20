package com.yalu.addon.mixin;

import com.mojang.logging.LogUtils;
import org.lwjgl.BufferUtils;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

/**
* 在中文环境下，把 Meteor Font 类构造器中的字体缓冲区替换为支持中日韩字符的
* 系统字体。这样既能覆盖 Meteor 自己的 CustomTextRenderer 路径，也能覆盖
* Catppuccin 的 RichTextRenderer 路径，因为二者最终都会调用 new Font(buffer, height)。
*/
@Mixin(targets = "meteordevelopment.meteorclient.renderer.text.Font", remap = false)
public class FontCjkMixin {

@Unique
private static final Logger LOG = LogUtils.getLogger();
@Unique
private static ByteBuffer cjkBuffer;
@Unique
private static boolean cjkTried;

// 按参数下标而不是变量名定位：新 Meteor 字节码未保留局部变量名 "buffer"，
// 用 name 匹配会扫到 0 个目标导致注入失败。实例方法 <init> 中 index 0 = this、index 1 = buffer。
@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, index = 1)
private static ByteBuffer swapBuffer(ByteBuffer original) {
if (cjkBuffer != null) return cjkBuffer;
if (cjkTried) return original;
cjkTried = true;

String lang = System.getProperty("user.language", "");
if (!lang.equalsIgnoreCase("zh")) return original;

String[] paths = {
System.getenv("SystemRoot") + "\\Fonts\\msyh.ttc",
System.getenv("SystemRoot") + "\\Fonts\\simsun.ttc",
System.getenv("SystemRoot") + "\\Fonts\\msyh.ttf",
"/System/Library/Fonts/PingFang.ttc",
"/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc",
};

for (String path : paths) {
File f = new File(path);
if (!f.isFile()) continue;
try (FileChannel ch = new FileInputStream(f).getChannel()) {
cjkBuffer = BufferUtils.createByteBuffer((int) ch.size());
ch.read(cjkBuffer);
cjkBuffer.flip();
LOG.info("[MeteorTranslation] Font CJK swap: " + path);
return cjkBuffer;
} catch (Exception ignored) {}
}
return original;
}
}
