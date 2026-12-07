package org.moboxmc.MoBoxGame.MOTD.Service;

import org.junit.Test;
import org.moboxmc.MoBoxGame.MOTD.Config.MotdEntry;
import org.moboxmc.MoBoxGame.MOTD.Config.MotdSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MotdServiceTest {
    @Test
    public void usesDefaultEntryWhenRandomDisabled() {
        MotdSettings settings = settings(false,1);
        MotdService service = new MotdService(settings,new FixedRandom(1));
        assertEquals("b",service.selectEntry().getId());
    }

    @Test
    public void randomSelectsConfiguredEntry() {
        MotdSettings settings = settings(true,0);
        MotdService service = new MotdService(settings,new FixedRandom(1));
        assertEquals("b",service.selectEntry().getId());
        assertTrue(service.nextDescription().contains("\u00A7b你可曾玩过1.20的猎人游戏？"));
    }

    @Test
    public void randomSelectionCanUseBothConfiguredMotds() {
        MotdService service = new MotdService(settings(true,0),new SequenceRandom());
        assertTrue(service.nextDescription().contains("\u00A77A"));
        assertEquals("b",service.selectEntry().getId());
    }

    @Test
    public void disabledMotdReturnsNull() {
        MotdSettings settings = new MotdSettings(false,true,0,entries());
        MotdService service = new MotdService(settings,new FixedRandom(0));
        assertNull(service.nextDescription());
    }

    private MotdSettings settings(boolean random, int defaultIndex) {
        return new MotdSettings(true,random,defaultIndex,entries());
    }

    private List<MotdEntry> entries() {
        List<MotdEntry> entries = new ArrayList<MotdEntry>();
        entries.add(new MotdEntry("a","<grey>A","       <aqua>群"));
        entries.add(new MotdEntry("b","<yellow>B","        <aqua>你可曾玩过1.20的猎人游戏？"));
        return entries;
    }

    private static final class FixedRandom extends Random {
        private final int value;

        private FixedRandom(int value) {
            this.value = value;
        }

        @Override
        public int nextInt(int bound) {
            return value % bound;
        }
    }

    private static final class SequenceRandom extends Random {
        private int index;

        @Override
        public int nextInt(int bound) {
            return index++ % bound;
        }
    }
}