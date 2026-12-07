package org.moboxmc.MoBoxGame.MOTD.Service;

import org.moboxmc.MoBoxGame.MOTD.Config.MotdEntry;
import org.moboxmc.MoBoxGame.MOTD.Config.MotdSettings;

import java.util.Random;

/**
 * 随机选择 MOTD 并生成 BungeeCord 描述文本。
 *
 * 配置快照与条目均为不可变对象，Random 在异步 Ping 事件中可安全并发调用。
 */
public final class MotdService {
    private final MotdSettings settings;
    private final Random random;

    public MotdService(MotdSettings settings) {
        this(settings,new Random());
    }

    public MotdService(MotdSettings settings, Random random) {
        if (settings == null) {
            throw new IllegalArgumentException("MOTD 配置不能为空");
        }
        if (random == null) {
            throw new IllegalArgumentException("随机数生成器不能为空");
        }
        this.settings = settings;
        this.random = random;
    }

    public MotdEntry selectEntry() {
        if (!settings.isRandom() || settings.getEntries().size() == 1) {
            return settings.getEntry(settings.getDefaultIndex());
        }
        return settings.getEntry(random.nextInt(settings.getEntries().size()));
    }

    public String nextDescription() {
        if (!settings.isEnabled()) {
            return null;
        }
        return selectEntry().renderLegacy();
    }

    public MotdSettings getSettings() {
        return settings;
    }
}