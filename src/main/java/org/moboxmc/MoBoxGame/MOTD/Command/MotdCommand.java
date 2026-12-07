package org.moboxmc.MoBoxGame.MOTD.Command;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;
import org.moboxmc.MoBoxGame.MOTD.MoBoxGameMOTD;

/**
 * /motd reload 与 /motd test 管理命令。
 */
public final class MotdCommand extends Command {
    private static final String PERMISSION = "moboxgame.motd.admin";
    private final MoBoxGameMOTD plugin;

    public MotdCommand(MoBoxGameMOTD plugin) {
        super("motd",PERMISSION);
        this.plugin = plugin;
        MoBoxGameMOTD.RuntimeState runtime = plugin.getRuntime();
        if (runtime != null) {
            setPermissionMessage(runtime.getMessages().get("general.no-permission"));
        }
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            send(sender,"general.no-permission","&c你没有权限执行这个操作。");
            return;
        }
        if (args.length != 1) {
            send(sender,"motd.usage","&c用法：/motd <reload|test>");
            return;
        }
        if ("reload".equalsIgnoreCase(args[0])) {
            boolean success = plugin.reloadPlugin();
            if (success) {
                send(sender,"motd.reload-success","&aMOTD 配置与消息已重新加载。");
            } else {
                send(sender,"motd.reload-failed","&cMOTD 重载失败，当前 MOTD 保持不变，请检查控制台日志。");
            }
            return;
        }
        if ("test".equalsIgnoreCase(args[0])) {
            showTest(sender);
            return;
        }
        send(sender,"motd.usage","&c用法：/motd <reload|test>");
    }

    private void showTest(CommandSender sender) {
        MoBoxGameMOTD.RuntimeState runtime = plugin.getRuntime();
        if (runtime == null) {
            send(sender,"motd.test-unavailable","&c当前没有可用的 MOTD 配置。");
            return;
        }
        String description = runtime.getMotdService().nextDescription();
        if (description == null) {
            send(sender,"motd.test-unavailable","&c当前没有可用的 MOTD 配置。");
            return;
        }
        send(sender,"motd.test-header","&e当前随机 MOTD 预览：");
        String[] lines = description.split("\\n",-1);
        for (int i = 0; i < lines.length; i++) {
            sender.sendMessage(TextComponent.fromLegacyText(lines[i]));
        }
    }

    private void send(CommandSender sender, String key, String fallback) {
        MoBoxGameMOTD.RuntimeState runtime = plugin.getRuntime();
        MessageService messages = runtime == null ? null : runtime.getMessages();
        String text = messages == null ? fallback : messages.get(key);
        sender.sendMessage(TextComponent.fromLegacyText(text));
    }
}