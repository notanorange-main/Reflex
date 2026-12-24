/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.util;

import net.minecraft.client.Minecraft;

/**
 * Easing util
 */
public class EaseOut {
    private final float duration;
    private final long startTime;

    // duration is in ns
    public EaseOut(float duration) {
        this.duration = duration;
        this.startTime = Minecraft.getSystemTime();
    }

    public float get() {
        if (isFinished()) {
            return 1.0f;
        }
        float left = 1.0f - (Minecraft.getSystemTime() - startTime) / duration;
        return 1.0f - left * left * left * left;
    }

    public boolean isFinished() {
        return Minecraft.getSystemTime() - startTime >= duration;
    }
}