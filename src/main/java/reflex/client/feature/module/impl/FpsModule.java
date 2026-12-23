/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl;

import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;

/**
 * Shows your FPS
 */
public class FpsModule extends Module {
    public FpsModule() {
        super("FPS");

        enabled = true; // Keep it enabled rn since we dont save settings yet

        // starting spot (top left)
        x = 2;
        y = 2;
    }

    // Draws the text, called every frame (not very performancey)
    public void draw() {
        //x and y so it can move 0xFFFFFF is.. still white
        Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(text(), x, y, 0xFFFFFF);
    }

    //as wide as the text
    public int getWidth() {
        return Minecraft.getMinecraft().fontRendererObj.getStringWidth(text());
    }

    //font heigh
    public int getHeight() {
        return 9;
    }

    private String text() {
        return "FPS: " + Minecraft.getDebugFPS();
    }
}