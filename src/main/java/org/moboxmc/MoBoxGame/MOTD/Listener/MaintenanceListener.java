package org.moboxmc.MoBoxGame.MOTD.Listener;

import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.md_5.bungee.event.EventPriority;
import org.moboxmc.MoBoxGame.MOTD.Service.MaintenanceService;

/** 维护只处理列表描述和新登录；不触碰在线玩家、后端切服或认证状态。 */
public final class MaintenanceListener implements Listener {
    private final MaintenanceService maintenance;

    public MaintenanceListener(MaintenanceService maintenance) {
        this.maintenance = maintenance;
    }

    // 普通 Ping 处理完人数后，只覆盖最终描述。即使普通 MOTD 关闭也显示维护提示。
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onProxyPing(ProxyPingEvent event) {
        if (maintenance.isEnabled() && event.getResponse() != null) {
            event.getResponse().setDescriptionComponent(new TextComponent(MaintenanceService.DESCRIPTION));
        }
    }

    // LoginEvent 先于 Proxy/Auth 的 PostLoginEvent；不解除或覆盖其他插件的拒绝。
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLogin(LoginEvent event) {
        if (event.isCancelled() || !maintenance.isEnabled()) {
            return;
        }
        String name = event.getConnection() == null ? null : event.getConnection().getName();
        if (!maintenance.allowsLogin(name)) {
            event.setCancelReason(new TextComponent(MaintenanceService.LOGIN_REASON));
            event.setCancelled(true);
        }
    }
}
