package com.yalu.addon;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.yalu.addon.util.LangStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.BiConsumer;

public class Translator {
    private static final Logger LOGGER = LoggerFactory.getLogger(Translator.class);
    private final JsonObject langJson = new JsonObject();
    private Map<String, String> currentLangStrings;
    /** 记录已加载语言代码的签名，语言未变化时跳过重复 reload */
    private String loadedLangSignature;
    /** 最近一次加载的语言代码、来源（jar/folder）与键数，供 /meteori18n info 与日志展示。 */
    private volatile List<String> loadedLangCodes = List.of();
    private volatile String loadedSource = LangStorage.SOURCE_JAR;
    private volatile int loadedKeyCount;
    /** 已记入 lang.json 的缺失键集合，避免渲染路径（下拉框、按钮每帧）反复刷盘 */
    private final Set<String> recordedMissingKeys = Collections.synchronizedSet(new HashSet<>());

    /**
     * 只读查询翻译：命中返回译文，未命中返回 fallback，不写 lang.json。
     * 用于渲染路径（如下拉框每帧文本），避免缺失键反复写盘。
     */
    public String get(String key, String fallback) {
        if (this.currentLangStrings == null) return fallback;
        String value = this.currentLangStrings.get(key);
        return value != null ? value : fallback;
    }

    /** 最近一次加载的语言代码（如 en_us, zh_cn）。 */
    public List<String> getLoadedLangCodes() {
        return loadedLangCodes;
    }

    /** 最近一次加载使用的来源：jar 或 folder。 */
    public String getLoadedSource() {
        return loadedSource;
    }

    /** 最近一次加载的翻译键总数。 */
    public int getLoadedKeyCount() {
        return loadedKeyCount;
    }

    /**
     * 记录缺失键到 lang.json。渲染路径（下拉框、按钮每帧）会频繁以同一键查询，
     * 只在第一次见到该缺失键时写入一次，避免每帧写盘。
     * 命中返回译文；未命中时写入 lang.json 并返回 fallback。
     */
    public String recordMissing(String key, String fallback) {
        if (!this.recordedMissingKeys.add(key)) return get(key, fallback);
        return this.Translate(key, fallback);
    }

