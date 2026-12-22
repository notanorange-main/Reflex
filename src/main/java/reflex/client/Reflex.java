/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client;

/**
 * The main file for starting and managing all systems
 * and all lifecycle events in Reflex
 */
public class Reflex {
    //Change the Strings below if you want to skid this <3
    public static final String CLIENT_NAME = "Reflex";
    public static final String EDITION = "Public";
    public static final String CLIENT_VERSION = "0.0.1-beta";

    // The instance for Reflex, the game reaches Reflex through this,
    // so nothing else ever needs to create an object
    public static final Reflex INSTANCE = new Reflex();

    // Private so a second copy can't be built by accident
    private Reflex() {
    }

    // Called in from Minecraft.startGame() after the game finishes loading
    public void init() {
        // Console log saying the Name, Edition, and Client version
        System.out.println(CLIENT_NAME + " " + EDITION + " " + CLIENT_VERSION + " started");
    }
}