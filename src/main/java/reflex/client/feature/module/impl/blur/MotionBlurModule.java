/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.blur;

import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;
import velour.base.effect.MotionBlur;

/**
 * Blurs the world when you turn
 */
public class MotionBlurModule extends Module {
    private static final double[] STRENGTHS = { 1.0, 1.6, 0.5 };
    private static final int[] SAMPLES = { 12, 20, 7 };

    private static MotionBlurModule instance;

    private final Setting strength = addSetting(new Setting("Strength", "Normal", "Strong", "Light"));
    private final Setting quality = addSetting(new Setting("Quality", "High", "MEGGA", "Low"));

    public MotionBlurModule() {
        super("Motion Blur");
        instance = this;
    }

    public static void blur() {
        if (instance == null || !instance.enabled) {
            MotionBlur.reset();
            return;
        }

        MotionBlur.draw(STRENGTHS[instance.strength.index], SAMPLES[instance.quality.index]);
    }
}