    public String Translate(String key,String name) {
        if (this.currentLangStrings == null) {
            return name;
        }
        String value = this.currentLangStrings.get(key);
        if(value != null){
            return value;
        }else{
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            langJson.addProperty(key,name);
            LOGGER.info("[MeteorTranslation] Missing key written to lang.json: {}", key);
            Path path = Paths.get("lang.json");
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                gson.toJson(langJson, writer);
            } catch (IOException e) {
                LOGGER.error("[MeteorTranslation] Failed to write lang.json: {}", e.toString());
            }
        }
        return name;
    }


    public void reload(ResourceManager manager)
    {
        reload(manager, false);
    }

    /** 强制重新加载标准语言文件，绕过幂等去重（用于 /meteori18n reload 手动重载）。 */
    public void forceReload(ResourceManager manager)
    {
        reload(manager, true);
    }

    private void reload(ResourceManager manager, boolean force)
    {
        // 首次加载时把 jar 内语言文件复制/合并到外部目录（meteori18n/lang）
        LangStorage.syncJarToFolder(manager);

        List<String> langCodes = getCurrentLangCodes();
        String source = LangStorage.getSource();

        // 幂等去重：启动时大量 Module/Setting 构造函数都会触发 reload，
        // 而语言代码、来源与外部文件都未变化时无需重新读文件，避免日志刷屏与重复 IO。
        // force=true 时（手动 reload 命令）跳过该判断，始终重新读取。
        String signature = langCodeSignature(langCodes) + "|" + source + "|" + LangStorage.externalSignature(langCodes);
        if (!force && signature.equals(loadedLangSignature)) return;

        LinkedHashMap<String, String> currentLangStrings = new LinkedHashMap<>();
        // 统计只针对所选目标语言（不含作为回退底座的 en_us）：
        // 若连同 en_us 一起统计，en_us 会始终贡献全量键，使键数恒等于 en_us 的键数，
        // 无法反映外部目录里目标语言文件实际提供了多少键。
        String statLangCode = targetLangCode(langCodes);
        LinkedHashMap<String, String> targetLangStrings = new LinkedHashMap<>();
        //从mixin获取管理器然后获取当前语言的语言代码，然后加载翻译文件
//		//这个方法会将语言文件内的键值对赋值给currentLangStrings（这是个HASHMAP（键值对））
        loadTranslations(manager, langCodes, source, statLangCode,
            currentLangStrings::put, targetLangStrings::put);
        //设置不可变的map 也就是说现在这个currentLangStrings就是当前语言的键值对翻译了
        this.currentLangStrings =
            Collections.unmodifiableMap(currentLangStrings);
        this.loadedLangSignature = signature;

        this.loadedLangCodes = List.copyOf(langCodes);
        this.loadedSource = source;
        this.loadedKeyCount = targetLangStrings.size();

        LOGGER.info("[MeteorTranslation] Translation load complete: source={}, languages={}, keys={} (target={})",
            source, String.join(", ", loadedLangCodes), loadedKeyCount, statLangCode);
        // 按键前缀分类统计翻译键数量（Button / Category / Dropdown / Gui / Module / Setting / Tab / mixinButton 等），便于观察各分类规模
        LOGGER.info("[MeteorTranslation] Translation keys by category: {}", summarizeCategories(targetLangStrings));
    }

    /** 用于键数统计的语言代码：列表末尾即目标语言（仅 en_us 时就是 en_us）。 */
    private static String targetLangCode(List<String> langCodes) {
        return langCodes.isEmpty() ? "en_us" : langCodes.get(langCodes.size() - 1);
    }

    /** 语言文件的固定分组顺序（与资源文件组序保持一致），未列出的前缀按字母序附在最后。 */
    private static final List<String> CATEGORY_ORDER = List.of(
        "Button", "Category", "Command", "Dropdown", "Gui", "Hud", "Module", "Setting", "Tab", "about",
        "hud_preset", "meteori18n", "mixinButton", "modmenu");

    /** 统计翻译键的顶部分组（第一个 . 之前的前缀）数量，按语言文件组序输出，末尾附总数。 */
    private static String summarizeCategories(Map<String, String> strings) {
        Map<String, Integer> counts = new HashMap<>();
        for (String key : strings.keySet()) {
            int dot = key.indexOf('.');
            String prefix = dot == -1 ? key : key.substring(0, dot);
            counts.merge(prefix, 1, Integer::sum);
        }

        List<String> prefixes = new ArrayList<>(counts.keySet());
        prefixes.sort((a, b) -> {
            int ia = CATEGORY_ORDER.indexOf(a), ib = CATEGORY_ORDER.indexOf(b);
            if (ia < 0) ia = CATEGORY_ORDER.size();
            if (ib < 0) ib = CATEGORY_ORDER.size();
            int c = Integer.compare(ia, ib);
            return c != 0 ? c : a.compareTo(b);
        });

        StringBuilder sb = new StringBuilder("total=").append(strings.size()).append(" [");
        for (int i = 0; i < prefixes.size(); i++) {
            String p = prefixes.get(i);
            if (i > 0) sb.append(", ");
            sb.append(p).append('=').append(counts.get(p));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String langCodeSignature(Iterable<String> langCodes) {
        StringBuilder sb = new StringBuilder();
        for (String code : langCodes) {
            sb.append(code).append(';');
        }
        return sb.toString();
    }

    private List<String> getCurrentLangCodes() {
        // Weird bug: Some users have their language set to "en_US" instead of
        // "en_us.json" for some reason. Last seen in 1.21.
        String configuredLanguage = LangStorage.getLanguage();
        String mainLangCode;
        if (LangStorage.LANG_AUTO.equals(configuredLanguage)) {
            // auto：跟随游戏当前语言
            mainLangCode = Minecraft.getInstance().getLanguageManager().getSelected().toLowerCase();
        } else {
            // 指定语言：忽略游戏语言，强制使用配置中的语言代码
            mainLangCode = configuredLanguage;
        }
        // 剥离可能带有的 .json 后缀，避免与 loadTranslations 追加的后缀重复
        mainLangCode = stripJsonSuffix(mainLangCode);

        ArrayList<String> langCodes = new ArrayList<>();
        langCodes.add("en_us");
        if(mainLangCode != null && !mainLangCode.isEmpty() && !"en_us".equals(mainLangCode))
            langCodes.add(mainLangCode);

        return langCodes;
    }

    private static String stripJsonSuffix(String langCode) {
        if (langCode.endsWith(".json")) {
            return langCode.substring(0, langCode.length() - 5);
        }
        return langCode;
    }

    private void loadTranslations(ResourceManager manager, Iterable<String> langCodes, String source,
                                  String statLangCode,
                                  BiConsumer<String, String> entryConsumer,
                                  BiConsumer<String, String> statConsumer)
    {
        boolean useExternal = LangStorage.SOURCE_FOLDER.equals(source);
        //遍历所有已经获取的语言代码
        for(String langCode : langCodes)
        {
            // 只有目标语言参与键数统计，en_us 仅作为回退兜底
            boolean stat = langCode.equals(statLangCode);
            BiConsumer<String, String> put = stat
                ? (key, value) -> { entryConsumer.accept(key, value); statConsumer.accept(key, value); }
                : entryConsumer;

            // folder 来源只读外部目录，jar 来源只读内置资源，两者互不作为回退
            if (useExternal) {
                Map<String, String> external = LangStorage.readExternal(langCode);
                if (external != null) {
                    external.forEach(put);
                    LOGGER.info("[MeteorTranslation] Loaded {} translations for {} from external folder ({})",
                        external.size(), langCode, LangStorage.langDirDisplay());
                } else {
                    LOGGER.warn("[MeteorTranslation] No external lang file for {}, skipped", langCode);
                }
                continue;
            }

            //设置路径
            String langFilePath = "lang/" + langCode + ".json";

            //注册语言ID
            Identifier langId = Identifier.fromNamespaceAndPath("yalu", langFilePath);

            int[] count = {0};
            for(Resource resource : manager.getResourceStack(langId))
                try(InputStream stream = resource.open())
                {
                    Language.loadFromJson(stream, (key, value) -> { put.accept(key, value); count[0]++; });

                }catch(IOException e)
                {
                    LOGGER.error("[MeteorTranslation] Failed to load translations for {} from pack {} (source=jar)", langCode, resource.sourcePackId(), e);
                }
            LOGGER.info("[MeteorTranslation] Loaded {} translations for {} from jar", count[0], langCode);
        }
    }
}
