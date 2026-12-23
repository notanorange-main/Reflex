/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module;

/**
 * One thing in Reflex that can be turned on or off,
 * like an FPS counter
 */
public class Module {
    // What the module is called
    public final String name;

    // If the module is enabled
    public boolean enabled;

    // Where it sits on screen, from the top left corner
    public int x;
    public int y;

    // Give it a name when you make it, ex. new Module("Monk")
    public Module(String name) {
        this.name = name;
    }

    // Flips it on or off
    public void toggle() {
        enabled = !enabled;
    }

    public void draw() {
    }

    // How big it is on screen and uh zero means theres nth there
    public int getWidth() {
        return 0;
    }

    public int getHeight() {
        return 0;
    }
}