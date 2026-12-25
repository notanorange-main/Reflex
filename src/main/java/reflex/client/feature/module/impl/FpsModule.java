/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl;

import net.minecraft.client.Minecraft;
import reflex.client.feature.hud.TextHud;
import reflex.client.feature.module.Setting;
import reflex.client.feature.module.setting.SwitchSetting;

/**
 * Shows your fps
 */
public class FpsModule extends TextHud {
    private final Setting text = new Setting("Text", "FPS: 60", "60 FPS", "60");
    private final SwitchSetting lower = new SwitchSetting("lower fps", false);

    public FpsModule() {
        super("FPS");
        addSetting(color);
        addSetting(text);
        addLook();
        addSetting(lower);

        enabled = true;
        x = 2;
        y = 2;
    }

    protected String[] lines() {
        int fps = Minecraft.getDebugFPS();
        if (lower.isOn()) {
            fps = Math.max(0, fps - 20);
        }

        return new String[] { text.get().replace("60", String.valueOf(fps)) };
    }
}
