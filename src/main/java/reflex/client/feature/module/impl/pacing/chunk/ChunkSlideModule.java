/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.pacing.chunk;

import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;
import velour.base.motion.Easing;

/**
 * new chunks slide in satifsyinlinyl instead of tping in
 */
public class ChunkSlideModule extends Module {
    //ms time
    private static final double TIME = 500;
    private static final double DEPTH = 16;

    private static final float CLOSE = 32;

    private static ChunkSlideModule instance;

    public ChunkSlideModule() {
        super("Chunk Slide");
        instance = this;
    }

    public static boolean on() {
        return instance != null && instance.enabled;
    }

    public static float slide(long builtAt, float x, float z) {
        if (!on() || x * x + z * z < CLOSE * CLOSE) {
            return 0;
        }

        double t = (Minecraft.getSystemTime() - builtAt) / TIME;
        if (t >= 1) {
            return 0;
        }
        return (float) (-DEPTH * (1 - Easing.OUT.apply(Math.max(0, t))));
    }
}