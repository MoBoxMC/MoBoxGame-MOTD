package org.moboxmc.MoBoxGame.MOTD.Service;

import net.md_5.bungee.api.ServerPing;
import org.moboxmc.MoBoxGame.MOTD.Config.PlayerCountSettings;

/**
 * 安全应用服务器列表 description 与可选玩家数覆盖。
 *
 * 覆盖 Players 时只在原 Players 对象上设置 max/online，不替换 sample 数组，
 * 也不触碰 version、favicon 或 ServerPing 的其他字段。
 */
public final class PingDescriptionApplier {
    private PingDescriptionApplier() {
    }

    public static void apply(ServerPing response, String description) {
        apply(response,description,PlayerCountSettings.none());
    }

    public static void apply(ServerPing response, String description, PlayerCountSettings playerCounts) {
        if (response == null) {
            return;
        }
        if (description != null) {
            response.setDescription(description);
        }
        applyPlayerCounts(response,playerCounts);
    }

    private static void applyPlayerCounts(ServerPing response, PlayerCountSettings playerCounts) {
        if (playerCounts == null || !playerCounts.hasOverrides()) {
            return;
        }
        ServerPing.Players players = response.getPlayers();
        if (players == null) {
            int max = playerCounts.getMax() == null ? 0 : playerCounts.getMax().intValue();
            int online = playerCounts.getOnline() == null ? 0 : playerCounts.getOnline().intValue();
            response.setPlayers(new ServerPing.Players(max,online,null));
            return;
        }
        if (playerCounts.getMax() != null) {
            players.setMax(playerCounts.getMax().intValue());
        }
        if (playerCounts.getOnline() != null) {
            players.setOnline(playerCounts.getOnline().intValue());
        }
    }
}