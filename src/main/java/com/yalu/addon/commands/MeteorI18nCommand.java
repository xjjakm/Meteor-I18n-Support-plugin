package com.yalu.addon.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.yalu.addon.util.LangStorage;
import com.yalu.addon.util.LanguageRefresh;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.gui.WidgetScreen;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.Locale;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;
import static com.yalu.addon.TranslateAddon.TRANSLATOR;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

/**
 * 使用 Fabric Command API (v2) 挂载 /meteori18n 命令。
 * <p>
 * 输出与 Meteor 无关：不经过 Meteor 的聊天前缀管线，而是直接用标准 Minecraft
 * 语言文件（assets/yalu/lang/*.json）的键组装「[前缀] 消息」并写入聊天。前缀
 * 与正文均按当前游戏语言本地化（如紫色「[彗星翻译]」）。
 * <ul>
 *   <li>/meteori18n           —— 显示帮助信息</li>
 *   <li>/meteori18n help      —— 显示帮助信息</li>
 *   <li>/meteori18n reload    —— 重新加载并应用翻译</li>
 *   <li>/meteori18n info      —— 显示当前语言、翻译来源与已加载键数</li>
 *   <li>/meteori18n load &lt;jar|folder&gt; &lt;auto|xx_xx&gt; —— 设置翻译来源与语言（保存到 meteori18n/config.json）</li>
 * </ul>
 */
public class MeteorI18nCommand {

