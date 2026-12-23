/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl;

import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;

/**
 * Shows your fpss
 */
public class FpsModule extends Module {
    public FpsModule() {
        super("FPS");

        enabled = true; // Keep it enabled rn since we dont have a clickgui or a way to enable it
    }

    // Draws the text, called every frame (not very performancey)
    public void draw() {
        Minecraft mc = Minecraft.getMinecraft();

        // Dont draw when it's off or when the F3 screen is on
        if (!enabled || mc.gameSettings.showDebugInfo) {
            return;
        }

        // 2 2 is the spot on screen and 0xFFFFFF is white <3
        mc.fontRendererObj.drawStringWithShadow("FPS: " + Minecraft.getDebugFPS(), 2, 2, 0xFFFFFF);
    }
}