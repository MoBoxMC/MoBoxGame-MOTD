package org.moboxmc.MoBoxGame.MOTD;

import net.md_5.bungee.api.plugin.Plugin;
import org.moboxmc.MoBoxGame.Lib.API.LibApi;
import org.moboxmc.MoBoxGame.Lib.Bungee.BungeeLibProvider;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigService;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;
import org.moboxmc.MoBoxGame.Lib.Message.YamlMessageService;
import org.moboxmc.MoBoxGame.MOTD.Command.MotdCommand;
import org.moboxmc.MoBoxGame.MOTD.Config.MotdConfigLoader;
import org.moboxmc.MoBoxGame.MOTD.Config.MotdConfigService;
import org.moboxmc.MoBoxGame.MOTD.Config.MotdSettings;
import org.moboxmc.MoBoxGame.MOTD.Listener.MaintenanceListener;
import org.moboxmc.MoBoxGame.MOTD.Listener.MotdPingListener;
import org.moboxmc.MoBoxGame.MOTD.Service.MaintenanceService;
import org.moboxmc.MoBoxGame.MOTD.Service.MotdService;

import java.io.File;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

/**
 * MoBoxGame-MOTD BungeeCord 插件入口。
 *
 * 插件管理列表描述、人数展示和维护登录检查，不触碰协议版本、
 * 玩家样本或 favicon；重载时先构建完整新快照，再原子替换运行时状态。
 */
public final class MoBoxGameMOTD extends Plugin {
    private static final String LIB_PLUGIN_NAME = "MoBoxGame-Lib";

    private LibApi lib;
    private MaintenanceService maintenance;
    private volatile RuntimeState runtime;

    @Override
    public void onEnable() {
        try {
            File dataFolder = getDataFolder();
            if (!dataFolder.exists() && !dataFolder.mkdirs()) {
                throw new IllegalStateException("无法创建插件数据目录：" + dataFolder);
            }
            lib = requireSharedLib();
            RuntimeState next = loadRuntime(getDataFolder().toPath());
            runtime = next;
            maintenance = new MaintenanceService(dataFolder.toPath(),lib.getPlatform().getLogger());
            getProxy().getPluginManager().registerListener(this,new MotdPingListener(this));
            getProxy().getPluginManager().registerListener(this,new MaintenanceListener(maintenance));
            if (maintenance.isEnabled()) {
                lib.getPlatform().getLogger().warn("MoBoxGame-MOTD 已恢复维护模式，仅允许白名单新登录");
            }
            getProxy().getPluginManager().registerCommand(this,
                    new MotdCommand(this::getRuntime,this::reloadPlugin,maintenance));
            logInfo(next,"console.starting");
            logInfo(next,"console.loaded","motds",String.valueOf(next.getSettings().getEntries().size()));
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE,"MoBoxGame-MOTD 启动失败",e);
            throw e;
        }
    }

    @Override
    public void onDisable() {
        RuntimeState old = runtime;
        if (old != null) {
            logInfo(old,"console.stopped");
        }
        runtime = null;
    }

    /**
     * 重载配置与消息。只有完整解析成功后才替换当前运行时快照。
     */
    public synchronized boolean reloadPlugin() {
        // 名单撤销独立生效，即使普通 MOTD 配置解析失败也不沿用旧名单。
        maintenance.reloadWhitelist();
        RuntimeState old = runtime;
        try {
            RuntimeState next = loadRuntime(getDataFolder().toPath());
            runtime = next;
            logInfo(next,"console.reloaded","motds",String.valueOf(next.getSettings().getEntries().size()));
            return true;
        } catch (Exception e) {
            logError(old,"console.reload-failed",e);
            return false;
        }
    }

    static RuntimeState loadRuntime(Path directory) {
        ConfigService configService = new MotdConfigService(directory);
        MessageService messages = new YamlMessageService(configService.getMessages());
        MotdSettings settings = MotdConfigLoader.load(configService.getConfig());
        MotdService motdService = new MotdService(settings);
        return new RuntimeState(configService,messages,settings,motdService);
    }

    private LibApi requireSharedLib() {
        Plugin libPlugin = getProxy().getPluginManager().getPlugin(LIB_PLUGIN_NAME);
        if (!(libPlugin instanceof BungeeLibProvider)) {
            throw new IllegalStateException("MoBoxGame-Lib 共享插件未加载");
        }
        LibApi shared = ((BungeeLibProvider) libPlugin).getLibApi();
        if (shared == null || !shared.isStarted()) {
            throw new IllegalStateException("MoBoxGame-Lib 尚未完成启用");
        }
        return shared;
    }

    public RuntimeState getRuntime() {
        return runtime;
    }

    private void logInfo(RuntimeState state, String key) {
        logInfo(state,key,null,null);
    }

    private void logInfo(RuntimeState state, String key, String placeholder, String value) {
        if (state == null || lib == null) {
            return;
        }
        if (placeholder == null) {
            lib.getPlatform().getLogger().info(state.getMessages().get(key));
            return;
        }
        Map<String,Object> values = new HashMap<String,Object>();
        values.put(placeholder,value);
        lib.getPlatform().getLogger().info(state.getMessages().get(key,values));
    }

    private void logError(RuntimeState state, String key, Exception exception) {
        String reason = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
        if (state != null && lib != null) {
            Map<String,Object> values = new HashMap<String,Object>();
            values.put("reason",reason);
            lib.getPlatform().getLogger().error(state.getMessages().get(key,values),exception);
        } else {
            getLogger().log(Level.SEVERE,"MoBoxGame-MOTD 重载失败，已保留原 MOTD：" + reason,exception);
        }
    }

    /**
     * 运行时不可变状态快照。
     */
    public static final class RuntimeState {
        private final ConfigService configService;
        private final MessageService messages;
        private final MotdSettings settings;
        private final MotdService motdService;

        private RuntimeState(ConfigService configService, MessageService messages,
                             MotdSettings settings, MotdService motdService) {
            this.configService = configService;
            this.messages = messages;
            this.settings = settings;
            this.motdService = motdService;
        }

        public ConfigService getConfigService() {
            return configService;
        }

        public MessageService getMessages() {
            return messages;
        }

        public MotdSettings getSettings() {
            return settings;
        }

        public MotdService getMotdService() {
            return motdService;
        }
    }
}
