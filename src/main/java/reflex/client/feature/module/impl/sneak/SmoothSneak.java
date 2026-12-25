/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.sneak;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import reflex.client.feature.module.Module;
import velour.base.motion.Animation;
import velour.v1.theme.Style;

/**
 * Makes smoothing sneak isntead of like snapping down
 */
public class SmoothSneak extends Module {
    private static final Animation eyes = Style.slide();

    private static SmoothSneak instance;
    private static float last;

    public SmoothSneak() {
        super("Smooth Sneak");
        instance = this;
    }

    // called in EntityRenderer.orientCamera() (incase skids wanna know the spots)
    public static float height(Entity entity) {
        float real = entity.getEyeHeight();
        boolean on = instance != null && instance.enabled;
        boolean you = entity == Minecraft.getMinecraft().thePlayer;

        if (on && you && Math.abs(real - last) < 0.2f) {
            eyes.to(real);
        } else {
            eyes.set(real);
        }

        last = real;
        return (float) eyes.get();
    }
}