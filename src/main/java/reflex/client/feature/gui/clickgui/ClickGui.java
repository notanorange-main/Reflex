/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.clickgui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import reflex.client.config.Config;
import reflex.client.feature.gui.hudeditor.HudEditor;
import reflex.client.feature.gui.settings.SettingsGui;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;

/**
 * The menu for turning modules on and off
 */
public class ClickGui extends GuiScreen {
    private static final int EDIT_HUD_ID = -1;
    private static final int SETTINGS_ID = 1000;

    private final ModuleManager moduleManager;

    public ClickGui(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    public void initGui() {
        buttonList.clear();

        for (int i = 0; i < moduleManager.modules.size(); i++) {
            Module module = moduleManager.modules.get(i);
            int y = 40 + i * 24;

            buttonList.add(new GuiButton(i, width / 2 - 100, y, 170, 20, label(module)));

            if (!module.settings.isEmpty()) {
                buttonList.add(new GuiButton(SETTINGS_ID + i, width / 2 + 74, y, 26, 20, "..."));
            }
        }

        int editY = 48 + moduleManager.modules.size() * 24;
        buttonList.add(new GuiButton(EDIT_HUD_ID, width / 2 - 100, editY, 200, 20, "Edit HUD"));
    }

    protected void actionPerformed(GuiButton button) {
        if (button.id == EDIT_HUD_ID) {
            mc.displayGuiScreen(new HudEditor(moduleManager));
        } else if (button.id >= SETTINGS_ID) {
            Module module = moduleManager.modules.get(button.id - SETTINGS_ID);
            mc.displayGuiScreen(new SettingsGui(moduleManager, module));
        } else {
            Module module = moduleManager.modules.get(button.id);
            module.toggle();
            button.displayString = label(module);
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();                       //makes bg darker
        super.drawScreen(mouseX, mouseY, partialTicks);//draws the screen
    }

    // saves whenever the menu closes
    public void onGuiClosed() {
        Config.save(moduleManager);
    }

    public boolean doesGuiPauseGame() {
        return false;
    }

    private String label(Module module) {
        return module.name + ": " + (module.enabled ? "ON" : "OFF");
    }
}
