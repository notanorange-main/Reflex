/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client;

import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;
import net.minecraft.client.Minecraft;
import reflex.client.config.Config;
import reflex.client.feature.gui.clickgui.ClickGui;
import reflex.client.feature.hud.Hud;
import reflex.client.feature.hud.impl.cps.Clicks;
import reflex.client.feature.hud.impl.custom.CustomButton;
import reflex.client.feature.hud.impl.music.MusicScreen;
import reflex.client.feature.module.Module;
import reflex.client.feature.module.ModuleManager;

/**
 * The main file for starting and managing all systems
 * and all lifecycle events in Reflex
 */
public class Reflex {
    public static final String CLIENT_NAME = "Reflex";
    public static final String EDITION = "Nextgen";
    public static final String CLIENT_VERSION = "0.0.1";

    // The instance for Reflex, the game reaches Reflex through this,
    // so nothing else ever needs to create an object
    public static final Reflex INSTANCE = new Reflex();

    private ModuleManager moduleManager;
    private Hud hud;

    // Private so a second copy can't be built by accident
    private Reflex() {
    }

    // Called in Minecraft.startGame() after the game finishes loading
    public void init() {
        moduleManager = new ModuleManager();
        moduleManager.loadMods();

        // Has to be after loadMods so there are mods to load into
        Config.load(moduleManager);

        hud = new Hud(moduleManager);

        // Console log saying the Name, Edition, and Client version
        System.out.println(CLIENT_NAME + " " + EDITION + " " + CLIENT_VERSION + " started");
    }

    // Called in GuiIngame.renderGameOverlay() to draw stuff on screen
    public void renderHud() {
        hud.render();
    }

    public static String fullName() {
        return (CLIENT_NAME + "-" + EDITION + "-" + CLIENT_VERSION).toLowerCase();
    }

    public void openMods() {
        Minecraft.getMinecraft().displayGuiScreen(new ClickGui(moduleManager));
    }

    public void onMouse(int button) {
        Clicks.add(button);
    }

    public boolean onChatClick(int mouseX, int mouseY) {
        for (Module module : moduleManager.modules) {
            if (module.enabled && module instanceof CustomButton && ((CustomButton) module).has(mouseX, mouseY)) {
                ((CustomButton) module).press();
                return true;
            }
        }
        return false;
    }

    // Called in Minecraft.runTick() when a key gets pressed
    public void onKey(int key) {
        Minecraft mc = Minecraft.getMinecraft();

        //Only opens if you aren't already in some other menu
        if (key == KeyboardConstants.KEY_RSHIFT && mc.currentScreen == null) {
            mc.displayGuiScreen(new ClickGui(moduleManager));
        }
        if (mc.currentScreen == null) {
            for (Module module : moduleManager.modules) {
                if (module.enabled && module instanceof CustomButton && ((CustomButton) module).key() == key) {
                    ((CustomButton) module).press();
                }
            }
        }

        if (key == KeyboardConstants.KEY_M && mc.currentScreen == null && moduleManager.music.enabled) {
            mc.displayGuiScreen(new MusicScreen(moduleManager.music));
        }
    }
}
