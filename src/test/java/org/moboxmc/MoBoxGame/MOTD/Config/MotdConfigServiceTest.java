package org.moboxmc.MoBoxGame.MOTD.Config;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MotdConfigServiceTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void releasesAndParsesDefaultTemplates() throws Exception {
        MotdConfigService service = new MotdConfigService(temporaryFolder.getRoot().toPath());
        MotdSettings settings = MotdConfigLoader.load(service.getConfig());

        assertTrue(Files.exists(temporaryFolder.getRoot().toPath().resolve("config.yml")));
        assertTrue(Files.exists(temporaryFolder.getRoot().toPath().resolve("messages.yml")));
        assertEquals(2,settings.getEntries().size());
        assertTrue(settings.getEntry(0).getLine1().contains("PC 1.8-26.3"));
        assertTrue(settings.getEntry(0).getLegacyLine2().startsWith("        \u00A77\u00A7l["));
        assertEquals(Integer.valueOf(2026),settings.getPlayerCounts().getMax());
        assertNull(settings.getPlayerCounts().getOnline());
    }
}