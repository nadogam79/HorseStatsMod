package dev.gallon.services;

import dev.gallon.domain.DisplayMinMax;
import dev.gallon.domain.GroupedKind;
import dev.gallon.domain.HorseStats;
import dev.gallon.domain.ModConfig;
import dev.gallon.domain.MountType;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DisplayServiceTest {
    @Test
    void overlayRespectsTheColoredStatsSetting() {
        ModConfig config = new ModConfig();
        config.setColoredStats(false);

        String message = DisplayService.buildOverlayMessage(config, stats()).getString();

        assertFalse(message.contains("\u00a7"));
    }

    @Test
    void combinedOverlayDisplaysTheOwnerOnlyOnce() {
        ModConfig config = new ModConfig();
        config.setGroupedStats(GroupedKind.GROUPED_AND_INDIVIDUAL);

        String message = DisplayService.buildOverlayMessage(config, stats()).getString();

        assertEquals(1, occurrences(message, "Alice"));
    }

    @Test
    void overlayDisplaysRawValuesNextToTheConvertedOnes() {
        for (GroupedKind kind : new GroupedKind[]{GroupedKind.INDIVIDUAL, GroupedKind.GROUPED_AND_INDIVIDUAL}) {
            ModConfig config = new ModConfig();
            config.setColoredStats(false);
            config.setGroupedStats(kind);

            String message = DisplayService.buildOverlayMessage(config, stats()).getString();

            assertTrue(message.contains(": 20.12 (20) "), message);
            assertTrue(message.contains(": 0.678900 (3.00) "), message);
            assertTrue(message.contains(": 0.231642 (10.00) "), message);
        }
    }

    @Test
    void aboveHeadLinesDisplayRawValuesNextToTheConvertedOnes() {
        ModConfig config = new ModConfig();
        config.setColoredStats(false);
        config.setDisplayMinMax(DisplayMinMax.MIN_AND_MAX);

        var lines = DisplayService.buildAboveHeadLines(config, stats());

        assertTrue(lines.get(0).getString().endsWith(": 20.12 (15/20/30)"), lines.get(0).getString());
        assertTrue(lines.get(1).getString().endsWith(": 0.678900 (1.153/3.00/5.9197)"), lines.get(1).getString());
        assertTrue(lines.get(2).getString().endsWith(": 0.231642 (4.856625/10.00/14.569875)"), lines.get(2).getString());
    }

    @Test
    void compactPanelOnlyDisplaysRawValues() {
        ModConfig config = new ModConfig();
        config.setColoredStats(false);
        config.setDisplayMinMax(DisplayMinMax.MIN_AND_MAX);

        var texts = DisplayService.buildCompactPanelTexts(config, stats());

        assertEquals(3, texts.size());
        assertTrue(texts.get(0).getString().endsWith(": 20.12"), texts.get(0).getString());
        assertTrue(texts.get(1).getString().endsWith(": 0.678900"), texts.get(1).getString());
        assertTrue(texts.get(2).getString().endsWith(": 0.231642"), texts.get(2).getString());
    }

    private static int occurrences(String value, String searched) {
        return (value.length() - value.replace(searched, "").length()) / searched.length();
    }

    private static HorseStats stats() {
        return new HorseStats(
                "Horse",
                20.0,
                3.0,
                10.0,
                20.123456789,
                0.6789,
                0.2316423,
                Optional.empty(),
                Optional.of("Alice"),
                MountType.HORSE
        );
    }
}
