package org.moboxmc.MoBoxGame.MOTD.Command;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;
import org.moboxmc.MoBoxGame.Lib.Message.ColorCode;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;
import org.moboxmc.MoBoxGame.MOTD.MoBoxGameMOTD.RuntimeState;
import org.moboxmc.MoBoxGame.MOTD.Service.MaintenanceService;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** MOTD 预览、配置重载和维护管理共用代理管理员权限。 */
public final class MotdCommand extends Command {
    private static final String PERMISSION = "moboxgame.motd.admin";
    private final Supplier<RuntimeState> runtime;
    private final BooleanSupplier reload;
    private final MaintenanceService maintenance;

    public MotdCommand(Supplier<RuntimeState> runtime, BooleanSupplier reload, MaintenanceService maintenance) {
        super("motd",PERMISSION);
        this.runtime = runtime;
        this.reload = reload;
        this.maintenance = maintenance;
        setPermissionMessage(message("general.no-permission","&c你没有权限执行这个操作。"));
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!hasPermission(sender)) {
            send(sender,"general.no-permission","&c你没有权限执行这个操作。");
        } else if (args.length > 0 && "maintenance".equalsIgnoreCase(args[0])) {
            manageMaintenance(sender,args);
        } else if (args.length == 1 && "reload".equalsIgnoreCase(args[0])) {
            if (reload.getAsBoolean()) {
                send(sender,"motd.reload-success","&aMOTD 配置与消息已重新加载。");
            } else {
                send(sender,"motd.reload-failed","&cMOTD 重载失败，当前 MOTD 保持不变，请检查控制台日志。");
            }
        } else if (args.length == 1 && "test".equalsIgnoreCase(args[0])) {
            showTest(sender);
        } else {
            send(sender,"motd.usage","&c用法：/motd <reload|test|maintenance on/off/status>");
        }
    }

    private void manageMaintenance(CommandSender sender, String[] args) {
        String action = args.length == 2 ? args[1] : "";
        if ("on".equalsIgnoreCase(action) || "off".equalsIgnoreCase(action)) {
            if (!maintenance.setEnabled("on".equalsIgnoreCase(action))) {
                send(sender,"maintenance.failed","&c维护状态保存失败，已保留原状态，请检查控制台日志。");
                return;
            }
        } else if (!"status".equalsIgnoreCase(action) && args.length != 1) {
            send(sender,"maintenance.usage","&e用法：/motd maintenance <on|off|status>");
            return;
        }
        if (maintenance.isEnabled()) {
            send(sender,"maintenance.enabled","&e服务器维护模式：已开启。");
        } else {
            send(sender,"maintenance.disabled","&a服务器维护模式：已关闭。");
        }
    }

    private void showTest(CommandSender sender) {
        if (maintenance.isEnabled()) {
            sender.sendMessage(new TextComponent(MaintenanceService.DESCRIPTION));
            return;
        }
        RuntimeState state = runtime.get();
        String description = state == null ? null : state.getMotdService().nextDescription();
        if (description == null) {
            send(sender,"motd.test-unavailable","&c当前没有可用的 MOTD 配置。");
            return;
        }
        send(sender,"motd.test-header","&e当前 MOTD 预览：");
        for (String line : description.split("\n",-1)) {
            sender.sendMessage(TextComponent.fromLegacyText(line));
        }
    }

    private void send(CommandSender sender, String key, String fallback) {
        sender.sendMessage(TextComponent.fromLegacyText(message(key,fallback)));
    }

    // 旧 messages.yml 没有维护消息键，直接使用中文默认值，不改写旧文件。
    private String message(String key, String fallback) {
        RuntimeState state = runtime.get();
        MessageService messages = state == null ? null : state.getMessages();
        return messages != null && messages.contains(key) ? messages.get(key) : ColorCode.translate(fallback);
    }
}
