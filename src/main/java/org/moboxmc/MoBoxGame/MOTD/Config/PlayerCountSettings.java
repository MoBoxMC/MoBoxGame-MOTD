package org.moboxmc.MoBoxGame.MOTD.Config;

/**
 * 服务器列表玩家数覆盖配置。
 *
 * null 表示不对该字段做覆盖，因此未配置 online 时会保留真实在线人数。
 */
public final class PlayerCountSettings {
    private final boolean enabled;
    private final Integer max;
    private final Integer online;

    public PlayerCountSettings(boolean enabled, Integer max, Integer online) {
        if (max != null && max.intValue() < 0) {
            throw new IllegalArgumentException("players.max 不能小于 0");
        }
        if (online != null && online.intValue() < 0) {
            throw new IllegalArgumentException("players.online 不能小于 0");
        }
        this.enabled = enabled;
        this.max = max;
        this.online = online;
    }

    public static PlayerCountSettings none() {
        return new PlayerCountSettings(false,null,null);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Integer getMax() {
        return max;
    }

    public Integer getOnline() {
        return online;
    }

    /**
     * 是否真正需要改写 Players 对象。
     */
    public boolean hasOverrides() {
        return enabled && (max != null || online != null);
    }
}