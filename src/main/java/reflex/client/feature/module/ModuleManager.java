/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module;

import java.util.ArrayList;
import java.util.List;

/**
 * List of every module in Reflex so the game
 * and client has one place to find them
 */
public class ModuleManager {
    // All the modules
    public final List<Module> modules = new ArrayList<Module>();

    // adds a module to the list
    public void register(Module module) {
        modules.add(module);
    }
}