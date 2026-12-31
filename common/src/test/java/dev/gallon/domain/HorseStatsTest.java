package dev.gallon.domain;

import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HorseStatsTest {
    @Test
    void groupedStatsAveragesNormalizedValues() {
        HorseStats stats = horse(
                30.0,
                1.153,
                4.856625
        );

        assertEquals(33, stats.getGroupedStats());
    }

    @Test
    void groupedStatsKeepsBoundaryValues() {
        HorseStats minimumStats = horse(
                15.0,
                1.153,
                4.856625
        );
        HorseStats maximumStats = horse(
                30.0,
                5.9197,
                14.569875
        );

        assertEquals(0, minimumStats.getGroupedStats());
        assertEquals(100, maximumStats.getGroupedStats());
    }

    @Test
    void formatsRawValuesWithSixDecimals() {
        assertEquals("0.999975", HorseStats.formatRaw(0.9999754));
        assertEquals("0.337388", HorseStats.formatRaw(0.3373876));
        assertEquals("0.999435", HorseStats.formatRaw(0.999435));
        assertEquals("0.336447", HorseStats.formatRaw(0.336447));
        assertEquals("1.000000", HorseStats.formatRaw(1.0));
    }

    @Test
    void alwaysUsesADotAsDecimalSeparator() {
        Locale previous = Locale.getDefault();
        Locale.setDefault(Locale.FRANCE);
        try {
            HorseStats stats = horse(29.95, 5.9, 14.5);

            assertEquals("29.95", stats.getRawHealthStr());
            assertEquals("0.700000", stats.getRawJumpStrengthStr());
            assertEquals("0.225000", stats.getRawMovementSpeedStr());
            assertEquals("5.90", stats.getJumpHeightStr(false));
            assertEquals("14.50", stats.getSpeedStr(false));
        } finally {
            Locale.setDefault(previous);
        }
    }

    private HorseStats horse(double health, double jumpHeight, double speed) {
        return new HorseStats(
                "Test horse",
                health,
                jumpHeight,
                speed,
                health,
                0.7,
                0.225,
                Optional.empty(),
                Optional.empty(),
                MountType.HORSE
        );
    }
}
