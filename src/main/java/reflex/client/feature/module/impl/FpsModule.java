/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl;

import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;

/**
 * Shows your FPS, starts in the top left corner
 */
public class FpsModule extends Module {
    private static final int[] COLORS = { 0xFFFFFF, 0xFF5555, 0x55FF55, 0x55FFFF, 0xFFFF55 };

    private final Setting color = addSetting(new Setting("Color", "White", "Red", "Green", "Aqua", "Yellow"));
    private final Setting shadow = addSetting(new Setting("Shadow", "ON", "OFF"));
    private final Setting lower = addSetting(new Setting("lower fps", "OFF", "ON"));

    public FpsModule() {
        super("FPS");

        enabled = true;
        x = 2;
        y = 2;
    }

    // Draws the text, called every frame
    public void draw() {
        Minecraft mc = Minecraft.getMinecraft();
        int rgb = COLORS[color.index];

        if (shadow.get().equals("ON")) {
            mc.fontRendererObj.drawStringWithShadow(text(), x, y, rgb);
        } else {
            mc.fontRendererObj.drawString(text(), x, y, rgb);
        }
    }

    public int getWidth() {
        return Minecraft.getMinecraft().fontRendererObj.getStringWidth(text());
    }

    public int getHeight() {
        return 9;
    }

    private String text() {
        int fps = Minecraft.getDebugFPS();
        if (lower.get().equals("ON")) {
            fps = Math.max(0, fps - 20);
        }

        return "FPS: " + fps;
    }
}