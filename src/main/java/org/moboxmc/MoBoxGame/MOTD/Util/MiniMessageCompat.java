package org.moboxmc.MoBoxGame.MOTD.Util;

import org.moboxmc.MoBoxGame.Lib.Message.ColorCode;

import java.util.HashMap;
import java.util.Map;

/**
 * 旧服 MiniMessage 标签到 BungeeCord 传统颜色码的轻量兼容转换。
 *
 * 只实现 MOTD 实际使用到的颜色、粗体、斜体、下划线、删除线、混淆和重置标签；
 * 不引入 MiniMessage 大型依赖，也不尝试支持点击、悬停、渐变等高级标签。
 */
public final class MiniMessageCompat {
    private static final Map<String,Character> COLORS = new HashMap<String,Character>();
    private static final Map<String,Character> FORMATS = new HashMap<String,Character>();

    static {
        putColor("black",'0');
        putColor("dark_blue",'1');
        putColor("dark_green",'2');
        putColor("dark_aqua",'3');
        putColor("dark_red",'4');
        putColor("dark_purple",'5');
        putColor("gold",'6');
        putColor("gray",'7');
        putColor("grey",'7');
        putColor("dark_gray",'8');
        putColor("dark_grey",'8');
        putColor("blue",'9');
        putColor("green",'a');
        putColor("aqua",'b');
        putColor("red",'c');
        putColor("light_purple",'d');
        putColor("yellow",'e');
        putColor("white",'f');

        putFormat("bold",'l');
        putFormat("b",'l');
        putFormat("italic",'o');
        putFormat("i",'o');
        putFormat("em",'o');
        putFormat("underline",'n');
        putFormat("u",'n');
        putFormat("strikethrough",'m');
        putFormat("st",'m');
        putFormat("obfuscated",'k');
        putFormat("obf",'k');
    }

    private MiniMessageCompat() {
    }

    /**
     * 将 MiniMessage 标签与传统 &amp; 颜色码统一转换为 Minecraft § 颜色码。
     */
    public static String toLegacy(String text) {
        if (text == null) {
            return null;
        }
        return ColorCode.translate(convertTags(text));
    }

    private static String convertTags(String text) {
        StringBuilder result = new StringBuilder(text.length() + 16);
        RenderState state = new RenderState();
        int index = 0;
        while (index < text.length()) {
            char current = text.charAt(index);
            if (current == '&' && index + 1 < text.length() && isLegacyCode(text.charAt(index + 1))) {
                state.acceptLegacy(text.charAt(index + 1));
                result.append(current).append(text.charAt(index + 1));
                index += 2;
                continue;
            }
            if (current == '<') {
                int end = text.indexOf('>',index + 1);
                if (end > index + 1) {
                    String rawTag = text.substring(index + 1,end);
                    String tag = normalizeTag(rawTag);
                    if (tag != null && applyTag(tag,state,result)) {
                        index = end + 1;
                        continue;
                    }
                }
            }
            result.append(current);
            index++;
        }
        return result.toString();
    }

    private static String normalizeTag(String rawTag) {
        if (rawTag == null) {
            return null;
        }
        String tag = rawTag.trim().toLowerCase(java.util.Locale.ENGLISH);
        if (tag.endsWith("/")) {
            tag = tag.substring(0,tag.length() - 1).trim();
        }
        return tag.isEmpty() ? null : tag;
    }

    private static boolean applyTag(String tag, RenderState state, StringBuilder result) {
        boolean closing = tag.startsWith("/");
        String name = closing ? tag.substring(1).trim() : tag;
        if (name.isEmpty()) {
            return false;
        }
        if (name.equals("reset")) {
            result.append("&r");
            state.reset();
            return true;
        }
        Character color = COLORS.get(name);
        if (color != null) {
            if (closing) {
                state.closeColor(result);
            } else {
                state.openColor(color.charValue(),result);
            }
            return true;
        }
        Character format = FORMATS.get(name);
        if (format != null) {
            state.changeFormat(format.charValue(),closing,result);
            return true;
        }
        return false;
    }

    private static boolean isLegacyCode(char code) {
        char lower = Character.toLowerCase(code);
        return (lower >= '0' && lower <= '9') || (lower >= 'a' && lower <= 'f')
                || lower == 'k' || lower == 'l' || lower == 'm' || lower == 'n'
                || lower == 'o' || lower == 'r';
    }

    private static boolean isLegacyColor(char code) {
        char lower = Character.toLowerCase(code);
        return (lower >= '0' && lower <= '9') || (lower >= 'a' && lower <= 'f');
    }

    private static void putColor(String name, char code) {
        COLORS.put(name,Character.valueOf(code));
    }

    private static void putFormat(String name, char code) {
        FORMATS.put(name,Character.valueOf(code));
    }

    private static final class RenderState {
        private Character color;
        private final java.util.ArrayList<Character> colorStack = new java.util.ArrayList<Character>();
        private int bold;
        private int italic;
        private int underline;
        private int strike;
        private int obfuscated;

        private void openColor(char code, StringBuilder result) {
            colorStack.add(color);
            color = Character.valueOf(code);
            appendStateAfterColor(result);
        }

        private void closeColor(StringBuilder result) {
            if (colorStack.isEmpty()) {
                return;
            }
            color = colorStack.remove(colorStack.size() - 1);
            appendFullState(result);
        }

        private void appendStateAfterColor(StringBuilder result) {
            if (color == null) {
                result.append("&r");
            } else {
                result.append('&').append(color.charValue());
            }
            appendFormats(result);
        }

        private void appendFullState(StringBuilder result) {
            if (color == null) {
                result.append("&r");
            } else {
                result.append('&').append(color.charValue());
            }
            appendFormats(result);
        }

        private void changeFormat(char code, boolean closing, StringBuilder result) {
            if (closing) {
                if (count(code) <= 0) {
                    return;
                }
                setCount(code,count(code) - 1);
                if (count(code) == 0) {
                    appendFullState(result);
                }
                return;
            }
            if (count(code) == 0) {
                result.append('&').append(code);
            }
            setCount(code,count(code) + 1);
        }

        private void acceptLegacy(char code) {
            char lower = Character.toLowerCase(code);
            if (isLegacyColor(lower)) {
                colorStack.clear();
                color = Character.valueOf(lower);
                resetFormats();
                return;
            }
            if (lower == 'r') {
                reset();
                return;
            }
            setCount(lower,1);
        }

        private int count(char code) {
            if (code == 'l') {
                return bold;
            }
            if (code == 'o') {
                return italic;
            }
            if (code == 'n') {
                return underline;
            }
            if (code == 'm') {
                return strike;
            }
            if (code == 'k') {
                return obfuscated;
            }
            return 0;
        }

        private void setCount(char code, int value) {
            if (code == 'l') {
                bold = value;
            } else if (code == 'o') {
                italic = value;
            } else if (code == 'n') {
                underline = value;
            } else if (code == 'm') {
                strike = value;
            } else if (code == 'k') {
                obfuscated = value;
            }
        }

        private void appendFormats(StringBuilder result) {
            if (obfuscated > 0) {
                result.append("&k");
            }
            if (bold > 0) {
                result.append("&l");
            }
            if (strike > 0) {
                result.append("&m");
            }
            if (underline > 0) {
                result.append("&n");
            }
            if (italic > 0) {
                result.append("&o");
            }
        }

        private void reset() {
            color = null;
            colorStack.clear();
            resetFormats();
        }

        private void resetFormats() {
            bold = 0;
            italic = 0;
            underline = 0;
            strike = 0;
            obfuscated = 0;
        }
    }
}