/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client;

import reflex.client.feature.module.ModuleManager;
import reflex.client.feature.module.impl.FpsModule;

/**
 * The main file for starting and managing all systems
 * and all lifecycle events in Reflex
 */
public class Reflex {
    public static final String CLIENT_NAME = "Reflex";
    public static final String EDITION = "Public";
    public static final String CLIENT_VERSION = "0.0.1-beta";

    // The instance for Reflex, the game reaches Reflex through this,
    // so nothing else ever needs to create an object
    public static final Reflex INSTANCE = new Reflex();
    /**
     * This is temp to test if a module
     * will load; ima remove this later
     */
    private ModuleManager moduleManager;

    // Kept here too so renderHud() can draw it
    private FpsModule fps;

    // Private so a second copy can't be built by accident
    private Reflex() {
    }

    // Called in Minecraft.startGame() after the game finishes loading
    public void init() {
        /**
         * This is temp
         */
        moduleManager = new ModuleManager();

        fps = new FpsModule();
        moduleManager.register(fps);

        // Console log saying the Name, Edition, and Client version
        System.out.println(CLIENT_NAME + " " + EDITION + " " + CLIENT_VERSION + " started");
    }

    // Called in GuiIngame.renderGameOverlay() to draw stuff on screen, STILL TEMP
    public void renderHud() {
        fps.draw();
    }
}