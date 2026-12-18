package me.stellarletter.worldsi18n;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * mc-worlds 的简体中文翻译表（{@code assets/mc-worlds/lang/zh_cn.json}，随本模组打包）。
 *
 * <p>mc-worlds 自带 en_us.json，命令文本都是 {@code Component.translatable(key, args)}，
 * 由客户端按自己的语言表渲染。中文客户端没有该模组的 zh_cn，查不到键时回退到 en_us 原文，
 * 于是出现中英混排。{@link WorldsText} 在服务端用这张表把文本解析成最终字符串后直接下发，
 * 客户端不需要任何资源包。</p>
 */
public final class WorldsLanguage {

    private static final String RESOURCE = "/assets/mc-worlds/lang/zh_cn.json";
    private static final Map<String, String> ENTRIES = load();

    private WorldsLanguage() {
    }

    private static Map<String, String> load() {
        Map<String, String> map = new HashMap<>();
        try (InputStream in = WorldsLanguage.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                WorldsI18n.LOGGER.warn("未找到内置的 {}，mc-worlds 文本将保持原文", RESOURCE);
                return map;
            }
            JsonObject obj = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                if (e.getValue().isJsonPrimitive()) {
                    map.put(e.getKey(), e.getValue().getAsString());
                }
            }
            WorldsI18n.LOGGER.info("已加载 mc-worlds 简体中文翻译 {} 条", map.size());
        } catch (Exception e) {
            WorldsI18n.LOGGER.warn("加载 {} 失败，mc-worlds 文本将保持原文：{}", RESOURCE, e.toString());
        }
        return Map.copyOf(map);
    }

    /** 取译文模板；没有则返回 null（调用方保留原 Component）。 */
    public static String get(String key) {
        return ENTRIES.get(key);
    }

    public static int size() {
        return ENTRIES.size();
    }
}
