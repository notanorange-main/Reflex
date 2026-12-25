/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import reflex.client.feature.gui.hudeditor.HudEditor;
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
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (screen instanceof HudEditor && ((HudEditor) screen).isOpen()) {
            return;
        }
        ScaledResolution size = Minecraft.getMinecraft().scaledResolution;
        // Go threw every module and draw the ones that are on
        for (Module module : moduleManager.modules) {
            if (module.enabled) {
                module.place(size.getScaledWidth(), size.getScaledHeight());
                module.render();
            }
        }
    }
}