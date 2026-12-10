package com.yalu.addon.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 外部语言文件的存储层：负责 meteori18n/config.json 的读写、外部 lang 目录与
 * jar 内置语言文件的首次复制/后续合并，以及按语言代码读取外部翻译。
 * <p>
 * 目录结构与游戏运行目录一致：
 * <pre>
 * meteori18n/
 *   config.json      —— {"source":"jar|folder","language":"auto|xx_xx","autoClearMiss":true,"autoClearAdd":true}
 *   lang/xx_xx.json  —— 外部语言文件（首次启动时由 jar 内语言文件复制而来）
 *   miss/xx_xx.json  —— 缺失键清单（en_us 有而目标语言缺的键 + 运行期新键）
 *   add/xx_xx.json   —— 目标语言相对 jar 内 en_us 多出的键
 * </pre>
 */
public final class LangStorage {

    public static final String SOURCE_JAR = "jar";
    public static final String SOURCE_FOLDER = "folder";
    public static final String LANG_AUTO = "auto";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .setPrettyPrinting()
        .disableHtmlEscaping()
        .create();

    /** config.json 的内容。 */
    public static final class Config {
        public String source = SOURCE_JAR;
        public String language = LANG_AUTO;
        /** 启动时是否清空 meteori18n/miss。用包装类型以兼容旧配置缺失该字段的情况（默认 true）。 */
        public Boolean autoClearMiss = Boolean.TRUE;
        /** 启动时是否清空 meteori18n/add。 */
        public Boolean autoClearAdd = Boolean.TRUE;
    }

    private static final Config CONFIG = new Config();
    private static boolean configLoaded;
    /** 是否已把 jar 内语言文件同步到外部目录（每次启动仅一次）。 */
    private static boolean jarSynced;
    /** 是否已按配置清空 miss/add 目录（每次启动仅一次）。 */
    private static boolean startupCleared;

    private LangStorage() {}

    // --- 路径 ---

