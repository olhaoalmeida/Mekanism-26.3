package fr.iglee42.evolvedmekanism.utils;

import net.minecraft.world.level.Level;

public final class EMNight {

    private EMNight() {
    }

    /**
     * Vanilla night, plus the displayed clock so a fixed-time dimension locked at night still counts.
     * {@link Level#isNight()} is false whenever the dimension has a fixed time.
     */
    public static boolean isNight(Level level) {
        // TODO(port): 26.3 replaced day time / fixed time with the world clock API
        return false;
    }
}
