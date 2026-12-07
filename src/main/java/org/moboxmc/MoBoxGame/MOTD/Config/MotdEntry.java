package org.moboxmc.MoBoxGame.MOTD.Config;

import org.moboxmc.MoBoxGame.MOTD.Util.MiniMessageCompat;

/**
 * 一套不可变 MOTD。
 */
public final class MotdEntry {
    private final String id;
    private final String line1;
    private final String line2;
    private final String legacyLine1;
    private final String legacyLine2;

    public MotdEntry(String id, String line1, String line2) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("MOTD 标识不能为空");
        }
        if (line1 == null || line2 == null) {
            throw new IllegalArgumentException("MOTD 两行内容不能为空");
        }
        this.id = id;
        this.line1 = line1;
        this.line2 = line2;
        this.legacyLine1 = MiniMessageCompat.toLegacy(line1);
        this.legacyLine2 = MiniMessageCompat.toLegacy(line2);
    }

    public String getId() {
        return id;
    }

    public String getLine1() {
        return line1;
    }

    public String getLine2() {
        return line2;
    }

    public String getLegacyLine1() {
        return legacyLine1;
    }

    public String getLegacyLine2() {
        return legacyLine2;
    }

    /**
     * 生成 BungeeCord ServerPing 使用的两行 legacy 文本。
     */
    public String renderLegacy() {
        return legacyLine1 + "\n" + legacyLine2;
    }
}