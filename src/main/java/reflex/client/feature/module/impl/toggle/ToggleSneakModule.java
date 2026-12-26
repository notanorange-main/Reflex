/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.toggle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.KeyBinding;

public class ToggleSneakModule extends ToggleModule {
    private static ToggleSneakModule instance;

    public ToggleSneakModule() {
        super("Toggle Sneak", "Off when you jump");
        instance = this;
    }

    public static ToggleSneakModule get() {
        return instance;
    }

    public static boolean sneak(boolean jumping) {
        Minecraft mc = Minecraft.getMinecraft();
        KeyBinding key = mc.gameSettings.keyBindSneak;
        EntityPlayerSP player = mc.thePlayer;
        if (instance == null || player == null) {
            return key.isKeyDown();
        }

        boolean ground = !player.capabilities.isFlying && !player.isRiding();
        instance.tick(key, ground, jumping);
        if (!instance.enabled || !ground) {
            return key.isKeyDown();
        }
        return instance.active() && !(mc.currentScreen instanceof GuiContainer);
    }
}
