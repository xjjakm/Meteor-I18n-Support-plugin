package com.yalu.addon.mixin;

import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.commands.commands.CommandsCommand;
import meteordevelopment.meteorclient.utils.Utils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * .commands 命令列表里的标题默认由 Utils.nameToTitle(name) 生成（英文），
 * 这里改为读取已被翻译引擎写入的 command.title。
 */
@Mixin(value = CommandsCommand.class, remap = false)
public class CommandsCommandMixin {
    @Redirect(method = "getCommandText", at = @At(value = "INVOKE",
        target = "Lmeteordevelopment/meteorclient/utils/Utils;nameToTitle(Ljava/lang/String;)Ljava/lang/String;"))
    private static String redirectNameToTitle(String name) {
        Command command = Commands.get(name);
        if (command != null) {
            String title = ((CommandAccessor) command).getTitle();
            if (title != null && !title.isEmpty()) return title;
        }
        return Utils.nameToTitle(name);
    }
}
