/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module.impl.toggle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;

public class ToggleSprintModule extends ToggleModule {
    private static ToggleSprintModule instance;

    public ToggleSprintModule() {
        super("Toggle Sprint", "Off when you stop");
        instance = this;
    }

    public static ToggleSprintModule get() {
        return instance;
    }

    public static boolean sprint(EntityPlayerSP player) {
        KeyBinding key = Minecraft.getMinecraft().gameSettings.keyBindSprint;
        if (instance == null) {
            return key.isKeyDown();
        }

        boolean before = instance.active();
        instance.tick(key, true, player.movementInput.moveForward <= 0);
        if (before && !instance.active()) {
            player.setSprinting(false);
        }
        return instance.enabled ? instance.active() : key.isKeyDown();
    }
}