    public static LiteralArgumentBuilder<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource> build() {
        return literal("meteori18n")
            .executes(context -> {
                help();
                return SINGLE_SUCCESS;
            })
            .then(literal("help").executes(context -> {
                help();
                return SINGLE_SUCCESS;
            }))
            .then(literal("reload").executes(context -> {
                reload();
                return SINGLE_SUCCESS;
            }))
            .then(literal("info").executes(context -> {
                info();
                return SINGLE_SUCCESS;
            }))
            .then(literal("load")
                .then(argument("source", StringArgumentType.word())
                    .suggests((context, builder) -> {
                        builder.suggest(LangStorage.SOURCE_JAR);
                        builder.suggest(LangStorage.SOURCE_FOLDER);
                        return builder.buildFuture();
                    })
                    .then(argument("language", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            builder.suggest(LangStorage.LANG_AUTO);
                            // 语言代码随所选来源动态获取：jar 读资源包，folder 读外部目录
                            String source = StringArgumentType.getString(context, "source");
                            for (String code : LangStorage.availableLanguages(source)) builder.suggest(code);
                            return builder.buildFuture();
                        })
                        .executes(context -> {
                            load(StringArgumentType.getString(context, "source"),
                                StringArgumentType.getString(context, "language"));
                            return SINGLE_SUCCESS;
                        }))))
            .then(literal("autoclear")
                .then(literal("miss")
                    .executes(context -> {
                        showAutoClear("miss");
                        return SINGLE_SUCCESS;
                    })
                    .then(argument("value", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            builder.suggest("true");
                            builder.suggest("false");
                            return builder.buildFuture();
                        })
                        .executes(context -> {
                            setAutoClear("miss", StringArgumentType.getString(context, "value"));
                            return SINGLE_SUCCESS;
                        })))
                .then(literal("add")
                    .executes(context -> {
                        showAutoClear("add");
                        return SINGLE_SUCCESS;
                    })
                    .then(argument("value", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            builder.suggest("true");
                            builder.suggest("false");
                            return builder.buildFuture();
                        })
                        .executes(context -> {
                            setAutoClear("add", StringArgumentType.getString(context, "value"));
                            return SINGLE_SUCCESS;
                        }))));
    }

    private static void reload() {
        try {
            applyReload();
            send("meteori18n.reload.success");
        } catch (Exception e) {
            sendError("meteori18n.reload.error");
        }
    }

    /** 显示当前加载的语言代码、来源与键数。 */
    private static void info() {
        List<String> codes = TRANSLATOR.getLoadedLangCodes();
        String loadedSource = TRANSLATOR.getLoadedSource();
        send("meteori18n.info.language", codes.isEmpty() ? "-" : String.join(", ", codes));
        send("meteori18n.info.source", sourceLabel(loadedSource));
        send("meteori18n.info.keys", TRANSLATOR.getLoadedKeyCount());
        if (LangStorage.SOURCE_FOLDER.equals(loadedSource)) {
            send("meteori18n.info.folder", LangStorage.langDirDisplay());
        }
    }

    /** 显示启动时是否清空指定目录（miss/add）。 */
    private static void showAutoClear(String target) {
        boolean value = "miss".equals(target) ? LangStorage.autoClearMiss() : LangStorage.autoClearAdd();
        send("meteori18n.autoclear.show", target, String.valueOf(value));
    }

    /** 设置启动清空开关：/meteori18n autoclear <miss|add> <true|false>。 */
    private static void setAutoClear(String target, String value) {
        Boolean parsed = parseBoolean(value);
        if (parsed == null) {
            sendError("meteori18n.autoclear.invalid");
            return;
        }
        try {
            LangStorage.setAutoClear(target, parsed);
            send("meteori18n.autoclear.set", target, String.valueOf(parsed));
        } catch (Exception e) {
            sendError("meteori18n.autoclear.error", e.getMessage() == null ? e.toString() : e.getMessage());
        }
    }

    private static Boolean parseBoolean(String value) {
        if (value == null) return null;
        String v = value.trim().toLowerCase(Locale.ROOT);
        if ("true".equals(v) || "on".equals(v) || "1".equals(v)) return Boolean.TRUE;
        if ("false".equals(v) || "off".equals(v) || "0".equals(v)) return Boolean.FALSE;
        return null;
    }

    /** 设置翻译来源与语言，落盘后立即重载。 */
    private static void load(String sourceArgument, String languageArgument) {
        String source = sourceArgument == null ? "" : sourceArgument.trim().toLowerCase(Locale.ROOT);
        String language = languageArgument == null ? "" : languageArgument.trim().toLowerCase(Locale.ROOT);

        if (!LangStorage.isValidSource(source)) {
            sendError("meteori18n.load.invalid-source");
            return;
        }
        if (!LangStorage.isValidLanguage(language)) {
            sendError("meteori18n.load.invalid-language");
            return;
        }
        if (!LangStorage.LANG_AUTO.equals(language) && !LangStorage.hasLanguage(source, language)) {
            sendError("meteori18n.load.not-found", language);
            return;
        }

        try {
            LangStorage.update(source, language);
            applyReload();
            send("meteori18n.load.success", sourceLabel(source),
                String.join(", ", TRANSLATOR.getLoadedLangCodes()), TRANSLATOR.getLoadedKeyCount());
        } catch (Exception e) {
            sendError("meteori18n.load.error", e.getMessage() == null ? e.toString() : e.getMessage());
        }
    }

    /** 与语言切换（LanguageManagerMixin）完全一致的重载流程。 */
    private static void applyReload() {
        ChatUtils.init();                           // 重建聊天前缀（ChatUtils 只在启动时初始化一次）
        LanguageRefresh.applyAll(true);              // 强制重载标准语言文件 + 重译模块/设置/分类/Tab/独立 Settings
        if (MeteorClient.mc.gui.screen() instanceof WidgetScreen widgetScreen) {
            widgetScreen.reload();                   // 刷新打开中的 Meteor GUI/HUD 编辑器控件树
        }
    }

    /** 来源（jar/folder）的本地化显示名。 */
    private static String sourceLabel(String source) {
        return Component.translatable("meteori18n.source." + source).getString();
    }

    private static void help() {
        send("meteori18n.help");
        send("meteori18n.help.root");
        send("meteori18n.help.help");
        send("meteori18n.help.reload");
        send("meteori18n.help.info");
        send("meteori18n.help.load");
        send("meteori18n.help.autoclear");
    }

    /** 发送一条带本地化前缀的普通聊天消息。 */
    private static void send(String key, Object... args) {
        addMessage(Component.translatable(key, args));
    }

    /** 发送一条带本地化前缀的红色错误消息。 */
    private static void sendError(String key, Object... args) {
        addMessage(Component.translatable(key, args).withStyle(ChatFormatting.RED));
    }

    private static void addMessage(Component message) {
        MutableComponent prefix = Component.literal("[")
            .withStyle(ChatFormatting.YELLOW)
            .append(Component.translatable("meteori18n.prefix").withStyle(ChatFormatting.DARK_PURPLE))
            .append(Component.literal("] ").withStyle(ChatFormatting.YELLOW));
        // 仅让「[彗星翻译]」前缀为紫色：消息自身有颜色（如 sendError 的红色）时保留，
        // 无颜色时显式补白，避免从父组件继承紫色。
        Component content = message.getStyle().getColor() != null
            ? message
            : message.copy().withStyle(ChatFormatting.WHITE);
        MeteorClient.mc.gui.hud.getChat().addClientSystemMessage(prefix.append(content));
    }
}
