package net.mcreator.permafrostparanoia.skating;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class SkateTuning {

    private SkateTuning() {}

    public static final double WALK_MPS = 4.317;

    public static final double ICE_MPS = 7.0;
    public static final double PACKED_ICE_MPS = 7.5;
    public static final double BLUE_ICE_MPS = 8.5;
    public static final double SNOW_MPS = 5.5;

    public static final double DRIFT_YAW_THRESHOLD = 150.0;
    public static final int DRIFT_WINDOW_TICKS = 20;
    public static final double DRIFT_SPEED_MIN_MPS = 5.0;
    public static final double DRIFT_IMPULSE_BPT = 0.28;
    public static final int DRIFT_IMPULSE_TICKS = 8;
    public static final int DRIFT_COOLDOWN_TICKS = 30;
    public static final double DRIFT_CHILL_BONUS = 8.0; // Part 2 hook

    public static final int DUST_WAKE_INTERVAL_TICKS = 3;

    public static boolean isSkateable(BlockState state) {
        return state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE) || state.is(Blocks.FROSTED_ICE) || state.is(Blocks.SNOW_BLOCK);
    }

    public static double speedFor(BlockState state) {
        if (state.is(Blocks.BLUE_ICE)) return BLUE_ICE_MPS;
        if (state.is(Blocks.PACKED_ICE)) return PACKED_ICE_MPS;
        if (state.is(Blocks.SNOW_BLOCK)) return SNOW_MPS;
        return ICE_MPS;
    }

    public static double multiplierFor(BlockState state) {
        return speedFor(state) / WALK_MPS;
    }
}