/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module;

import reflex.client.feature.module.impl.*;
import reflex.client.feature.module.impl.blur.MenuBlurModule;
import reflex.client.feature.module.impl.blur.MotionBlurModule;
import reflex.client.feature.module.impl.chat.SmoothChatModule;
import reflex.client.feature.module.impl.hotbar.SmoothHotbarModule;
import reflex.client.feature.module.impl.pacing.FramePacingModule;
import reflex.client.feature.module.impl.pacing.chunk.ChunkSlideModule;
import reflex.client.feature.module.impl.sneak.SmoothSneak;
import reflex.client.feature.module.impl.tab.TabSlideModule;
import reflex.client.feature.module.impl.zoom.SmoothZoomModule;

import java.util.ArrayList;
import java.util.List;

/**
 * List of every module in Reflex so the game
 * and client has one place to find them
 */
public class ModuleManager {
    // All the modules
    public final List<Module> modules = new ArrayList<Module>();

    // lets other places load mods
    public void loadMods() {
        register(new FpsModule());
        register(new TabSlideModule());
        register(new SmoothChatModule());
        register(new MotionBlurModule());
        register(new SmoothSneak());
        register(new MenuBlurModule());
        register(new SmoothZoomModule());
        register(new SmoothHotbarModule());
        register(new FramePacingModule());
        // register(new ChunkSlideModule()); This is too buggy i'll fix this later
    }

    // adds a module to the list
    public void register(Module module) {
        modules.add(module);
    }
}