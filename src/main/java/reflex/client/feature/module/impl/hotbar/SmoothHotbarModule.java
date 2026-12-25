/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.hotbar;

import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;
import velour.base.motion.Animation;
import velour.v1.theme.Style;

/**
 * that box is your hotbar sldies now <3
 */
public class SmoothHotbarModule extends Module {
    private static final Animation box = Style.slide();

    private static SmoothHotbarModule instance;
    private static int last;

    public SmoothHotbarModule() {
        super("Smooth Hotbar");
        instance = this;
    }

    public static boolean on() {
        return instance != null && instance.enabled;
    }

    //called in GuiIngame.renderTooltip() incase ur wondering
    public static float slot(int held) {
        if (on()) {
            box.to(held);
        } else {
            box.set(held);
        }

        last = held;
        return (float) box.get();
    }

    public static boolean moving() {
        Minecraft mc = Minecraft.getMinecraft();
        return on() && (box.moving() || mc.thePlayer != null && mc.thePlayer.inventory.currentItem != last);
    }
}