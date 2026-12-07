package org.moboxmc.MoBoxGame.MOTD.Service;

import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.event.ProxyPingEvent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class BungeeApiCompatibilityTest {
    @Test
    public void requiredPingApisAreAvailable() throws Exception {
        assertEquals(ServerPing.class,ProxyPingEvent.class.getMethod("getResponse").getReturnType());
        assertNotNull(ServerPing.class.getMethod("setDescription",String.class));
        assertNotNull(ServerPing.class.getMethod("getVersion"));
        assertNotNull(ServerPing.class.getMethod("getPlayers"));
        assertNotNull(ServerPing.class.getMethod("getFaviconObject"));
        assertNotNull(ServerPing.Players.class.getMethod("setMax",int.class));
        assertNotNull(ServerPing.Players.class.getMethod("setOnline",int.class));
        assertNotNull(ServerPing.Players.class.getMethod("getSample"));
    }
}