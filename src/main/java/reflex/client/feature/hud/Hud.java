/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud;

import net.minecraft.client.Minecraft;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;

/**
 * Draws all the on screen stuff for Reflex
 */
public class Hud {
    // Where Hud gets the list of modules from
    private final ModuleManager moduleManager;

    public Hud(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    public void render() {
        // Go threw every module and draw the ones that are on
        for (Module module : moduleManager.modules) {
            if (module.enabled) {
                module.draw();
            }
        }
    }
}