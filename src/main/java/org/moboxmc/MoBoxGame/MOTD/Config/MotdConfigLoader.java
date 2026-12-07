package org.moboxmc.MoBoxGame.MOTD.Config;

import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 解析并校验 MOTD 主配置。
 */
public final class MotdConfigLoader {
    public static final int CURRENT_CONFIG_VERSION = 1;
    private static final int MAX_ENTRIES = 128;
    private static final String DEFAULT_VERSION_TEXT = "PC 1.8-26.3";

    private MotdConfigLoader() {
    }

    public static MotdSettings load(Config config) {
        if (config == null) {
            throw new ConfigException("MOTD 配置不能为空");
        }
        int version = config.getInt("config-version",CURRENT_CONFIG_VERSION);
        if (version > CURRENT_CONFIG_VERSION) {
            throw new ConfigException("不支持未来配置版本：" + version);
        }
        if (version < 1) {
            throw new ConfigException("配置版本必须大于等于 1");
        }
        boolean enabled = config.getBoolean("motd.enabled",true);
        boolean random = config.getBoolean("motd.random",true);
        String versionText = config.getString("motd.version-text",DEFAULT_VERSION_TEXT).trim();
        if (versionText.isEmpty()) {
            versionText = DEFAULT_VERSION_TEXT;
        }
        Object rawEntries = config.get("motd.entries");
        if (!(rawEntries instanceof List)) {
            throw new ConfigException("motd.entries 必须是列表");
        }
        List<?> source = (List<?>) rawEntries;
        if (source.isEmpty()) {
            throw new ConfigException("motd.entries 至少需要一项");
        }
        if (source.size() > MAX_ENTRIES) {
            throw new ConfigException("motd.entries 最多支持 " + MAX_ENTRIES + " 项");
        }
        List<MotdEntry> entries = new ArrayList<MotdEntry>(source.size());
        Set<String> ids = new LinkedHashSet<String>();
        for (int i = 0; i < source.size(); i++) {
            Object item = source.get(i);
            if (!(item instanceof Map)) {
                throw new ConfigException("motd.entries 第 " + (i + 1) + " 项必须是映射");
            }
            Map<?,?> map = (Map<?,?>) item;
            String id = optionalText(map.get("id"),"motd-" + (i + 1));
            if (ids.contains(id)) {
                throw new ConfigException("MOTD 标识重复：" + id);
            }
            ids.add(id);
            String line1 = applyVersionText(requiredText(map,"line1",i),versionText);
            String line2 = applyVersionText(requiredText(map,"line2",i),versionText);
            entries.add(new MotdEntry(id,line1,line2));
        }
        String defaultId = config.getString("motd.default-entry","");
        int defaultIndex = findDefaultIndex(entries,defaultId);
        PlayerCountSettings playerCounts = loadPlayerCounts(config);
        return new MotdSettings(enabled,random,defaultIndex,playerCounts,entries);
    }

    private static PlayerCountSettings loadPlayerCounts(Config config) {
        boolean enabled = config.getBoolean("players.enabled",true);
        Integer max = optionalInt(config,"players.max");
        Integer online = optionalInt(config,"players.online");
        return new PlayerCountSettings(enabled,max,online);
    }

    private static Integer optionalInt(Config config, String path) {
        if (!config.contains(path)) {
            return null;
        }
        Object value = config.get(path);
        if (value == null || String.valueOf(value).trim().isEmpty()) {
            return null;
        }
        try {
            int parsed = value instanceof Number
                    ? ((Number) value).intValue()
                    : Integer.parseInt(String.valueOf(value).trim());
            if (parsed < 0) {
                throw new ConfigException(path + " 不能小于 0");
            }
            return Integer.valueOf(parsed);
        } catch (NumberFormatException e) {
            throw new ConfigException(path + " 必须是整数",e);
        }
    }

    private static String applyVersionText(String text, String versionText) {
        return text.replace("{version}",versionText);
    }

    private static int findDefaultIndex(List<MotdEntry> entries, String defaultId) {
        if (defaultId == null || defaultId.trim().isEmpty()) {
            return 0;
        }
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).getId().equals(defaultId)) {
                return i;
            }
        }
        throw new ConfigException("motd.default-entry 找不到对应标识：" + defaultId);
    }

    private static String optionalText(Object value, String defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        String text = String.valueOf(value);
        return text.trim().isEmpty() ? defaultValue : text;
    }

    private static String requiredText(Map<?,?> map, String key, int index) {
        Object value = map.get(key);
        if (value == null) {
            throw new ConfigException("motd.entries 第 " + (index + 1) + " 项缺少 " + key);
        }
        return String.valueOf(value);
    }
}