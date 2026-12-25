/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.blur;

import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.Setting;
import velour.base.effect.MenuBlur;

/**
 * Blurs the game behind all menus
 */
public class MenuBlurModule extends Module {
    private static final double[] STRENGTHS = { 1.0, 1.6, 0.5 };

    private static MenuBlurModule instance;

    private final Setting strength = addSetting(new Setting("Strength", "Normal", "mega", "Light"));

    public MenuBlurModule() {
        super("Menu Blur");
        instance = this;
    }

    public static boolean on() {
        return instance != null && instance.enabled;
    }

    public static boolean blur() {
        if (!on()) {
            return false;
        }

        MenuBlur.draw(STRENGTHS[instance.strength.index]);
        return true;
    }

    public static void fadeOut() {
        if (on() && Minecraft.getMinecraft().currentScreen == null) {
            MenuBlur.fadeOut(STRENGTHS[instance.strength.index]);
        }
    }
}