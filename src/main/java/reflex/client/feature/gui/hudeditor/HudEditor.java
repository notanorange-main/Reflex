/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.hudeditor;

import net.minecraft.client.gui.GuiScreen;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;

/**
 * The screen for dragging hud stuff around
 */
public class HudEditor extends GuiScreen {
    private final ModuleManager moduleManager;

    //The module being dragged, null when nth is
    private Module dragging;

    //where you grabbed it so it doesnt jump to your mouse
    private int grabX;
    private int grabY;

    public HudEditor(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (dragging != null) {
            //Follow the mouse but stay on the screen
            dragging.x = Math.max(0, Math.min(mouseX - grabX, width - dragging.getWidth()));
            dragging.y = Math.max(0, Math.min(mouseY - grabY, height - dragging.getHeight()));
        }

        //See threw box behind each one so you know what you can grab
        for (Module module : moduleManager.modules) {
            if (module.enabled && module.getWidth() > 0) {
                drawRect(module.x - 2, module.y - 2, module.x + module.getWidth() + 2,
                        module.y + module.getHeight() + 2, 0x66FFFFFF);
            }
        }
    }

    // pick up wtvr is under the mouse
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        //0 is left click I think or 1 we'll see
        if (button != 0) {
            return;
        }

        for (Module module : moduleManager.modules) {
            if (module.enabled && mouseX >= module.x && mouseX < module.x + module.getWidth()
                    && mouseY >= module.y && mouseY < module.y + module.getHeight()) {
                dragging = module;
                grabX = mouseX - module.x;
                grabY = mouseY - module.y;
            }
        }
    }

    //letting go drops it
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = null;
    }

    //kweeps singleplayer running while you edit
    public boolean doesGuiPauseGame() {
        return false;
    }
}