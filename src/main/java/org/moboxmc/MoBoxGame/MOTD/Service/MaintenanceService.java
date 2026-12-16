package org.moboxmc.MoBoxGame.MOTD.Service;

import org.moboxmc.MoBoxGame.Lib.Platform.LibLogger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 维护标记与私有名单只存在于本代理数据目录。命令串行更新，登录与 Ping 只读内存。
 */
public final class MaintenanceService {
    public static final String DESCRIPTION = "服务器维护中......";
    public static final String LOGIN_REASON = "服务器维护中，请稍后";
    private static final Pattern PLAYER_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");

    private final Path marker;
    private final Path whitelistFile;
    private final LibLogger logger;
    private volatile boolean enabled;
    private volatile Set<String> whitelist = Collections.emptySet();

    public MaintenanceService(Path directory, LibLogger logger) {
        this.marker = directory.resolve("maintenance.enabled");
        this.whitelistFile = directory.resolve("maintenance-whitelist.txt");
        this.logger = logger;
        reloadWhitelist();
        // 只有确定标记不存在时才按默认关闭处理。
        this.enabled = !Files.notExists(marker);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public synchronized boolean setEnabled(boolean next) {
        if (next) {
            // 进入维护前重新读取，避免停用期间已撤销的名字仍被放行。
            reloadWhitelist();
        }
        if (enabled == next) {
            return true;
        }
        try {
            if (next) {
                Files.createFile(marker);
            } else {
                Files.deleteIfExists(marker);
            }
        } catch (IOException | SecurityException e) {
            logger.error("MoBoxGame-MOTD 保存维护状态失败，保留原状态：" + marker,e);
            return false;
        }
        enabled = next;
        logger.info(next ? "MoBoxGame-MOTD 已开启维护模式" : "MoBoxGame-MOTD 已关闭维护模式");
        return true;
    }

    /** 缺失、不可读或任一行非法时撤销全部豁免，不保留旧名单，不记录内容。 */
    public synchronized void reloadWhitelist() {
        try {
            whitelist = readWhitelist();
        } catch (IOException | SecurityException e) {
            whitelist = Collections.emptySet();
            logger.warn("MoBoxGame-MOTD 私有白名单读取失败或格式错误，维护期间将拒绝所有新登录。");
        }
    }

    private Set<String> readWhitelist() throws IOException {
        if (Files.notExists(whitelistFile)) {
            return Collections.emptySet();
        }
        Set<String> names = new HashSet<String>();
        try (BufferedReader reader = Files.newBufferedReader(whitelistFile,StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            if (line != null && line.startsWith("\uFEFF")) {
                line = line.substring(1);
            }
            while (line != null) {
                String name = line.trim();
                if (!name.isEmpty() && !name.startsWith("#")) {
                    if (!PLAYER_NAME.matcher(name).matches()) {
                        throw new IOException("维护白名单格式错误");
                    }
                    names.add(name.toLowerCase(Locale.ROOT));
                }
                line = reader.readLine();
            }
        }
        return Collections.unmodifiableSet(names);
    }

    /** 只豁免本插件的维护检查，不赋权，也不改变 Auth 会话。 */
    public boolean allowsLogin(String name) {
        return !enabled || (name != null && PLAYER_NAME.matcher(name).matches()
                && whitelist.contains(name.toLowerCase(Locale.ROOT)));
    }
}
