package org.moboxmc.MoBoxGame.MOTD.Service;

import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.api.ServerPing;
import org.junit.Test;
import org.moboxmc.MoBoxGame.MOTD.Config.PlayerCountSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class PingDescriptionApplierTest {
    @Test
    public void changesOnlyDescriptionWhenNoPlayerOverride() {
        ServerPing response = response();
        ServerPing.Protocol protocol = response.getVersion();
        ServerPing.Players players = response.getPlayers();
        ServerPing.PlayerInfo[] sample = players.getSample();
        Favicon favicon = response.getFaviconObject();

        PingDescriptionApplier.apply(response,"\u00A77\u00A7l第一行\n        \u00A7b第二行");

        assertSame(protocol,response.getVersion());
        assertSame(players,response.getPlayers());
        assertSame(sample,response.getPlayers().getSample());
        assertSame(favicon,response.getFaviconObject());
        assertEquals(12,response.getPlayers().getOnline());
        assertEquals(100,response.getPlayers().getMax());
        assertTrue(response.getDescription().endsWith("\u00A77\u00A7l第一行\n        \u00A7b第二行"));
    }

    @Test
    public void maxOverrideKeepsRealOnlineAndPingObjects() {
        ServerPing response = response();
        ServerPing.Protocol protocol = response.getVersion();
        ServerPing.PlayerInfo[] sample = response.getPlayers().getSample();
        Favicon favicon = response.getFaviconObject();

        PingDescriptionApplier.apply(response,"新 MOTD",new PlayerCountSettings(true,Integer.valueOf(2026),null));

        assertSame(protocol,response.getVersion());
        assertSame(sample,response.getPlayers().getSample());
        assertSame(favicon,response.getFaviconObject());
        assertEquals(2026,response.getPlayers().getMax());
        assertEquals(12,response.getPlayers().getOnline());
        assertTrue(response.getDescription().endsWith("新 MOTD"));
    }

    @Test
    public void explicitOnlineOverrideKeepsSampleAndVersion() {
        ServerPing response = response();
        ServerPing.PlayerInfo[] sample = response.getPlayers().getSample();

        PingDescriptionApplier.apply(response,null,new PlayerCountSettings(true,null,Integer.valueOf(77)));

        assertSame(sample,response.getPlayers().getSample());
        assertEquals(100,response.getPlayers().getMax());
        assertEquals(77,response.getPlayers().getOnline());
    }

    private ServerPing response() {
        ServerPing.Protocol protocol = new ServerPing.Protocol("PC 1.8-26.3",47);
        ServerPing.PlayerInfo[] sample = new ServerPing.PlayerInfo[] {
                new ServerPing.PlayerInfo("MoBoxPlayer","00000000-0000-0000-0000-000000000001")
        };
        ServerPing.Players players = new ServerPing.Players(100,12,sample);
        Favicon favicon = Favicon.create("data:image/png;base64,AAAA");
        return new ServerPing(protocol,players,"旧 MOTD",favicon);
    }
}