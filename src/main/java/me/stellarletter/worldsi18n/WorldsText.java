package me.stellarletter.worldsi18n;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * 把 mc-worlds 的输出在服务端就地本地化成简体中文文本。
 *
 * <p>背景：mc-worlds 的命令输出几乎全是 {@code Component.translatable(...)}（键和译文只带
 * {@code en_us.json}），而且部分句子被拆成几个可独立翻译的键，例如</p>
 * <pre>
 *   Component.translatable("...command.create.creating")      // "Creating world "
 *       .append(Component.literal(id))
 *       .append(Component.translatable("...creating.progress")); // " please wait"
 * </pre>
 * <p>客户端拿到这种 Component 后按界面语言逐段查表：中文客户端没有 zh_cn，查不到就回退到
 * en_us 原文，于是出现「原版句子中文、mod 句子英文、夹着 id」的混排。这里在服务端按 zh_cn
 * 表解析成最终字符串（保留颜色样式）再以纯文本 Component 下发，客户端无需任何资源包。</p>
 *
 * <p>只处理含 mc-worlds 键的文本；其他模组/原版文本原样放行。</p>
 */
public final class WorldsText {

    private WorldsText() {
    }

    private static boolean isWorldsKey(String key) {
        return key != null && (key.startsWith("dev.wroud.mc.worlds.") || key.startsWith("gamerule.mc-worlds."));
    }

    /** 返回本地化后的纯文本 Component（风格与原组件一致）；不是 mc-worlds 的文本返回 {@code null}。 */
    public static Component localize(Component root) {
        if (root == null || !containsWorldsKey(root)) {
            return null;
        }
        try {
            MutableComponent out = resolve(root, true);
            return out;
        } catch (RuntimeException e) {
            WorldsI18n.LOGGER.debug("mc-worlds 文本本地化失败，保留原 Component：{}", e.toString());
            return null;
        }
    }

    private static boolean containsWorldsKey(Component c) {
        if (c == null) {
            return false;
        }
        if (c.getContents() instanceof TranslatableContents tc && isWorldsKey(tc.getKey())) {
            return true;
        }
        for (Component sibling : c.getSiblings()) {
            if (containsWorldsKey(sibling)) {
                return true;
            }
        }
        return false;
    }

    /** 解析一个组件树；返回 null 表示「原样保留」（非 worlds 内容或没有译文）。 */
    private static MutableComponent resolve(Component component, boolean root) {
        if (component == null) {
            return null;
        }
        MutableComponent result;
        if (component.getContents() instanceof TranslatableContents tc) {
            if (!isWorldsKey(tc.getKey())) {
                if (root) {
                    return null;
                }
                result = component.plainCopy();
            } else {
                String template = WorldsLanguage.get(tc.getKey());
                if (template == null) {
                    WorldsI18n.LOGGER.debug("缺少 mc-worlds 中文键 {}", tc.getKey());
                    return null;
                }
                result = format(template, tc.getArgs(), tc.getKey());
            }
        } else {
            if (root) {
                return null;
            }
            result = component.plainCopy();
        }
        if (result == null) {
            return null;
        }
        result.withStyle(component.getStyle());
        for (Component sibling : component.getSiblings()) {
            MutableComponent resolved = resolve(sibling, false);
            result.append(resolved != null ? resolved : sibling.copy());
        }
        return result;
    }

    /**
     * 用 {@code %s} / {@code %1$s}（也支持 %d）替换参数。顺序参数按出现顺序消费；
     * Component 参数递归解析并保留其样式；纯字符串参数按字面追加。
     */
    private static MutableComponent format(String template, Object[] args, String key) {
        MutableComponent out = Component.empty();
        StringBuilder literal = new StringBuilder();
        int next = 0; // 下一个顺序参数的下标
        int i = 0;
        while (i < template.length()) {
            char ch = template.charAt(i);
            if (ch == '%' && i + 1 < template.length()) {
                int j = i + 1;
                int k = j;
                while (k < template.length() && Character.isDigit(template.charAt(k))) {
                    k++;
                }
                int explicit = -1;
                if (k > j && k < template.length() && template.charAt(k) == '$') {
                    explicit = Integer.parseInt(template.substring(j, k)) - 1;
                    j = k + 1;
                }
                if (j < template.length() && (template.charAt(j) == 's' || template.charAt(j) == 'd')) {
                    if (literal.length() > 0) {
                        out.append(literal.toString());
                        literal.setLength(0);
                    }
                    int index = explicit >= 0 ? explicit : next++;
                    Object value = args != null && index >= 0 && index < args.length ? args[index] : null;
                    appendArg(out, value);
                    i = j + 1;
                    continue;
                }
            }
            literal.append(ch);
            i++;
        }
        if (literal.length() > 0) {
            out.append(literal.toString());
        }
        return out;
    }

    private static void appendArg(MutableComponent out, Object value) {
        if (value instanceof Component component) {
            MutableComponent resolved = resolve(component, false);
            out.append(resolved != null ? resolved : component.copy());
        } else if (value == null) {
            out.append(Component.literal("null"));
        } else {
            out.append(Component.literal(String.valueOf(value)));
        }
    }
}
