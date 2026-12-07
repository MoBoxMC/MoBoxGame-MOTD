package org.moboxmc.MoBoxGame.MOTD.Config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 运行时 MOTD 配置快照。
 *
 * 重载时先完整构建新快照，再一次性替换，避免解析失败时清空旧 MOTD。
 */
public final class MotdSettings {
    private final boolean enabled;
    private final boolean random;
    private final int defaultIndex;
    private final PlayerCountSettings playerCounts;
    private final List<MotdEntry> entries;

    public MotdSettings(boolean enabled, boolean random, int defaultIndex, List<MotdEntry> entries) {
        this(enabled,random,defaultIndex,PlayerCountSettings.none(),entries);
    }

    public MotdSettings(boolean enabled, boolean random, int defaultIndex,
                        PlayerCountSettings playerCounts, List<MotdEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            throw new IllegalArgumentException("至少需要配置一套 MOTD");
        }
        if (defaultIndex < 0 || defaultIndex >= entries.size()) {
            throw new IllegalArgumentException("默认 MOTD 索引越界");
        }
        this.enabled = enabled;
        this.random = random;
        this.defaultIndex = defaultIndex;
        this.playerCounts = playerCounts == null ? PlayerCountSettings.none() : playerCounts;
        this.entries = Collections.unmodifiableList(new ArrayList<MotdEntry>(entries));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isRandom() {
        return random;
    }

    public int getDefaultIndex() {
        return defaultIndex;
    }

    public PlayerCountSettings getPlayerCounts() {
        return playerCounts;
    }

    public List<MotdEntry> getEntries() {
        return entries;
    }

    public MotdEntry getEntry(int index) {
        return entries.get(index);
    }
}