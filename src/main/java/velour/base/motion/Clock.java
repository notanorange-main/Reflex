/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package velour.base.motion;

import net.minecraft.client.Minecraft;

/**
 * time + is it moving?
 */
public class Clock {
    private static double lastMove = -1000;

    //ms
    public static double now() {
        return Minecraft.getSystemTime();
    }

    public static void moved() {
        lastMove = now();
    }

    public static boolean anyMoving() {
        return now() - lastMove < 200;
    }
}