    private static Path gameDir() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null ? mc.gameDirectory.toPath() : null;
    }

    public static Path rootDir() {
        Path dir = gameDir();
        return dir != null ? dir.resolve("meteori18n") : null;
    }

    public static Path langDir() {
        Path root = rootDir();
        return root != null ? root.resolve("lang") : null;
    }

    public static Path configPath() {
        Path root = rootDir();
        return root != null ? root.resolve("config.json") : null;
    }

    /** 缺失键记录目录 meteori18n/miss。 */
    public static Path missDir() {
        Path root = rootDir();
        return root != null ? root.resolve("miss") : null;
    }

    /** 新增键记录目录 meteori18n/add。 */
    public static Path addDir() {
        Path root = rootDir();
        return root != null ? root.resolve("add") : null;
    }

    /** meteori18n/miss/xx_xx.json；语言代码未知时返回 null。 */
    public static Path missFile(String code) {
        Path dir = missDir();
        return dir != null && code != null && !code.isEmpty() ? dir.resolve(code + ".json") : null;
    }

    /** meteori18n/add/xx_xx.json；语言代码未知时返回 null。 */
    public static Path addFile(String code) {
        Path dir = addDir();
        return dir != null && code != null && !code.isEmpty() ? dir.resolve(code + ".json") : null;
    }

    /** 外部语言目录的字符串形式，供聊天/日志展示；不可用时返回 "-"。 */
    public static String langDirDisplay() {
        Path dir = langDir();
        return dir != null ? dir.toString() : "-";
    }

    // --- 配置 ---

    public static synchronized Config config() {
        if (!configLoaded) loadConfig();
        return CONFIG;
    }

    public static String getSource() {
        return config().source;
    }

    public static String getLanguage() {
        return config().language;
    }

    private static void loadConfig() {
        Path path = configPath();
        if (path == null) return; // Minecraft 尚未就绪，稍后再试
        configLoaded = true;
        if (!Files.isRegularFile(path)) {
            saveConfig();
            LOGGER.info("[MeteorTranslation] Created default config {}", path);
            return;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            Config loaded = GSON.fromJson(reader, Config.class);
            if (loaded != null) {
                if (isValidSource(loaded.source)) CONFIG.source = loaded.source;
                if (isValidLanguage(loaded.language)) CONFIG.language = loaded.language.trim().toLowerCase(Locale.ROOT);
                if (loaded.autoClearMiss != null) CONFIG.autoClearMiss = loaded.autoClearMiss;
                if (loaded.autoClearAdd != null) CONFIG.autoClearAdd = loaded.autoClearAdd;
            }
            LOGGER.info("[MeteorTranslation] Loaded config from {}: source={}, language={}", path, CONFIG.source, CONFIG.language);
        } catch (Exception e) {
            LOGGER.error("[MeteorTranslation] Failed to read config {}: {}", path, e.toString());
        }
    }

    public static synchronized void saveConfig() {
        Path path = configPath();
        if (path == null) return;
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(CONFIG), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("[MeteorTranslation] Failed to write config {}: {}", path, e.toString());
        }
    }

    /** 更新来源与语言并落盘。参数非法时抛 {@link IllegalArgumentException}。 */
    public static synchronized void update(String source, String language) {
        String src = source == null ? "" : source.trim().toLowerCase(Locale.ROOT);
        String lang = language == null ? "" : language.trim().toLowerCase(Locale.ROOT);
        if (!isValidSource(src)) throw new IllegalArgumentException("Unknown source: " + source);
        if (!isValidLanguage(lang)) throw new IllegalArgumentException("Invalid language: " + language);
        CONFIG.source = src;
        CONFIG.language = lang;
        saveConfig();
        LOGGER.info("[MeteorTranslation] Config updated: source={}, language={}, file={}", src, lang, configPath());
    }

    public static boolean isValidSource(String source) {
        return SOURCE_JAR.equals(source) || SOURCE_FOLDER.equals(source);
    }

    public static boolean isValidLanguage(String language) {
        if (language == null) return false;
        String lang = language.trim().toLowerCase(Locale.ROOT);
        return LANG_AUTO.equals(lang) || lang.matches("[a-z]{2,5}(_[a-z0-9]{2,8})?");
    }

    /** 启动时是否清空 meteori18n/miss（默认 true）。 */
    public static boolean autoClearMiss() {
        return !Boolean.FALSE.equals(config().autoClearMiss);
    }

    /** 启动时是否清空 meteori18n/add（默认 true）。 */
    public static boolean autoClearAdd() {
        return !Boolean.FALSE.equals(config().autoClearAdd);
    }

    /** 设置启动清空开关并落盘；target 仅支持 miss / add。 */
    public static synchronized void setAutoClear(String target, boolean value) {
        if ("miss".equals(target)) {
            CONFIG.autoClearMiss = value;
        } else if ("add".equals(target)) {
            CONFIG.autoClearAdd = value;
        } else {
            throw new IllegalArgumentException("Unknown target: " + target);
        }
        saveConfig();
        LOGGER.info("[MeteorTranslation] Config updated: autoClear{}={}, file={}", target, value, configPath());
    }

    // --- jar / 外部文件 ---

    /** 外部目录中是否存在指定语言文件。 */
    public static boolean hasExternalLanguage(String code) {
        Path file = externalFile(code);
        return file != null && Files.isRegularFile(file);
    }

    /** 指定来源下是否存在该语言文件。 */
    public static boolean hasLanguage(String source, String code) {
        if (SOURCE_FOLDER.equals(source)) return hasExternalLanguage(code);
        ResourceManager manager = currentResourceManager();
        if (manager == null) return false;
        return !manager.getResourceStack(langId(code)).isEmpty();
    }

    private static ResourceManager currentResourceManager() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null ? mc.getResourceManager() : null;
    }

    private static Identifier langId(String code) {
        return Identifier.fromNamespaceAndPath("yalu", "lang/" + code + ".json");
    }

    private static Path externalFile(String code) {
        Path dir = langDir();
        return dir != null ? dir.resolve(code + ".json") : null;
    }

    /** 读取外部语言文件；文件不存在或解析失败返回 null。 */
    public static LinkedHashMap<String, String> readExternal(String code) {
        Path file = externalFile(code);
        if (file == null || !Files.isRegularFile(file)) return null;
        try (InputStream in = Files.newInputStream(file)) {
            return readJson(in);
        } catch (Exception e) {
            LOGGER.error("[MeteorTranslation] Failed to read external lang file {}: {}", file, e.toString());
            return null;
        }
    }

    /** 读取 jar 内置语言文件（合并资源栈）；资源不存在返回 null。 */
    public static LinkedHashMap<String, String> readJar(ResourceManager manager, String code) {
        if (manager == null) return null;
        List<Resource> stack = manager.getResourceStack(langId(code));
        if (stack.isEmpty()) return null;
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        for (Resource resource : stack) {
            try (InputStream in = resource.open()) {
                map.putAll(readJson(in));
            } catch (IOException e) {
                LOGGER.error("[MeteorTranslation] Failed to read jar lang file {} from pack {}: {}",
                    code, resource.sourcePackId(), e.toString());
            }
        }
        return map;
    }

    /**
     * 启动时按配置清空 miss/add 目录（每次启动仅执行一次）。
     * 未就绪（Minecraft 尚未创建）时直接返回，等下一次调用再执行。
     */
    public static synchronized void clearGeneratedOnStart() {
        if (startupCleared || rootDir() == null) return;
        startupCleared = true;
        if (autoClearMiss()) {
            int removed = clearDirectory(missDir());
            LOGGER.info("[MeteorTranslation] Cleared miss dir on startup: {}, removed={}", missDir(), removed);
        }
        if (autoClearAdd()) {
            int removed = clearDirectory(addDir());
            LOGGER.info("[MeteorTranslation] Cleared add dir on startup: {}, removed={}", addDir(), removed);
        }
    }

    /** 删除目录下所有 .json 文件（保留目录本身），返回删除数量。 */
    public static int clearDirectory(Path dir) {
        if (dir == null || !Files.isDirectory(dir)) return 0;
        int removed = 0;
        try (var stream = Files.list(dir)) {
            for (Path file : stream.toList()) {
                if (!file.getFileName().toString().endsWith(".json")) continue;
                try {
                    if (Files.deleteIfExists(file)) removed++;
                } catch (IOException e) {
                    LOGGER.error("[MeteorTranslation] Failed to delete {}: {}", file, e.toString());
                }
            }
        } catch (IOException e) {
            LOGGER.error("[MeteorTranslation] Failed to list dir {}: {}", dir, e.toString());
        }
        return removed;
    }

    /** 把键值对写入指定 JSON 文件（自动创建父目录）。 */
    public static void writeLanguageFile(Path file, Map<String, String> entries) throws IOException {
        Files.createDirectories(file.getParent());
        writeJson(file, entries);
    }

    /** 外部目录内已存在的语言代码（用于命令补全），按字母序。 */
    public static List<String> availableExternalCodes() {
        List<String> codes = new ArrayList<>();
        Path dir = langDir();
        if (dir == null || !Files.isDirectory(dir)) return codes;
        try (var stream = Files.list(dir)) {
            stream.filter(p -> p.getFileName().toString().endsWith(".json"))
                .forEach(p -> {
                    String name = p.getFileName().toString();
                    codes.add(name.substring(0, name.length() - 5));
                });
        } catch (IOException e) {
            LOGGER.error("[MeteorTranslation] Failed to list external lang dir {}: {}", dir, e.toString());
        }
        codes.sort(String::compareTo);
        return codes;
    }

    /** jar 内置的语言代码（动态读取资源包），按字母序。 */
    public static List<String> availableJarCodes() {
        List<String> codes = new ArrayList<>();
        ResourceManager manager = currentResourceManager();
        if (manager == null) return codes;
        Map<Identifier, Resource> resources = manager.listResources("lang",
            id -> "yalu".equals(id.getNamespace()) && id.getPath().endsWith(".json"));
        for (Identifier id : resources.keySet()) {
            String name = fileName(id);
            codes.add(name.substring(0, name.length() - ".json".length()));
        }
        codes.sort(String::compareTo);
        return codes;
    }

    /** 指定来源下可用的语言代码（jar 读资源包，folder 读外部目录），用于命令补全。 */
    public static List<String> availableLanguages(String source) {
        return SOURCE_FOLDER.equals(source) ? availableExternalCodes() : availableJarCodes();
    }

    /** 外部文件的 mtime/size 签名：文件被修改后可用于触发重载。 */
    public static String externalSignature(Iterable<String> codes) {
        Path dir = langDir();
        if (dir == null) return "";
        StringBuilder sb = new StringBuilder();
        for (String code : codes) {
            Path file = dir.resolve(code + ".json");
            sb.append(code).append('=');
            try {
                if (Files.isRegularFile(file)) {
                    sb.append(Files.size(file)).append('@').append(Files.getLastModifiedTime(file).toMillis());
                } else {
                    sb.append("none");
                }
            } catch (IOException e) {
                sb.append("error");
            }
            sb.append(';');
        }
        return sb.toString();
    }

    /**
     * 启动时同步 jar 内置语言文件到外部目录：
     * 首次使用（目录不存在）时按 jar 内容原样复制；之后每次启动把 jar 中新增的键
     * 合并进外部文件（已有键保留外部值，不覆盖用户修改）。
     */
    public static synchronized void syncJarToFolder(ResourceManager manager) {
        if (jarSynced || manager == null) return;
        Path dir = langDir();
        if (dir == null) return;

        Map<Identifier, Resource> resources = manager.listResources("lang",
            id -> "yalu".equals(id.getNamespace()) && id.getPath().endsWith(".json"));
        if (resources.isEmpty()) {
            LOGGER.warn("[MeteorTranslation] No jar language files found for external sync, will retry later");
            return;
        }

        try {
            Files.createDirectories(dir);
            int seeded = 0, mergedFiles = 0, addedKeys = 0;
            for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
                String fileName = fileName(entry.getKey());
                Path target = dir.resolve(fileName);
                if (!Files.exists(target)) {
                    try (InputStream in = entry.getValue().open()) {
                        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                    seeded++;
                    LOGGER.info("[MeteorTranslation] Seeded external lang file {} from jar", target);
                } else {
                    LinkedHashMap<String, String> external = readFileMap(target);
                    LinkedHashMap<String, String> jar = readResourceMap(entry.getValue());
                    int before = external.size();
                    for (Map.Entry<String, String> e : jar.entrySet()) {
                        if (!external.containsKey(e.getKey())) external.put(e.getKey(), e.getValue());
                    }
                    if (external.size() > before) {
                        writeJson(target, external);
                        mergedFiles++;
                        addedKeys += external.size() - before;
                        LOGGER.info("[MeteorTranslation] Merged {} new keys from jar into external lang file {}", external.size() - before, target);
                    }
                }
            }
            jarSynced = true;
            LOGGER.info("[MeteorTranslation] External lang dir synced with jar: dir={}, seeded={}, mergedFiles={}, addedKeys={}",
                dir, seeded, mergedFiles, addedKeys);
        } catch (Exception e) {
            LOGGER.error("[MeteorTranslation] Failed to sync external lang dir {}: {}", dir, e.toString());
        }
    }

    private static String fileName(Identifier id) {
        String path = id.getPath();
        return path.substring(path.lastIndexOf('/') + 1);
    }

    private static LinkedHashMap<String, String> readResourceMap(Resource resource) throws IOException {
        try (InputStream in = resource.open()) {
            return readJson(in);
        }
    }

    private static LinkedHashMap<String, String> readFileMap(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            return readJson(in);
        }
    }

    private static LinkedHashMap<String, String> readJson(InputStream in) {
        JsonObject obj = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
            JsonElement value = entry.getValue();
            if (value != null && value.isJsonPrimitive()) map.put(entry.getKey(), value.getAsString());
        }
        return map;
    }

    private static void writeJson(Path file, Map<String, String> entries) throws IOException {
        JsonObject obj = new JsonObject();
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            obj.addProperty(entry.getKey(), entry.getValue());
        }
        Files.writeString(file, GSON.toJson(obj) + System.lineSeparator(), StandardCharsets.UTF_8);
    }
}
