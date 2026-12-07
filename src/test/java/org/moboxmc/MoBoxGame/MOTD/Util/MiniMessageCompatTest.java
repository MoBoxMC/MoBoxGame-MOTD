package org.moboxmc.MoBoxGame.MOTD.Util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MiniMessageCompatTest {
    @Test
    public void convertsLegacyMiniMessageColorsAndBold() {
        String source = "<grey><bold>-=| <yellow><bold>MoBoxMC 墨盒次元 <grey><bold>| <light_purple><bold>PC 1.8-26.3 <grey><bold>|=-";
        String expected = "\u00A77\u00A7l-=| \u00A7e\u00A7lMoBoxMC 墨盒次元 \u00A77\u00A7l| \u00A7d\u00A7lPC 1.8-26.3 \u00A77\u00A7l|=-";
        assertEquals(expected,MiniMessageCompat.toLegacy(source));
    }

    @Test
    public void preservesEightLeadingSpacesOnSecondLine() {
        String source = "        <grey><bold>[ <aqua>交流群788524912 <grey><bold>]";
        String expected = "        \u00A77\u00A7l[ \u00A7b\u00A7l交流群788524912 \u00A77\u00A7l]";
        assertEquals(expected,MiniMessageCompat.toLegacy(source));
    }

    @Test
    public void convertsClosingTagsWithoutLosingOtherFormatting() {
        String source = "<red><bold>A</bold>B</red>C";
        String expected = "\u00A7c\u00A7lA\u00A7cB\u00A7rC";
        assertEquals(expected,MiniMessageCompat.toLegacy(source));
    }

    @Test
    public void acceptsTraditionalAmpersandCodes() {
        String source = "&7&l[ &b交流群788524912 &7&l]";
        String expected = "\u00A77\u00A7l[ \u00A7b交流群788524912 \u00A77\u00A7l]";
        assertEquals(expected,MiniMessageCompat.toLegacy(source));
    }
}