package org.moboxmc.MoBoxGame.MOTD.Service;

import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.api.ServerPing;
import org.junit.Test;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertSame;

public class PingDescriptionApplierTest {
    @Test
    public void changesOnlyDescription() {
        ServerPing.Protocol protocol = new ServerPing.Protocol("PC 1.8-1.20",47);
        ServerPing.PlayerInfo[] sample = new ServerPing.PlayerInfo[] {
                new ServerPing.PlayerInfo("MoBoxPlayer","00000000-0000-0000-0000-000000000001")
        };
        ServerPing.Players players = new ServerPing.Players(12,100,sample);
        Favicon favicon = Favicon.create("data:image/png;base64,AAAA");
        ServerPing response = new ServerPing(protocol,players,"旧 MOTD",favicon);

        PingDescriptionApplier.apply(response,"\u00A77\u00A7l第一行\n        \u00A7b第二行");

        assertSame(protocol,response.getVersion());
        assertSame(players,response.getPlayers());
        assertSame(sample,response.getPlayers().getSample());
        assertSame(favicon,response.getFaviconObject());
        assertTrue(response.getDescription().endsWith("\u00A77\u00A7l第一行\n        \u00A7b第二行"));
    }
}