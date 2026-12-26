/*
 * Copyright © 2026 Reflex Team. Licensed under the MIT License.
 * See the LICENSE file in the project root for details.
 */

package reflex.client.feature.module;

import reflex.client.feature.hud.impl.armor.ArmorModule;
import reflex.client.feature.hud.impl.bossbar.BossBarModule;
import reflex.client.feature.hud.impl.coords.CoordsModule;
import reflex.client.feature.hud.impl.cps.CpsModule;
import reflex.client.feature.hud.impl.keystrokes.KeystrokesModule;
import reflex.client.feature.hud.impl.music.MusicModule;
import reflex.client.feature.hud.impl.toggle.ToggleHudModule;
import reflex.client.feature.module.impl.*;
import reflex.client.feature.module.impl.blur.MenuBlurModule;
import reflex.client.feature.module.impl.blur.MotionBlurModule;
import reflex.client.feature.module.impl.chat.SmoothChatModule;
import reflex.client.feature.module.impl.hit.HitColorModule;
import reflex.client.feature.module.impl.hotbar.SmoothHotbarModule;
import reflex.client.feature.module.impl.light.FullbrightModule;
import reflex.client.feature.module.impl.look.FreelookModule;
import reflex.client.feature.module.impl.look.SnaplookModule;
import reflex.client.feature.module.impl.pacing.FramePacingModule;
import reflex.client.feature.module.impl.sneak.SmoothSneak;
import reflex.client.feature.module.impl.tab.TabSlideModule;
import reflex.client.feature.module.impl.toggle.ToggleSneakModule;
import reflex.client.feature.module.impl.toggle.ToggleSprintModule;
import reflex.client.feature.module.impl.zoom.SmoothZoomModule;
import velour.base.svg.Svg;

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
        register(new CoordsModule(), "HUD", "map-pin");
        register(new CpsModule(), "HUD", "mouse-pointer-click");
        register(new KeystrokesModule(), "HUD", "keyboard");
        register(music, "HUD", "sixteenth-notes");
        register(new BossBarModule(), "HUD", "skull");
        register(new ArmorModule(), "HUD", "shield");
        register(new ToggleHudModule(), "HUD", "toggle-right");
        register(new ToggleSprintModule(), "Movement", "footprints");
        register(new ToggleSneakModule(), "Movement", "arrow-down-to-line");
        register(new TabSlideModule(), "Smooth", "list");
        register(new SmoothChatModule(), "Smooth", "message-square");
        register(new MotionBlurModule(), "Visual", "wind");
        register(new SmoothSneak(), "Smooth", "chevrons-down");
        register(new MenuBlurModule(), "Visual", "app-window");
        register(new FullbrightModule(), "Visual", "sun");
        register(new HitColorModule(), "Visual", "swords");
        register(new FreelookModule(), "Visual", "rotate-3d");
        register(new SnaplookModule(), "Visual", "camera");
        register(new SmoothZoomModule(), "Smooth", "zoom-in");
        register(new SmoothHotbarModule(), "Smooth", "rectangle-ellipsis");
        register(new FramePacingModule(), "FPS", "gauge");
        // register(new ChunkSlideModule()); This is too buggy i'll fix this later
    }//yes I am so fucking lazy im not making a category and manually typing it and im using icons i found off lucide

    public Module find(String name) {
        for (Module module : modules) {
            if (module.name.equals(name)) {
                return module;
            }
        }
        return null;
    }

    // adds a module to the list
    public void register(Module module, String category, String icon) {
        module.category = category;
        module.icon = new Svg(icon, false);
        module.setHome();
        modules.add(module);
    }
}