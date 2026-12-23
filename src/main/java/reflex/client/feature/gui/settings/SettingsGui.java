/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.gui.settings;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import reflex.client.config.Config;
import reflex.client.feature.gui.clickgui.ClickGui;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;
import reflex.client.feature.module.Setting;

/**
 * The settings for one module
 */
public class SettingsGui extends GuiScreen {
    private static final int BACK_ID = -1;

    private final ModuleManager moduleManager;
    private final Module module;

    public SettingsGui(ModuleManager moduleManager, Module module) {
        this.moduleManager = moduleManager;
        this.module = module;
    }

    // oje button per setting, then a back button
    public void initGui() {
        buttonList.clear();

        for (int i = 0; i < module.settings.size(); i++) {
            Setting setting = module.settings.get(i);
            buttonList.add(new GuiButton(i, width / 2 - 100, 40 + i * 24, 200, 20, label(setting)));
        }

        int backY = 48 + module.settings.size() * 24;
        buttonList.add(new GuiButton(BACK_ID, width / 2 - 100, backY, 200, 20, "Back"));
    }

    protected void actionPerformed(GuiButton button) {
        if (button.id == BACK_ID) {
            mc.displayGuiScreen(new ClickGui(moduleManager));
            return;
        }

        Setting setting = module.settings.get(button.id);
        setting.next();
        button.displayString = label(setting);
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, module.name, width / 2, 20, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    public void onGuiClosed() {
        Config.save(moduleManager);
    }

    public boolean doesGuiPauseGame() {
        return false;
    }

    private String label(Setting setting) {
        return setting.name + ": " + setting.get();
    }
}
