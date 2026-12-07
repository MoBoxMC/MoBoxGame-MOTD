package org.moboxmc.MoBoxGame.MOTD.Listener;

import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import org.moboxmc.MoBoxGame.MOTD.MoBoxGameMOTD;
import org.moboxmc.MoBoxGame.MOTD.Service.PingDescriptionApplier;

/**
 * BungeeCord 服务器列表 Ping 监听器。
 */
public final class MotdPingListener implements Listener {
    private final MoBoxGameMOTD plugin;

    public MotdPingListener(MoBoxGameMOTD plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onProxyPing(ProxyPingEvent event) {
        MoBoxGameMOTD.RuntimeState runtime = plugin.getRuntime();
        if (runtime == null) {
            return;
        }
        String description = runtime.getSettings().isEnabled()
                ? runtime.getMotdService().nextDescription()
                : null;
        PingDescriptionApplier.apply(event.getResponse(),description,runtime.getSettings().getPlayerCounts());
    }
}