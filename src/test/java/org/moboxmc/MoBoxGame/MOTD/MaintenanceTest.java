package org.moboxmc.MoBoxGame.MOTD;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.event.EventBus;
import net.md_5.bungee.event.EventHandler;
import net.md_5.bungee.event.EventPriority;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.moboxmc.MoBoxGame.Lib.Bungee.BungeeLogger;
import org.moboxmc.MoBoxGame.MOTD.Command.MotdCommand;
import org.moboxmc.MoBoxGame.MOTD.Config.PlayerCountSettings;
import org.moboxmc.MoBoxGame.MOTD.Listener.MaintenanceListener;
import org.moboxmc.MoBoxGame.MOTD.Service.MaintenanceService;
import org.moboxmc.MoBoxGame.MOTD.Service.PingDescriptionApplier;

import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class MaintenanceTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();
    private final EventBus bus = new EventBus();
    private final Logger logger = Logger.getAnonymousLogger();
    private Path directory;
    private MaintenanceService maintenance;
    private MotdCommand command;
    private MoBoxGameMOTD.RuntimeState runtime;
    private String reply;

    @Before
    public void setup() {
        directory = folder.getRoot().toPath();
        logger.setUseParentHandlers(false);
        maintenance = new MaintenanceService(directory,new BungeeLogger(logger));
        bus.register(new MaintenanceListener(maintenance));
        runtime = MoBoxGameMOTD.loadRuntime(directory);
        command = new MotdCommand(() -> runtime,() -> {
            maintenance.reloadWhitelist();
            runtime = MoBoxGameMOTD.loadRuntime(directory);
            return true;
        },maintenance);
    }

    @Test
    public void commandsArePersistentAndStatusIsReadOnly() {
        assertFalse(maintenance.isEnabled());
        CommandSender console = sender("CONSOLE",true);
        command.execute(console,new String[] {"maintenance","status"});
        assertTrue(reply.contains("已关闭"));
        command.execute(console,new String[] {"maintenance","on","extra"});
        assertFalse(maintenance.isEnabled());
        command.execute(console,new String[] {"maintenance","on"});
        assertTrue(reply.contains("已开启"));
        command.execute(console,new String[] {"reload"});
        command.execute(console,new String[] {"test"});
        assertEquals("服务器维护中......",reply);
        assertTrue(new MaintenanceService(directory,new BungeeLogger(logger)).isEnabled());
        command.execute(sender("Admin",true),new String[] {"maintenance","off"});
        assertTrue(reply.contains("已关闭"));
        assertFalse(new MaintenanceService(directory,new BungeeLogger(logger)).isEnabled());
    }

    @Test
    public void legacyFilesAreNotRewrittenAndMaintenanceOverridesDisabledMotd() throws Exception {
        Path config = directory.resolve("config.yml");
        Path messages = directory.resolve("messages.yml");
        String oldConfig = "# 旧配置\nconfig-version: 1\nmotd:\n  enabled: false\n  entries:\n    - line1: 'A'\n      line2: 'B'\n";
        String oldMessages = "# 自定义消息\nmotd:\n  reload-success: '旧配置已加载'\n";
        Files.write(config,oldConfig.getBytes(StandardCharsets.UTF_8));
        Files.write(messages,oldMessages.getBytes(StandardCharsets.UTF_8));
        CommandSender console = sender("CONSOLE",true);
        command.execute(console,new String[] {"reload"});
        assertEquals("旧配置已加载",reply);
        assertNull(runtime.getMotdService().nextDescription());
        command.execute(console,new String[] {"maintenance","on"});
        assertTrue(reply.contains("已开启"));
        ServerPing response = new ServerPing();
        bus.post(new ProxyPingEvent(null,response,null));
        assertEquals("服务器维护中......",response.getDescriptionComponent().toPlainText());
        assertNull(response.getPlayers());
        assertNull(response.getFaviconObject());
        assertEquals(oldConfig,new String(Files.readAllBytes(config),StandardCharsets.UTF_8));
        assertEquals(oldMessages,new String(Files.readAllBytes(messages),StandardCharsets.UTF_8));
    }

    @Test
    public void writeFailureKeepsPreviousState() {
        Path invalidDirectory = directory.resolve("missing-directory");
        MaintenanceService service = new MaintenanceService(invalidDirectory,new BungeeLogger(logger));
        boolean before = service.isEnabled();
        assertFalse(service.setEnabled(!before));
        assertEquals(before,service.isEnabled());
    }

    @Test
    public void emptyOrMissingPrivateFileRejectsEveryLoginDuringMaintenance() throws Exception {
        assertFalse(Files.exists(directory.resolve("maintenance-whitelist.txt")));
        assertTrue(maintenance.setEnabled(true));
        assertTrue(login("Example_One").isCancelled());
        writeWhitelist("# 无豁免\n\n");
        command.execute(sender("CONSOLE",true),new String[] {"reload"});
        assertTrue(login("Example_One").isCancelled());
        assertTrue(new MaintenanceService(directory,new BungeeLogger(logger)).isEnabled());
    }

    @Test
    public void reloadReplacesWhitelistAndRevokesMissingOrInvalidFile() throws Exception {
        writeWhitelist("Example_One\n");
        assertTrue(maintenance.setEnabled(true));
        assertTrue(new MaintenanceService(directory,new BungeeLogger(logger)).allowsLogin("EXAMPLE_ONE"));
        CommandSender console = sender("CONSOLE",true);
        writeWhitelist("Example_Two\n");
        command.execute(console,new String[] {"reload"});
        assertTrue(login("Example_One").isCancelled());
        assertFalse(login("Example_Two").isCancelled());
        Files.delete(directory.resolve("maintenance-whitelist.txt"));
        command.execute(console,new String[] {"reload"});
        assertTrue(login("Example_Two").isCancelled());
        writeWhitelist("Example_Two\n*\n");
        command.execute(console,new String[] {"reload"});
        assertTrue(login("Example_Two").isCancelled());
        assertTrue(login("Guest").isCancelled());
        assertTrue(maintenance.isEnabled());
    }

    private void writeWhitelist(String text) throws Exception {
        Files.write(directory.resolve("maintenance-whitelist.txt"),text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void onlyExactAllowlistedNamesCanProceedAndNoneGainPermission() throws Exception {
        writeWhitelist("\uFEFF# 示例\n Example_One \nExample_Two\n");
        assertFalse(login("Guest").isCancelled());
        assertTrue(maintenance.setEnabled(true));
        for (String name : new String[] {"Example_One","eXAMPLE_one","Example_Two","EXAMPLE_TWO"}) {
            LoginEvent event = login(name);
            assertFalse(name,event.isCancelled());
            assertNull(event.getCancelReasonComponents());
            CommandSender player = sender(name,false);
            assertFalse(command.hasPermission(player));
            command.execute(player,new String[] {"maintenance","off"});
            assertTrue(reply.contains("没有权限"));
            assertTrue(maintenance.isEnabled());
        }
        for (String name : new String[] {"Admin","*","Example_One*"," Example_One","Example_One ","Example_Two1","Example_On","",null}) {
            LoginEvent event = login(name);
            assertTrue(name,event.isCancelled());
            assertEquals("服务器维护中，请稍后",BaseComponent.toPlainText(event.getCancelReasonComponents()));
        }
        assertTrue(maintenance.setEnabled(false));
        assertFalse(login("Guest").isCancelled());
    }

    @Test
    public void preservesEarlierDenialsEvenForAllowlistedNames() throws Exception {
        writeWhitelist("Example_One\n");
        bus.register(new EarlierListener());
        assertTrue(maintenance.setEnabled(true));
        for (String name : new String[] {"Example_One","Guest"}) {
            LoginEvent event = login(name);
            assertTrue(event.isCancelled());
            assertEquals("已有拒绝原因",BaseComponent.toPlainText(event.getCancelReasonComponents()));
        }
    }

    @Test
    public void lastPingDescriptionWinsWithoutChangingPlayersOrIcon() {
        ServerPing.PlayerInfo[] sample = {new ServerPing.PlayerInfo("Guest",UUID.randomUUID())};
        ServerPing.Players players = new ServerPing.Players(100,12,sample);
        ServerPing.Protocol version = new ServerPing.Protocol("BungeeCord",47);
        Favicon icon = Favicon.create("data:image/png;base64,AAAA");
        ServerPing response = new ServerPing(version,players,new TextComponent("初始"),icon);
        bus.register(new EarlierListener());
        assertTrue(maintenance.setEnabled(true));
        ProxyPingEvent event = new ProxyPingEvent(null,response,null);
        bus.post(event);
        assertSame(response,event.getResponse());
        assertEquals("服务器维护中......",response.getDescriptionComponent().toPlainText());
        assertSame(players,response.getPlayers());
        assertEquals(12,players.getOnline());
        assertEquals(2026,players.getMax());
        assertSame(sample,players.getSample());
        assertSame(icon,response.getFaviconObject());
        assertSame(version,response.getVersion());
        assertTrue(maintenance.setEnabled(false));
        bus.post(event);
        assertEquals("普通 MOTD",response.getDescriptionComponent().toPlainText());
    }

    public static final class EarlierListener {
        @EventHandler(priority = EventPriority.HIGH)
        public void deny(LoginEvent event) {
            event.setCancelReason(new TextComponent("已有拒绝原因"));
            event.setCancelled(true);
        }

        @EventHandler(priority = EventPriority.HIGH)
        public void normalPing(ProxyPingEvent event) {
            PingDescriptionApplier.apply(event.getResponse(),"普通 MOTD",new PlayerCountSettings(true,2026,null));
        }
    }

    private LoginEvent login(String name) {
        PendingConnection connection = (PendingConnection) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {PendingConnection.class},(proxy,method,args) -> {
                    if ("getName".equals(method.getName())) {
                        return name;
                    }
                    throw new AssertionError(method.getName());
                });
        LoginEvent event = new LoginEvent(connection,null);
        bus.post(event);
        return event;
    }

    private CommandSender sender(String name, boolean admin) {
        return (CommandSender) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {CommandSender.class},(proxy,method,args) -> {
                    switch (method.getName()) {
                        case "getName":
                            return name;
                        case "hasPermission":
                            assertEquals("moboxgame.motd.admin",args[0]);
                            return admin;
                        case "sendMessage":
                            reply = args[0] instanceof BaseComponent[] ? BaseComponent.toPlainText((BaseComponent[]) args[0])
                                    : ((BaseComponent) args[0]).toPlainText();
                            return null;
                        default:
                            throw new AssertionError(method.getName());
                    }
                });
    }
}
