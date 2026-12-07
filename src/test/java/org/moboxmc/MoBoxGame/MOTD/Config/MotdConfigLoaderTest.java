package org.moboxmc.MoBoxGame.MOTD.Config;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigException;
import org.moboxmc.MoBoxGame.Lib.Config.MapConfig;
import org.moboxmc.MoBoxGame.Lib.Config.YamlConfig;

import java.net.URL;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class MotdConfigLoaderTest {
    @Test
    public void parsesTwoMotdsPlayersAndVersionTextFromYaml() throws Exception {
        URL resource = getClass().getClassLoader().getResource("motd-test-config.yml");
        assertNotNull(resource);
        Config config = new YamlConfig(Paths.get(resource.toURI()));
        MotdSettings settings = MotdConfigLoader.load(config);

        assertTrue(settings.isEnabled());
        assertTrue(settings.isRandom());
        assertEquals(0,settings.getDefaultIndex());
        assertEquals(2,settings.getEntries().size());
        assertEquals("a",settings.getEntry(0).getId());
        assertEquals("b",settings.getEntry(1).getId());
        assertTrue(settings.getEntry(0).getLine1().contains("PC 1.8-26.3"));
        assertTrue(settings.getEntry(1).getLine1().contains("PC 1.8-26.3"));
        assertTrue(settings.getEntry(1).renderLegacy().startsWith("\u00A77\u00A7l-=|"));
        assertTrue(settings.getEntry(0).getLegacyLine2().startsWith("        \u00A77\u00A7l["));
        assertTrue(settings.getPlayerCounts().isEnabled());
        assertEquals(Integer.valueOf(2026),settings.getPlayerCounts().getMax());
        assertNull(settings.getPlayerCounts().getOnline());
    }

    @Test
    public void missingPlayersSectionKeepsOriginalCounts() {
        MotdSettings settings = MotdConfigLoader.load(new MapConfig(minimalRoot()));
        assertFalse(settings.getPlayerCounts().hasOverrides());
    }

    @Test
    public void parsesExplicitOnlineOverride() {
        Map<String,Object> root = minimalRoot();
        Map<String,Object> players = section(root,"players");
        players.put("enabled",true);
        players.put("max",2026);
        players.put("online",777);
        MotdSettings settings = MotdConfigLoader.load(new MapConfig(root));
        assertTrue(settings.getPlayerCounts().hasOverrides());
        assertEquals(Integer.valueOf(2026),settings.getPlayerCounts().getMax());
        assertEquals(Integer.valueOf(777),settings.getPlayerCounts().getOnline());
    }

    @Test
    public void rejectsFutureConfigVersion() {
        Map<String,Object> root = minimalRoot();
        root.put("config-version",2);
        try {
            MotdConfigLoader.load(new MapConfig(root));
            fail("应当拒绝未来配置版本");
        } catch (ConfigException expected) {
            assertTrue(expected.getMessage().contains("未来配置版本"));
        }
    }

    @Test
    public void rejectsDuplicateIds() {
        Map<String,Object> root = minimalRoot();
        List<Map<String,Object>> entries = new ArrayList<Map<String,Object>>();
        entries.add(entry("same","line1","line2"));
        entries.add(entry("same","line1","line2"));
        section(root,"motd").put("entries",entries);
        try {
            MotdConfigLoader.load(new MapConfig(root));
            fail("应当拒绝重复 MOTD 标识");
        } catch (ConfigException expected) {
            assertTrue(expected.getMessage().contains("重复"));
        }
    }

    private Map<String,Object> minimalRoot() {
        Map<String,Object> root = new LinkedHashMap<String,Object>();
        root.put("config-version",1);
        Map<String,Object> motd = new LinkedHashMap<String,Object>();
        motd.put("enabled",true);
        motd.put("random",false);
        motd.put("default-entry","one");
        List<Map<String,Object>> entries = new ArrayList<Map<String,Object>>();
        entries.add(entry("one","line1","line2"));
        motd.put("entries",entries);
        root.put("motd",motd);
        return root;
    }

    @SuppressWarnings("unchecked")
    private Map<String,Object> section(Map<String,Object> root, String key) {
        Object value = root.get(key);
        if (value instanceof Map) {
            return (Map<String,Object>) value;
        }
        Map<String,Object> created = new LinkedHashMap<String,Object>();
        root.put(key,created);
        return created;
    }

    private Map<String,Object> entry(String id, String line1, String line2) {
        Map<String,Object> entry = new LinkedHashMap<String,Object>();
        entry.put("id",id);
        entry.put("line1",line1);
        entry.put("line2",line2);
        return entry;
    }
}