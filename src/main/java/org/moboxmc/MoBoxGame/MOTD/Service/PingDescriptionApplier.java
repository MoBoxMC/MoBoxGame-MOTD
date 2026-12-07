package org.moboxmc.MoBoxGame.MOTD.Service;

import net.md_5.bungee.api.ServerPing;

/**
 * 只替换 ServerPing.description，保留版本、人数、样本和 favicon。
 *
 * setDescription(String) 在 BungeeCord 1.16 API 中标记为 deprecated，但它直接使用
 * TextComponent.fromLegacyText 保存 § 颜色码，能稳定保持旧服的两行 legacy 文本格式。
 */
public final class PingDescriptionApplier {
    private PingDescriptionApplier() {
    }

    @SuppressWarnings("deprecation")
    public static void apply(ServerPing response, String description) {
        if (response == null || description == null) {
            return;
        }
        response.setDescription(description);
    }
}