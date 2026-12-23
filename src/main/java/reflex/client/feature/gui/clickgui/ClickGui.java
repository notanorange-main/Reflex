/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.clickgui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import reflex.client.feature.gui.hudeditor.HudEditor;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;

/**
 * The menu for turning modules on and off
 */
public class ClickGui extends GuiScreen {
    //modules never to <0 or was it 1 uhh should collide w this tho
    private static final int EDIT_HUD_ID = -1;

    private final ModuleManager moduleManager;

    public ClickGui(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    // Runs when the screen opens, makes one button per module
    public void initGui() {
        buttonList.clear();

        for (int i = 0; i < moduleManager.modules.size(); i++) {
            Module module = moduleManager.modules.get(i);

            buttonList.add(new GuiButton(i, width / 2 - 100, 40 + i * 24, 200, 20, label(module)));
        }

        //goes under the last module, opens the hud editorr
        int editY = 48 + moduleManager.modules.size() * 24;
        buttonList.add(new GuiButton(EDIT_HUD_ID, width / 2 - 100, editY, 200, 20, "Edit HUD"));
    }

    // Runs when a button gets clicked
    protected void actionPerformed(GuiButton button) {
        if (button.id == EDIT_HUD_ID) {
            mc.displayGuiScreen(new HudEditor(moduleManager));
            return;
        }

        Module module = moduleManager.modules.get(button.id);
        module.toggle();

        // Update the text so it says if its on or off
        button.displayString = label(module);
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();                       //makes bg darker
        super.drawScreen(mouseX, mouseY, partialTicks);//draws the screen
    }

    // Keeps singleplayer running while the menu is open
    public boolean doesGuiPauseGame() {
        return false;
    }

    // The text on a button
    private String label(Module module) {
        return module.name + ": " + (module.enabled ? "ON" : "OFF");
    }
}