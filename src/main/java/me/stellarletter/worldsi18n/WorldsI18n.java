package me.stellarletter.worldsi18n;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Worlds I18n —— mc-worlds 文本本地化引擎的独立子模组（纯服务端）。
 *
 * <p>mc-worlds 2.3.8 的命令输出全是 {@code Component.translatable(...)}，只带
 * {@code en_us.json}；中文客户端查不到 zh_cn 会回退到英文原文（它的部分句子还被拆成
 * 几个键拼接，于是渲染成「中文提示 + 英文键名/残句」的混排）。</p>
 *
 * <p>本模组在服务端把发给玩家的 mc-worlds 文本按内置 zh_cn 表解析成最终字符串（保留
 * 颜色样式）再以纯文本 Component 下发——客户端<b>无需安装任何资源包</b>，也不受客户端
 * 语言设置影响。与 MultiManhunt 等业务模组解耦，可单独安装。</p>
 */
public final class WorldsI18n implements ModInitializer {

    public static final String MOD_ID = "worlds-i18n";
    public static final Logger LOGGER = LoggerFactory.getLogger("WorldsI18n");

    @Override
    public void onInitialize() {
        LOGGER.info("WorldsI18n 已加载（mc-worlds 简体中文本地化引擎，内置 {} 条译文）", WorldsLanguage.size());
    }
}