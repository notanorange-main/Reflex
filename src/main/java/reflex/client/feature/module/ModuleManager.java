/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module;

import reflex.client.feature.hud.impl.music.MusicModule;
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
import velour.svg.Svg;

import java.util.ArrayList;
import java.util.List;

/**
 * List of every module in Reflex so the game
 * and client has one place to find them
 */
public class ModuleManager {
    // All the modules
    public final List<Module> modules = new ArrayList<Module>();
    public final MusicModule music = new MusicModule();

    // lets other places load mods
    public void loadMods() {
        register(new FpsModule(), "HUD", "chart-no-axes-column");
        register(new TabSlideModule(), "Smooth", "list");
        register(new SmoothChatModule(), "Smooth", "message-square");
        register(new MotionBlurModule(), "Visual", "wind");
        register(new SmoothSneak(), "Smooth", "chevrons-down");
        register(new MenuBlurModule(), "Visual", "app-window");
        register(new SmoothZoomModule(), "Smooth", "zoom-in");
        register(new SmoothHotbarModule(), "Smooth", "rectangle-ellipsis");
        register(new FramePacingModule(), "FPS", "gauge");
        register(music, "HUD", "sixteenth-notes");
        // register(new ChunkSlideModule()); This is too buggy i'll fix this later
    }//yes I am so fucking lazy im not making a category and manually typing it and im using icons i found off lucide

    // adds a module to the list
    public void register(Module module, String category, String icon) {
        module.category = category;
        module.icon = new Svg(icon, false);
        modules.add(module);
    }
}